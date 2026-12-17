package org.leodreamer.sftcore.integration.mek.render;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import mekanism.client.render.transmitter.RenderTransmitterBase;
import mekanism.common.tile.transmitter.TileEntityTransmitter;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;

import javax.annotation.ParametersAreNonnullByDefault;

/** Capture the original local-space mesh once. Instance attributes provide tint, opacity and light. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class TransmitterMesh extends ModelVertices {

    private static final int MAX_MODELS = 2048;
    private static final LinkedHashMap<Key, Model> MODELS = new LinkedHashMap<>(128, 0.75F, true);
    private static final SimpleMaterial OIT_MATERIAL = SimpleMaterial.builder()
        .transparency(Transparency.ORDER_INDEPENDENT).mipmap(false).build();
    private static final SimpleMaterial ALPHA_MATERIAL = SimpleMaterial.builderOf(OIT_MATERIAL)
        .transparency(Transparency.TRANSLUCENT).build();
    private static SimpleMaterial material = OIT_MATERIAL;

    private record Key(TextureAtlasSprite sprite, int shape, int stage) {}

    private TransmitterMesh() {}

    static void reset(boolean irisInstancing) {
        MODELS.clear();
        // Iris instancing shaders do not write Flywheel's OIT buffers.
        material = irisInstancing ? ALPHA_MATERIAL : OIT_MATERIAL;
    }

    @Nullable
    static Model get(TileEntityTransmitter tile, TextureAtlasSprite icon, int shape, int stage) {
        var key = new Key(icon, shape, stage);
        var cached = MODELS.get(key);
        if (cached != null) {
            return cached;
        }
        var renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(tile);
        if (!(renderer instanceof RenderTransmitterBase<?>)) {
            return null;
        }
        var vertices = new TransmitterMesh();
        renderer
            .render(tile, 0, new PoseStack(), type -> vertices, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        if (vertices.vertexCount() == 0 || vertices.vertexCount() % 4 != 0) {
            return null;
        }
        var model = vertices.build(material);
        MODELS.put(key, model);
        if (MODELS.size() > MAX_MODELS) {
            MODELS.pollFirstEntry();
        }
        return model;
    }
}
