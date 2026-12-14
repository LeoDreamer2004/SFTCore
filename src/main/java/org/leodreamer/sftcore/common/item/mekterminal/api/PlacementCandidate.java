package org.leodreamer.sftcore.common.item.mekterminal.api;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record PlacementCandidate(BlockState state, Item item, boolean consumeItem) {

    private static final PlacementCandidate AIR = simple(Blocks.AIR);

    public static PlacementCandidate air() {
        return AIR;
    }

    public static PlacementCandidate simple(Holder<? extends Block> block) {
        return simple(block.value());
    }

    public static PlacementCandidate simple(Block block) {
        return simple(block.defaultBlockState());
    }

    public static PlacementCandidate simple(BlockState state) {
        return new PlacementCandidate(state, state.getBlock().asItem(), true);
    }

    @SafeVarargs
    public static PlacementCandidate anyOf(InventorySnapshot snapshot, Holder<? extends Block>... candidates) {
        for (var candidate : candidates) {
            var block = candidate.value();
            if (block != Blocks.AIR && snapshot.tryTake(block.asItem())) {
                return simple(block);
            }
        }
        return air();
    }

    public boolean isAir() {
        return state.isAir();
    }

    public Placement toPlacement(BlockPos pos) {
        if (isAir()) {
            throw new IllegalStateException("Air candidate cannot be converted to placement");
        }
        return new Placement(pos, state, item, consumeItem);
    }
}
