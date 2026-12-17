package org.leodreamer.sftcore.mixin.xaero;

import org.leodreamer.sftcore.integration.xaero.MinimapFrame;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xaero.common.graphics.CustomVertexConsumers;
import xaero.common.minimap.MinimapProcessor;
import xaero.common.minimap.render.MinimapFBORenderer;
import xaero.hud.compat.mods.ImmediatelyFastHelper;
import xaero.hud.minimap.module.MinimapSession;

@Pseudo
@Mixin(value = MinimapFBORenderer.class, remap = false)
public abstract class MinimapFBORendererMixin {

    @Unique
    private static final long SFTCORE_MAX_FRAME_AGE = 1_000_000_000L / 30;

    @Unique
    private MinimapFrame sftcore$frame;
    @Unique
    private long sftcore$renderedAt;

    // The rotation target also contains radar dots. Never reuse it across ticks or camera movement.
    @Inject(method = "renderChunksToFBO", at = @At("HEAD"), cancellable = true)
    private void sftcore$reuseFrame(
        MinimapSession minimapSession, GuiGraphics guiGraphics, MinimapProcessor minimap, Vec3 renderPos,
        ResourceKey<Level> mapDimension, double mapDimensionScale, int viewW, float partial, int level,
        boolean useWorldMap, boolean lockedNorth, int shape, double ps, double pc,
        boolean cave, CustomVertexConsumers cvc, CallbackInfo ci
    ) {
        var client = Minecraft.getInstance();
        var camera = client.getCameraEntity();
        if (camera == null || client.screen != null) {
            sftcore$frame = null;
            return;
        }
        var renderer = (MinimapFBORenderer) (Object) this;
        var frame = new MinimapFrame(
            client.gui.getGuiTicks(), camera.getId(), renderPos, mapDimension, mapDimensionScale,
            viewW, renderer.getZoom(), level, useWorldMap, lockedNorth, shape, ps, pc, cave
        );
        if (
            sftcore$renderedAt != 0 && System.nanoTime() - sftcore$renderedAt < SFTCORE_MAX_FRAME_AGE &&
                frame.equals(sftcore$frame)
        ) {
            // Preserve Xaero's batch boundary. renderChunks restores the target and binds the texture.
            guiGraphics.flush();
            ImmediatelyFastHelper.triggerBatchingBuffersFlush(guiGraphics);
            ci.cancel();
            return;
        }
        sftcore$frame = frame;
        sftcore$renderedAt = 0;
    }

    @Inject(method = "renderChunksToFBO", at = @At("RETURN"))
    private void sftcore$markCompletedFrame(CallbackInfo ci) {
        sftcore$renderedAt = System.nanoTime();
    }

    @Inject(method = { "loadFrameBuffer", "deleteFramebuffers" }, at = @At("HEAD"))
    private void sftcore$invalidateFrame(CallbackInfo ci) {
        sftcore$frame = null;
    }
}
