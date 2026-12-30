package org.leodreamer.sftcore.integration.ponder.api;

import org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag;

import net.minecraft.client.renderer.RenderType;

import net.createmod.catnip.client.render.model.BakedModelBufferer;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.catnip.render.SuperByteBufferBuilder;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.scene.Selection;

import java.util.IdentityHashMap;
import java.util.Map;

/** Temporary builders for the layers of one section during a single Ponder render pass. */
public final class PonderSectionBuffers {

    public interface Level {

        void sftcore$enableBatchedLayers();

        boolean sftcore$hasBatchedLayers();
    }

    private final Map<RenderType, SuperByteBufferBuilder> layers = new IdentityHashMap<>();

    public static boolean appliesTo(PonderLevel world) {
        if (((Level) world).sftcore$hasBatchedLayers()) {
            return true;
        }
        return world.scene != null && world.scene.getTags().stream()
            .anyMatch(tag -> tag != null && SFTPonderTag.MEK_MULTIBLOCK.getRl().equals(tag.getId()));
    }

    public PonderSectionBuffers(PonderLevel world, Selection section) {
        for (var layer : RenderType.chunkBufferLayers()) {
            var builder = new SuperByteBufferBuilder();
            builder.prepare();
            layers.put(layer, builder);
        }
        world.setMask(section);
        world.pushFakeLight(0);
        try {
            // Catnip emits all layers in one traversal. Copy each mesh before the emitter closes it.
            BakedModelBufferer.bufferBlocks(
                section.iterator(), world, null, true,
                (layer, shaded, data) -> layers.get(layer).add(data, shaded)
            );
        } finally {
            world.popLight();
            world.clearMask();
        }
    }

    public SuperByteBuffer build(RenderType layer) {
        return layers.get(layer).build();
    }
}
