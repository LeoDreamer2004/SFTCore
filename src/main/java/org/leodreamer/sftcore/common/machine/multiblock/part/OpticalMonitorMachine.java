package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.optics.OpticalBand;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredPartMachine;

import net.minecraft.world.level.block.state.properties.IntegerProperty;

import java.util.List;

public final class OpticalMonitorMachine extends TieredPartMachine {

    public static final IntegerProperty LIGHT = IntegerProperty.create("light", 0, OpticalBand.values().length);

    public OpticalMonitorMachine(BlockEntityCreationInfo info) {
        super(info, definitionOf(info).getTier());
    }

    @Override
    public boolean canShared(MultiblockControllerMachine controller, String substructureName) {
        return false;
    }

    @Override
    public void addedToController(MultiblockControllerMachine controller, String substructureName) {
        super.addedToController(controller, substructureName);
        // A corner panel can have several exposed faces. Its display belongs on the controller facade.
        setFrontFacing(controller.getFrontFacing());
    }

    public void indicate(List<OpticalPortMachine> sources) {
        int light = 0;
        double closest = Double.MAX_VALUE;
        for (var port : sources) {
            double distance = getBlockPos().distSqr(port.getBlockPos());
            if (port.getFlux() > 0 && distance < closest) {
                closest = distance;
                light = port.getBand().ordinal() + 1;
            }
        }
        var state = getRenderState();
        if (state.getValue(LIGHT) != light) {
            setRenderState(state.setValue(LIGHT, light));
        }
    }
}
