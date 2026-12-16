package org.leodreamer.sftcore.mixin.mekanism;

import org.leodreamer.sftcore.integration.mek.render.FluidCuboid;
import org.leodreamer.sftcore.integration.mek.render.TransmitterMesh;

import net.minecraft.client.Camera;
import net.minecraft.core.BlockPos;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mekanism.client.render.MekanismRenderer;
import mekanism.client.render.MekanismRenderer.Model3D;
import mekanism.client.render.RenderResizableCuboid;
import mekanism.client.render.RenderResizableCuboid.FaceDisplay;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MekanismRenderer.class, remap = false)
public abstract class MekanismRendererMixin {

    @Inject(
        method = "renderObject(Lmekanism/client/render/MekanismRenderer$Model3D;Lcom/mojang/blaze3d/vertex/PoseStack;" +
            "Lcom/mojang/blaze3d/vertex/VertexConsumer;IIILmekanism/client/render/RenderResizableCuboid$FaceDisplay;" +
            "Lnet/minecraft/client/Camera;Lnet/minecraft/core/BlockPos;)V",
        at = @At("HEAD"), cancellable = true
    )
    private static void sftcore$drawFluid(
        @Nullable Model3D object, PoseStack matrix, VertexConsumer buffer, int argb, int light, int overlay,
        FaceDisplay faceDisplay, Camera camera, BlockPos renderPos, CallbackInfo ci
    ) {
        if (object == null) {
            return;
        }
        // Bake every enabled face. The camera can move after the mesh has been uploaded.
        if (buffer instanceof TransmitterMesh) {
            RenderResizableCuboid.renderCube(object, matrix, buffer, argb, light, overlay, faceDisplay, camera, null);
            ci.cancel();
            return;
        }
        if (
            faceDisplay == FaceDisplay.FRONT && buffer instanceof BufferBuilder builder &&
                FluidCuboid.supports(object)
        ) {
            FluidCuboid.draw(object, matrix.last(), builder, argb, light, overlay, camera.getPosition(), renderPos);
            ci.cancel();
        }
    }
}
