package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.common.optics.OpticalBeam;
import org.leodreamer.sftcore.common.optics.OpticalConduit;
import org.leodreamer.sftcore.common.optics.OpticalNetwork;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;

import net.minecraft.core.Direction;

import org.jetbrains.annotations.Nullable;

public final class OpticalPassthroughHatchMachine extends MultiblockPartMachine implements OpticalConduit {

    private @Nullable OpticalBeam beam;

    public OpticalPassthroughHatchMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public Direction.Axis axis() {
        return getFrontFacing().getAxis();
    }

    @Override
    public @Nullable OpticalBeam beam() {
        return beam;
    }

    @Override
    public void accept(@Nullable OpticalBeam beam) {
        this.beam = beam;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        OpticalNetwork.changed(getLevel(), getBlockPos(), axis());
    }

    @Override
    public void onUnload() {
        beam = null;
        OpticalNetwork.changed(getLevel(), getBlockPos(), axis());
        super.onUnload();
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        if (oldFacing.getAxis() != newFacing.getAxis()) {
            beam = null;
            OpticalNetwork.changed(getLevel(), getBlockPos(), oldFacing.getAxis());
            OpticalNetwork.changed(getLevel(), getBlockPos(), newFacing.getAxis());
        }
    }
}
