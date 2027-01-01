package org.leodreamer.sftcore.common.optics;

import net.minecraft.core.Direction;

import org.jetbrains.annotations.Nullable;

/** One passive, bidirectional segment of an optical line. */
public interface OpticalConduit {

    Direction.Axis axis();

    @Nullable
    OpticalBeam beam();

    void accept(@Nullable OpticalBeam beam);
}
