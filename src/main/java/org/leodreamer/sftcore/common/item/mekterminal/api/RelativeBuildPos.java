package org.leodreamer.sftcore.common.item.mekterminal.api;

import net.minecraft.core.BlockPos;

public record RelativeBuildPos(
    int x,
    int y,
    int z
) {

    public boolean isOrigin() {
        return x == 0 && y == 0 && z == 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof RelativeBuildPos(int x1, int y1, int z1)) {
            return x == x1 && y == y1 && z == z1;
        }
        return false;
    }

    public BlockPos addTo(BlockPos origin) {
        return origin.offset(x, y, z);
    }

    public BlockPos minusTo(BlockPos origin) {
        return origin.offset(-x, -y, -z);
    }
}
