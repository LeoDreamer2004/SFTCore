package org.leodreamer.sftcore.client.renderer.structure;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.client.Minecraft;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.function.ToLongFunction;

/** Shared, render-thread-only caches. Register once per data type, never per screen. */
@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
public final class PreviewCache<K, V> {

    private static final List<PreviewCache<?, ?>> CACHES = new ArrayList<>();

    static int generation;

    private final Cache<K, V> entries;
    private final Map<K, CompletableFuture<V>> pending = new HashMap<>();

    public PreviewCache(int mebibytes, ToLongFunction<V> bytes) {
        entries = CacheBuilder.newBuilder()
            .concurrencyLevel(1)
            .maximumWeight((long) mebibytes << 20)
            .weigher((K key, V value) -> (int) Math.clamp(bytes.applyAsLong(value), 1L, Integer.MAX_VALUE))
            .build();
        CACHES.add(this);
    }

    @Nullable
    V find(K key) {
        return entries.getIfPresent(key);
    }

    void put(K key, V value) {
        entries.put(key, value);
    }

    /** Coalesce requests from duplicate JEI layouts without retaining their widgets. */
    public CompletableFuture<V> request(K key, Supplier<CompletableFuture<V>> build) {
        var cached = find(key);
        if (cached != null) {
            return CompletableFuture.completedFuture(cached);
        }
        var existing = pending.get(key);
        if (existing != null) {
            return existing;
        }
        var task = build.get();
        pending.put(key, task);
        task.whenCompleteAsync((value, failure) -> {
            if (!pending.remove(key, task)) {
                return;
            }
            if (failure == null) {
                put(key, value);
            } else {
                SFTCore.LOGGER.error("Failed to prepare structure preview for {}", key, failure);
            }
        }, Minecraft.getInstance());
        return task;
    }

    public void clear() {
        pending.clear();
        entries.invalidateAll();
    }

    private static void invalidate() {
        generation++;
        CACHES.forEach(PreviewCache::clear);
    }

    @SubscribeEvent
    public static void onModelReload(ModelEvent.BakingCompleted event) {
        invalidate();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        invalidate();
    }
}
