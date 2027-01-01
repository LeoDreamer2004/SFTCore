package org.leodreamer.sftcore.client.renderer.structure;

import com.gregtechceu.gtceu.client.model.ctm.OctagonalOrientation;
import com.gregtechceu.gtceu.client.model.ctm.TextureConnections;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.FluidState;

import brachy.modularui.drawable.schema.RenderFilter;
import brachy.modularui.drawable.schema.RenderLevel;
import brachy.modularui.drawable.schema.SchemaLevel;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.function.Supplier;

/** Read the formed schema once. CTM and ambient occlusion ask about the same neighbours many times per face. */
public final class StructureLevel extends RenderLevel {

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private final IdentityHashMap<BakedQuad, Int2ObjectOpenHashMap<List<BakedQuad>>> faces = new IdentityHashMap<>();

    // GTM has already resolved the actual neighbouring appearances, including corners and obscured faces.
    public List<BakedQuad> connectedFace(
        BakedQuad base, Direction side, TextureConnections connections, Supplier<List<BakedQuad>> build
    ) {
        int mask = side.ordinal() << 8;
        for (var direction : OctagonalOrientation.VALUES) {
            if (connections.connected(direction)) {
                mask |= 1 << direction.ordinal();
            }
        }
        var variants = faces.computeIfAbsent(base, ignored -> new Int2ObjectOpenHashMap<>());
        var quads = variants.get(mask);
        if (quads == null) {
            quads = build.get();
            variants.put(mask, quads);
        }
        return quads;
    }

    // Frozen after formation. The mesh cache must not keep the virtual world or its block entities alive.
    static final class Snapshot {

        final BoundingBox bounds;
        final BlockState[] states;
        final int minHeight;
        final int height;

        Snapshot(SchemaLevel level, BoundingBox bounds) {
            this.bounds = bounds;
            states = new BlockState[bounds.getXSpan() * bounds.getYSpan() * bounds.getZSpan()];
            minHeight = level.getMinBuildHeight();
            height = level.getHeight();
        }

        private int index(BlockPos pos) {
            return ((pos.getY() - bounds.minY()) * bounds.getZSpan() + pos.getZ() - bounds.minZ()) *
                bounds.getXSpan() + pos.getX() - bounds.minX();
        }

        BlockState get(BlockPos pos) {
            if (!bounds.isInside(pos)) {
                return AIR;
            }
            var state = states[index(pos)];
            return state == null ? AIR : state;
        }
    }

    final Snapshot snapshot;

    StructureLevel(SchemaLevel level, BoundingBox bounds) {
        super(level, RenderFilter.ALL);
        snapshot = new Snapshot(level, bounds);
    }

    void capture(BlockPos pos) {
        snapshot.states[snapshot.index(pos)] = getSchema().getLevel().getBlockState(pos);
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return snapshot.get(pos);
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return getBlockState(pos).getFluidState();
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos pos) {
        return getBlockState(pos).hasBlockEntity() ? getSchema().getLevel().getBlockEntity(pos) : null;
    }

    @Override
    public ModelData getModelData(BlockPos pos) {
        var entity = getBlockEntity(pos);
        return entity == null ? ModelData.EMPTY : entity.getModelData();
    }

    // All previews use full-bright lighting. Looking up virtual chunk light here changes no output vertices.
    @Override
    public int getBrightness(LightLayer light, BlockPos pos) {
        return 15;
    }

    @Override
    public int getRawBrightness(BlockPos pos, int amount) {
        return 15;
    }
}
