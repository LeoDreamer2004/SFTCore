package org.leodreamer.sftcore.api.machine.pattern;

import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.Predicates;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;
import com.gregtechceu.gtceu.api.multiblock.util.PatternOrientation;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;

import net.minecraft.core.Direction;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.Block;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;

public final class RelativeBlockInfo extends BlockInfo {

    private final RelativeDirection direction;

    private RelativeBlockInfo(Block block, RelativeDirection direction) {
        super(
            orientation(block, direction.getRelativeFacing(Direction.NORTH, Direction.UP))
                .apply(block.defaultBlockState())
        );
        this.direction = direction;
    }

    // Show the intended orientation without restricting hand-built machines to a world axis.
    public static MultiPredicate orientedBlock(Block block, RelativeDirection direction) {
        return Predicates.builder("OrientedBlock")
            .predicate(context -> context.state().is(block))
            .candidates(new RelativeBlockInfo(block, direction))
            .toMultiPredicate();
    }

    public BlockItemStateProperties orientation(PatternOrientation orientation) {
        return orientation(getBlockState().getBlock(), orientation.absolute(direction));
    }

    private static BlockItemStateProperties orientation(Block block, Direction facing) {
        if (block.defaultBlockState().hasProperty(AXIS)) {
            return BlockItemStateProperties.EMPTY.with(AXIS, facing.getAxis());
        }
        return BlockItemStateProperties.EMPTY.with(FACING, facing);
    }
}
