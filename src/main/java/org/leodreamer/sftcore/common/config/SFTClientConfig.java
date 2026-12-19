package org.leodreamer.sftcore.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.Map;

public final class SFTClientConfig {

    public static final ModConfigSpec SPEC;
    public static final Map<String, String> LANG;
    public static final ModConfigSpec.EnumValue<HudLocation> HUD_LOCATION;
    public static final ModConfigSpec.IntValue HUD_OFFSET_X;
    public static final ModConfigSpec.IntValue HUD_OFFSET_Y;
    public static final ModConfigSpec.BooleanValue MECHANICAL_PIPES;
    public static final ModConfigSpec.BooleanValue PRESSURIZED_TUBES;
    public static final ModConfigSpec.BooleanValue UNIVERSAL_CABLES;

    static {
        var builder = new SFTConfigBuilder();
        builder.push("hud", "Wireless HUD", "Adjust where wireless energy information appears on screen.");
        HUD_LOCATION = builder.defineEnum(
            "hudLocation", HudLocation.LEFT_UPPER, "HUD position",
            "Anchor the HUD to a corner or center it at the top or bottom."
        );
        HUD_OFFSET_X = builder.defineInRange(
            "hudOffsetX", 0, -100, 100, "Horizontal offset",
            "Positive moves the HUD right. Negative moves it left."
        );
        HUD_OFFSET_Y = builder.defineInRange(
            "hudOffsetY", 0, -100, 100, "Vertical offset",
            "Positive values move the HUD away from the top or bottom edge. Negative values move it closer."
        );
        builder.pop();

        builder.push(
            "gpuTransmitters", "Mekanism GPU rendering",
            "Render Mekanism transmitter contents with Flywheel Indirect or Iris Flywheel Compat. " +
                "Requires transparent transmitters."
        );
        MECHANICAL_PIPES = builder.define(
            "mechanicalPipes", true, "Mechanical pipes", "Use Flywheel to render fluids inside mechanical pipes."
        );
        PRESSURIZED_TUBES = builder.define(
            "pressurizedTubes", true, "Pressurized tubes", "Use Flywheel to render chemicals in pressurized tubes."
        );
        UNIVERSAL_CABLES = builder.define(
            "universalCables", true, "Universal cables", "Use Flywheel to render energy inside universal cables."
        );
        builder.pop();

        SPEC = builder.build();
        LANG = builder.getLanguage();
    }

    private SFTClientConfig() {}
}
