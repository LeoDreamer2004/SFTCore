package org.leodreamer.sftcore.mixin.mekanism;

import org.leodreamer.sftcore.integration.mek.render.TransmitterModel;
import org.leodreamer.sftcore.integration.mek.render.TransmitterVisual;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.Level;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import mekanism.client.render.transmitter.RenderTransmitterBase;
import mekanism.common.tile.transmitter.TileEntityTransmitter;
import mekanism.common.util.EnumUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = RenderTransmitterBase.class, remap = false)
public abstract class RenderTransmitterBaseMixin {

    @Unique
    private static final Reference2ObjectOpenHashMap<TextureAtlasSprite, Int2ObjectOpenHashMap<TransmitterModel>> sftcore$models = new Reference2ObjectOpenHashMap<>();

    @ModifyReturnValue(method = "shouldRenderTransmitter", at = @At("RETURN"))
    private boolean sftcore$skipInstanced(boolean visible, TileEntityTransmitter tile) {
        return visible && !TransmitterVisual.isInstanced(tile);
    }

    @Shadow
    private static List<BakedQuad> getBakedQuads(List<String> visible, TextureAtlasSprite icon, Level world) {
        throw new AssertionError();
    }

    @Inject(method = "onStitch", at = @At("HEAD"))
    private static void sftcore$clearModels(CallbackInfo ci) {
        sftcore$models.clear();
        TransmitterVisual.invalidateModels();
    }

    @Inject(
        method = "renderModel(Lmekanism/common/tile/transmitter/TileEntityTransmitter;Lcom/mojang/blaze3d/vertex/PoseStack;" +
            "Lcom/mojang/blaze3d/vertex/VertexConsumer;IFIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V",
        at = @At("HEAD"), cancellable = true
    )
    private void sftcore$renderContents(
        TileEntityTransmitter transmitter, PoseStack matrix, VertexConsumer builder, int rgb, float alpha, int light,
        int overlayLight, TextureAtlasSprite icon, CallbackInfo ci
    ) {
        // Keep the six connection types in a primitive key. Resolve OBJ group names only on misses.
        int key = TransmitterModel.connectionKey(transmitter);
        var byConnection = sftcore$models.computeIfAbsent(icon, ignored -> new Int2ObjectOpenHashMap<>());
        var model = byConnection.get(key);
        if (model == null) {
            var networkTransmitter = transmitter.getTransmitter();
            var visible = new ArrayList<String>(EnumUtils.DIRECTIONS.length);
            for (var side : EnumUtils.DIRECTIONS) {
                visible.add(side.getSerializedName() + networkTransmitter.getConnectionType(side).name());
            }
            model = new TransmitterModel(getBakedQuads(visible, icon, transmitter.getLevel()));
            byConnection.put(key, model);
        }

        // Only use camera-relative culling in the normal world perspective pass.
        boolean cull = transmitter.getLevel() == Minecraft.getInstance().level &&
            RenderSystem.getProjectionMatrix().m23() < -0.95F;
        model.draw(matrix.last(), builder, rgb, alpha, light, overlayLight, cull);
        ci.cancel();
    }
}
