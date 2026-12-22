package org.leodreamer.sftcore.common.item.mekterminal.api;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import it.unimi.dsi.fastutil.longs.Long2ReferenceLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

/** Builders only see relative coordinates. The plan reserves materials without touching the player's inventory. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class BuildPlan {

    private final BlockGetter level;
    private final BlockPos origin;
    private final InventorySnapshot inventory;
    private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
    private final Long2ReferenceMap<BlockState> blocks = new Long2ReferenceLinkedOpenHashMap<>();

    private BuildPlan(BlockGetter level, BlockPos origin, InventorySnapshot inventory) {
        this.level = level;
        this.origin = origin;
        this.inventory = inventory;
    }

    public static BuildPlan preview() {
        return new BuildPlan(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, InventorySnapshot.UNLIMITED);
    }

    public static BuildPlan forPlayer(BuildContext ctx) {
        return new BuildPlan(ctx.level(), ctx.origin(), InventorySnapshot.of(ctx.player()));
    }

    public Long2ReferenceMap<BlockState> blocks() {
        return blocks;
    }

    public boolean unlimited() {
        return inventory.unlimited();
    }

    public int remaining(Block block) {
        return inventory.count(block.asItem());
    }

    public BlockState existing(BlockPos pos) {
        return level.getBlockState(worldPos(pos));
    }

    private BlockPos worldPos(BlockPos pos) {
        return cursor.setWithOffset(origin, pos);
    }

    public void place(BlockPos pos, Holder<? extends Block> block) {
        var target = worldPos(pos);
        if (level.getBlockState(target).isAir()) {
            reserve(target.asLong(), block.value());
        }
    }

    /** Terminals prefer ports on the first wall row and fill remaining faces with glass. */
    public void wall(BlockPos pos, Holder<? extends Block> port, Holder<? extends Block> glass) {
        var target = worldPos(pos);
        if (level.getBlockState(target).isAir()) {
            long key = target.asLong();
            if (pos.getY() != 1 || !reserve(key, port.value())) {
                reserve(key, glass.value());
            }
        }
    }

    public void choose(BlockPos pos, List<Holder<? extends Block>> choices) {
        var target = worldPos(pos);
        if (!level.getBlockState(target).isAir()) {
            return;
        }
        long key = target.asLong();
        for (var choice : choices) {
            if (reserve(key, choice.value())) {
                return;
            }
        }
    }

    private boolean reserve(long pos, Block block) {
        if (!inventory.tryTake(block.asItem())) {
            return false;
        }
        blocks.put(pos, block.defaultBlockState());
        return true;
    }
}
