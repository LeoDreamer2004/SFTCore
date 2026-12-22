package org.leodreamer.sftcore.client.gui.dimension;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.dimension.SkySettings.Daylight;
import org.leodreamer.sftcore.common.dimension.platform.PlatformPreset;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;

import javax.annotation.ParametersAreNonnullByDefault;

/** One bounded GUI quad. The shader samples an infinite tiling without instantiating any client chunks. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
final class PlatformRenderer implements AutoCloseable {

    private static final ResourceLocation SUN = ResourceLocation.withDefaultNamespace("textures/environment/sun.png");
    private static final ResourceLocation MOON = ResourceLocation
        .withDefaultNamespace("textures/environment/moon_phases.png");
    private static final ResourceLocation CLOUDS = ResourceLocation
        .withDefaultNamespace("textures/environment/clouds.png");
    private static ShaderInstance shader;

    private final int[] bindings = new int[5];
    @Nullable
    private DynamicTexture volume;
    @Nullable
    private PlatformPreset preset;
    @Nullable
    private ShaderInstance loadedShader;
    private boolean cutaway;

    @SubscribeEvent
    public static void register(RegisterShadersEvent event) throws IOException {
        event.registerShader(
            new ShaderInstance(event.getResourceProvider(), SFTCore.id("platform"), DefaultVertexFormat.POSITION_TEX),
            loaded -> shader = loaded
        );
    }

    private int texture(PlatformView view) {
        // The atlas coordinates also change on resource reload.
        if (volume == null || preset != view.preset || cutaway != view.cutaway || loadedShader != shader) {
            close();
            volume = PlatformTexture.build(view.preset, view.cutaway);
            preset = view.preset;
            cutaway = view.cutaway;
            loadedShader = shader;
        }
        return volume.getId();
    }

    void draw(GuiGraphics graphics, PlatformView view, int width, int height) {
        var tile = view.tile();
        var cam = view.camera().project(tile, view.cutaway, width, height);
        graphics.flush();
        var previous = RenderSystem.getShader();
        for (int i = 0; i < bindings.length; i++) {
            bindings[i] = RenderSystem.getShaderTexture(i);
        }
        try {
            RenderSystem.setShaderTexture(0, texture(view));
            RenderSystem.setShaderTexture(1, InventoryMenu.BLOCK_ATLAS);
            RenderSystem.setShaderTexture(2, SUN);
            RenderSystem.setShaderTexture(3, MOON);
            RenderSystem.setShaderTexture(4, CLOUDS);
            RenderSystem.setShader(() -> shader);
            float scale = (float) Minecraft.getInstance().getWindow().getGuiScale();
            shader.safeGetUniform("Surface").set((float) -tile.minY(), preset == PlatformPreset.VOID ? 1f : 0f);
            shader.safeGetUniform("Eye").set(cam.x(), cam.y(), cam.z());
            shader.safeGetUniform("Rotation").set(
                Mth.sin(cam.yaw()), Mth.cos(cam.yaw()),
                Mth.sin(cam.pitch()), Mth.cos(cam.pitch())
            );
            shader.safeGetUniform("Lens").set(
                width / cam.focal(), height / cam.focal(), cam.focal() * scale,
                view.boundaries ? 1f : 0f
            );
            shader.safeGetUniform("Tile").set(
                (float) tile.size(), (float) (tile.maxY() - tile.minY() + 1),
                cam.nearFog(), cam.farFog()
            );
            shader.safeGetUniform("Sky").set(
                (view.color >> 16 & 255) / 255f, (view.color >> 8 & 255) / 255f,
                (view.color & 255) / 255f, view.phase()
            );
            shader.safeGetUniform("Wind")
                .set(view.daylight == Daylight.CYCLE ? (Util.getMillis() % 256000L) / 1000f : 0f);

            var matrix = graphics.pose().last().pose();
            var builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            builder.addVertex(matrix, 1, 1, 0).setUv(0, 0);
            builder.addVertex(matrix, 1, height + 1, 0).setUv(0, 1);
            builder.addVertex(matrix, width + 1, height + 1, 0).setUv(1, 1);
            builder.addVertex(matrix, width + 1, 1, 0).setUv(1, 0);
            BufferUploader.drawWithShader(builder.buildOrThrow());
        } finally {
            for (int i = 0; i < bindings.length; i++) {
                RenderSystem.setShaderTexture(i, bindings[i]);
            }
            RenderSystem.setShader(() -> previous);
        }
    }

    @Override
    public void close() {
        if (volume != null) {
            volume.close();
            volume = null;
        }
    }
}
