package org.leodreamer.sftcore.client.renderer.structure;

import com.gregtechceu.gtceu.client.mui.schema.MutableSchema;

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

public final class PreviewScene {

    public interface View {

        List<BlockPos> positions();

        default List<BlockPos> context() {
            return List.of();
        }

        List<BlockPos> positions(Block block);

        BoundingBox bounds();
    }

    public interface Source {

        MutableSchema schema();

        View view();

        boolean whole();
    }

    public static final int BACKGROUND = 0xFFC6C6C6;
    private static final Direction[] FACES = Direction.values();
    private static final int FRONT = 0xFFFFCD76;
    private static final int SELECTED = 0xFFFFBB46;
    private static final int HOVER = 0xFF75EEFF;
    private static final int MAX_ISOLATED = 3;
    public final PreviewCamera camera;
    private final Direction front;
    private final Source state;
    private final ScreenRectangle area;
    private final StructureMesh.Cache meshes;
    @Nullable
    private StructureMesh mesh;
    @Nullable
    private StructureMesh context;
    private final LinkedHashMap<Block, StructureMesh> isolated = new LinkedHashMap<>(4, 0.75f, true);

    public PreviewScene(
        Source state,
        Direction front,
        StructureMesh.Cache meshes,
        ScreenRectangle area,
        int sidebarLeft
    ) {
        this.area = area;
        this.front = front;
        this.meshes = meshes;
        this.state = state;
        camera = new PreviewCamera(front, area, sidebarLeft);
    }

    private StructureMesh mesh() {
        if (mesh == null || mesh.view != state.view() || !mesh.current()) {
            isolated.clear();
            var view = state.view();
            mesh = new StructureMesh(state, view.positions(), meshes);
            context = view.context().isEmpty() ? null : new StructureMesh(state, view.context(), null);
        }
        return mesh;
    }

    private StructureMesh isolate(Block block, List<BlockPos> positions) {
        var result = isolated.computeIfAbsent(block, ignored -> new StructureMesh(state, positions, null));
        if (isolated.size() > MAX_ISOLATED) {
            isolated.pollFirstEntry();
        }
        return result;
    }

    @Nullable
    public BlockPos pick(double x, double y, @Nullable Block pinned) {
        var full = mesh();
        var ray = camera.ray(state.view().bounds(), x, y);
        var focus = pinned == null ? List.<BlockPos>of() : state.view().positions(pinned);
        if (pinned != null && !focus.isEmpty()) {
            var hit = isolate(pinned, focus).pick(ray);
            if (hit != null) {
                return hit;
            }
        }
        return full.pick(ray);
    }

    public void draw(
        GuiGraphics graphics, @Nullable BlockPos hover, @Nullable Block material, @Nullable BlockPos selected
    ) {
        var pose = graphics.pose();
        // GuiGraphics in 1.21.1 takes screen coordinates, while JEI translates and may scale the recipe.
        var matrix = pose.last().pose();
        var start = matrix.transformPosition(area.left(), area.top(), 0, new Vector3f());
        var end = matrix.transformPosition(area.right(), area.bottom(), 0, new Vector3f());
        graphics.enableScissor(Mth.floor(start.x), Mth.floor(start.y), Mth.ceil(end.x), Mth.ceil(end.y));
        pose.pushPose();
        try {
            graphics.flush();
            var bounds = state.view().bounds();
            float scale = camera.apply(pose, bounds);
            clearDepth();
            if (front.getAxis().isHorizontal()) {
                drawFront(graphics, bounds, scale);
                clearDepth();
            }
            var active = mesh();
            if (context != null) {
                // Two disjoint meshes: an old casing must never obscure a new part or intercept a pick.
                graphics.setColor(0.34f, 0.38f, 0.48f, 1);
                try {
                    context.draw(graphics);
                } finally {
                    graphics.setColor(1, 1, 1, 1);
                }
                clearDepth();
            }
            var focus = material == null ? List.<BlockPos>of() : state.view().positions(material);
            if (material == null || focus.isEmpty()) {
                active.draw(graphics);
                if (selected != null) {
                    highlight(graphics, List.of(selected), SELECTED, scale);
                }
            } else {
                // Dim only the structure, then reveal matching blocks even when hidden inside a casing.
                graphics.setColor(0.5f, 0.5f, 0.5f, 1);
                try {
                    active.draw(graphics);
                } finally {
                    graphics.setColor(1, 1, 1, 1);
                }
                clearDepth();
                isolate(material, focus).draw(graphics);
                highlight(graphics, focus, SELECTED, scale);
            }
            if (hover != null && (selected == null || !hover.equals(selected))) {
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

    private void drawFront(GuiGraphics graphics, BoundingBox box, float scale) {
        var layer = RenderType.debugQuads();
        var vertices = graphics.bufferSource().getBuffer(layer);
        var matrix = graphics.pose().last().pose();
        float fx = front.getStepX();
        float fz = front.getStepZ();
        float w = 4 / scale;
        float x = (box.minX() + box.maxX() + 1) * 0.5f + fx * (box.getXSpan() * 0.5f + w);
        float z = (box.minZ() + box.maxZ() + 1) * 0.5f + fz * (box.getZSpan() * 0.5f + w);
        float y = box.minY() - 0.01f;
        vertices.addVertex(matrix, x + fz * w, y, z - fx * w).setColor(FRONT);
        vertices.addVertex(matrix, x - fz * w, y, z + fx * w).setColor(FRONT);
        vertices.addVertex(matrix, x + fx * w * 2, y, z + fz * w * 2).setColor(FRONT);
        vertices.addVertex(matrix, x + fx * w * 2, y, z + fz * w * 2).setColor(FRONT);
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
