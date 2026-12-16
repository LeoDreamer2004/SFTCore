package org.leodreamer.sftcore.integration.mek.render;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.engine_room.flywheel.api.material.Material;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.model.SimpleQuadMesh;
import dev.engine_room.flywheel.lib.model.SingleMeshModel;
import dev.engine_room.flywheel.lib.vertex.DefaultVertexList;
import it.unimi.dsi.fastutil.floats.FloatArrayList;

import javax.annotation.ParametersAreNonnullByDefault;

/** Local-space quad data. Instances supply lighting, overlay and tint. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
class ModelVertices implements VertexConsumer, DefaultVertexList {

    private static final int STRIDE = 8;
    private final FloatArrayList data = new FloatArrayList();
    private int start;

    Model build(Material material) {
        data.trim();
        return new SingleMeshModel(new SimpleQuadMesh(this), material);
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        start = data.size();
        data.size(start + STRIDE);
        data.set(start, x);
        data.set(start + 1, y);
        data.set(start + 2, z);
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        data.set(start + 3, u);
        data.set(start + 4, v);
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        data.set(start + 5, x);
        data.set(start + 6, y);
        data.set(start + 7, z);
        return this;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        return this;
    }

    @Override
    public int vertexCount() {
        return data.size() / STRIDE;
    }

    @Override
    public float x(int index) {
        return data.getFloat(index * STRIDE);
    }

    @Override
    public float y(int index) {
        return data.getFloat(index * STRIDE + 1);
    }

    @Override
    public float z(int index) {
        return data.getFloat(index * STRIDE + 2);
    }

    @Override
    public float u(int index) {
        return data.getFloat(index * STRIDE + 3);
    }

    @Override
    public float v(int index) {
        return data.getFloat(index * STRIDE + 4);
    }

    @Override
    public float normalX(int index) {
        return data.getFloat(index * STRIDE + 5);
    }

    @Override
    public float normalY(int index) {
        return data.getFloat(index * STRIDE + 6);
    }

    @Override
    public float normalZ(int index) {
        return data.getFloat(index * STRIDE + 7);
    }
}
