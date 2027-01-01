package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import org.leodreamer.sftcore.api.machine.expandable.ExpansionDisplay;
import org.leodreamer.sftcore.common.machine.multiblock.optical.OpticalWorkableMachine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;

import net.minecraft.core.Direction;

import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.PanelSyncManager;

import java.util.List;

/** Docking reports the cell to the plant without gating its own optical recipes. */
public final class PhotochemicalFlowCellMachine extends OpticalWorkableMachine {

    private final ChemicalLink link;

    public PhotochemicalFlowCellMachine(BlockEntityCreationInfo info) {
        super(info, Role.PROCESSOR);
        link = attachTrait(new ChemicalLink());
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        link.onRotated();
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = super.getWidgetsForDisplay(syncManager);
        widgets.add(ExpansionDisplay.connection(link, syncManager));
        return widgets;
    }
}
