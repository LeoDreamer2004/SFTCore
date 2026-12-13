package org.leodreamer.sftcore.mixin.vanilla;

import net.minecraft.world.level.levelgen.synth.ImprovedNoise;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;

import it.unimi.dsi.fastutil.doubles.DoubleList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(PerlinNoise.class)
public abstract class PerlinNoiseMixin {

    @Shadow
    @Final
    private static int ROUND_OFF;

    @Shadow
    @Final
    private ImprovedNoise[] noiseLevels;

    @Shadow
    @Final
    private DoubleList amplitudes;

    @Shadow
    @Final
    private double lowestFreqInputFactor;

    @Shadow
    @Final
    private double lowestFreqValueFactor;

    /**
     * @author SFTCore
     * @reason Use the JVM floor intrinsic instead of converting each octave coordinate through a long.
     */
    @Overwrite
    public static double wrap(double value) {
        return value - Math.floor(value / ROUND_OFF + 0.5) * ROUND_OFF;
    }

    /**
     * @author SFTCore
     * @reason Skip fixed-Y and vertical scaling logic for ordinary three-dimensional samples.
     */
    @Overwrite
    public double getValue(double x, double y, double z) {
        double result = 0;
        double frequency = lowestFreqInputFactor;
        double weight = lowestFreqValueFactor;
        var levels = noiseLevels;
        for (int i = 0; i < levels.length; i++) {
            var level = levels[i];
            if (level != null) {
                double noise = level.noise(wrap(x * frequency), wrap(y * frequency), wrap(z * frequency));
                result += amplitudes.getDouble(i) * noise * weight;
            }
            frequency *= 2;
            weight *= 0.5;
        }
        return result;
    }
}
