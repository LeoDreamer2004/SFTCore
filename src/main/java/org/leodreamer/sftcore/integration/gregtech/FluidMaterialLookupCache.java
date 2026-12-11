package org.leodreamer.sftcore.integration.gregtech;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.MethodsReturnNonnullByDefault;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

import java.util.concurrent.atomic.AtomicLong;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID)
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
