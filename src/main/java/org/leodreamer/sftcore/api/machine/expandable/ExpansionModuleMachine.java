package org.leodreamer.sftcore.api.machine.expandable;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;

import net.minecraft.core.Direction;

import brachy.modularui.api.widget.IWidget;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;

import java.util.List;

/** A non-processing endpoint. Only dedicated junctions should opt into relaying connections. */
public class ExpansionModuleMachine extends MultiblockControllerMachine implements IMuiMachine {

    private final ExpansionLink link;

    public ExpansionModuleMachine(BlockEntityCreationInfo info, ExpansionLink link) {
        super(info);
        this.link = attachTrait(link);
    }

    public final ExpansionNetwork getExpansionNetwork() {
        return link.network();
    }

    protected boolean isJunction() {
        return false;
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        link.onRotated();
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings
    ) {
        mainWidget.child(getMainTextPanel(syncManager, MULTI_UI_TEXT_PANEL_WIDTH, 64).margin(4, 2));
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        return List.of(ExpansionDisplay.connection(link, syncManager));
    }
}
