package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public final class SFTDimensions {

    private SFTDimensions() {}

    public static final ResourceKey<Level> VOID_DIMENSION = ResourceKey.create(
        Registries.DIMENSION,
        SFTCore.id("void")
    );
}
