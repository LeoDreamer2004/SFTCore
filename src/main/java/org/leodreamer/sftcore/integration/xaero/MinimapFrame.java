package org.leodreamer.sftcore.integration.xaero;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public record MinimapFrame(
    int tick, int camera, Vec3 position, ResourceKey<Level> dimension, double scale,
    int size, double zoom, int light, boolean worldMap, boolean northLocked,
    int shape, double sin, double cos, boolean cave
) {}
