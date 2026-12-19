package org.leodreamer.sftcore.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.Map;

public final class SFTStartupConfig {

    public static final ModConfigSpec SPEC;
    public static final Map<String, String> LANG;
    public static final ModConfigSpec.BooleanValue DISABLE_INFERRED_RECYCLING;
    public static final ModConfigSpec.BooleanValue SKIP_GT_RECIPE_SERIALIZATION;
    public static final ModConfigSpec.BooleanValue ENABLE_RECHISELED_STAIRS_AND_SLABS;
    public static final ModConfigSpec.BooleanValue SIMPLIFY_COLLISION_SHAPES;

    private static final String RESTART = "Requires a game restart.";

    static {
        var builder = new SFTConfigBuilder();
        builder.gameRestart();
        DISABLE_INFERRED_RECYCLING = builder.define(
            "disableInferredRecycling", true, "Disable inferred GregTech recycling recipes",
            "Recycling recipes inferred from crafting and machine inputs are disabled by default due to frequent " +
                "bugs and poor performance. Basic material processing and durability-based recycling for tools " +
                "and rotors are unaffected. " + RESTART
        );
        builder.gameRestart();
        SKIP_GT_RECIPE_SERIALIZATION = builder.define(
            "skipGTRecipeSerialization", true, "Skip dynamic GTRecipe serialization (experimental)",
            "Experimental: load supported dynamic GregTech recipes without a JSON round trip. " +
                "Disable this if recipes are missing or incorrect. KubeJS and recipe dumps always use JSON. " +
                RESTART
        );
        builder.gameRestart();
        ENABLE_RECHISELED_STAIRS_AND_SLABS = builder.define(
            "enableRechiseledStairsAndSlabs", false, "Enable Rechiseled stairs and slabs",
            "Register Rechiseled stairs and slabs, including variants with connected textures. " +
                "Use the same value on the server and all clients. Disabling these blocks can remove them from " +
                "existing worlds. " + RESTART
        );
        builder.gameRestart();
        SIMPLIFY_COLLISION_SHAPES = builder.define(
            "simplifyCollisionShapes", true, "Simplify collision and selection shapes",
            "Speed up loading by simplifying collision and selection shapes. Placed Sophisticated Backpacks, " +
                "Seismic Vibrators, and Logistical Sorters each use one box. Mekanism energy cubes use a full " +
                "block and the Digital Miner uses nine boxes. " +
                "Use the same value on the server and all clients. " + RESTART
        );

        SPEC = builder.build();
        LANG = builder.getLanguage();
    }

    private SFTStartupConfig() {}
}
