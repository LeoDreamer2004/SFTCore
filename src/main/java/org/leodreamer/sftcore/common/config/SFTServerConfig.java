package org.leodreamer.sftcore.common.config;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import net.neoforged.neoforge.common.ModConfigSpec;

@DataGenScanned
public final class SFTServerConfig {

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue KEEP_DISTINCT;
    public static final ModConfigSpec.DoubleValue DURATION_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue WIRELESS_RATE_LIMIT;

    static {
        var builder = new ModConfigSpec.Builder();
        KEEP_DISTINCT = builder.comment("Exclude block items already listed as blocks from a full registry dump.")
            .define("keepDistinct", true);
        DURATION_MULTIPLIER = builder
            .comment("Duration multiplier for powered GregTech recipes. Reload recipes to apply changes.")
            .defineInRange("durationMultiplier", 1.0 / 3, 0.1, 1.0);
        WIRELESS_RATE_LIMIT = builder.comment("Limit wireless energy transfer based on bound energy storage.")
            .define("isWirelessRateEnable", true);
        SPEC = builder.build();
    }

    private SFTServerConfig() {}

    private static final String PREFIX = SFTCore.MOD_ID + ".configuration.";

    @RegisterLanguage("Remove duplicate block items from dumps")
    private static final String DISTINCT_LABEL = PREFIX + "keepDistinct";

    @RegisterLanguage("GregTech recipe duration multiplier")
    private static final String DURATION_LABEL = PREFIX + "durationMultiplier";

    @RegisterLanguage("Limit wireless energy transfer")
    private static final String WIRELESS_LABEL = PREFIX + "isWirelessRateEnable";
}
