package org.leodreamer.sftcore.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.Nullable;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN;

/** A bank of paired panels opens together, interlocked with the opposite bank across the vestibule. */
public final class AirlockBlock extends SpacePanelBlock {

    private static final int DOOR_SPACING = 3;
    private static final int DOOR_WIDTH = 3;
    private static final int OPEN_TICKS = 60;
    private static final VoxelShape RAILS_X = Shapes.or(box(0, 0, 0, 2, 16, 16), box(14, 0, 0, 16, 16, 16));
    private static final VoxelShape RAILS_Y = Shapes.or(box(0, 0, 0, 16, 2, 16), box(0, 14, 0, 16, 16, 16));
    private static final VoxelShape RAILS_Z = Shapes.or(box(0, 0, 0, 16, 16, 2), box(0, 0, 14, 16, 16, 16));

    public AirlockBlock(Properties properties) {
        super(properties.noOcclusion());
        registerDefaultState(defaultBlockState().setValue(OPEN, false).setValue(AXIS, Direction.Axis.X));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OPEN, AXIS);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return RotatedPillarBlock.rotatePillar(super.rotate(state, rotation), rotation);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var face = context.getClickedFace();
        var base = context.getLevel().getBlockState(context.getClickedPos().relative(face.getOpposite()));
        if (isOtherHalf(base) && base.getValue(FACING).getAxis() != face.getAxis()) {
            return defaultBlockState().setValue(FACING, base.getValue(FACING));
        }
        // A manually placed doorway is upright; the habitat can later align it to any of its local axes.
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (!state.getValue(OPEN)) {
            return Shapes.block();
        }
        return switch (state.getValue(AXIS)) {
            case X -> RAILS_X;
            case Y -> RAILS_Y;
            case Z -> RAILS_Z;
        };
    }

    @Override
    protected VoxelShape getCollisionShape(
        BlockState state, BlockGetter level, BlockPos pos, CollisionContext context
    ) {
        return state.getValue(OPEN) ? Shapes.empty() : Shapes.block();
    }

    @Override
    protected InteractionResult useWithoutItem(
        BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit
    ) {
        var joint = findJoint(level, pos, state.getValue(FACING));
        if (joint == null && !state.getValue(OPEN)) {
            // Allow the second half to be placed directly against the first.
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server && !toggle(server, pos, state, joint, player)) {
            level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.5F, 1.5F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(OPEN) && !toggle(level, pos, state, findJoint(level, pos, state.getValue(FACING)), null)) {
            level.scheduleTick(pos, this, 10);
        }
    }

    private static boolean toggle(
        ServerLevel level, BlockPos pos, BlockState state, @Nullable Direction joint, @Nullable Player player
    ) {
        boolean open = !state.getValue(OPEN);
        var facing = state.getValue(FACING);
        // The bank runs perpendicular to the passage and the panel seam, even on a rolled station.
        var side = joint == null ?
            Direction.fromAxisAndDirection(state.getValue(AXIS), Direction.AxisDirection.POSITIVE) :
            facing.getClockWise(joint.getAxis());
        var start = joint == null ? pos : edge(level, pos, joint, side.getOpposite(), state);
        var end = joint == null ? pos : edge(level, pos, joint, side, state).relative(joint);
        if (open) {
            for (var panel : BlockPos.betweenClosed(start, end)) {
                if (isInterlocked(level, panel, facing)) {
                    return false;
                }
            }
        } else if (!level.isUnobstructed(null, Shapes.create(AABB.encapsulatingFullBlocks(start, end)))) {
            return false;
        }

        for (var panel : BlockPos.betweenClosed(start, end)) {
            setHalf(level, panel.immutable(), level.getBlockState(panel), side.getAxis(), open);
        }
        var sound = open ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE;
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1, 1);
        level.gameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
        return true;
    }

    private static BlockPos edge(Level level, BlockPos pos, Direction joint, Direction side, BlockState state) {
        var opposite = level.getBlockState(pos.relative(joint));
        for (int i = 1; i < DOOR_WIDTH; i++) {
            var next = pos.relative(side);
            if (
                !level.isLoaded(next) || !level.isLoaded(next.relative(joint)) ||
                    !matches(level.getBlockState(next), state) ||
                    !matches(level.getBlockState(next.relative(joint)), opposite)
            ) {
                break;
            }
            pos = next;
        }
        return pos;
    }

    private static boolean matches(BlockState panel, BlockState expected) {
        return panel.is(expected.getBlock()) && panel.getValue(FACING) == expected.getValue(FACING);
    }

    private static void setHalf(ServerLevel level, BlockPos pos, BlockState state, Direction.Axis axis, boolean open) {
        if (state.getValue(OPEN) == open) {
            return;
        }
        level.setBlockAndUpdate(pos, state.setValue(AXIS, axis).setValue(OPEN, open));
        if (open) {
            // Either half can still close if its partner is broken or unloaded.
            level.scheduleTick(pos, state.getBlock(), OPEN_TICKS);
        }
    }

    private boolean isOtherHalf(BlockState state) {
        return state.getBlock() instanceof AirlockBlock && !state.is(this);
    }

    @Nullable
    private Direction findJoint(Level level, BlockPos pos, Direction facing) {
        for (var direction : Direction.values()) {
            if (direction.getAxis() == facing.getAxis()) {
                continue;
            }
            var neighbor = pos.relative(direction);
            if (level.isLoaded(neighbor)) {
                var state = level.getBlockState(neighbor);
                if (isOtherHalf(state) && state.getValue(FACING) == facing) {
                    return direction;
                }
            }
        }
        return null;
    }

    private static boolean isInterlocked(ServerLevel level, BlockPos pos, Direction facing) {
        return isOpenOrUnloaded(level, pos.relative(facing, DOOR_SPACING)) ||
            isOpenOrUnloaded(level, pos.relative(facing, -DOOR_SPACING));
    }

    private static boolean isOpenOrUnloaded(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return true;
        }
        var state = level.getBlockState(pos);
        return state.getBlock() instanceof AirlockBlock && state.getValue(OPEN);
    }
}
