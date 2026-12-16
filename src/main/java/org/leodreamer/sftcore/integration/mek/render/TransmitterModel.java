package org.leodreamer.sftcore.integration.mek.render;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.util.FastColor;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mekanism.client.render.MekanismRenderer;
import mekanism.common.lib.transmitter.ConnectionType;
import mekanism.common.tile.transmitter.TileEntityTransmitter;
import mekanism.common.util.EnumUtils;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.List;

/**
 * Mekanism bakes one normal into the entire contents model. Only the transform, tint and lighting
 * vary per transmitter. Read the original vertex data directly instead of unpacking every quad
 * through a temporary byte buffer and two light/brightness arrays on every frame.
 */
public final class TransmitterModel {

    private static final int CONNECTIONS = ConnectionType.values().length;

    public static int connectionKey(TileEntityTransmitter tile) {
        var transmitter = tile.getTransmitter();
        int key = 0;
        for (var side : EnumUtils.DIRECTIONS) {
            key = key * CONNECTIONS + transmitter.getConnectionType(side).ordinal();
        }
        return key;
    }

    private final List<BakedQuad> quads;
    private final @Nullable Vector3f normal;
    private final Vector4f[] planes;

    public TransmitterModel(List<BakedQuad> quads) {
        this.quads = quads;
        normal = commonNormal(quads);
        planes = new Vector4f[quads.size()];
        if (normal != null) {
            for (int i = 0; i < planes.length; i++) {
                planes[i] = plane(quads.get(i).getVertices());
            }
        }
    }

    @Nullable
    private static Vector3f commonNormal(List<BakedQuad> quads) {
        int normal = 0;
        for (var quad : quads) {
            var data = quad.getVertices();
            if (data.length != 4 * IQuadTransformer.STRIDE) {
                return null;
            }
            for (int i = 0; i < data.length; i += IQuadTransformer.STRIDE) {
                int packed = data[i + IQuadTransformer.NORMAL] & 0xFFFFFF;
                if (data[i + IQuadTransformer.UV2] != 0 || packed == 0 || (normal != 0 && normal != packed)) {
                    return null;
                }
                normal = packed;
            }
        }
        return new Vector3f((byte) normal / 127F, (byte) (normal >> 8) / 127F, (byte) (normal >> 16) / 127F);
    }

    private static Vector3f position(int[] data, int vertex) {
        int p = vertex * IQuadTransformer.STRIDE + IQuadTransformer.POSITION;
        return new Vector3f(
            Float.intBitsToFloat(data[p]), Float.intBitsToFloat(data[p + 1]), Float.intBitsToFloat(data[p + 2])
        );
    }

    // Lighting normals are deliberately uniform. Derive facing from both triangles of the OBJ
    // quad instead. Keep non-planar, concave and degenerate faces from custom models unconditionally.
    @Nullable
    private static Vector4f plane(int[] data) {
        var origin = position(data, 0);
        var diagonal = position(data, 2).sub(origin);
        var first = position(data, 1).sub(origin).cross(diagonal).normalize();
        var second = diagonal.cross(position(data, 3).sub(origin)).normalize();
        if (!first.isFinite() || !second.isFinite() || !first.equals(second, 1.0E-6F)) {
            return null;
        }
        return new Vector4f(first, first.dot(origin));
    }

    public void draw(
        PoseStack.Pose pose, VertexConsumer consumer, int rgb, float alpha, int light, int overlay, boolean cull
    ) {
        var matrix = pose.pose();
        // Leave custom vertex consumers and transformed normals to the active rendering backend.
        // In particular, Sodium and vanilla normalize nonuniformly scaled normals differently.
        if (
            normal == null || !(consumer instanceof BufferBuilder buffer) ||
                (matrix.properties() & Matrix4fc.PROPERTY_TRANSLATION) == 0
        ) {
            float red = MekanismRenderer.getRed(rgb);
            float green = MekanismRenderer.getGreen(rgb);
            float blue = MekanismRenderer.getBlue(rgb);
            for (var quad : quads) {
                consumer.putBulkData(pose, quad, red, green, blue, alpha, light, overlay, false);
            }
            return;
        }
        int color = FastColor.ARGB32.color((int) (alpha * 255), rgb);
        for (int q = 0; q < quads.size(); q++) {
            // The culling render type discards these faces after the translucent sort. With a
            // camera-relative translation we can drop them earlier. Allow one block for view bob.
            var plane = planes[q];
            if (cull && plane != null && plane.dot(matrix.m30(), matrix.m31(), matrix.m32(), 1) > 1) {
                continue;
            }
            var data = quads.get(q).getVertices();
            for (int i = 0; i < data.length; i += IQuadTransformer.STRIDE) {
                int p = i + IQuadTransformer.POSITION;
                int uv = i + IQuadTransformer.UV0;
                buffer.addVertex(
                    matrix.m30() + Float.intBitsToFloat(data[p]), matrix.m31() + Float.intBitsToFloat(data[p + 1]),
                    matrix.m32() + Float.intBitsToFloat(data[p + 2]), color,
                    Float.intBitsToFloat(data[uv]), Float.intBitsToFloat(data[uv + 1]),
                    overlay, light, normal.x, normal.y, normal.z
                );
            }
        }
    }
}
