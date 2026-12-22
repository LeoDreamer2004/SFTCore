package org.leodreamer.sftcore.common.item.mekterminal.builder.impl;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildDimensions;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildPlan;
import org.leodreamer.sftcore.common.item.mekterminal.builder.IMekMultiblockBuilder;
import org.leodreamer.sftcore.common.item.mekterminal.config.impl.ThermalEvaporationConfig;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import mekanism.common.registries.MekanismBlocks;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class ThermalEvaporationBuilder implements IMekMultiblockBuilder {

    @Override
    public ResourceLocation id() {
        return SFTCore.id("thermal_evaporation");
    }

    @Override
    public Block clickAt() {
        return MekanismBlocks.THERMAL_EVAPORATION_CONTROLLER.get();
    }

    @Override
    public BlockPos anchor(BlockState start) {
        // The controller sits one block above the base and one block from the edge.
        return switch (start.getValue(BlockStateProperties.HORIZONTAL_FACING)) {
            case NORTH -> new BlockPos(1, 1, 0);
            case SOUTH -> new BlockPos(1, 1, ThermalEvaporationConfig.DEPTH - 1);
            case WEST -> new BlockPos(0, 1, 1);
            case EAST -> new BlockPos(ThermalEvaporationConfig.WIDTH - 1, 1, 1);
            default -> throw new IllegalStateException("Expected a horizontal controller: " + start);
        };
    }

    @Override
    public void plan(BuildPlan plan, MekTerminalData data) {
        int height = ThermalEvaporationConfig.resolve(data).height.get();
        var size = new BuildDimensions(ThermalEvaporationConfig.WIDTH, height, ThermalEvaporationConfig.DEPTH);
        size.forEach((pos, part) -> {
            boolean top = pos.getY() == height - 1;
            switch (part) {
                case CORNER -> plan.place(pos, MekanismBlocks.THERMAL_EVAPORATION_BLOCK);
                case EDGE -> plan.place(
                    pos, top ? MekanismBlocks.STRUCTURAL_GLASS :
                        MekanismBlocks.THERMAL_EVAPORATION_BLOCK
                );
                case FACE -> {
                    if (!top) {
                        plan.wall(pos, MekanismBlocks.THERMAL_EVAPORATION_VALVE, MekanismBlocks.STRUCTURAL_GLASS);
                    }
                }
                case INNER -> {}
            }
        });
    }
}
