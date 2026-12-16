package org.leodreamer.sftcore.common.config;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import net.neoforged.neoforge.common.ModConfigSpec;

@DataGenScanned
public final class SFTClientConfig {

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.EnumValue<HudLocation> HUD_LOCATION;
    public static final ModConfigSpec.IntValue HUD_OFFSET_X;
    public static final ModConfigSpec.IntValue HUD_OFFSET_Y;
    public static final ModConfigSpec.BooleanValue MECHANICAL_PIPES;
    public static final ModConfigSpec.BooleanValue PRESSURIZED_TUBES;
    public static final ModConfigSpec.BooleanValue UNIVERSAL_CABLES;

    static {
        var builder = new ModConfigSpec.Builder();
        builder.push("hud");
        HUD_LOCATION = builder.defineEnum("hudLocation", HudLocation.LEFT_UPPER);
        HUD_OFFSET_X = builder.defineInRange("hudOffsetX", 0, -100, 100);
        HUD_OFFSET_Y = builder.defineInRange("hudOffsetY", 0, -100, 100);
        builder.pop();

        builder.comment("Render Mekanism transmitter contents with Flywheel Indirect or Iris Flywheel Compat.")
            .push("gpuTransmitters");
        MECHANICAL_PIPES = builder.define("mechanicalPipes", true);
        PRESSURIZED_TUBES = builder.define("pressurizedTubes", true);
        UNIVERSAL_CABLES = builder.define("universalCables", true);
        builder.pop();
        SPEC = builder.build();
    }

    private SFTClientConfig() {}

    private static final String PREFIX = SFTCore.MOD_ID + ".configuration.";

    @RegisterLanguage("SFTCore Settings")
    private static final String TITLE = PREFIX + "title";

    @RegisterLanguage("Wireless HUD")
    private static final String HUD_LABEL = PREFIX + "hud";

    @RegisterLanguage("HUD position")
    private static final String LOCATION_LABEL = PREFIX + "hudLocation";

    @RegisterLanguage("Horizontal offset")
    private static final String OFFSET_X_LABEL = PREFIX + "hudOffsetX";

    @RegisterLanguage("Vertical offset")
    private static final String OFFSET_Y_LABEL = PREFIX + "hudOffsetY";

    @RegisterLanguage("Mekanism GPU rendering")
    private static final String GPU_LABEL = PREFIX + "gpuTransmitters";

    @RegisterLanguage("Mechanical pipes")
    private static final String PIPES_LABEL = PREFIX + "mechanicalPipes";

    @RegisterLanguage("Pressurized tubes")
    private static final String TUBES_LABEL = PREFIX + "pressurizedTubes";

    @RegisterLanguage("Universal cables")
    private static final String CABLES_LABEL = PREFIX + "universalCables";
}
