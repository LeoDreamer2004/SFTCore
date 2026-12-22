package org.leodreamer.sftcore.common.item.mekterminal.builder.impl;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.common.item.mekterminal.builder.IPatternShapedBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import mekanism.generators.common.registries.GeneratorsBlocks;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class FusionReactorBuilder implements IPatternShapedBuilder {

    /**
     * The controller always occupies the fixed top-center position.
     */
    private static final BlockPos CONTROLLER = new BlockPos(2, 4, 2);

    private static final Pattern PATTERN = Pattern.start()
        // y = 0
        .layer(
            "  X  ",
            " XGX ",
            "XGGGX",
            " XGX ",
            "  X  "
        )
        // y = 1
        .layer(
            " XGX ",
            "X   X",
            "G   G",
            "X   X",
            " XGX "
        )
        // y = 2
        .layer(
            "XGPGX",
            "G   G",
            "P   P",
            "G   G",
            "XGQGX"
        )
        // y = 3
        .layer(
            " XGX ",
            "X   X",
            "G   G",
            "X   X",
            " XGX "
        )
        // y = 4
        .layer(
            "  X  ",
            " XGX ",
            "XGCGX",
            " XGX ",
            "  X  "
        )

        .where('X', GeneratorsBlocks.FUSION_REACTOR_FRAME)
        .where('G', GeneratorsBlocks.REACTOR_GLASS)
        .where('P', List.of(GeneratorsBlocks.FUSION_REACTOR_PORT, GeneratorsBlocks.REACTOR_GLASS))
        .where(
            'Q',
            List.of(
                GeneratorsBlocks.LASER_FOCUS_MATRIX, GeneratorsBlocks.FUSION_REACTOR_PORT,
                GeneratorsBlocks.REACTOR_GLASS
            )
        )
        .where('C', GeneratorsBlocks.FUSION_REACTOR_CONTROLLER)
        .build();

    @Override
    public ResourceLocation id() {
        return SFTCore.id("fusion_reactor");
    }

    @Override
    public Block clickAt() {
        return GeneratorsBlocks.FUSION_REACTOR_CONTROLLER.get();
    }

    @Override
    public BlockPos anchor(BlockState start) {
        return CONTROLLER;
    }

    @Override
    public Pattern pattern() {
        return PATTERN;
    }
}
