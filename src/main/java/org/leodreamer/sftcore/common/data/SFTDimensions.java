package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

import java.util.UUID;

@DataGenScanned
public final class SFTDimensions {

    private SFTDimensions() {}

    @RegisterLanguage("Personal Dimension")
    public static final String PERSONAL_DIMENSION_NAME = "dimension.sftcore.personal";
    @RegisterLanguage("%s's Personal Dimension")
    public static final String OWNED_DIMENSION_NAME = PERSONAL_DIMENSION_NAME + ".named";
    @RegisterLanguage("[Unknown Player]")
    public static final String UNKNOWN_OWNER = PERSONAL_DIMENSION_NAME + ".unknown_owner";
    @RegisterLanguage("Low Earth Orbit")
    public static final String LOW_EARTH_ORBIT_DIMENSION_NAME = "dimension.sftcore.low_earth_orbit";
    @RegisterLanguage("Europa")
    public static final String EUROPA_DIMENSION_NAME = "dimension.sftcore.europa";
    @RegisterLanguage("Mercury")
    public static final String MERCURY_DIMENSION_NAME = "dimension.sftcore.mercury";
    @RegisterLanguage("Low Earth Orbit")
    public static final String LOW_EARTH_ORBIT_BIOME_NAME = "biome.sftcore.low_earth_orbit";
    @RegisterLanguage("Europan Ice Plains")
    public static final String EUROPA_BIOME_NAME = "biome.sftcore.europa";
    @RegisterLanguage("Mercurian Sunlands")
    public static final String MERCURY_DAY_BIOME_NAME = "biome.sftcore.mercury_day";
    @RegisterLanguage("Mercurian Terminator")
    public static final String MERCURY_TWILIGHT_BIOME_NAME = "biome.sftcore.mercury_twilight";
    @RegisterLanguage("Mercurian Nightside")
    public static final String MERCURY_NIGHT_BIOME_NAME = "biome.sftcore.mercury_night";

    public static final ResourceKey<DimensionType> PERSONAL_TYPE = ResourceKey.create(
        Registries.DIMENSION_TYPE,
        SFTCore.id("personal")
    );

    public static final ResourceKey<Level> LOW_EARTH_ORBIT = dimension("low_earth_orbit");
    public static final ResourceKey<Level> EUROPA = dimension("europa");
    public static final ResourceKey<Level> MERCURY = dimension("mercury");

    private static ResourceKey<Level> dimension(String name) {
        return ResourceKey.create(Registries.DIMENSION, SFTCore.id(name));
    }

    public static boolean isVacuum(Level level) {
        var key = level.dimension();
        return key == LOW_EARTH_ORBIT || key == EUROPA || key == MERCURY;
    }

    public static double gravityScale(Level level) {
        var key = level.dimension();
        if (key == LOW_EARTH_ORBIT) {
            // Keep a slight pull so players can land on the station without a thruster.
            return 0.08;
        }
        if (key == EUROPA) {
            return 0.13;
        }
        return key == MERCURY ? 0.38 : 1.0;
    }

    public static ResourceKey<Level> personal(UUID owner) {
        return dimension("personal/" + owner);
    }

    public static boolean isPersonal(Level level) {
        return level.dimensionTypeRegistration().is(PERSONAL_TYPE);
    }
}
