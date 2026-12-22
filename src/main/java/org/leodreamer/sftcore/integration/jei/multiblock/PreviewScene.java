package org.leodreamer.sftcore.integration.jei.multiblock;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import java.util.LinkedHashMap;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class PreviewScene {

    private static final int GRID = 0x2487BBD6;
    private static final Direction[] FACES = Direction.values();
    private static final int FRONT = 0xFFFFCD76;
    private static final int SELECTED = 0xFFFFBB46;
    private static final int HOVER = 0xFF75EEFF;
    private static final int MAX_ISOLATED = 3;
    final PreviewCamera camera;
    private final PreviewState state;
    private final ScreenRectangle area;
    private final StructureMesh.Cache meshes;
    @Nullable
    private StructureMesh mesh;
    private final LinkedHashMap<Block, StructureMesh> isolated = new LinkedHashMap<>(4, 0.75f, true);

    PreviewScene(PreviewState state, StructureMesh.Cache meshes, ScreenRectangle area, int sidebarLeft) {
        this.area = area;
        this.meshes = meshes;
        this.state = state;
        camera = new PreviewCamera(state.plan.front, area, sidebarLeft);
    }

    private StructureMesh mesh() {
        if (mesh == null || mesh.view != state.view || !mesh.current()) {
            isolated.clear();
            mesh = new StructureMesh(state, null, meshes);
        }
        return mesh;
    }

    @Nullable
    private StructureIndex.Material find(@Nullable Block block) {
        if (block != null) {
            for (var entry : state.view.materials()) {
                if (entry.part().block() == block) {
                    return entry;
                }
            }
        }
        return null;
    }

    private StructureMesh isolate(StructureIndex.Material entry) {
        var result = isolated.computeIfAbsent(entry.part().block(), ignored -> new StructureMesh(state, entry, meshes));
        if (isolated.size() > MAX_ISOLATED) {
            isolated.pollFirstEntry();
        }
        return result;
    }

    @Nullable
    BlockPos pick(double x, double y) {
        var full = mesh();
        var ray = camera.ray(state.view.bounds(), x, y);
        var focus = find(state.pinned);
        if (focus != null) {
            var hit = isolate(focus).pick(ray);
            if (hit != null) {
                return hit;
            }
        }
        return full.pick(ray);
    }

    void draw(GuiGraphics graphics, @Nullable BlockPos hover, @Nullable Block material) {
        var pose = graphics.pose();
        // GuiGraphics in 1.21.1 takes screen coordinates, while JEI translates and may scale the recipe.
        var matrix = pose.last().pose();
        var start = matrix.transformPosition(area.left(), area.top(), 0, new Vector3f());
        var end = matrix.transformPosition(area.right(), area.bottom(), 0, new Vector3f());
        graphics.enableScissor(Mth.floor(start.x), Mth.floor(start.y), Mth.ceil(end.x), Mth.ceil(end.y));
        pose.pushPose();
        try {
            graphics.flush();
            var bounds = state.view.bounds();
            float scale = camera.apply(pose, bounds);
            clearDepth();
            floor(graphics, bounds, scale, state.plan.front);
            clearDepth();
            mesh().draw(graphics);
            var focus = find(material);
            if (focus != null) {
                // Draw matching blocks again over a dimmed model. Even a coil hidden inside a casing stays visible.
                clearDepth();
                pose.pushPose();
                pose.last().pose().set(matrix);
                graphics.fill(area.left(), area.top(), area.right(), area.bottom(), 0xAA252A40);
                pose.popPose();
                clearDepth();
                isolate(focus).draw(graphics);
                highlight(graphics, focus.positions(), SELECTED, scale);
            } else if (state.selected != null) {
                highlight(graphics, List.of(state.selected.pos()), SELECTED, scale);
            }
            if (hover != null && (state.selected == null || !hover.equals(state.selected.pos()))) {
                highlight(graphics, List.of(hover), HOVER, scale);
            }
        } finally {
            pose.popPose();
            clearDepth();
            graphics.disableScissor();
        }
    }

    // Limited to the scissored area. Each pass must see its own depth without disturbing neighbouring JEI controls.
    private static void clearDepth() {
        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
    }

    private static void floor(GuiGraphics graphics, BoundingBox box, float scale, Direction front) {
        var layer = RenderType.debugQuads();
        var vertices = graphics.bufferSource().getBuffer(layer);
        var matrix = graphics.pose().last().pose();
        float x = (box.minX() + box.maxX() + 1) * 0.5f;
        float z = (box.minZ() + box.maxZ() + 1) * 0.5f;
        float y = box.minY() - 0.01f;
        float step = Math.max(1, Math.round(14 / scale));
        float radius = step * 22;
        float width = 0.5f / scale;
        for (int i = -22; i <= 22; i++) {
            float lineX = x + step * i;
            float lineZ = z + step * i;
            rect(vertices, matrix, lineX, y, z - radius, lineX + width, z + radius, GRID);
            rect(vertices, matrix, x - radius, y, lineZ, x + radius, lineZ + width, GRID);
        }
        rect(
            vertices, matrix, box.minX() - 0.05f, y, box.minZ() - 0.05f,
            box.maxX() + 1.1f, box.maxZ() + 1.1f, 0x550C1020
        );
        if (front.getAxis().isHorizontal()) {
            float fx = front.getStepX();
            float fz = front.getStepZ();
            x += fx * (box.getXSpan() * 0.5f + 4 / scale);
            z += fz * (box.getZSpan() * 0.5f + 4 / scale);
            float w = 4 / scale;
            vertices.addVertex(matrix, x + fz * w, y, z - fx * w).setColor(FRONT);
            vertices.addVertex(matrix, x - fz * w, y, z + fx * w).setColor(FRONT);
            vertices.addVertex(matrix, x + fx * w * 2, y, z + fz * w * 2).setColor(FRONT);
            vertices.addVertex(matrix, x + fx * w * 2, y, z + fz * w * 2).setColor(FRONT);
        }
        graphics.bufferSource().endBatch(layer);
    }

    private static void rect(
        VertexConsumer vertices, Matrix4f matrix, float x, float y, float z,
        float endX, float endZ, int color
    ) {
        vertices.addVertex(matrix, x, y, z).setColor(color);
        vertices.addVertex(matrix, x, y, endZ).setColor(color);
        vertices.addVertex(matrix, endX, y, endZ).setColor(color);
        vertices.addVertex(matrix, endX, y, z).setColor(color);
    }

    // Vanilla world-space lines bias depth towards the camera, exposing the rear edges in an orthographic GUI.
    // Draw the borders on the front-facing planes instead, using the depth of the actual model.
    private static void highlight(GuiGraphics graphics, List<BlockPos> positions, int color, float scale) {
        var type = RenderType.debugQuads();
        var vertices = graphics.bufferSource().getBuffer(type);
        var base = graphics.pose().last().pose();
        var plane = new Matrix4f();
        float width = Math.min(0.06f, 0.65f / scale);
        for (var face : FACES) {
            var rotation = face.getRotation();
            if (plane.set(base).rotate(rotation).m12() <= 0) {
                continue;
            }
            for (var pos : positions) {
                plane.set(base).translate(pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f)
                    .rotate(rotation).translate(0, 0.505f, 0);
                float inner = 0.5f - width;
                rect(vertices, plane, -inner, 0, -inner, inner, inner, 0x4D000000 | color & 0xFFFFFF);
                rect(vertices, plane, -0.5f, 0, -0.5f, 0.5f, -inner, color);
                rect(vertices, plane, -0.5f, 0, inner, 0.5f, 0.5f, color);
                rect(vertices, plane, -0.5f, 0, -inner, -inner, inner, color);
                rect(vertices, plane, inner, 0, -inner, 0.5f, inner, color);
            }
        }
        graphics.bufferSource().endBatch(type);
    }
}
