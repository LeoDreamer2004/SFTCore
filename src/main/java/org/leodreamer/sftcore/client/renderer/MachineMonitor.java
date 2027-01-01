package org.leodreamer.sftcore.client.renderer;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;

import javax.annotation.ParametersAreNonnullByDefault;

/** A full-bright screen with a top-left origin and 16 pixels per block. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
abstract class MachineMonitor {

    private final VertexConsumer out;
    private final Matrix4f pose;

    static Matrix4f controllerTransform(Direction front) {
        return new Matrix4f().translation(0.5f, 0.5f, 0.5f).rotateY(-front.toYRot() * Mth.DEG_TO_RAD);
    }

    /** The origin is relative to the controller center. Positive Z points towards the viewer. */
    protected MachineMonitor(VertexConsumer out, Matrix4f transform, float left, float top, float depth) {
        this.out = out;
        pose = new Matrix4f(transform).translate(left, top, depth + 0.502f).scale(1f / 16, -1f / 16, 1);
    }

    protected final void quad(
        int x, int y, int w, int h, float u0, float v0, float u1, float v1, int color, float z
    ) {
        vertex(x, y, z, u0, v0, color);
        vertex(x, y + h, z, u0, v1, color);
        vertex(x + w, y + h, z, u1, v1, color);
        vertex(x + w, y, z, u1, v0, color);
    }

    private void vertex(int x, int y, float z, float u, float v, int color) {
        out.addVertex(pose, x, y, z).setColor(0xff000000 | color).setUv(u, v).setLight(LightTexture.FULL_BRIGHT);
    }
}
