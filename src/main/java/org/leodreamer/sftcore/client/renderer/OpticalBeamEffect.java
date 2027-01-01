package org.leodreamer.sftcore.client.renderer;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.common.machine.multiblock.optical.OpticalWorkableMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import javax.annotation.ParametersAreNonnullByDefault;

/** Two crossed strips from the animated optical atlas. U follows the direction of travel. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class OpticalBeamEffect {

    static final RenderType LAYER = RenderType.entityTranslucentEmissive(InventoryMenu.BLOCK_ATLAS);
    private static final float MIN_RADIUS = 1f / 16;
    private static final float MAX_RADIUS = 2f / 16;
    private static final ResourceLocation RED = SFTCore.id("block/optical/fiber_beam_ir");
    private static final ResourceLocation GREEN = SFTCore.id("block/optical/fiber_beam_g");
    private static final ResourceLocation VIOLET = SFTCore.id("block/optical/fiber_beam_uv");
    private static final ResourceLocation WHITE = SFTCore.id("block/optical/fiber_beam");

    private final Matrix4f pose = new Matrix4f();
    private final Edge start = new Edge();
    private final Edge end = new Edge();
    private final Edge entering = new Edge();
    private final Edge leaving = new Edge();
    private final Vector3f direction = new Vector3f();
    private final Vector3f side = new Vector3f();

    // Match the four-pixel aperture of the slim fiber and keep split beams visible.
    static float radius(int flux) {
        if (flux >= OpticalWorkableMachine.SOURCE_FLUX) {
            return MAX_RADIUS;
        }
        float fraction = (float) flux / OpticalWorkableMachine.SOURCE_FLUX;
        return Mth.lerp(Mth.sqrt(fraction), MIN_RADIUS, MAX_RADIUS);
    }

    void begin(Matrix4f model, float x, float y, float z) {
        pose.set(model).translate(x, y, z);
    }

    private static ResourceLocation texture(OpticalBand band) {
        return switch (band) {
            case IR -> RED;
            case VIS -> GREEN;
            case NUV -> VIOLET;
            default -> WHITE;
        };
    }

    private static int tint(OpticalBand band) {
        int color = ARGB32.opaque(band.getColor());
        // The precolored sprites have a lighter core than the raw band color.
        return WHITE.equals(texture(band)) ? color : ARGB32.lerp(0.45f, color, -1);
    }

    void beam(VertexConsumer out, Vec3 from, Vec3 to, OpticalBand band, float radius) {
        beam(out, from, to, band, radius, band, radius);
    }

    void beam(
        VertexConsumer out, Vec3 from, Vec3 to, OpticalBand input, float inputRadius, OpticalBand output,
        float outputRadius
    ) {
        start.center.set(from.x, from.y, from.z);
        end.center.set(to.x, to.y, to.z);
        end.center.sub(start.center, direction);
        float length = direction.length();
        if (length < 1.0e-3f) {
            return;
        }
        // A single neutral sprite keeps the animation continuous across a change of band.
        var texture = input == output ? texture(input) : WHITE;
        var sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
        int color = WHITE.equals(texture) ? tint(input) : -1;
        start.set(sprite.getU0(), inputRadius, color);
        end.set(sprite.getU1(), outputRadius, input == output ? color : tint(output));
        boolean transition = input != output || inputRadius != outputRadius;
        if (transition) {
            // Only the central block tapers. The GPU interpolates color and width between its faces.
            float half = Math.min(0.5f, 0.5f / length);
            entering.between(start, end, 0.5f - half, start);
            leaving.between(start, end, 0.5f + half, end);
        }
        direction.div(length);
        if (Math.abs(direction.y) < 0.95f) {
            direction.cross(0, 1, 0, side);
        } else {
            direction.cross(0, 0, 1, side);
        }
        side.normalize();
        // Sample the bright core and its two colored edges, excluding the transparent padding.
        float v0 = sprite.getV(6f / 16);
        float v1 = sprite.getV(10f / 16);
        for (int plane = 0; plane < 2; plane++) {
            if (transition) {
                strip(out, start, entering, v0, v1);
                strip(out, entering, leaving, v0, v1);
                strip(out, leaving, end, v0, v1);
            } else {
                strip(out, start, end, v0, v1);
            }
            direction.cross(side, side);
        }
    }

    private void strip(VertexConsumer out, Edge from, Edge to, float v0, float v1) {
        vertex(out, from, -from.radius, v0);
        vertex(out, from, from.radius, v1);
        vertex(out, to, to.radius, v1);
        vertex(out, to, -to.radius, v0);
    }

    private void vertex(VertexConsumer out, Edge edge, float offset, float v) {
        var point = edge.center;
        out.addVertex(pose, point.x + offset * side.x, point.y + offset * side.y, point.z + offset * side.z)
            .setColor(edge.color).setUv(edge.u, v).setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
    }

    private static final class Edge {

        private final Vector3f center = new Vector3f();
        private float u;
        private float radius;
        private int color;

        private void set(float u, float radius, int color) {
            this.u = u;
            this.radius = radius;
            this.color = color;
        }

        private void between(Edge from, Edge to, float t, Edge style) {
            from.center.lerp(to.center, t, center);
            set(Mth.lerp(t, from.u, to.u), style.radius, style.color);
        }
    }
}
