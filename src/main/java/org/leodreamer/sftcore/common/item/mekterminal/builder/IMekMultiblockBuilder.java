package org.leodreamer.sftcore.common.item.mekterminal.builder;

import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildPlan;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.ParametersAreNonnullByDefault;

/** Defines the same relative layout for a terminal preview and a server-side build. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IMekMultiblockBuilder {

    ResourceLocation id();

    Block clickAt();

    /** Position of the clicked block relative to the structure's minimum corner. */
    default BlockPos anchor(BlockState start) {
        return BlockPos.ZERO;
    }

    void plan(BuildPlan plan, MekTerminalData data);
}
