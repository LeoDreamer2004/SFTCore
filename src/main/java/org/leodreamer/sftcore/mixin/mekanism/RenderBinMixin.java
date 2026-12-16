package org.leodreamer.sftcore.mixin.mekanism;

import org.leodreamer.sftcore.integration.mek.render.BinDisplay;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import mekanism.client.render.tileentity.RenderBin;
import mekanism.common.tile.TileEntityBin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RenderBin.class, remap = false)
public abstract class RenderBinMixin {

    @Unique
    private static final String SFTCORE_RENDER_BIN = "render(Lmekanism/common/tile/TileEntityBin;F" +
        "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;" +
        "IILnet/minecraft/util/profiling/ProfilerFiller;)V";
    @Unique
    private final BinDisplay sftcore$display = new BinDisplay();

    @Inject(method = SFTCORE_RENDER_BIN, at = @At("HEAD"), cancellable = true)
    private void sftcore$skipBack(
        TileEntityBin tile, float partialTick, PoseStack matrix, MultiBufferSource renderer, int light,
        int overlayLight,
        ProfilerFiller profiler, CallbackInfo ci
    ) {
        if (BinDisplay.isBehind(tile)) {
            ci.cancel();
        }
    }

    @WrapOperation(
        method = SFTCORE_RENDER_BIN,
        at = @At(
            value = "INVOKE",
            target = "Lmekanism/client/render/tileentity/RenderBin;getCount(Lmekanism/common/tile/TileEntityBin;)" +
                "Lnet/minecraft/network/chat/Component;"
        )
    )
    private Component sftcore$label(RenderBin renderer, TileEntityBin bin, Operation<Component> original) {
        return sftcore$display.label(bin, tile -> original.call(renderer, tile));
    }

    @WrapOperation(
        method = SFTCORE_RENDER_BIN,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/item/ItemStack;" +
                "Lnet/minecraft/world/item/ItemDisplayContext;IILcom/mojang/blaze3d/vertex/PoseStack;" +
                "Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;I)V"
        )
    )
    private void sftcore$icon(
        ItemRenderer renderer, ItemStack stack, ItemDisplayContext displayContext, int combinedLight,
        int combinedOverlay, PoseStack poseStack,
        MultiBufferSource bufferSource, Level level, int seed, Operation<Void> original
    ) {
        if (!sftcore$display.drawIcon(renderer, stack, combinedLight, combinedOverlay, poseStack, bufferSource)) {
            original.call(
                renderer, stack, displayContext, combinedLight, combinedOverlay, poseStack, bufferSource, level, seed
            );
        }
    }
}
