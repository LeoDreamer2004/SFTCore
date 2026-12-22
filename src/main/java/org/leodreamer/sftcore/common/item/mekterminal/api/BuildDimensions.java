package org.leodreamer.sftcore.common.item.mekterminal.api;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;

import java.util.function.BiConsumer;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record BuildDimensions(
    int width,
    int height,
    int depth
) {

    public enum Part {
        INNER,
        FACE,
        EDGE,
        CORNER
    }

    /** The position is reused. Visit in placement order, including when only some materials are available. */
    public void forEach(BiConsumer<BlockPos, Part> visitor) {
        var pos = new BlockPos.MutableBlockPos();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int borders = boundary(x, width) + boundary(y, height);
                for (int z = 0; z < depth; z++) {
                    var part = switch (borders + boundary(z, depth)) {
                        case 0 -> Part.INNER;
                        case 1 -> Part.FACE;
                        case 2 -> Part.EDGE;
                        default -> Part.CORNER;
                    };
                    visitor.accept(pos.set(x, y, z), part);
                }
            }
        }
    }

    private static int boundary(int coordinate, int size) {
        return coordinate == 0 || coordinate == size - 1 ? 1 : 0;
    }
}
