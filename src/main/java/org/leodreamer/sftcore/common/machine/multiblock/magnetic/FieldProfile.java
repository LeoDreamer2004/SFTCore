package org.leodreamer.sftcore.common.machine.multiblock.magnetic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;

public enum FieldProfile implements StringRepresentable {

    UNIFORM(4),
    GRADIENT(3),
    ANY(0);

    private final int height;

    FieldProfile(int height) {
        this.height = height;
    }

    public BlockPos focus(BlockPos controller, Direction front) {
        return this == ANY ? controller : controller.relative(front, -3).above(height);
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
