package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.common.data.SFTDimensions;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.util.CubicSampler;
import net.minecraft.world.phys.Vec3;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {

    // Replace only the biome fog sample. Fluids, sunrise and status effects keep their vanilla behavior.
    @WrapOperation(
        method = "setupColor",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/util/CubicSampler;gaussianSampleVec3(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/util/CubicSampler$Vec3Fetcher;)Lnet/minecraft/world/phys/Vec3;"
        )
    )
    private static Vec3 sftcore$personalHorizon(
        Vec3 pos, CubicSampler.Vec3Fetcher sampler, Operation<Vec3> original,
        Camera camera, float partialTick, ClientLevel level, int distance, float bossColor
    ) {
        return SFTDimensions.isPersonal(level) ? level.getSkyColor(camera.getPosition(), partialTick) :
            original.call(pos, sampler);
    }
}
