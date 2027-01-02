package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.machine.trait.CatalystItemStackHandler;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.mui.GTMuiMachineUtil;

import net.minecraft.world.level.block.state.properties.BooleanProperty;

import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

public final class ProcessMasterHatchMachine extends TieredIOPartMachine implements IMuiMachine {

    public static final BooleanProperty LOADED = BooleanProperty.create("loaded");

    @SaveField
    private final CatalystItemStackHandler masters;

    public ProcessMasterHatchMachine(BlockEntityCreationInfo info) {
        super(info, GTValues.UEV, IO.IN);
        masters = attachTrait(new CatalystItemStackHandler(4, IO.IN, IO.BOTH));
        masters.setFilter(stack -> stack.is(SFTItems.CIRCUIT_MASTERS));
        masters.addChangedListener(this::mastersChanged);
    }

    @Override
    public boolean canShared(MultiblockControllerMachine controller, String substructureName) {
        return false;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        mastersChanged();
    }

    private void mastersChanged() {
        if (getLevel() == null || isRemote()) {
            return;
        }
        var state = getRenderState();
        boolean loaded = !masters.isEmpty();
        if (state.getValue(LOADED) != loaded) {
            setRenderState(state.setValue(LOADED, loaded));
        }
        for (var controller : getControllers()) {
            if (controller instanceof WorkableMultiblockMachine machine) {
                machine.recipeLogic.markLastRecipeDirty();
                machine.recipeLogic.updateTickSubscription();
            }
        }
    }

    public boolean contains(SizedIngredient master) {
        for (int slot = 0; slot < masters.getSlots(); slot++) {
            if (master.test(masters.getStackInSlot(slot))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings
    ) {
        mainWidget.child(
            GTMuiMachineUtil.createSquareSlotGroupFromInventory(masters.storage, "masters", syncManager).center()
        );
    }
}
