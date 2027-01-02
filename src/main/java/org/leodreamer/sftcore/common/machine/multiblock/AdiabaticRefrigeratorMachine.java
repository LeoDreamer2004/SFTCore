package org.leodreamer.sftcore.common.machine.multiblock;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.block.ParamagneticSaltCoreBlock.Phase;
import org.leodreamer.sftcore.common.machine.multiblock.part.AdrStrokeSignalHatchMachine;
import org.leodreamer.sftcore.common.machine.trait.SFTRecipeLogic;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.MultiblockWorldSavedData;
import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static org.leodreamer.sftcore.common.block.ParamagneticSaltCoreBlock.PHASE;
import static org.leodreamer.sftcore.common.data.SFTBlocks.MAGNETIC_POLE_FACE;
import static org.leodreamer.sftcore.common.data.SFTBlocks.SUPERCONDUCTING_POLE_CASING;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class AdiabaticRefrigeratorMachine extends WorkableElectricMultiblockMachine {

    public static final int POLE_RADIUS = 2;
    public static final int CLOSED_DISTANCE = 3;
    public static final int OPEN_DISTANCE = 6;

    @RegisterLanguage("Waiting for both pole plates to close")
    private static final String CLOSE_POLES = "sftcore.magnetics.close_poles";
    @RegisterLanguage("Waiting for both pole plates to retract 3 blocks")
    private static final String OPEN_POLES = "sftcore.magnetics.open_poles";

    private @Nullable BlockPos column;
    private @Nullable Phase phase;
    private @Nullable PoleWatch poles;

    public AdiabaticRefrigeratorMachine(BlockEntityCreationInfo info) {
        super(info, new CoolingLogic());
    }

    @Override
    public void formStructure(String name) {
        super.formStructure(name);
        column = getBlockPos().relative(getFrontFacing(), -3).above();
        phase = null;
        updatePhase(requestedPhase(recipeLogic.getStatus()));
    }

    @Override
    public void onUnload() {
        stopWatching();
        super.onUnload();
    }

    @Override
    public void invalidateStructure(String name) {
        updatePhase(Phase.IDLE);
        column = null;
        super.invalidateStructure(name);
    }

    @Override
    public void onPartUnload() {
        updatePhase(Phase.IDLE);
        super.onPartUnload();
    }

    @Override
    public void recipeLogicStatusChanged(RecipeLogic.Status oldStatus, RecipeLogic.Status newStatus) {
        super.recipeLogicStatusChanged(oldStatus, newStatus);
        updatePhase(requestedPhase(newStatus));
    }

    private Phase requestedPhase(RecipeLogic.Status status) {
        // Hold the command during travel. Dropping CLOSE on entering WAITING reverses the drive immediately.
        boolean moving = status == RecipeLogic.Status.WAITING && recipeLogic.getLastRecipe() != null;
        return status == RecipeLogic.Status.WORKING || moving ? workingPhase() : Phase.IDLE;
    }

    private Phase workingPhase() {
        // GT saves duration and progress together with the consumed inputs, including during a stroke.
        int duration = recipeLogic.getMaxProgress();
        return duration > 0 && recipeLogic.getProgress() >= Math.ceilDiv(duration, 2) ?
            Phase.DEMAGNETIZING : Phase.MAGNETIZING;
    }

    private boolean aligned(Phase stroke) {
        if (column == null || !(getLevel() instanceof ServerLevel level)) {
            return false;
        }
        if (poles == null) {
            poles = new PoleWatch(this, level, column.above());
        }
        return poles.aligned(stroke);
    }

    private void stopWatching() {
        if (poles != null) {
            MultiblockWorldSavedData.getOrCreate(poles.level).removeMapping(poles);
            poles = null;
        }
    }

    private void updatePhase(Phase next) {
        if (next == Phase.IDLE) {
            stopWatching();
        }
        if (phase == next || column == null || isRemote()) {
            return;
        }
        phase = next;
        setChanged();
        var level = getLevel();
        if (level.isLoaded(column)) {
            for (int i = 0; i < 3; i++) {
                var pos = column.above(i);
                var state = level.getBlockState(pos);
                if (state.hasProperty(PHASE) && state.getValue(PHASE) != next) {
                    level.setBlock(pos, state.setValue(PHASE, next), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
            }
        }
        for (var part : getParts()) {
            if (part instanceof AdrStrokeSignalHatchMachine signal) {
                signal.indicate(next);
            }
        }
    }

    /** Index the two travel paths for GT's block change notifications, independently of the static chamber. */
    private static final class PoleWatch extends PatternState {

        private final ServerLevel level;
        private final ChunkPos[] chunks;
        private final Direction.Axis axis;
        private final int origin;
        private @Nullable Phase checked;
        private boolean valid;

        private PoleWatch(AdiabaticRefrigeratorMachine machine, ServerLevel level, BlockPos center) {
            setController(machine, machine.getBlockPos());
            this.level = level;
            var front = machine.getFrontFacing();
            var side = front.getClockWise();
            axis = side.getAxis();
            origin = center.get(axis);
            chunks = ChunkPos.rangeClosed(
                new ChunkPos(center.relative(side, -OPEN_DISTANCE).relative(front, -POLE_RADIUS)),
                new ChunkPos(center.relative(side, OPEN_DISTANCE).relative(front, POLE_RADIUS))
            ).toArray(ChunkPos[]::new);
            var rim = new BlockInfo(SUPERCONDUCTING_POLE_CASING.get());
            for (var away : List.of(side, side.getOpposite())) {
                var face = new BlockInfo(
                    MAGNETIC_POLE_FACE.getDefaultState().setValue(HORIZONTAL_FACING, away.getOpposite())
                );
                var min = center.relative(away, CLOSED_DISTANCE).relative(front, -POLE_RADIUS).below(POLE_RADIUS);
                var max = center.relative(away, OPEN_DISTANCE).relative(front, POLE_RADIUS).above(POLE_RADIUS);
                for (var pos : BlockPos.betweenClosed(min, max)) {
                    boolean edge = Math.abs(pos.getY() - center.getY()) == POLE_RADIUS ||
                        Math.abs(pos.get(front.getAxis()) - center.get(front.getAxis())) == POLE_RADIUS;
                    getCache().put(pos.asLong(), edge ? rim : face);
                }
            }
            MultiblockWorldSavedData.getOrCreate(level).addMapping(this);
        }

        @Override
        public void onBlockStateChanged(BlockPos pos, BlockState oldState, BlockState newState) {
            // A contraption can move many blocks in a tick. Check the final positions once, before drawing EU.
            checked = null;
        }

        private boolean aligned(Phase stroke) {
            for (var chunk : chunks) {
                if (level.getChunkSource().getChunkNow(chunk.x, chunk.z) == null) {
                    checked = null;
                    return false;
                }
            }
            if (checked != stroke) {
                valid = check(stroke == Phase.DEMAGNETIZING);
                checked = stroke;
            }
            return valid;
        }

        private boolean check(boolean open) {
            var pos = new BlockPos.MutableBlockPos();
            for (var cell : getCache().long2ObjectEntrySet()) {
                pos.set(cell.getLongKey());
                var state = level.getBlockState(pos);
                if (Math.abs(pos.get(axis) - origin) == (open ? OPEN_DISTANCE : CLOSED_DISTANCE)) {
                    if (state != cell.getValue().getBlockState()) {
                        return false;
                    }
                } else if (open ? !state.isAir() : state.is(MAGNETIC_POLE_FACE.get())) {
                    // The gap must clear on retraction. Allow piston rods behind closed plates, but no second pair.
                    return false;
                }
            }
            return true;
        }
    }

    private static final class CoolingLogic extends SFTRecipeLogic {

        private static final Component CLOSE = Component.translatable(CLOSE_POLES);
        private static final Component OPEN = Component.translatable(OPEN_POLES);

        @Override
        public void setupRecipe(GTRecipe recipe) {
            // Even at the overclock limit, each stroke has to complete one real processing tick.
            if (recipe.duration < 2) {
                recipe = recipe.copy();
                recipe.duration = 2;
            }
            super.setupRecipe(recipe);
        }

        @Override
        public void setProgress(int value) {
            if (value > progress && lastRecipe != null) {
                var machine = (AdiabaticRefrigeratorMachine) getMachine();
                var stroke = machine.workingPhase();
                if (!isWorking() || !machine.aligned(stroke)) {
                    return;
                }
                // Covers and time bottles may accelerate a stroke, never cross its end stop.
                int end = stroke == Phase.MAGNETIZING ? Math.ceilDiv(duration, 2) : duration;
                value = Math.min(value, end - 1);
            }
            super.setProgress(value);
        }

        @Override
        public void handleRecipeWorking() {
            var machine = (AdiabaticRefrigeratorMachine) getMachine();
            var stroke = machine.workingPhase();
            if (!machine.aligned(stroke)) {
                var reason = stroke == Phase.MAGNETIZING ? CLOSE : OPEN;
                if (!isWaiting() || getBestFailureReason() != reason) {
                    setWaiting(reason);
                }
                return;
            }
            super.handleRecipeWorking();
        }

        @Override
        protected void regressRecipe() {
            // Rolling back across the midpoint would reverse the drive mid-stroke.
        }

        @Override
        public void serverTick() {
            // GT advances progress after onWorking and can start another cycle in this same tick.
            super.serverTick();
            if (isWorking()) {
                var machine = (AdiabaticRefrigeratorMachine) getMachine();
                machine.updatePhase(machine.workingPhase());
            }
        }
    }
}
