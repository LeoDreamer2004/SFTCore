package org.leodreamer.sftcore.common.item.mekterminal.api;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record BuildDimensions(
    int width,
    int height,
    int depth
) {

    public int volume() {
        return width * height * depth;
    }

    public int surface() {
        return 2 * (width * height + width * depth + height * depth);
    }
}
