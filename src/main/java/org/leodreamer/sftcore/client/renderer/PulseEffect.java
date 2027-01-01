package org.leodreamer.sftcore.client.renderer;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderBuffersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.IOException;

import javax.annotation.ParametersAreNonnullByDefault;

/** Shared, full-bright ribbons, glows and solid facets in chamber-local coordinates. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
public abstract class PulseEffect {

    private static ShaderInstance shader;
    // Premultiplied color lets a faint halo add light without dimming an overlapping arc's white core.
    private static final RenderStateShard.TransparencyStateShard LIGHT = new RenderStateShard.TransparencyStateShard(
        "crystal_pulse", () -> {
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        }, () -> {
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
        }
    );
    static final RenderType LAYER = RenderType.create(
        SFTCore.MOD_ID + ":crystal_reactor", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 16384,
        RenderType.CompositeState.builder()
            .setShaderState(new RenderStateShard.ShaderStateShard(() -> shader))
            .setTransparencyState(LIGHT)
            .setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .setCullState(RenderStateShard.NO_CULL)
            .createCompositeState(false)
    );

    private final Matrix4f pose = new Matrix4f();
    private final Vector3f right = new Vector3f();
    private final Vector3f up = new Vector3f();
    private final Vector3f normal = new Vector3f();
    private final Vector3f vertex = new Vector3f();
    final Vector3f side = new Vector3f();
    private float opacity;

    @SubscribeEvent
    public static void registerBuffer(RegisterRenderBuffersEvent event) {
        event.registerRenderBuffer(LAYER);
    }

    @SubscribeEvent
    public static void registerShader(RegisterShadersEvent event) throws IOException {
        event.registerShader(
            new ShaderInstance(event.getResourceProvider(), SFTCore.id("crystal_reactor"), LAYER.format()),
            loaded -> shader = loaded
        );
    }

    @SubscribeEvent
    public static void renderBeforeGlass(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
            // Translucent windows write depth before Minecraft flushes custom fixed buffers.
            Minecraft.getInstance().renderBuffers().bufferSource().endBatch(LAYER);
        }
    }

    final void prepare(Matrix4f model, Matrix4f chamber, Camera camera, Vec3 center, float offsetY, float opacity) {
        pose.set(model).mul(chamber);
        right.set(camera.getLeftVector()).negate().mulTransposeDirection(chamber);
        up.set(camera.getUpVector()).mulTransposeDirection(chamber);
        this.opacity = opacity;
        var eye = camera.getPosition();
        normal.set((float) (eye.x - center.x), (float) (eye.y - center.y), (float) (eye.z - center.z))
            .mulTransposeDirection(chamber).add(0, offsetY, 0);
        if (normal.lengthSquared() < 1e-6f) {
            right.cross(up, normal);
        } else {
            normal.normalize();
        }
    }

    final void facet(VertexConsumer out, float x, float y, float z, int color) {
        point(out, x, y, z, 2, 0, color);
    }

    // Share a single transverse axis along the arc so adjacent quads meet exactly, even at sharp bends.
    final float orient(float dx, float dy, float dz) {
        float length = side.set(dx, dy, dz).cross(normal).length();
        if (length < 1e-5f) {
            side.set(right);
        } else {
            side.div(length);
        }
        return length;
    }

    final void ribbon(VertexConsumer out, Vector3f a, Vector3f b, float width, int start, int end) {
        float dx = side.x * width;
        float dy = side.y * width;
        float dz = side.z * width;
        point(out, a.x - dx, a.y - dy, a.z - dz, -1, 2, start);
        point(out, a.x + dx, a.y + dy, a.z + dz, 1, 2, start);
        point(out, b.x + dx, b.y + dy, b.z + dz, 1, 2, end);
        point(out, b.x - dx, b.y - dy, b.z - dz, -1, 2, end);
    }

    final void glow(VertexConsumer out, float x, float y, float z, float w, float h, int tint, float strength) {
        int color = alpha(tint, strength);
        corner(out, x, y, z, w, h, -1, -1, color);
        corner(out, x, y, z, w, h, 1, -1, color);
        corner(out, x, y, z, w, h, 1, 1, color);
        corner(out, x, y, z, w, h, -1, 1, color);
    }

    private void corner(
        VertexConsumer out, float x, float y, float z, float w, float h, int u, int v, int color
    ) {
        point(
            out, x + right.x * w * u + up.x * h * v, y + right.y * w * u + up.y * h * v,
            z + right.z * w * u + up.z * h * v, u, v, color
        );
    }

    private void point(VertexConsumer out, float x, float y, float z, float u, float v, int color) {
        pose.transformPosition(x, y, z, vertex);
        out.addVertex(vertex.x, vertex.y, vertex.z).setUv(u, v).setColor(color);
    }

    final int alpha(int color, float weight) {
        return ARGB32.color(Math.round(255 * opacity * weight), color);
    }
}
