package org.leodreamer.sftcore.common.machine.multiblock.optical;

import org.leodreamer.sftcore.common.block.OpticalComponentBlock;
import org.leodreamer.sftcore.common.optics.OpticalDevice;
import org.leodreamer.sftcore.common.optics.OpticalPorts;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

import it.unimi.dsi.fastutil.longs.LongSet;
import lombok.Getter;

import static com.gregtechceu.gtceu.api.block.property.GTBlockStateProperties.ACTIVE;
import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.IS_ACTIVE;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.COLLIMATING_STATION;

public class OpticalRouterMachine extends MultiblockControllerMachine implements OpticalDevice {

    @Getter
    private final OpticalPorts opticalPorts = new OpticalPorts();
    private LongSet indicators = LongSet.of();

    public OpticalRouterMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public void formStructure(String name) {
        super.formStructure(name);
        indicators = OpticalAssembly.install(this, name);
        connect();
        opticsChanged();
    }

    protected void connect() {
        opticalPorts.refresh(this);
    }

    @Override
    public void invalidateStructure(String name) {
        disconnect();
        super.invalidateStructure(name);
    }

    @Override
    public void onPartUnload() {
        disconnect();
        super.onPartUnload();
    }

    protected void disconnect() {
        indicate(false);
        indicators = LongSet.of();
        opticalPorts.getOutputs().forEach(port -> port.emit(null));
        opticalPorts.clear();
    }

    @Override
    public void opticsChanged() {
        if (isRemote() || !isFormed() || opticalPorts.getInputs().isEmpty() || opticalPorts.getOutputs().isEmpty()) {
            return;
        }
        route();
        boolean active = false;
        for (var output : opticalPorts.getOutputs()) {
            active |= output.getFlux() > 0;
        }
        indicate(active);
    }

    private void indicate(boolean active) {
        if (isRemote()) {
            return;
        }
        opticalPorts.indicate(active);
        var state = getRenderState();
        if (state.getValue(IS_ACTIVE) == active) {
            return;
        }
        setRenderState(state.setValue(IS_ACTIVE, active));
        var level = getLevel();
        for (long packed : indicators) {
            var pos = BlockPos.of(packed);
            var component = level.getBlockState(pos);
            if (component.getBlock() instanceof OpticalComponentBlock block && block.lightsUp(component)) {
                level
                    .setBlock(pos, component.setValue(ACTIVE, active), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    protected void route() {
        var input = opticalPorts.getInputs().getFirst();
        var output = opticalPorts.getOutputs().getFirst();
        var beam = input.beam();
        var entry = input.getFrontFacing();
        var exit = output.getFrontFacing();
        boolean collimate = getDefinition() == COLLIMATING_STATION.get();
        boolean aligned = collimate ? exit == entry.getOpposite() : entry.getAxis() != exit.getAxis();
        if (beam == null || !aligned) {
            output.emit(null);
            return;
        }
        output.emit(
            collimate ? beam.reemit(getBlockPos(), exit, beam.light()) :
                beam.relay(getBlockPos(), exit, beam.light().flux())
        );
    }
}
