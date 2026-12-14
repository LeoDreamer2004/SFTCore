package org.leodreamer.sftcore.common.item.mekterminal.builder.impl;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildContext;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildDimensions;
import org.leodreamer.sftcore.common.item.mekterminal.api.PlacementCandidate;
import org.leodreamer.sftcore.common.item.mekterminal.api.RelativeBuildPos;
import org.leodreamer.sftcore.common.item.mekterminal.builder.IControllerRelativePosition;
import org.leodreamer.sftcore.common.item.mekterminal.builder.IPatternShapedBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import mekanism.generators.common.registries.GeneratorsBlocks;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class FusionReactorBuilder
    implements IPatternShapedBuilder, IControllerRelativePosition {

    /**
     * The controller always occupies the fixed top-center position.
     */
    private static final RelativeBuildPos CONTROLLER = new RelativeBuildPos(2, 4, 2);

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

        .where('X', PlacementCandidate.simple(GeneratorsBlocks.FUSION_REACTOR_FRAME))
        .where('G', PlacementCandidate.simple(GeneratorsBlocks.REACTOR_GLASS))
        .where(
            'P',
            (inventory, pos) -> PlacementCandidate.anyOf(
                inventory,
                GeneratorsBlocks.FUSION_REACTOR_PORT,
                GeneratorsBlocks.REACTOR_GLASS
            )
        )
        .where(
            'Q',
            (inventory, pos) -> PlacementCandidate.anyOf(
                inventory,
                GeneratorsBlocks.LASER_FOCUS_MATRIX,
                GeneratorsBlocks.FUSION_REACTOR_PORT,
                GeneratorsBlocks.REACTOR_GLASS
            )
        )
        .where('C', PlacementCandidate.simple(GeneratorsBlocks.FUSION_REACTOR_CONTROLLER))
        .build();

    @Override
    public ResourceLocation id() {
        return SFTCore.id("fusion_reactor");
    }

    @Override
    public Block controllerBlock() {
        return GeneratorsBlocks.FUSION_REACTOR_CONTROLLER.get();
    }

    @Override
    public RelativeBuildPos controllerInDimension(
        BuildContext ctx,
        MekTerminalData data,
        BuildDimensions dimensions
    ) {
        return CONTROLLER;
    }

    @Override
    public Pattern pattern(MekTerminalData data) {
        return PATTERN;
    }
}
