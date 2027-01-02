package org.leodreamer.sftcore.common.dimension.space;

import org.leodreamer.sftcore.common.data.SFTDimensions;

import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;

import java.util.function.LongFunction;

public enum SpaceDestination implements StringRepresentable {

    ORBIT(SFTDimensions.LOW_EARTH_ORBIT, seed -> OrbitPlatform::fill, 0, 7),
    EUROPA(SFTDimensions.EUROPA, EuropaTerrain::new, 0, -14),
    MERCURY(SFTDimensions.MERCURY, MercuryTerrain::new, -90, -9);

    private final ResourceKey<Level> dimension;
    private final LongFunction<PlanetTerrain> terrain;
    private final float yaw;
    private final float pitch;

    SpaceDestination(ResourceKey<Level> dimension, LongFunction<PlanetTerrain> terrain, float yaw, float pitch) {
        this.dimension = dimension;
        this.terrain = terrain;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    @Override
    public String getSerializedName() {
        return dimension.location().getPath();
    }

    public static final String LANDING_CRITERION = "crew_landing";

    public String landingAdvancement() {
        return "crew_landing_" + getSerializedName();
    }

    public ResourceKey<Level> dimension() {
        return dimension;
    }

    PlanetTerrain terrain(long seed) {
        return terrain.apply(seed);
    }

    public float yaw() {
        return yaw;
    }

    public float pitch() {
        return pitch;
    }
}
