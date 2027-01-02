package org.leodreamer.sftcore.common.block;

import org.leodreamer.sftcore.api.machine.modular.ModularLink;
import org.leodreamer.sftcore.common.machine.multiblock.space.CelestialGateMachine;

import com.gregtechceu.gtceu.api.multiblock.pattern.IStructureChangeIgnored;
import com.gregtechceu.gtceu.api.multiblock.util.PatternOrientation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.function.Supplier;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** The structure can align panels to its local axes after formation. */
public abstract class SpacePanelBlock extends Block implements IStructureChangeIgnored {

    protected SpacePanelBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(facing(), Direction.NORTH));
    }

    protected DirectionProperty facing() {
        return FACING;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(facing());
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var direction = facing() == FACING ? context.getNearestLookingDirection() : context.getHorizontalDirection();
        return defaultBlockState().setValue(facing(), direction.getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(facing(), rotation.rotate(state.getValue(facing())));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(facing(), mirror.mirror(state.getValue(facing())));
    }

    public static class Display extends SpacePanelBlock {

        private final Supplier<? extends Block> casing;

        public Display(Properties properties, Supplier<? extends Block> casing) {
            super(properties);
            this.casing = casing;
        }

        @Override
        public BlockState getAppearance(
            BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side,
            @Nullable BlockState queryState, @Nullable BlockPos queryPos
        ) {
            return side == state.getValue(FACING) ? state : casing.get().defaultBlockState();
        }
    }

    public static final class FlightDisplay extends Display {

        public static final BooleanProperty BACK = BooleanProperty.create("back");

        public FlightDisplay(Properties properties, Supplier<? extends Block> casing) {
            super(properties, casing);
            registerDefaultState(defaultBlockState().setValue(BACK, false));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(BACK);
        }

        @Override
        protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit
        ) {
            if (!state.getValue(BACK) || hit.getDirection() != state.getValue(FACING)) {
                return InteractionResult.PASS;
            }
            if (player instanceof ServerPlayer serverPlayer) {
                CelestialGateMachine.returnFromDisplay(serverPlayer, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
    }

    public static final class Port extends Display implements ModularLink.DockingFrame {

        private final int inset;

        public Port(Properties properties, Supplier<? extends Block> casing, int inset) {
            super(properties, casing);
            this.inset = inset;
        }

        @Override
        public BlockPos dockingCenter(BlockPos marker, Direction side, PatternOrientation orientation) {
            // Side markers are on the top rim, floor and ceiling markers on the front rim.
            var rim = side.getAxis() == orientation.upwards().getAxis() ? orientation.front() : orientation.upwards();
            return marker.relative(rim.getOpposite(), inset);
        }
    }

    public static final class Collector extends SpacePanelBlock {

        private static final VoxelShape X = box(7, 0, 0, 9, 16, 16);
        private static final VoxelShape Y = box(0, 7, 0, 16, 9, 16);
        private static final VoxelShape Z = box(0, 0, 7, 16, 16, 9);

        public Collector(Properties properties) {
            super(properties.noOcclusion());
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return switch (state.getValue(FACING).getAxis()) {
                case X -> X;
                case Y -> Y;
                case Z -> Z;
            };
        }
    }

    public static final class Heliostat extends SpacePanelBlock {

        private static final Map<Direction, VoxelShape> SHAPES = Map.of(
            Direction.NORTH, shape(Direction.NORTH), Direction.EAST, shape(Direction.EAST),
            Direction.SOUTH, shape(Direction.SOUTH), Direction.WEST, shape(Direction.WEST)
        );

        public Heliostat(Properties properties) {
            super(properties.noOcclusion());
        }

        @Override
        protected DirectionProperty facing() {
            return HORIZONTAL_FACING;
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SHAPES.get(state.getValue(HORIZONTAL_FACING));
        }

        private static VoxelShape shape(Direction facing) {
            // Approximate the 22.5-degree mirror with eight strips above its central support.
            var shape = box(5, 0, 5, 11, 8, 11);
            double slope = Math.tan(Math.toRadians(22.5));
            for (int start = 0; start < 16; start += 2) {
                double y = 8 + (7 - start) * slope;
                int offset = facing.getAxisDirection() == Direction.AxisDirection.NEGATIVE ? start : 14 - start;
                var strip = facing.getAxis() == Direction.Axis.X ?
                    box(offset, y - 1.5, 0, offset + 2, y + 1.5, 16) :
                    box(0, y - 1.5, offset, 16, y + 1.5, offset + 2);
                shape = Shapes.or(shape, strip);
            }
            return shape;
        }
    }
}
