package org.leodreamer.sftcore.common.block;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.SFTBlockEntities;
import org.leodreamer.sftcore.common.data.lang.TooltipEntry.Accent;
import org.leodreamer.sftcore.common.optics.OpticalNetwork;

import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.placement.PoleHelper;
import net.createmod.catnip.placement.PlacementHelpers;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.SAND;
import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.SKY;

@DataGenScanned
public final class OpticalFiberBlock extends RotatedPillarBlock implements EntityBlock {

    @Accent(SKY)
    @RegisterLanguage("IR range: %s m, doubles per band")
    public static final String RANGE_HINT = "sftcore.optics.fiber.range";
    @Accent(SAND)
    @RegisterLanguage("Right-click with wrench for glass, wire cutter for gauge")
    public static final String WINDOW_HINT = "sftcore.optics.window.hint";

    public static final MapCodec<OpticalFiberBlock> CODEC = simpleCodec(OpticalFiberBlock::new);
    public static final BooleanProperty SLIM = BooleanProperty.create("slim");
    public static final BooleanProperty WINDOWED = BooleanProperty.create("windowed");
    public static final BooleanProperty CONNECT_NEG = BooleanProperty.create("connect_neg");
    public static final BooleanProperty CONNECT_POS = BooleanProperty.create("connect_pos");
    private static final VoxelShape X = box(0, 5, 5, 16, 11, 11);
    private static final VoxelShape Y = box(5, 0, 5, 11, 16, 11);
    private static final VoxelShape Z = box(5, 5, 0, 11, 11, 16);
    private static final int PLACEMENT_HELPER = PlacementHelpers.register(new FiberPlacement());

    public OpticalFiberBlock(Properties properties) {
        super(properties);
        registerDefaultState(
            defaultBlockState().setValue(WINDOWED, true).setValue(SLIM, true)
                .setValue(CONNECT_NEG, false).setValue(CONNECT_POS, false)
        );
    }

    @Override
    public MapCodec<OpticalFiberBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SLIM, WINDOWED, CONNECT_NEG, CONNECT_POS);
    }

    @Override
    public OpticalFiberBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OpticalFiberBlockEntity(SFTBlockEntities.OPTICAL_FIBER_PIPE.get(), pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (!state.getValue(SLIM)) {
            return super.getShape(state, level, pos, context);
        }
        return switch (state.getValue(AXIS)) {
            case X -> X;
            case Y -> Y;
            case Z -> Z;
        };
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        var state = super.getStateForPlacement(context);
        return state == null ? null : connections(state, context.getLevel(), context.getClickedPos());
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbor, Direction side) {
        return side.getAxis() == state.getValue(AXIS) && joins(state, neighbor);
    }

    private BlockState connections(BlockState state, BlockGetter level, BlockPos pos) {
        var axis = state.getValue(AXIS);
        return state.setValue(CONNECT_NEG, joins(state, level.getBlockState(pos.relative(axis, -1))))
            .setValue(CONNECT_POS, joins(state, level.getBlockState(pos.relative(axis, 1))));
    }

    private boolean joins(BlockState state, BlockState neighbor) {
        return neighbor.is(this) && state.getValue(WINDOWED).equals(neighbor.getValue(WINDOWED)) &&
            state.getValue(SLIM).equals(neighbor.getValue(SLIM)) &&
            neighbor.getValue(AXIS) == state.getValue(AXIS);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        if (!old.is(this) || level.isClientSide) {
            return;
        }
        if (old.getValue(AXIS) != state.getValue(AXIS)) {
            OpticalNetwork.changed(level, pos, old.getValue(AXIS));
            OpticalNetwork.changed(level, pos, state.getValue(AXIS));
        } else if (
            !old.getValue(WINDOWED).equals(state.getValue(WINDOWED)) &&
                level.getBlockEntity(pos) instanceof OpticalFiberBlockEntity fiber
        ) {
            fiber.syncLight(state);
        }
    }

    @Override
    protected BlockState updateShape(
        BlockState state, Direction side, BlockState neighbor, LevelAccessor level,
        BlockPos pos, BlockPos neighborPos
    ) {
        if (side.getAxis() != state.getValue(AXIS)) {
            return state;
        }
        var end = side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? CONNECT_POS : CONNECT_NEG;
        return state.setValue(end, joins(state, neighbor));
    }

    // GT tests in-world rotation before forwarding a wrench click to the block. Reserve it for the window.
    @Override
    public BlockState rotate(BlockState state, LevelAccessor level, BlockPos pos, Rotation rotation) {
        return state;
    }

    @Override
    protected ItemInteractionResult useItemOn(
        ItemStack stack, BlockState state, Level level, BlockPos pos,
        Player player, InteractionHand hand, BlockHitResult hit
    ) {
        var helper = PlacementHelpers.get(PLACEMENT_HELPER);
        if (!player.isShiftKeyDown() && player.mayBuild() && helper.matchesItem(stack)) {
            return helper.getOffset(player, level, state, pos, hit)
                .placeInWorld(level, (BlockItem) stack.getItem(), player, hand, hit);
        }
        var tool = ToolHelper.is(stack, GTToolType.WIRE_CUTTER) ? GTToolType.WIRE_CUTTER : GTToolType.WRENCH;
        if (!player.mayBuild() || !ToolHelper.is(stack, tool) || !ToolHelper.canUse(stack)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            var setting = tool == GTToolType.WIRE_CUTTER ? SLIM : WINDOWED;
            level.setBlockAndUpdate(pos, connections(state.cycle(setting), level, pos));
            ToolHelper.playToolSound(tool, serverPlayer);
            if (!player.isCreative()) {
                ToolHelper.damageItem(stack, serverPlayer, 1);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private static final class FiberPlacement extends PoleHelper<Direction.Axis> {

        private FiberPlacement() {
            super(state -> state.getBlock() instanceof OpticalFiberBlock, state -> state.getValue(AXIS), AXIS);
        }

        @Override
        public Predicate<ItemStack> getItemPredicate() {
            return stack -> stack.getItem() instanceof BlockItem item && item.getBlock() instanceof OpticalFiberBlock;
        }
    }
}
