package org.leodreamer.sftcore.mixin.vanilla;

import net.minecraft.util.CubicSpline;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(
    value = {
        CubicSpline.Multipoint.class,
        DensityFunction.NoiseHolder.class,
        DensityFunctions.HolderHolder.class,
        DensityFunctions.Spline.class,
        DensityFunctions.Spline.Coordinate.class
    },
    targets = {
        "net.minecraft.world.level.levelgen.DensityFunctions$Ap2",
        "net.minecraft.world.level.levelgen.DensityFunctions$BlendDensity",
        "net.minecraft.world.level.levelgen.DensityFunctions$Clamp",
        "net.minecraft.world.level.levelgen.DensityFunctions$Mapped",
        "net.minecraft.world.level.levelgen.DensityFunctions$Marker",
        "net.minecraft.world.level.levelgen.DensityFunctions$MulOrAdd",
        "net.minecraft.world.level.levelgen.DensityFunctions$Noise",
        "net.minecraft.world.level.levelgen.DensityFunctions$RangeChoice",
        "net.minecraft.world.level.levelgen.DensityFunctions$ShiftedNoise",
        "net.minecraft.world.level.levelgen.DensityFunctions$WeirdScaledSampler"
    }
)
@SuppressWarnings("public-target")
public abstract class NoiseRecordHashMixin {

    @Unique
    private int sftcore$hash;

    @WrapMethod(method = "hashCode")
    private int sftcore$cachedHash(Operation<Integer> original) {
        int hash = sftcore$hash;
        if (hash == 0) {
            hash = original.call();
            sftcore$hash = hash;
        }
        return hash;
    }
}
