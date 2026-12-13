package org.leodreamer.sftcore.mixin.vanilla;

import net.minecraft.world.level.levelgen.synth.ImprovedNoise;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ImprovedNoise.class)
public abstract class ImprovedNoiseMixin {

    // SimplexNoise.GRADIENT in vanilla order, padded to a four-double stride.
    // spotless:off
    @Unique
    private static final double[] sftcore$gradients = {
         1,  1,  0, 0,    -1,  1,  0, 0,     1, -1,  0, 0,    -1, -1,  0, 0,
         1,  0,  1, 0,    -1,  0,  1, 0,     1,  0, -1, 0,    -1,  0, -1, 0,
         0,  1,  1, 0,     0, -1,  1, 0,     0,  1, -1, 0,     0, -1, -1, 0,
         1,  1,  0, 0,     0, -1,  1, 0,    -1,  1,  0, 0,     0, -1, -1, 0
    };
    // spotless:on

    @Shadow
    @Final
    public double xo;

    @Shadow
    @Final
    public double yo;

    @Shadow
    @Final
    public double zo;

    @Shadow
    protected abstract double sampleAndLerp(int x, int y, int z, double dx, double dy, double dz, double fadeY);

    /**
     * @author SFTCore
     * @reason Avoid indirect gradient lookups and integer conversions at all eight corners.
     */
    @Overwrite
    private static double gradDot(int index, double x, double y, double z) {
        int offset = (index & 15) << 2;
        var gradients = sftcore$gradients;
        return gradients[offset] * x + gradients[offset + 1] * y + gradients[offset + 2] * z;
    }

    /**
     * @author SFTCore
     * @reason Specialize the common unscaled path while retaining vanilla interpolation.
     */
    @Overwrite
    public double noise(double x, double y, double z) {
        x += xo;
        y += yo;
        z += zo;
        int gridX = sftcore$floor(x);
        int gridY = sftcore$floor(y);
        int gridZ = sftcore$floor(z);
        double dy = y - gridY;
        return sampleAndLerp(gridX, gridY, gridZ, x - gridX, dy, z - gridZ, dy);
    }

    @Unique
    private static int sftcore$floor(double value) {
        // Preserve Mth.floor's integer underflow outside the normal coordinate range.
        return value < Integer.MIN_VALUE ? Integer.MAX_VALUE : (int) Math.floor(value);
    }
}
