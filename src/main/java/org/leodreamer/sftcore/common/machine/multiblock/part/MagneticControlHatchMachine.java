package org.leodreamer.sftcore.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredPartMachine;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.utils.ExtendedUseOnContext;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public final class MagneticControlHatchMachine extends TieredPartMachine {

    public enum Mode implements StringRepresentable {

        AUTO,
        SHIM,
        REDSTONE;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final EnumProperty<Mode> MODE = EnumProperty.create("mode", Mode.class);
    public static final IntegerProperty LEVEL = BlockStateProperties.LEVEL;

    // GT persists the displayed mode and level. Keep the setpoint while redstone overrides the display.
    @SaveField
    private int manualLevel;

    public MagneticControlHatchMachine(BlockEntityCreationInfo info) {
        super(info, definitionOf(info).getTier());
    }

    public Mode getMode() {
        return getRenderState().getValue(MODE);
    }

    public int getFieldLevel() {
        return getRenderState().getValue(LEVEL);
    }

    @Override
    protected InteractionResult onScrewdriverClick(ExtendedUseOnContext context) {
        if (!isRemote()) {
            updateDisplay(getRenderState().cycle(MODE).getValue(MODE));
        }
        return InteractionResult.sidedSuccess(isRemote());
    }

    @Override
    public InteractionResult onUse(ExtendedUseOnContext context) {
        var result = super.onUse(context);
        if (result != InteractionResult.PASS || !context.getItemInHand().isEmpty() || getMode() == Mode.REDSTONE) {
            return result;
        }
        if (!isRemote()) {
            manualLevel = Math.floorMod(manualLevel + (context.isSecondaryUseActive() ? -1 : 1), 16);
            updateDisplay(getMode());
        }
        return InteractionResult.sidedSuccess(isRemote());
    }

    @Override
    public boolean canConnectRedstone(@Nullable Direction side) {
        return side != null && (getCoverContainer().getCoverAtSide(side) == null || super.canConnectRedstone(side));
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (getMode() == Mode.REDSTONE) {
            scheduleForNextServerTick(this::refreshRedstone);
        }
    }

    @Override
    public void onNeighborChanged(Block neighborBlock, BlockPos neighborPos, boolean isMoving) {
        super.onNeighborChanged(neighborBlock, neighborPos, isMoving);
        refreshRedstone();
    }

    private void refreshRedstone() {
        if (!isRemote() && !isRemoved() && getMode() == Mode.REDSTONE) {
            updateDisplay(Mode.REDSTONE);
        }
    }

    private void updateDisplay(Mode mode) {
        int strength = mode == Mode.REDSTONE ? getLevel().getBestNeighborSignal(getBlockPos()) : manualLevel;
        if (getMode() != mode || getFieldLevel() != strength) {
            setRenderState(getRenderState().setValue(MODE, mode).setValue(LEVEL, strength));
            setChanged();
        }
    }
}
