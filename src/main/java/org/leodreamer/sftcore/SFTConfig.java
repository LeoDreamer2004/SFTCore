package org.leodreamer.sftcore;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

@EventBusSubscriber(modid = SFTCore.MOD_ID)
public class SFTConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec.BooleanValue KEEP_DISTINCT = BUILDER
        .comment("Whether to delete the repeated items which occurred in blocks")
        .define("keepDistinct", true);
    private static final ModConfigSpec.DoubleValue DURATION_MULTIPLIER = BUILDER
        .comment("Duration Multiplier for GT Machines")
        .defineInRange("durationMultiplier", 1.0 / 3, 0.1, 1);

    public static ModConfigSpec SPEC = BUILDER.build();
    public static boolean keepDistinct;
    public static double durationMultiplier;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent.Loading event) {
        keepDistinct = KEEP_DISTINCT.get();
        durationMultiplier = DURATION_MULTIPLIER.get();
    }
}
