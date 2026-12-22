package org.leodreamer.sftcore.common.item.mekterminal.builder.impl;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildPlan;
import org.leodreamer.sftcore.common.item.mekterminal.builder.IMekMultiblockBuilder;
import org.leodreamer.sftcore.common.item.mekterminal.config.impl.FissionReactorConfig;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import mekanism.generators.common.registries.GeneratorsBlocks;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class FissionReactorBuilder implements IMekMultiblockBuilder {

    @Override
    public ResourceLocation id() {
        return SFTCore.id("fission_reactor");
    }

    @Override
    public Block clickAt() {
        return GeneratorsBlocks.FISSION_REACTOR_CASING.get();
    }

    @Override
    public void plan(BuildPlan plan, MekTerminalData data) {
        var config = FissionReactorConfig.resolve(data);
        int maxX = config.width.get() - 1;
        int maxY = config.height.get() - 1;
        int maxZ = config.depth.get() - 1;
        var pos = new BlockPos.MutableBlockPos();
        shell(plan, pos, maxX, maxY, maxZ);
        // Alternate columns to leave a coolant gap between adjacent fuel assemblies.
        for (int x = 1; x < maxX; x++) {
            for (int z = (x & 1) == 0 ? 2 : 1; z < maxZ; z += 2) {
                fuelColumn(plan, pos.set(x, 1, z), maxY - 1);
            }
        }
    }

    private static void shell(BuildPlan plan, BlockPos.MutableBlockPos pos, int maxX, int maxY, int maxZ) {
        for (int x = 0; x <= maxX; x++) {
            for (int z = 0; z <= maxZ; z++) {
                var block = x == 0 || z == 0 || x == maxX || z == maxZ ?
                    GeneratorsBlocks.FISSION_REACTOR_CASING : GeneratorsBlocks.REACTOR_GLASS;
                plan.place(pos.set(x, 0, z), block);
                plan.place(pos.set(x, maxY, z), block);
            }
        }
        for (int y = 1; y < maxY; y++) {
            for (int x = 0; x <= maxX; x++) {
                if (x == 0 || x == maxX) {
                    plan.place(pos.set(x, y, 0), GeneratorsBlocks.FISSION_REACTOR_CASING);
                    plan.place(pos.set(x, y, maxZ), GeneratorsBlocks.FISSION_REACTOR_CASING);
                } else {
                    wall(plan, pos.set(x, y, 0));
                    wall(plan, pos.set(x, y, maxZ));
                }
            }
            for (int z = 1; z < maxZ; z++) {
                wall(plan, pos.set(0, y, z));
                wall(plan, pos.set(maxX, y, z));
            }
        }
    }

    private static void wall(BuildPlan plan, BlockPos pos) {
        plan.wall(pos, GeneratorsBlocks.FISSION_REACTOR_PORT, GeneratorsBlocks.REACTOR_GLASS);
    }

    private static void fuelColumn(BuildPlan plan, BlockPos.MutableBlockPos pos, int top) {
        var fuel = GeneratorsBlocks.FISSION_FUEL_ASSEMBLY;
        var rod = GeneratorsBlocks.CONTROL_ROD_ASSEMBLY;
        int available = plan.remaining(fuel.get());
        int missing = 0;
        int rodY = top;
        boolean hasRod = false;

        // Only missing assemblies cost fuel. Never cap a column below an existing assembly or control rod.
        for (int y = 1; y <= top; y++) {
            var state = plan.existing(pos.setY(y));
            if (state.isAir()) {
                if (y < rodY && ++missing > available) {
                    rodY = y;
                }
            } else if (state.is(rod.get()) && y <= rodY && !hasRod) {
                rodY = y;
                hasRod = true;
            } else if (y >= rodY || !state.is(fuel.get())) {
                return;
            }
        }

        if (rodY == 1 || (!hasRod && plan.remaining(rod.get()) == 0)) {
            return;
        }
        for (int y = 1; y < rodY; y++) {
            plan.place(pos.setY(y), fuel);
        }
        if (!hasRod) {
            plan.place(pos.setY(rodY), rod);
        }
    }
}
