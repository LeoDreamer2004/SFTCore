package org.leodreamer.sftcore.integration.gregtech;

import org.leodreamer.sftcore.SFTCore;

import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.concurrent.atomic.AtomicLong;

@Mod.EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class FluidMaterialLookupCache {

    private static final AtomicLong GENERATION = new AtomicLong();
    private static volatile long emptyGeneration = -1;

    private FluidMaterialLookupCache() {}

    public static long generation() {
        return GENERATION.get();
    }

    public static boolean isKnownEmpty(long generation) {
        return emptyGeneration == generation;
    }

    public static void recordEmpty(long generation) {
        emptyGeneration = generation;
    }

    public static void invalidate() {
        GENERATION.incrementAndGet();
    }

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        invalidate();
    }
}
