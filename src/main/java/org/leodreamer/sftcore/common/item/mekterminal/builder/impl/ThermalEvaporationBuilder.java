package org.leodreamer.sftcore.common.item.mekterminal.builder.impl;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.api.*;
import org.leodreamer.sftcore.common.item.mekterminal.builder.ICubeShapedBuilder;
import org.leodreamer.sftcore.common.item.mekterminal.builder.ISidedControllerRelativePosition;
import org.leodreamer.sftcore.common.item.mekterminal.config.impl.ThermalEvaporationConfig;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import mekanism.common.registries.MekanismBlocks;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class ThermalEvaporationBuilder implements ISidedControllerRelativePosition, ICubeShapedBuilder {

    @Override
    public ResourceLocation id() {
        return SFTCore.id("thermal_evaporation");
    }

    @Override
    public Block controllerBlock() {
        return MekanismBlocks.THERMAL_EVAPORATION_CONTROLLER.get();
    }

    @Override
    public BuildDimensions dimensions(MekTerminalData data) {
        var config = ThermalEvaporationConfig.resolve(data);

        return new BuildDimensions(
            ThermalEvaporationConfig.WIDTH,
            config.height.get(),
            ThermalEvaporationConfig.DEPTH
        );
    }

    @Override
    public int controllerY(MekTerminalData data, BuildDimensions dimensions) {
        return 1;
    }

    @Override
    public int controllerSideOffset(MekTerminalData data, BuildDimensions dimensions) {
        return 1; // 1 or 2 are both OK. Use 1 for default
    }

    @Override
    public PlacementCandidate candidateForPart(
        MekTerminalData data,
        Part part,
        RelativeBuildPos pos,
        InventorySnapshot inventory
    ) {
        if (pos.y() == dimensions(data).height() - 1) {
            return switch (part) {
                case CORNER -> PlacementCandidate
                    .simple(MekanismBlocks.THERMAL_EVAPORATION_BLOCK);
                case EDGE -> PlacementCandidate
                    .simple(MekanismBlocks.STRUCTURAL_GLASS);
                case FACE, INNER -> PlacementCandidate.air();
            };
        }

        return switch (part) {
            case CORNER, EDGE -> PlacementCandidate
                .simple(MekanismBlocks.THERMAL_EVAPORATION_BLOCK);
            case FACE -> pos.y() == 1 ?
                PlacementCandidate.anyOf(
                    inventory,
                    MekanismBlocks.THERMAL_EVAPORATION_VALVE,
                    MekanismBlocks.STRUCTURAL_GLASS
                ) :
                PlacementCandidate.simple(MekanismBlocks.STRUCTURAL_GLASS);
            case INNER -> PlacementCandidate.air();
        };
    }
}
