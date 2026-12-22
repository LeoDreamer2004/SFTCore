package org.leodreamer.sftcore.integration.jei.multiblock;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.HitResult;

import net.createmod.catnip.client.render.model.BakedModelBufferer;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.catnip.render.SuperByteBufferBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

/** A CPU mesh for the current slice. JEI has no widget disposal hook, so never own a persistent GL buffer here. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class StructureMesh {

    // A single whole-model entry for returning from a slice or reopening the preview. The key uses every
    // placed state, including its orientation. Block entities and levels always belong to the current widget.
    static final class Cache {

        @Nullable
        private BakedModel generation;
        @Nullable
        private BoundingBox bounds;
        private BlockState[] states = new BlockState[0];
        private Map<RenderType, SuperByteBuffer> geometry = Map.of();

        private Map<RenderType, SuperByteBuffer> whole(
            BakedModel generation, StructureIndex.View view, StructureLevel level
        ) {
            if (
                this.generation != generation || !view.bounds().equals(bounds) || !Arrays.equals(states, level.states)
            ) {
                geometry = bake(level, view.positions());
                this.generation = generation;
                bounds = view.bounds();
                states = level.states;
            }
            return geometry;
        }
    }

    private final StructureLevel level;
    private final BakedModel generation;
    private final Map<RenderType, SuperByteBuffer> layers;
    private final List<BlockEntity> entities = new ArrayList<>();
    final StructureIndex.View view;

    StructureMesh(PreviewState state, @Nullable StructureIndex.Material focus, Cache cache) {
        view = state.view;
        var positions = focus == null ? view.positions() : focus.positions();
        var bounds = focus == null ? view.bounds() : BoundingBox.encapsulatingPositions(positions).orElseThrow();
        level = new StructureLevel(state.structure.schema, bounds, positions);

        var dispatcher = Minecraft.getInstance().getBlockEntityRenderDispatcher();
        for (var pos : positions) {
            var entity = level.getBlockEntity(pos);
            if (entity == null) {
                continue;
            }
            var renderer = dispatcher.getRenderer(entity);
            // Skip inactive multiblock contents just as the dispatcher would in a real level.
            if (renderer != null && renderer.shouldRender(entity, pos.getCenter())) {
                entities.add(entity);
            }
        }

        generation = Minecraft.getInstance().getModelManager().getMissingModel();
        layers = focus == null && state.layer == 0 ? cache.whole(generation, view, level) : bake(level, positions);
    }

    boolean current() {
        // Resource reloads replace the baked models, including the missing-model marker.
        return generation == Minecraft.getInstance().getModelManager().getMissingModel();
    }

    private static Map<RenderType, SuperByteBuffer> bake(StructureLevel level, List<BlockPos> positions) {
        var builders = new IdentityHashMap<RenderType, SuperByteBufferBuilder>();
        BakedModelBufferer.bufferBlocks(
            positions.iterator(), level, null, true,
            (layerType, shaded, data) -> builders.computeIfAbsent(layerType, ignored -> {
                var builder = new SuperByteBufferBuilder();
                builder.prepare();
                return builder;
            }).add(data, shaded)
        );
        var layers = new IdentityHashMap<RenderType, SuperByteBuffer>();
        builders.forEach((type, builder) -> layers.put(type, builder.build()));
        return layers;
    }

    @Nullable
    BlockPos pick(ClipContext ray) {
        var hit = level.clip(ray);
        return hit.getType() == HitResult.Type.BLOCK ? hit.getBlockPos() : null;
    }

    void draw(GuiGraphics graphics) {
        var buffers = graphics.bufferSource();
        for (var layer : RenderType.chunkBufferLayers()) {
            if (layer == RenderType.translucent()) {
                renderEntities(graphics);
            }
            var buffer = layers.get(layer);
            if (buffer != null) {
                buffer.light(LightTexture.FULL_BRIGHT).disableDiffuse()
                    .renderInto(graphics.pose(), buffers.getBuffer(layer));
                buffers.endBatch(layer);
            }
        }
    }

    private void renderEntities(GuiGraphics graphics) {
        if (entities.isEmpty()) {
            return;
        }
        var mc = Minecraft.getInstance();
        var pose = graphics.pose();
        float partialTick = mc.getTimer().getGameTimeDeltaPartialTick(false);
        for (var entity : entities) {
            var renderer = mc.getBlockEntityRenderDispatcher().getRenderer(entity);
            if (renderer == null) {
                continue;
            }
            var pos = entity.getBlockPos();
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
