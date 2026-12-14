package org.leodreamer.sftcore.common.item.mekterminal.builder.impl;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildDimensions;
import org.leodreamer.sftcore.common.item.mekterminal.api.InventorySnapshot;
import org.leodreamer.sftcore.common.item.mekterminal.api.PlacementCandidate;
import org.leodreamer.sftcore.common.item.mekterminal.api.RelativeBuildPos;
import org.leodreamer.sftcore.common.item.mekterminal.builder.ICubeShapedBuilder;
import org.leodreamer.sftcore.common.item.mekterminal.builder.ISimpleRelativePosition;
import org.leodreamer.sftcore.common.item.mekterminal.config.impl.ThermalBoilerConfig;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import mekanism.common.registries.MekanismBlocks;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class ThermalBoilerBuilder
    implements ISimpleRelativePosition, ICubeShapedBuilder {

    @Override
    public ResourceLocation id() {
        return SFTCore.id("thermal_boiler");
    }

    @Override
    public Block clickAt() {
        return MekanismBlocks.BOILER_CASING.get();
    }

    @Override
    public BuildDimensions dimensions(MekTerminalData data) {
        var config = ThermalBoilerConfig.resolve(data);

        return new BuildDimensions(
            config.width.get(),
            config.height.get(),
            config.depth.get()
        );
    }

    @Override
    public PlacementCandidate candidateForPart(
        MekTerminalData data,
        Part part,
        RelativeBuildPos pos,
        InventorySnapshot inventory
    ) {
        var config = ThermalBoilerConfig.resolve(data);
        int disperserY = config.getDisperserY();

        if (pos.y() == disperserY) {
            return PlacementCandidate.simple(
                part == Part.INNER ?
                    MekanismBlocks.PRESSURE_DISPERSER : MekanismBlocks.BOILER_CASING
            );
        }

        return switch (part) {
            case CORNER, EDGE -> PlacementCandidate.simple(MekanismBlocks.BOILER_CASING);
            case FACE -> pos.y() == 1 ?
                PlacementCandidate.anyOf(
                    inventory,
                    MekanismBlocks.BOILER_VALVE,
                    MekanismBlocks.STRUCTURAL_GLASS
                ) :
                PlacementCandidate.simple(MekanismBlocks.STRUCTURAL_GLASS);
            case INNER -> pos.y() > disperserY ? PlacementCandidate.air() :
                PlacementCandidate.simple(MekanismBlocks.SUPERHEATING_ELEMENT);
        };
    }
}
