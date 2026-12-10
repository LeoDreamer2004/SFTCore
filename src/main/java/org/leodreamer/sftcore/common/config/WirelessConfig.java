package org.leodreamer.sftcore.common.config;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import dev.toma.configuration.Configuration;
import dev.toma.configuration.config.Config;
import dev.toma.configuration.config.Configurable;
import dev.toma.configuration.config.format.ConfigFormats;

@Config(id = SFTCore.MOD_ID)
@DataGenScanned
public class WirelessConfig {

    @RegisterLanguage("Wireless Configuration")
    private static final String SCREEN = "config.screen.sftcore";

    public static WirelessConfig INSTANCE = Configuration.registerConfig(WirelessConfig.class, ConfigFormats.YAML)
        .getConfigInstance();

    @Configurable
    @Configurable.Comment(
        { "If enabled, you need to use a wireless energy binding tool to bind the battery box or substation to increase the wireless energy transfer limit." }
    )
    public boolean isWirelessRateEnable = true;

    @Configurable
    @Configurable.Comment({ "HUD Settings" })
    public HUDConfig hud = new HUDConfig();

    public static class HUDConfig {

        @Configurable
        @Configurable.Comment({ "Sets HUD location", "Default: left-upper" })
        public HudLocation hudLocation = HudLocation.LEFT_UPPER;

        @Configurable
        @Configurable.Comment({ "Horizontal offset of HUD.", "Default: 0" })
        @Configurable.Range(min = -100, max = 100)
        public int hudOffsetX = 0;

        @Configurable
        @Configurable.Comment({ "Vertical offset of HUD.", "Default: 0" })
        @Configurable.Range(min = -100, max = 100)
        public int hudOffsetY = 0;
    }

    @RegisterLanguage("HUD Configuration")
    public static final String HUD = "config.sftcore.option.hud";

    @RegisterLanguage("HUD Location")
    public static final String HUD_LOCATION = "config.sftcore.option.hudLocation";

    @RegisterLanguage("HUD Offset X")
    public static final String HUD_OFFSET_X = "config.sftcore.option.hudOffsetX";

    @RegisterLanguage("HUD Offset Y")
    public static final String HUD_OFFSET_Y = "config.sftcore.option.hudOffsetY";

    @RegisterLanguage("Enable wireless power transfer limit.")
    public static final String IS_WIRELESS_RATE_ENABLE = "config.sftcore.option.isWirelessRateEnable";
}
