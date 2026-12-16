package org.leodreamer.sftcore.integration.ae2.logic;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternData;

import net.minecraft.world.level.Level;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEItemKey;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.MapMaker;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.util.List;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;

@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class ProcessingPatternCache {

    private static final ConcurrentMap<Level, ProcessingPatternCache> LEVELS = new MapMaker().weakKeys().makeMap();

    private final Cache<AEItemKey, IPatternDetails> decoded = CacheBuilder.newBuilder()
        .maximumSize(4096).build();
    private final Cache<Expansion, List<IPatternDetails>> expanded = CacheBuilder.newBuilder()
        .maximumWeight(8192)
        .weigher((Expansion key, List<IPatternDetails> patterns) -> 1 + patterns.size())
        .build();

    private ProcessingPatternCache() {}

    public static ProcessingPatternCache of(Level level) {
        return LEVELS.computeIfAbsent(level, ignored -> new ProcessingPatternCache());
    }

    public IPatternDetails decode(AEItemKey key, Supplier<IPatternDetails> decoder) {
        return getOrCreate(decoded, key, decoder);
    }

    public List<IPatternDetails> expand(
        WildcardPatternData data, boolean stable, Supplier<List<IPatternDetails>> generator
    ) {
        return getOrCreate(expanded, new Expansion(data, stable), generator);
    }

    private static <K, V> V getOrCreate(Cache<K, V> cache, K key, Supplier<V> factory) {
        var cached = cache.getIfPresent(key);
        if (cached != null) {
            return cached;
        }
        var value = factory.get();
        if (value != null) {
            cache.put(key, value);
        }
        return value;
    }

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        LEVELS.clear();
    }

    @SubscribeEvent
    public static void onUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof Level level) {
            LEVELS.remove(level);
        }
    }

    private record Expansion(WildcardPatternData data, boolean stable) {}
}
