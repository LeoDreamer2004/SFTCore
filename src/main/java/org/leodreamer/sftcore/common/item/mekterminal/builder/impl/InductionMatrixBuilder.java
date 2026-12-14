package org.leodreamer.sftcore.common.item.mekterminal.builder.impl;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.api.*;
import org.leodreamer.sftcore.common.item.mekterminal.builder.ICubeShapedBuilder;
import org.leodreamer.sftcore.common.item.mekterminal.builder.ISimpleRelativePosition;
import org.leodreamer.sftcore.common.item.mekterminal.config.impl.InductionMatrixConfig;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import mekanism.common.registries.MekanismBlocks;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class InductionMatrixBuilder implements ISimpleRelativePosition, ICubeShapedBuilder {

    @Override
    public ResourceLocation id() {
        return SFTCore.id("induction_matrix");
    }

    @Override
    public Block clickAt() {
        return MekanismBlocks.INDUCTION_CASING.get();
    }

    @Override
    public BuildDimensions dimensions(MekTerminalData data) {
        var config = InductionMatrixConfig.resolve(data);
        return new BuildDimensions(config.width.get(), config.height.get(), config.depth.get());
    }

    @Override
    public PlacementCandidate candidateForPart(
        MekTerminalData data,
        Part part,
        RelativeBuildPos pos,
        InventorySnapshot inventory
    ) {
        return switch (part) {
            case CORNER, EDGE -> PlacementCandidate
                .simple(MekanismBlocks.INDUCTION_CASING);
            case FACE -> pos.y() == 1 ?
                PlacementCandidate.anyOf(
                    inventory,
                    MekanismBlocks.INDUCTION_PORT,
                    MekanismBlocks.STRUCTURAL_GLASS
                ) :
                PlacementCandidate.simple(MekanismBlocks.STRUCTURAL_GLASS);
            case INNER -> PlacementCandidate.anyOf(
                inventory,
                MekanismBlocks.ULTIMATE_INDUCTION_CELL,
                MekanismBlocks.ULTIMATE_INDUCTION_PROVIDER,
                MekanismBlocks.ELITE_INDUCTION_CELL,
                MekanismBlocks.ELITE_INDUCTION_PROVIDER,
                MekanismBlocks.ADVANCED_INDUCTION_CELL,
                MekanismBlocks.ADVANCED_INDUCTION_PROVIDER,
                MekanismBlocks.BASIC_INDUCTION_CELL,
                MekanismBlocks.BASIC_INDUCTION_PROVIDER
            );
        };
    }
}
