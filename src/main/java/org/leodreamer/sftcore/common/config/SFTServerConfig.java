package org.leodreamer.sftcore.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.Map;

public final class SFTServerConfig {

    public static final ModConfigSpec SPEC;
    public static final Map<String, String> LANG;
    public static final ModConfigSpec.BooleanValue KEEP_DISTINCT;
    public static final ModConfigSpec.DoubleValue DURATION_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue WIRELESS_RATE_LIMIT;

    static {
        var builder = new SFTConfigBuilder();
        KEEP_DISTINCT = builder.define(
            "keepDistinct", true, "Remove duplicate block items from dumps",
            "Omit items already listed as blocks in full registry dumps."
        );
        DURATION_MULTIPLIER = builder.defineInRange(
            "durationMultiplier", 1.0 / 3, 0.1, 1.0, "GregTech recipe duration multiplier",
            "Multiply the duration of GregTech recipes that consume EU. The minimum duration is one tick. " +
                "Reload recipes to apply changes."
        );
        WIRELESS_RATE_LIMIT = builder.define(
            "isWirelessRateEnable", true, "Limit wireless energy transfer",
            "Limit each wireless energy transfer based on the bound energy storage. " +
                "Without a valid binding, no energy can be transferred while this limit is enabled."
        );

        SPEC = builder.build();
        LANG = builder.getLanguage();
    }

    private SFTServerConfig() {}
}
