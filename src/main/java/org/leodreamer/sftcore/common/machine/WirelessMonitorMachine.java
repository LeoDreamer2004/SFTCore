package org.leodreamer.sftcore.common.machine;

import org.leodreamer.sftcore.api.gui.monitor.*;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanelBuilder;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;

import net.minecraft.MethodsReturnNonnullByDefault;

import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.EnumSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class WirelessMonitorMachine extends MetaMachine implements IMuiMachine {

    private final boolean computation;

    @SaveField
    private Statistics scope = Statistics.TEAM;

    @SaveField
    private Format format = Format.UNIT;

    @SaveField
    private Status status = Status.ALL;

    @SaveField
    private Sorting sorting = Sorting.ASCENDING;

    public WirelessMonitorMachine(BlockEntityCreationInfo holder, boolean computation) {
        super(holder);
        this.computation = computation;
    }

    @Override
    public MachineUIPanelBuilder getPanelBuilder(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        return IMuiMachine.super.getPanelBuilder(data, syncManager, settings).attachInventory(false)
            .addDefaultConfigurators(false);
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings
    ) {
        mainWidget.child(
            WirelessMonitorUI.build(
                syncManager, getLevel(), this::getOwnerUUID, computation ? 102 : 112,
                new EnumSyncValue<>(Statistics.class, () -> scope, value -> scope = value),
                new EnumSyncValue<>(Format.class, () -> format, value -> format = value),
                new EnumSyncValue<>(Status.class, () -> status, value -> status = value),
                computation ? null : new EnumSyncValue<>(Sorting.class, () -> sorting, value -> sorting = value)
            )
        );
    }
}
