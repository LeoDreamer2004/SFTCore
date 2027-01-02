package org.leodreamer.sftcore.common.dimension.space;

import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/** A read-only, world-space noise field shared by the generation workers of one planet. */
final class TerrainNoise {

    private final SimplexNoise noise;

    TerrainNoise(long seed) {
        noise = new SimplexNoise(new XoroshiroRandomSource(seed));
    }

    double sample(double x, double z, double scale) {
        // Offset each octave: otherwise all scales meet at the same zero crossing at the landing site.
        return noise.getValue(x / scale + noise.xo + scale, z / scale + noise.yo);
    }

    static double ramp(double start, double end, double value) {
        return Mth.smoothstep(Mth.clamp((value - start) / (end - start), 0.0, 1.0));
    }

    static double relief(int x, int z) {
        return ramp(8, 28, Math.max(Math.abs(x), Math.abs(z)));
    }
}
