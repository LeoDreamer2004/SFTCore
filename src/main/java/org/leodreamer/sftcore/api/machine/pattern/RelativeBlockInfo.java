package org.leodreamer.sftcore.api.machine.pattern;

import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.Predicates;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;
import com.gregtechceu.gtceu.api.multiblock.util.PatternOrientation;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;

import net.minecraft.core.Direction;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.VERTICAL_DIRECTION;

public final class RelativeBlockInfo extends BlockInfo {

    private final RelativeDirection direction;

    public RelativeBlockInfo(Block block, RelativeDirection direction) {
        this(block.defaultBlockState(), direction);
    }

    private RelativeBlockInfo(BlockState state, RelativeDirection direction) {
        super(orientation(state.getBlock(), direction.getRelativeFacing(Direction.NORTH, Direction.UP)).apply(state));
        this.direction = direction;
    }

    // Show the intended orientation without restricting hand-built machines to a world axis.
    public static MultiPredicate orientedBlock(Block block, RelativeDirection direction) {
        return orientedBlock(block.defaultBlockState(), direction);
    }

    public static MultiPredicate orientedBlock(BlockState state, RelativeDirection direction) {
        var half = state.getOptionalValue(DOUBLE_BLOCK_HALF).orElse(null);
        return Predicates.builder("OrientedBlock")
            .predicate(
                context -> context.state().is(state.getBlock()) &&
                    (half == null || context.state().getValue(DOUBLE_BLOCK_HALF) == half)
            )
            .candidates(new RelativeBlockInfo(state, direction))
            .toMultiPredicate();
    }

    public BlockItemStateProperties orientation(PatternOrientation orientation) {
        return orientation(getBlockState().getBlock(), orientation.absolute(direction));
    }

    private static BlockItemStateProperties orientation(Block block, Direction facing) {
        if (!block.defaultBlockState().hasProperty(FACING) && block.defaultBlockState().hasProperty(AXIS)) {
            return BlockItemStateProperties.EMPTY.with(AXIS, facing.getAxis());
        }
        if (block.defaultBlockState().hasProperty(VERTICAL_DIRECTION)) {
            return BlockItemStateProperties.EMPTY.with(VERTICAL_DIRECTION, facing);
        }
        return BlockItemStateProperties.EMPTY.with(FACING, facing);
    }
}
