package org.leodreamer.sftcore.common.item.mekterminal.builder.impl;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildDimensions;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildPlan;
import org.leodreamer.sftcore.common.item.mekterminal.builder.IMekMultiblockBuilder;
import org.leodreamer.sftcore.common.item.mekterminal.config.impl.InductionMatrixConfig;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import mekanism.common.registries.MekanismBlocks;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class InductionMatrixBuilder implements IMekMultiblockBuilder {

    private static final List<Holder<? extends Block>> COMPONENTS = List.of(
        MekanismBlocks.ULTIMATE_INDUCTION_CELL, MekanismBlocks.ULTIMATE_INDUCTION_PROVIDER,
        MekanismBlocks.ELITE_INDUCTION_CELL, MekanismBlocks.ELITE_INDUCTION_PROVIDER,
        MekanismBlocks.ADVANCED_INDUCTION_CELL, MekanismBlocks.ADVANCED_INDUCTION_PROVIDER,
        MekanismBlocks.BASIC_INDUCTION_CELL, MekanismBlocks.BASIC_INDUCTION_PROVIDER
    );

    @Override
    public ResourceLocation id() {
        return SFTCore.id("induction_matrix");
    }

    @Override
    public Block clickAt() {
        return MekanismBlocks.INDUCTION_CASING.get();
    }

    @Override
    public void plan(BuildPlan plan, MekTerminalData data) {
        var config = InductionMatrixConfig.resolve(data);
        var size = new BuildDimensions(config.width.get(), config.height.get(), config.depth.get());
        boolean roomForBoth = size.width() > 3 || size.height() > 3 || size.depth() > 3;
        size.forEach((pos, part) -> {
            switch (part) {
                case CORNER, EDGE -> plan.place(pos, MekanismBlocks.INDUCTION_CASING);
                case FACE -> plan.wall(pos, MekanismBlocks.INDUCTION_PORT, MekanismBlocks.STRUCTURAL_GLASS);
                case INNER -> {
                    // Unlimited materials would otherwise fill every slot with cells, leaving zero throughput.
                    if (plan.unlimited() && roomForBoth && pos.getX() == 1 && pos.getY() == 1 && pos.getZ() == 1) {
                        plan.place(pos, MekanismBlocks.ULTIMATE_INDUCTION_PROVIDER);
                    } else {
                        plan.choose(pos, COMPONENTS);
                    }
                }
            }
        });
    }
}
