package org.leodreamer.sftcore.common.item.mekterminal.builder.impl;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildDimensions;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildPlan;
import org.leodreamer.sftcore.common.item.mekterminal.builder.IMekMultiblockBuilder;
import org.leodreamer.sftcore.common.item.mekterminal.config.impl.IndustrialTurbineConfig;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import mekanism.common.registries.MekanismBlocks;
import mekanism.generators.common.registries.GeneratorsBlocks;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class IndustrialTurbineBuilder implements IMekMultiblockBuilder {

    @Override
    public ResourceLocation id() {
        return SFTCore.id("industrial_turbine");
    }

    @Override
    public Block clickAt() {
        return GeneratorsBlocks.TURBINE_CASING.get();
    }

    @Override
    public void plan(BuildPlan plan, MekTerminalData data) {
        var config = IndustrialTurbineConfig.resolve(data);
        int width = config.getWidth();
        int height = config.height.get();
        int center = width / 2;
        int complexY = config.getComplexY();
        int coilY = config.getFirstUpperY();
        int rotors = config.rotors.get();
        new BuildDimensions(width, height, width).forEach((pos, part) -> {
            int y = pos.getY();
            switch (part) {
                case CORNER, EDGE -> plan.place(pos, GeneratorsBlocks.TURBINE_CASING);
                case FACE -> {
                    if (y == 0 || y == complexY) {
                        plan.place(pos, GeneratorsBlocks.TURBINE_CASING);
                    } else if (y > complexY && y < height - 1) {
                        plan.place(pos, GeneratorsBlocks.TURBINE_VENT);
                    } else {
                        plan.wall(pos, GeneratorsBlocks.TURBINE_VALVE, MekanismBlocks.STRUCTURAL_GLASS);
                    }
                }
                case INNER -> {
                    boolean shaft = pos.getX() == center && pos.getZ() == center;
                    if (y > complexY) {
                        boolean coil = y == coilY && isCoilPosition(rotors, pos, center);
                        plan.place(
                            pos, coil ? GeneratorsBlocks.ELECTROMAGNETIC_COIL :
                                GeneratorsBlocks.SATURATING_CONDENSER
                        );
                    } else if (y == complexY) {
                        plan.place(
                            pos, shaft ? GeneratorsBlocks.ROTATIONAL_COMPLEX : MekanismBlocks.PRESSURE_DISPERSER
                        );
                    } else if (shaft) {
                        plan.place(pos, GeneratorsBlocks.TURBINE_ROTOR);
                    }
                }
            }
        });
    }

    /**
     * Coil layout on the first upper layer:
     *
     * <pre>
     * R <= 6       7 <= R <= 10        R > 10
     * . . .            . C .           C C C
     * C C C            C C C           C C C
     * . . .            . C .           C C C
     * </pre>
     */
    private static boolean isCoilPosition(int rotorCount, BlockPos pos, int center) {
        int dx = Math.abs(pos.getX() - center);
        int dz = Math.abs(pos.getZ() - center);

        if (rotorCount <= 6) {
            return dz == 0 && dx <= 1;
        }
        if (rotorCount <= 10) {
            return dx + dz <= 1;
        }
        return dx <= 1 && dz <= 1;
    }
}
