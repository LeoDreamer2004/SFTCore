package org.leodreamer.sftcore.integration.mek.render;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import mekanism.client.render.MekanismRenderer.Model3D;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Front-facing, uniformly tinted Mekanism contents. Walk the visible planes directly, retaining
 * Mekanism's tile boundaries, winding, UV orientation and quad order for translucent sorting.
 */
public final class FluidCuboid {

    private static final Vector3f NORMAL = new Vector3f(1, 1, 1).normalize();
    private static final ThreadLocal<FluidCuboid> SCRATCH = ThreadLocal.withInitial(FluidCuboid::new);

    private Matrix4f matrix;
    private BufferBuilder buffer;
    private int color;
    private int light;
    private int overlay;
    private final Vector3f normal = new Vector3f();
    private final Vector3f pos = new Vector3f();

    private FluidCuboid() {}

    public static void draw(
        Model3D cube, PoseStack.Pose pose, BufferBuilder buffer, int color, int light, int overlay, Vec3 camera,
        BlockPos origin
    ) {
        // Reuse the transform scratch space across pipe arms, without retaining a batch or pose.
        var renderer = SCRATCH.get();
        if (renderer.buffer != null) {
            renderer = new FluidCuboid();
        }
        renderer.matrix = pose.pose();
        renderer.buffer = buffer;
        try {
            renderer.color = color;
            renderer.light = light;
            renderer.overlay = overlay;
            NORMAL.mul(pose.normal(), renderer.normal);
            renderer.drawVisibleFaces(cube, camera, origin);
        } finally {
            renderer.matrix = null;
            renderer.buffer = null;
        }
    }

    public static boolean supports(Model3D cube) {
        // Offset models such as valves need the original renderer's extra pose translation.
        return cube.minX >= 0 && cube.minX < 1 && cube.minY >= 0 && cube.minY < 1 && cube.minZ >= 0 && cube.minZ < 1 &&
            cube.minX < cube.maxX && cube.minY < cube.maxY && cube.minZ < cube.maxZ;
    }

    private void drawVisibleFaces(Model3D cube, Vec3 camera, BlockPos origin) {
        double x = camera.x - origin.getX();
        double y = camera.y - origin.getY();
        double z = camera.z - origin.getZ();
        if (x <= cube.minX) {
            plane(cube, Direction.WEST, cube.minX, cube.minZ, cube.maxZ, cube.minY, cube.maxY);
        } else if (x >= cube.maxX) {
            plane(cube, Direction.EAST, cube.maxX, cube.minZ, cube.maxZ, cube.minY, cube.maxY);
        }
        if (y >= cube.maxY) {
            plane(cube, Direction.UP, cube.maxY, cube.minX, cube.maxX, cube.minZ, cube.maxZ);
        } else if (y <= cube.minY) {
            plane(cube, Direction.DOWN, cube.minY, cube.minX, cube.maxX, cube.minZ, cube.maxZ);
        }
        if (z <= cube.minZ) {
            plane(cube, Direction.NORTH, cube.minZ, cube.minX, cube.maxX, cube.minY, cube.maxY);
        } else if (z >= cube.maxZ) {
            plane(cube, Direction.SOUTH, cube.maxZ, cube.minX, cube.maxX, cube.minY, cube.maxY);
        }
    }

    private void plane(Model3D cube, Direction side, float depth, float left, float right, float bottom, float top) {
        var sprite = cube.getSpriteToRender(side);
        if (sprite == null) {
            return;
        }
        boolean horizontal = side.getAxis() == Direction.Axis.Y;
        boolean reverse = side == Direction.WEST || side == Direction.SOUTH;
        for (int row = 0; row < top; row++) {
            float b = row == 0 ? bottom : row;
            float t = Math.min(row + 1, top);
            float v0 = sprite.getV(1 - ((horizontal ? t : b) - row));
            float v1 = sprite.getV(1 - ((horizontal ? b : t) - row));
            for (int col = 0; col < right; col++) {
                float l = col == 0 ? left : col;
                float r = Math.min(col + 1, right);
                float u0 = sprite.getU((horizontal ? l : r) - col);
                float u1 = sprite.getU((horizontal ? r : l) - col);
                float a = reverse ? r : l;
                float c = reverse ? l : r;
                switch (side.getAxis()) {
                    case X -> {
                        vertex(depth, b, a, u0, v0);
                        vertex(depth, t, a, u0, v1);
                        vertex(depth, t, c, u1, v1);
                        vertex(depth, b, c, u1, v0);
                    }
                    case Y -> {
                        float z0 = side == Direction.UP ? b : t;
                        float z1 = side == Direction.UP ? t : b;
                        vertex(l, depth, z0, u0, v0);
                        vertex(l, depth, z1, u0, v1);
                        vertex(r, depth, z1, u1, v1);
                        vertex(r, depth, z0, u1, v0);
                    }
                    case Z -> {
                        vertex(a, b, depth, u0, v0);
                        vertex(a, t, depth, u0, v1);
                        vertex(c, t, depth, u1, v1);
                        vertex(c, b, depth, u1, v0);
                    }
                }
            }
        }
    }

    private void vertex(float x, float y, float z, float u, float v) {
        matrix.transformPosition(x, y, z, pos);
        buffer.addVertex(pos.x, pos.y, pos.z, color, u, v, overlay, light, normal.x, normal.y, normal.z);
    }
}
