package org.leodreamer.sftcore.common.item.mekterminal.builder.impl;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildDimensions;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildPlan;
import org.leodreamer.sftcore.common.item.mekterminal.builder.IMekMultiblockBuilder;
import org.leodreamer.sftcore.common.item.mekterminal.config.impl.ThermalBoilerConfig;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import mekanism.common.registries.MekanismBlocks;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class ThermalBoilerBuilder implements IMekMultiblockBuilder {

    @Override
    public ResourceLocation id() {
        return SFTCore.id("thermal_boiler");
    }

    @Override
    public Block clickAt() {
        return MekanismBlocks.BOILER_CASING.get();
    }

    @Override
    public void plan(BuildPlan plan, MekTerminalData data) {
        var config = ThermalBoilerConfig.resolve(data);
        var size = new BuildDimensions(config.width.get(), config.height.get(), config.depth.get());
        int disperserY = config.getDisperserY();
        size.forEach((pos, part) -> {
            if (pos.getY() == disperserY) {
                plan.place(
                    pos, part == BuildDimensions.Part.INNER ?
                        MekanismBlocks.PRESSURE_DISPERSER : MekanismBlocks.BOILER_CASING
                );
                return;
            }
            switch (part) {
                case CORNER, EDGE -> plan.place(pos, MekanismBlocks.BOILER_CASING);
                case FACE -> plan.wall(pos, MekanismBlocks.BOILER_VALVE, MekanismBlocks.STRUCTURAL_GLASS);
                case INNER -> {
                    if (pos.getY() < disperserY) {
                        plan.place(pos, MekanismBlocks.SUPERHEATING_ELEMENT);
                    }
                }
            }
        });
    }
}
