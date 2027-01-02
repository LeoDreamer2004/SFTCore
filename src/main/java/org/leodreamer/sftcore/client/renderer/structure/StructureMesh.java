package org.leodreamer.sftcore.client.renderer.structure;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.HitResult;

import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import net.createmod.catnip.client.render.model.BakedModelBufferer;
import net.createmod.catnip.render.MutableTemplateMesh;
import net.createmod.catnip.render.ShadeSeparatingSuperByteBuffer;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.catnip.render.TemplateMesh;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** A CPU mesh for the current slice. JEI has no widget disposal hook, so never own a persistent GL buffer here. */
final class StructureMesh implements BlockGetter {

    private static final PreviewCache<Key, Geometry> CACHE = new PreviewCache<>(96, Geometry::bytes);

    // A part's appearance can depend on the controller even when it is in the other (dimmed) mesh.
    private record Key(Long2ReferenceMap<BlockState> layout, List<BlockPos> visible) {}

    private record Geometry(
        StructureLevel.Snapshot snapshot, Map<RenderType, List<SuperByteBuffer>> layers, List<BlockPos> renderers,
        long bytes
    ) {}

    private final PreviewWorld world;
    private final Geometry geometry;

    private StructureMesh(PreviewWorld world, Geometry geometry) {
        this.world = world;
        this.geometry = geometry;
    }

    static final class Builder implements Iterator<BlockPos> {

        private final PreviewWorld world;
        private final List<BlockPos> positions;
        private final BoundingBox bounds;
        private final Map<RenderType, List<SuperByteBuffer>> layers = new IdentityHashMap<>();
        private final List<BlockPos> renderers = new ArrayList<>();
        @Nullable
        private final Key key;
        @Nullable
        private StructureLevel level;
        @Nullable
        private Geometry geometry;
        private int captured;
        private int baked;
        private long deadline;
        private long bytes;

        Builder(PreviewWorld world, List<BlockPos> positions, BoundingBox bounds, boolean shared) {
            this.world = world;
            this.positions = positions;
            this.bounds = bounds;
            key = shared ? new Key(world.layout, positions) : null;
            geometry = key == null ? null : CACHE.find(key);
        }

        @Nullable
        StructureMesh advance(long until) {
            if (geometry != null) {
                return geometry.renderers.isEmpty() || world.prepare(until) ? new StructureMesh(world, geometry) : null;
            }
            if (!world.prepare(until) || System.nanoTime() >= until) {
                return null;
            }
            if (level == null) {
                level = new StructureLevel(world.level(), bounds);
                bytes = 1024L + 32L * world.layout.size() + 40L * positions.size() +
                    (long) level.snapshot.states.length * Long.BYTES;
            }
            // Finish the whole neighbour map before the first tessellation, including CTM across batch boundaries.
            while (captured < positions.size()) {
                if (System.nanoTime() >= until) {
                    return null;
                }
                var pos = positions.get(captured++);
                level.capture(pos);
                var entity = level.getBlockEntity(pos);
                if (entity != null) {
                    var renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(entity);
                    if (renderer != null && renderer.shouldRender(entity, pos.getCenter())) {
                        renderers.add(pos);
                    }
                }
            }

            deadline = until;
            if (hasNext()) {
                // Copy each batch once. Appending to a growing template would recopy previous frames.
                BakedModelBufferer.bufferBlocks(this, level, null, true, (type, shaded, data) -> {
                    var batch = new MutableTemplateMesh(data);
                    bytes += (long) batch.vertexCount() * TemplateMesh.BYTE_STRIDE + 1024;
                    layers.computeIfAbsent(type, ignored -> new ArrayList<>())
                        .add(new ShadeSeparatingSuperByteBuffer(batch));
                });
            }
            if (baked < positions.size()) {
                return null;
            }
            geometry = new Geometry(level.snapshot, layers, renderers, bytes);
            if (key != null) {
                CACHE.put(key, geometry);
            }
            return new StructureMesh(world, geometry);
        }

        double progress() {
            if (geometry != null) {
                return geometry.renderers.isEmpty() ? 1 : world.progress();
            }
            return 0.25 * world.progress() + (0.05 * captured + 0.7 * baked) / Math.max(1, positions.size());
        }

        @Override
        public boolean hasNext() {
            return baked < positions.size() && System.nanoTime() < deadline;
        }

        @Override
        public BlockPos next() {
            return positions.get(baked++);
        }
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return geometry.snapshot.get(pos);
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return getBlockState(pos).getFluidState();
    }

    @Override
    @Nullable
    public BlockEntity getBlockEntity(BlockPos pos) {
        return getBlockState(pos).hasBlockEntity() ? world.entity(pos) : null;
    }

    @Override
    public int getMinBuildHeight() {
        return geometry.snapshot.minHeight;
    }

    @Override
    public int getHeight() {
        return geometry.snapshot.height;
    }

    @Nullable
    BlockPos pick(ClipContext ray, @Nullable StructureMesh occluder, @Nullable PreviewScene.Animation animation) {
        var hit = clip(ray);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return null;
        }
        if (animation != null && animation.occludes(ray.getFrom(), hit.getLocation())) {
            return null;
        }
        if (occluder != null) {
            var other = occluder.clip(ray);
            var eye = ray.getFrom();
            if (
                other.getType() == HitResult.Type.BLOCK &&
                    eye.distanceToSqr(other.getLocation()) < eye.distanceToSqr(hit.getLocation())
            ) {
                return null;
            }
        }
        return hit.getBlockPos();
    }

    void drawRetained(GuiGraphics graphics) {
        graphics.setColor(0.4f, 0.4f, 0.4f, 1);
        try {
            draw(graphics, RenderType.solid());
        } finally {
            graphics.setColor(1, 1, 1, 1);
        }
    }

    void draw(GuiGraphics graphics) {
        draw(graphics, RenderType.translucent());
    }

    private void draw(GuiGraphics graphics, RenderType translucentLayer) {
        var buffers = graphics.bufferSource();
        for (var layer : RenderType.chunkBufferLayers()) {
            if (layer == RenderType.translucent()) {
                renderEntities(graphics);
            }
            var batches = geometry.layers.get(layer);
            if (batches != null) {
                // Keep cutout masks intact, but draw retained glass in the opaque pass.
                var target = layer == RenderType.translucent() ? translucentLayer : layer;
                var vertices = buffers.getBuffer(target);
                for (var buffer : batches) {
                    buffer.light(LightTexture.FULL_BRIGHT).disableDiffuse().renderInto(graphics.pose(), vertices);
                }
                buffers.endBatch(target);
            }
        }
    }

    private void renderEntities(GuiGraphics graphics) {
        if (geometry.renderers.isEmpty()) {
            return;
        }
        var mc = Minecraft.getInstance();
        var pose = graphics.pose();
        float partialTick = mc.getTimer().getGameTimeDeltaPartialTick(false);
        for (var pos : geometry.renderers) {
            var entity = world.entity(pos);
            if (entity == null) {
                continue;
            }
            var renderer = mc.getBlockEntityRenderDispatcher().getRenderer(entity);
            if (renderer == null) {
                continue;
            }
            pose.pushPose();
            try {
                pose.translate(pos.getX(), pos.getY(), pos.getZ());
                renderer.render(
                    entity, partialTick, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY
                );
            } finally {
                pose.popPose();
            }
        }
        graphics.bufferSource().endBatch();
    }
}
