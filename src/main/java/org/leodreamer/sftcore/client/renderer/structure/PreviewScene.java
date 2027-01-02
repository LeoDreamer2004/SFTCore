package org.leodreamer.sftcore.client.renderer.structure;

import org.leodreamer.sftcore.common.data.lang.StructureLabels;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class PreviewScene {

    /** A moving model outside the structure. Its travel affects framing, never placement or material counts. */
    public interface Animation {

        BoundingBox bounds();

        boolean occludes(Vec3 eye, Vec3 hit);

        void draw(GuiGraphics graphics, long deadline);
    }

    public interface View {

        List<BlockPos> positions();

        default List<BlockPos> context() {
            return List.of();
        }

        List<BlockPos> positions(Block block);

        BoundingBox bounds();
    }

    public interface Source {

        Long2ReferenceMap<BlockState> states();

        View view();

        boolean whole();

        @Nullable
        default Animation createAnimation() {
            return null;
        }

        @Nullable
        CompletableFuture<?> pending();

        default boolean ready() {
            return pending() == null;
        }
    }

    public static final int BACKGROUND = 0xFFC6C6C6;
    private static final Direction[] FACES = Direction.values();
    private static final int FRONT = 0xFFFFCD76;
    private static final int SELECTED = 0xFFFFBB46;
    private static final int HOVER = 0xFF75EEFF;
    private static final long MIN_BUDGET = 4_000_000L;
    private static final long MAX_BUDGET = 18_000_000L;
    private static final int MAX_ISOLATED = 3;
    public final PreviewCamera camera;
    private final Direction front;
    private final Source state;
    private final ScreenRectangle area;
    private final int center;
    @Nullable
    private PreviewBuild build;
    @Nullable
    private Animation animation;
    private long lastDraw;
    @Nullable
    private Block focusBlock;
    @Nullable
    private StructureMesh.Builder focusBuilder;
    private final LinkedHashMap<Block, StructureMesh> isolated = new LinkedHashMap<>(4, 0.75f, true);

    public PreviewScene(Source state, Direction front, ScreenRectangle area, int sidebarLeft) {
        this.area = area;
        this.front = front;
        this.state = state;
        center = (area.left() + sidebarLeft) / 2;
        camera = new PreviewCamera(front, area, sidebarLeft);
    }

    private PreviewBuild current() {
        if (build == null || !build.matches(state)) {
            isolated.clear();
            focusBlock = null;
            focusBuilder = null;
            build = PreviewBuild.start(state, build);
            animation = state.whole() ? state.createAnimation() : null;
        }
        return build;
    }

    private BoundingBox cameraBounds() {
        return animation == null ? state.view().bounds() : animation.bounds();
    }

    @Nullable
    private StructureMesh isolate(PreviewWorld world, Block block, List<BlockPos> positions, long until) {
        var result = isolated.get(block);
        if (result != null) {
            return result;
        }
        if (focusBlock != block || focusBuilder == null) {
            focusBlock = block;
            focusBuilder = new StructureMesh.Builder(
                world, positions, BoundingBox.encapsulatingPositions(positions).orElseThrow(), false
            );
        }
        result = focusBuilder.advance(until);
        if (result != null) {
            isolated.put(block, result);
            focusBuilder = null;
            if (isolated.size() > MAX_ISOLATED) {
                isolated.pollFirstEntry();
            }
        }
        return result;
    }

    @Nullable
    public BlockPos pick(double x, double y, @Nullable Block pinned) {
        // JEI queries ingredients outside drawWidget too. Never advance a build from a tooltip or an input event.
        if (!state.ready() || build == null || !build.matches(state)) {
            return null;
        }
        var active = build.visible();
        if (active == null) {
            return null;
        }
        var ray = camera.ray(cameraBounds(), x, y);
        var focus = pinned == null ? null : isolated.get(pinned);
        if (focus != null) {
            var hit = focus.pick(ray, null, null);
            if (hit != null) {
                return hit;
            }
        }
        return active.pick(ray, build.context, focus == null ? animation : null);
    }

    private void progress(GuiGraphics graphics, double progress) {
        int y = area.top() + area.height() / 2;
        int width = 64;
        int x = center - width / 2;
        graphics.fill(x, y, x + width, y + 3, 0xFF9297A1);
        graphics.fill(x, y, x + Math.round((float) (progress * width)), y + 3, 0xFF287B88);
        graphics.drawCenteredString(
            Minecraft.getInstance().font, (int) (progress * 100) + "%", center, y - 13, 0xFFFAFFFF
        );
    }

    public void draw(
        GuiGraphics graphics, @Nullable BlockPos hover, @Nullable Block material, @Nullable BlockPos selected
    ) {
        long now = System.nanoTime();
        // At low FPS a fixed slice needs hundreds of frames. Leave most of the frame for normal rendering.
        long budget = lastDraw == 0 ? MIN_BUDGET : Math.clamp((now - lastDraw) / 3, MIN_BUDGET, MAX_BUDGET);
        lastDraw = now;
        var task = state.pending();
        if (task != null) {
            if (task.isCompletedExceptionally()) {
                graphics.drawCenteredString(
                    Minecraft.getInstance().font, Component.translatable(StructureLabels.NO_PREVIEW),
                    area.left() + area.width() / 2, area.top() + area.height() / 2, 0xFFFFDFDF
                );
            } else {
                progress(graphics, 0);
            }
            return;
        }
        long until = now + budget;
        var job = current();
        var active = job.advance(until);
        if (active == null) {
            progress(graphics, job.progress());
            return;
        }
        var focus = material == null ? List.<BlockPos>of() : state.view().positions(material);
        var detail = material == null || focus.isEmpty() ? null : isolate(job.world, material, focus, until);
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
            float scale = camera.apply(pose, cameraBounds());
            clearDepth();
            if (front.getAxis().isHorizontal()) {
                drawFront(graphics, bounds, scale);
                clearDepth();
            }
            // Retained blocks and additions share depth. Only an explicit material highlight sees through them.
            if (job.context != null) {
                job.context.drawRetained(graphics);
            }
            if (detail == null) {
                if (animation != null) {
                    animation.draw(graphics, until);
                }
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
                detail.draw(graphics);
                highlight(graphics, focus, SELECTED, scale);
            }
            if (hover != null && !hover.equals(selected)) {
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
        VertexConsumer vertices, Matrix4f matrix, float x, float z,
        float endX, float endZ, int color
    ) {
        vertices.addVertex(matrix, x, 0, z).setColor(color);
        vertices.addVertex(matrix, x, 0, endZ).setColor(color);
        vertices.addVertex(matrix, endX, 0, endZ).setColor(color);
        vertices.addVertex(matrix, endX, 0, z).setColor(color);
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
                rect(vertices, plane, -inner, -inner, inner, inner, 0x4D000000 | color & 0xFFFFFF);
                rect(vertices, plane, -0.5f, -0.5f, 0.5f, -inner, color);
                rect(vertices, plane, -0.5f, inner, 0.5f, 0.5f, color);
                rect(vertices, plane, -0.5f, -inner, -inner, inner, color);
                rect(vertices, plane, inner, -inner, 0.5f, inner, color);
            }
        }
        graphics.bufferSource().endBatch(type);
    }
}
