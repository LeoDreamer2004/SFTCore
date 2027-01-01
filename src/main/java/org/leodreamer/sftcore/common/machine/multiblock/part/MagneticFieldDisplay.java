package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.common.data.SFTBlocks;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.MagneticFields;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** Fixed entrance-wall display. The meter and renderer sample the same horizontal slice. */
public final class MagneticFieldDisplay {

    public static final int CELLS = 21;
    public static final int SIZE = 9;
    public static final int RADIUS = SIZE / 2;
    public static final float WIDTH = SIZE - 0.18f;
    public static final int CENTER_HEIGHT = RADIUS + 1;

    private MagneticFieldDisplay() {}

    public static void install(MagneticControlHatchMachine hatch, Direction facing) {
        hatch.setFrontFacing(facing);
        var level = hatch.getLevel();
        var center = hatch.getBlockPos().above(CENTER_HEIGHT);
        var right = facing.getCounterClockWise();
        var lower = center.relative(right, -RADIUS).below(RADIUS);
        var upper = center.relative(right, RADIUS).above(RADIUS);
        for (var pos : BlockPos.betweenClosed(lower, upper)) {
            var state = level.getBlockState(pos);
            if (state.is(SFTBlocks.FIELD_DISPLAY_BLOCK.get()) && state.getValue(HORIZONTAL_FACING) != facing) {
                level.setBlock(pos, state.setValue(HORIZONTAL_FACING, facing), Block.UPDATE_CLIENTS);
            }
        }
    }

    /** Map the screen onto a horizontal slice. Up points away from the viewer, right stays right. */
    public static BlockPos position(BlockPos origin, Direction facing, int column, int row) {
        return origin.relative(facing.getCounterClockWise(), column - CELLS / 2).relative(facing, row - CELLS / 2);
    }

    public record Cell(BlockPos hatch, Direction facing, int column, int row) {

        public BlockPos position(BlockPos origin) {
            return MagneticFieldDisplay.position(origin, facing, column, row);
        }
    }

    public static @Nullable Cell pick(Level level, BlockPos pos, Direction facing, Vec3 hit) {
        var hall = MagneticFields.controllerAt(level, pos);
        if (hall == null || hall.getFrontFacing() != facing.getOpposite()) {
            return null;
        }
        var hatch = hall.controlPos();
        if (pos.get(facing.getAxis()) != hatch.get(facing.getAxis())) {
            return null;
        }
        return locate(hatch, facing, hit);
    }

    public static @Nullable Cell locate(BlockPos hatch, Direction facing, Vec3 hit) {
        var center = hatch.above(CENTER_HEIGHT);
        var offset = hit.subtract(Vec3.atCenterOf(center));
        var right = facing.getCounterClockWise();
        double x = offset.x * right.getStepX() + offset.z * right.getStepZ();
        int column = (int) Math.floor((x / WIDTH + 0.5) * CELLS);
        int row = (int) Math.floor((0.5 - offset.y / WIDTH) * CELLS);
        if (column < 0 || column >= CELLS || row < 0 || row >= CELLS) {
            return null;
        }
        return new Cell(hatch, facing, column, row);
    }

    public static float sample(Level level, BlockPos pos, Direction facing, Vec3 hit) {
        var cell = pick(level, pos, facing, hit);
        if (cell == null) {
            return 0;
        }
        var field = MagneticFields.at(level, cell.hatch);
        return field == null ? 0 : field.strength(cell.position(field.center()));
    }
}
