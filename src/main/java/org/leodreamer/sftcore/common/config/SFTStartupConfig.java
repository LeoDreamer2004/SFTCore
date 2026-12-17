package org.leodreamer.sftcore.common.config;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import net.neoforged.neoforge.common.ModConfigSpec;

@DataGenScanned
public final class SFTStartupConfig {

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLE_RECHISELED_STAIRS_AND_SLABS;

    static {
        var builder = new ModConfigSpec.Builder();
        ENABLE_RECHISELED_STAIRS_AND_SLABS = builder.comment(
            "Register Rechiseled stairs and slabs, including connecting variants. Requires a game restart.",
            "Use the same value on the server and all clients. Disabling these blocks can remove them from existing worlds."
        ).gameRestart().define("enableRechiseledStairsAndSlabs", false);
        SPEC = builder.build();
    }

    private SFTStartupConfig() {}

    @RegisterLanguage("Enable Rechiseled stairs and slabs")
    private static final String SHAPES_LABEL = SFTCore.MOD_ID + ".configuration.enableRechiseledStairsAndSlabs";
}
