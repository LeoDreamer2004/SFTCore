package org.leodreamer.sftcore.mixin.ponder;

import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderBloom;
import org.leodreamer.sftcore.integration.ponder.api.mekanism.MekSectionBuffers;

import com.gregtechceu.gtceu.client.bloom.BloomRenderer;
import com.gregtechceu.gtceu.client.bloom.BloomShaderManager;
import com.gregtechceu.gtceu.client.renderer.GTRenderTypes;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mekanism.client.render.tileentity.MultiblockTileEntityRenderer;
import mekanism.client.render.tileentity.RenderTeleporter;
import net.createmod.catnip.render.MutableTemplateMesh;
import net.createmod.catnip.render.ShadeSeparatingSuperByteBuffer;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.catnip.render.SuperByteBufferCache;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.scene.Selection;
import net.createmod.ponder.foundation.element.AnimatedSceneElementBase;
import net.createmod.ponder.foundation.element.WorldSectionElementImpl;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = WorldSectionElementImpl.class, remap = false)
public abstract class WorldSectionElementMixin extends AnimatedSceneElementBase implements PonderBloom.Section {

    @Shadow
    @Nullable
    private Selection section;

    @Unique
    private boolean sftcore$checkedScene;

    @Unique
    private @Nullable SuperByteBufferCache sftcore$mekCache;

    @Unique
    private @Nullable MekSectionBuffers sftcore$mekLayers;

    @Unique
    private @Nullable SuperByteBuffer sftcore$bloom;

    @Shadow
    public abstract void transformMS(PoseStack ms, float pt);

    // Ponder's global keys include the identity of the section and its world. Reopening the same
    // page never reuses those keys. Keep these meshes only as long as their section is reachable.
    @ModifyExpressionValue(
        method = "renderLayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/createmod/catnip/render/SuperByteBufferCache;getInstance()Lnet/createmod/catnip/render/SuperByteBufferCache;"
        )
    )
    private SuperByteBufferCache sftcore$sectionCache(SuperByteBufferCache shared, PonderLevel world) {
        if (!sftcore$checkedScene) {
            sftcore$checkedScene = true;
            if (MekSectionBuffers.appliesTo(world)) {
                sftcore$mekCache = new SuperByteBufferCache();
                sftcore$mekCache.registerCompartment(WorldSectionElementImpl.PONDER_WORLD_SECTION);
            }
        }
        return sftcore$mekCache != null ? sftcore$mekCache : shared;
    }

    // Ponder bypasses the dispatcher's shouldRender check. Mekanism needs it to skip
    // unformed multiblock contents, empty fluid tanks and inactive portal fields.
    @WrapOperation(
        method = "renderBlockEntities",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderDispatcher;getRenderer(Lnet/minecraft/world/level/block/entity/BlockEntity;)Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderer;"
        )
    )
    private <T extends BlockEntity> @Nullable BlockEntityRenderer<T> sftcore$checkMultiblockRenderer(
        BlockEntityRenderDispatcher dispatcher, T tile, Operation<@Nullable BlockEntityRenderer<T>> original
    ) {
        var renderer = original.call(dispatcher, tile);
        if (
            (renderer instanceof MultiblockTileEntityRenderer<?, ?> || renderer instanceof RenderTeleporter) &&
                !renderer.shouldRender(tile, tile.getBlockPos().getCenter())
        ) {
            return null;
        }
        return renderer;
    }

    @WrapMethod(method = "buildStructureBuffer")
    private SuperByteBuffer sftcore$captureBloom(
        PonderLevel world, RenderType layer, Operation<SuperByteBuffer> original
    ) {
        // Catnip tessellates all layers before filtering. Capture just once per section rebuild.
        if (layer != RenderType.solid()) {
            return sftcore$mekLayers == null ? original.call(world, layer) : sftcore$mekLayers.build(layer);
        }
        sftcore$bloom = null;
        if (!BloomShaderManager.isBloomActive()) {
            return sftcore$buildSection(world, layer, original);
        }

        var type = GTRenderTypes.bloom();
        try (var storage = new ByteBufferBuilder(RenderType.TRANSIENT_BUFFER_SIZE)) {
            var vertices = new BufferBuilder(storage, type.mode(), type.format());
            try (var ignored = BloomRenderer.bloomChunkContext().with(() -> vertices)) {
                var structure = sftcore$buildSection(world, layer, original);
                try (var mesh = vertices.build()) {
                    if (mesh != null) {
                        sftcore$bloom = new ShadeSeparatingSuperByteBuffer(new MutableTemplateMesh(mesh));
                    }
                }
                return structure;
            }
        }
    }

    @Unique
    private SuperByteBuffer sftcore$buildSection(
        PonderLevel world, RenderType layer, Operation<SuperByteBuffer> original
    ) {
        if (section == null || sftcore$mekCache == null) {
            return original.call(world, layer);
        }
        sftcore$mekLayers = new MekSectionBuffers(world, section);
        return sftcore$mekLayers.build(layer);
    }

    // Only Ponder's own cache should keep the built buffers, even if some layers were already cached.
    @Inject(method = "renderLast", at = @At("HEAD"))
    private void sftcore$releaseLayers(CallbackInfo ci) {
        sftcore$mekLayers = null;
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
