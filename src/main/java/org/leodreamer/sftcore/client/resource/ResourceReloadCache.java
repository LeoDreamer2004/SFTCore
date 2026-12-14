package org.leodreamer.sftcore.client.resource;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;

import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.SequenceInputStream;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

/** Caches static packs only, for the lifetime of a single client resource reload. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class ResourceReloadCache {

    private static final int MAX_LOOKUPS_PER_PACK = 16_384;
    private static final int MAX_FILE_BYTES = 1024 * 1024;
    private static final long MAX_TOTAL_BYTES = 64L * 1024 * 1024;
    private static volatile @Nullable Session current;

    private ResourceReloadCache() {}

    public static synchronized Session begin() {
        var previous = current;
        if (previous != null) {
            previous.finish();
        }
        var session = new Session();
        current = session;
        return session;
    }

    public static synchronized void end(Session session) {
        session.finish();
        if (current == session) {
            current = null;
        }
    }

    public static final class Session {

        private final ConcurrentLinkedQueue<State> packs = new ConcurrentLinkedQueue<>();
        private final Entry missing = new Entry(this, InputStream::nullInputStream);
        private volatile boolean active = true;
        private volatile long bytes;

        private synchronized @Nullable State register() {
            if (!active) {
                return null;
            }
            var state = new State(this);
            packs.add(state);
            return state;
        }

        private synchronized void store(Entry entry, byte[] data) {
            if (active && bytes + data.length <= MAX_TOTAL_BYTES) {
                entry.data = data;
                bytes += data.length;
            }
        }

        private synchronized void finish() {
            if (!active) {
                return;
            }
            active = false;
            for (var pack : packs) {
                pack.entries.values().forEach(entry -> entry.data = null);
                pack.entries.clear();
                pack.namespaces = null;
            }
            packs.clear();
            bytes = 0;
        }
    }

    /** One instance per static pack; dynamic packs deliberately never use this adapter. */
    public static final class Pack {

        private volatile @Nullable State state;

        private @Nullable State state(PackType type) {
            var session = current;
            if (type != PackType.CLIENT_RESOURCES || session == null || !session.active) {
                return null;
            }
            var result = state;
            if (result == null || result.session != session) {
                synchronized (this) {
                    result = state;
                    if (result == null || result.session != session) {
                        state = result = session.register();
                    }
                }
            }
            return result;
        }

        public @Nullable IoSupplier<InputStream> resource(
            PackType type, ResourceLocation id, Supplier<@Nullable IoSupplier<InputStream>> loader
        ) {
            var cache = state(type);
            if (cache == null) {
                return loader.get();
            }
            var entry = cache.entries.get(id);
            if (entry == null) {
                if (cache.entries.size() >= MAX_LOOKUPS_PER_PACK) {
                    return loader.get();
                }
                entry = cache.entries.computeIfAbsent(id, key -> {
                    var source = loader.get();
                    return source == null ? cache.session.missing : new Entry(cache.session, source);
                });
            }
            if (!cache.session.active) {
                cache.entries.remove(id, entry);
            }
            return entry == cache.session.missing ? null : entry;
        }

        public PackResources.ResourceOutput output(PackType type, PackResources.ResourceOutput output) {
            var cache = state(type);
            if (cache == null) {
                return output;
            }
            return (id, source) -> {
                if (!cache.session.active || cache.entries.size() >= MAX_LOOKUPS_PER_PACK) {
                    output.accept(id, source);
                    return;
                }
                // An actual listing wins over an earlier missing-resource lookup.
                var entry = cache.entries.compute(
                    id,
                    (key, old) -> old == null || old == cache.session.missing ? new Entry(cache.session, source) : old
                );
                if (!cache.session.active) {
                    cache.entries.remove(id, entry);
                }
                output.accept(id, entry);
            };
        }

        public Set<String> namespaces(PackType type, Supplier<Set<String>> loader) {
            var cache = state(type);
            if (cache == null) {
                return loader.get();
            }
            var result = cache.namespaces;
            if (result == null) {
                synchronized (cache) {
                    result = cache.namespaces;
                    if (result == null) {
                        cache.namespaces = result = new HashSet<>(loader.get());
                    }
                }
            }
            // Preserve the original API's independently mutable result.
            return new HashSet<>(result);
        }
    }

    private static final class State {

        private final Session session;
        private final ConcurrentHashMap<ResourceLocation, Entry> entries = new ConcurrentHashMap<>();
        private volatile @Nullable Set<String> namespaces;

        private State(Session session) {
            this.session = session;
        }
    }

    private static final class Entry implements IoSupplier<InputStream> {

        private final Session session;
        private final IoSupplier<InputStream> source;
        private volatile byte @Nullable [] data;
        private volatile boolean opened;
        private volatile boolean oversized;

        private Entry(Session session, IoSupplier<InputStream> source) {
            this.session = session;
            this.source = source;
        }

        @Override
        public InputStream get() throws IOException {
            if (!session.active || oversized) {
                return source.get();
            }
            var cached = data;
            if (cached != null) {
                return new ByteArrayInputStream(cached);
            }
            // Do not allocate byte buffers for resources that are only opened once.
            if (!opened) {
                opened = true;
                return source.get();
            }
            synchronized (this) {
                if (!session.active || oversized || session.bytes >= MAX_TOTAL_BYTES) {
                    return source.get();
                }
                cached = data;
                if (cached != null) {
                    return new ByteArrayInputStream(cached);
                }
                var stream = source.get();
                byte[] bytes;
                try {
                    bytes = stream.readNBytes(MAX_FILE_BYTES + 1);
                } catch (IOException | RuntimeException | Error error) {
                    try {
                        stream.close();
                    } catch (IOException closeError) {
                        error.addSuppressed(closeError);
                    }
                    throw error;
                }
                if (bytes.length > MAX_FILE_BYTES) {
                    oversized = true;
                    return new SequenceInputStream(new ByteArrayInputStream(bytes), stream);
                }
                stream.close();
                session.store(this, bytes);
                return new ByteArrayInputStream(bytes);
            }
        }
    }
}
