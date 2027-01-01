package org.leodreamer.sftcore.api.machine.modular;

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
public class ModularUnitMachine extends MultiblockControllerMachine implements IMuiMachine {

    private final ModularLink link;

    public ModularUnitMachine(BlockEntityCreationInfo info, ModularLink link) {
        super(info);
        this.link = attachTrait(link);
    }

    public final ModularNetwork getModularNetwork() {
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
        return List.of(ModularDisplay.connection(link, syncManager));
    }
}
