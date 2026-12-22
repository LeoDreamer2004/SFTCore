package org.leodreamer.sftcore.common.item.mekterminal.api;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class BuildExecutor {

    private BuildExecutor() {}

    public static int execute(BuildContext ctx, BuildPlan plan) {
        int success = 0;
        for (var entry : plan.blocks().long2ReferenceEntrySet()) {
            if (placeOne(ctx, BlockPos.of(entry.getLongKey()), entry.getValue())) {
                success++;
            }
        }
        return success;
    }

    private static boolean placeOne(BuildContext ctx, BlockPos pos, BlockState state) {
        if (!ctx.level().isEmptyBlock(pos)) {
            return false;
        }
        if (ctx.player().getAbilities().instabuild) {
            return ctx.level().setBlock(pos, state, Block.UPDATE_ALL);
        }
        var inventory = ctx.player().getInventory();
        var item = state.getBlock().asItem();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            var stack = inventory.getItem(i);
            if (stack.isEmpty() || !stack.is(item)) {
                continue;
            }
            var taken = inventory.removeItem(i, 1);
            inventory.setChanged();
            if (ctx.level().setBlock(pos, state, Block.UPDATE_ALL)) {
                return true;
            }
            inventory.placeItemBackInInventory(taken);
            return false;
        }
        return false;
    }
}
