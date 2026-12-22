package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

import java.util.UUID;

public final class SFTDimensions {

    private SFTDimensions() {}

    public static final ResourceKey<DimensionType> PERSONAL_TYPE = ResourceKey.create(
        Registries.DIMENSION_TYPE,
        SFTCore.id("personal")
    );

    public static ResourceKey<Level> personal(UUID owner) {
        return ResourceKey.create(Registries.DIMENSION, SFTCore.id("personal/" + owner));
    }

    public static boolean isPersonal(Level level) {
        return level.dimensionTypeRegistration().is(PERSONAL_TYPE);
    }
}
