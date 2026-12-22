package org.leodreamer.sftcore.integration.jei.multiblock;

import com.gregtechceu.gtceu.client.mui.schema.MutableSchema;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.FluidState;

import brachy.modularui.drawable.schema.RenderFilter;
import brachy.modularui.drawable.schema.RenderLevel;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

/** Read the formed schema once. CTM and ambient occlusion ask about the same neighbours many times per face. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class StructureLevel extends RenderLevel {

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    private final BoundingBox bounds;
    // Immutable after construction. Sharing this array does not retain the schema or its block entities.
    final BlockState[] states;

    StructureLevel(MutableSchema schema, BoundingBox bounds, List<BlockPos> positions) {
        super(schema, RenderFilter.ALL);
        this.bounds = bounds;
        states = new BlockState[bounds.getXSpan() * bounds.getYSpan() * bounds.getZSpan()];
        var level = schema.getLevel();
        for (var pos : positions) {
            states[index(pos)] = level.getBlockState(pos);
        }
    }

    private int index(BlockPos pos) {
        return ((pos.getY() - bounds.minY()) * bounds.getZSpan() + pos.getZ() - bounds.minZ()) *
            bounds.getXSpan() + pos.getX() - bounds.minX();
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        if (!bounds.isInside(pos)) {
            return AIR;
        }
        var state = states[index(pos)];
        return state == null ? AIR : state;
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
