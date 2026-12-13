package org.leodreamer.sftcore.mixin.ponder;

import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderBloom;

import com.gregtechceu.gtceu.client.bloom.BloomRenderer;
import com.gregtechceu.gtceu.client.bloom.BloomShaderManager;
import com.gregtechceu.gtceu.client.renderer.GTRenderTypes;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.RenderType;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.createmod.catnip.render.MutableTemplateMesh;
import net.createmod.catnip.render.ShadeSeparatingSuperByteBuffer;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.foundation.element.AnimatedSceneElementBase;
import net.createmod.ponder.foundation.element.WorldSectionElementImpl;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = WorldSectionElementImpl.class, remap = false)
public abstract class WorldSectionElementMixin extends AnimatedSceneElementBase implements PonderBloom.Section {

    @Unique
    private @Nullable SuperByteBuffer sftcore$bloom;

    @Shadow
    public abstract void transformMS(PoseStack pose, float pt);

    @WrapMethod(method = "buildStructureBuffer")
    private SuperByteBuffer sftcore$captureBloom(
        PonderLevel world, RenderType layer, Operation<SuperByteBuffer> original
    ) {
        // Catnip tessellates all layers before filtering. Capture just once per section rebuild.
        if (layer != RenderType.solid()) {
            return original.call(world, layer);
        }
        sftcore$bloom = null;
        if (!BloomShaderManager.isBloomActive()) {
            return original.call(world, layer);
        }

        var type = GTRenderTypes.bloom();
        try (var storage = new ByteBufferBuilder(RenderType.TRANSIENT_BUFFER_SIZE)) {
            var vertices = new BufferBuilder(storage, type.mode(), type.format());
            try (var ignored = BloomRenderer.bloomChunkContext().with(() -> vertices)) {
                var structure = original.call(world, layer);
                try (var mesh = vertices.build()) {
                    if (mesh != null) {
                        sftcore$bloom = new ShadeSeparatingSuperByteBuffer(new MutableTemplateMesh(mesh));
                    }
                }
                return structure;
            }
        }
    }

    @Override
    public void sftcore$renderBloom(PoseStack pose, VertexConsumer vertices, float pt) {
        if (sftcore$bloom == null) {
            return;
        }
        pose.pushPose();
        float fade = applyFade(pose, pt);
        transformMS(sftcore$bloom.getTransforms(), pt);
        int brightness = Math.round(255 * fade);
        sftcore$bloom.disableDiffuse().color(brightness, brightness, brightness, 255)
            .light(lightCoordsFromFade(fade)).renderInto(pose, vertices);
        pose.popPose();
    }
}
