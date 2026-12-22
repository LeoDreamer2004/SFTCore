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
    public static final ModConfigSpec.BooleanValue ALLOY_TOOLTIPS;
    public static final ModConfigSpec.BooleanValue PREFER_RESOURCE_PACK_PANORAMA;
    public static final ModConfigSpec.EnumValue<MoleculeDisplay> MOLECULE_DISPLAY;
    public static final ModConfigSpec.BooleanValue AROMATIC_CIRCLES;

    public enum MoleculeDisplay {
        AUTO,
        ALWAYS,
        SHIFT,
        OFF
    }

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

        ALLOY_TOOLTIPS = builder.define(
            "alloyTooltips", true, "Alloy tooltips",
            "Use themed item and fluid tooltips with an ID and mod name footer when available."
        );
        PREFER_RESOURCE_PACK_PANORAMA = builder.define(
            "preferResourcePackPanorama", false, "Prefer resource pack panorama",
            "Use the main menu panorama and overlay from resource packs. " +
                "Missing faces use the current stage background."
        );

        builder.push(
            "molecules", "Molecular structures",
            "Show skeletal structures below GregTech chemical formulas in item and JEI fluid tooltips."
        );
        MOLECULE_DISPLAY = builder.defineEnum(
            "moleculeDisplay", MoleculeDisplay.AUTO, "Show structures",
            "AUTO requires Shift only for large structures. ALWAYS shows all structures, SHIFT requires Shift for " +
                "every structure, and OFF hides them. The original formula stays visible."
        );
        AROMATIC_CIRCLES = builder.define(
            "aromaticCircles", false, "Aromatic circles",
            "Draw isolated benzene rings with a circle instead of alternating double bonds."
        );
        builder.pop();

        SPEC = builder.build();
        LANG = builder.getLanguage();
    }

    private SFTClientConfig() {}
}
