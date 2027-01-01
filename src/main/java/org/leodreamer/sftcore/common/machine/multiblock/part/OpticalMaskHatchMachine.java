package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.machine.trait.CatalystItemStackHandler;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.mui.GTMuiMachineUtil;

import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;

public final class OpticalMaskHatchMachine extends TieredIOPartMachine implements IMuiMachine {

    @SaveField
    private final CatalystItemStackHandler masks;

    public OpticalMaskHatchMachine(BlockEntityCreationInfo info) {
        super(info, GTValues.UEV, IO.IN);
        // Expose both transfer directions for automated mask changes, but only catalysts to GT recipes.
        masks = attachTrait(new CatalystItemStackHandler(4, IO.IN, IO.BOTH));
        masks.setFilter(stack -> stack.is(SFTItems.PHOTOMASKS));
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
        UISettings settings
    ) {
        mainWidget
            .child(GTMuiMachineUtil.createSquareSlotGroupFromInventory(masks.storage, "masks", syncManager).center());
    }
}
