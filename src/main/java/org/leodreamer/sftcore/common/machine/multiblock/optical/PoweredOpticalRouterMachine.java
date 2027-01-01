package org.leodreamer.sftcore.common.machine.multiblock.optical;

import org.leodreamer.sftcore.api.optics.OpticalBand;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanelBuilder;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableEnergyContainer;
import com.gregtechceu.gtceu.utils.lang.GTCommonComponents;

import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.LongSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** A continuous optical load. Only a change in paid throughput needs to propagate through the network. */
public abstract class PoweredOpticalRouterMachine extends OpticalRouterMachine implements IMuiMachine {

    private final long euPerIR;
    private @Nullable NotifiableEnergyContainer supply;
    private @Nullable TickableSubscription powerTick;
    private long groupCost;
    private long requestedGroups;
    @Getter
    private long energyUsage;

    protected PoweredOpticalRouterMachine(BlockEntityCreationInfo info, long euPer64IR) {
        super(info);
        euPerIR = euPer64IR / 64;
    }

    @Override
    protected void connect() {
        super.connect();
        stopPower();
        supply = getTraitFromParts(NotifiableEnergyContainer.class);
    }

    @Override
    protected void disconnect() {
        stopPower();
        supply = null;
        super.disconnect();
    }

    public long getSupplyVoltage() {
        return supply == null ? 0 : supply.getInputVoltage();
    }

    protected final long poweredGroups(long requested, long wattsPerGroup) {
        if (requested == 0 || supply == null) {
            stopPower();
            return 0;
        }
        groupCost = euPerIR * (wattsPerGroup / OpticalBand.IR.wattsPerFlux());
        requestedGroups = requested;
        powerTick = subscribeServerTick(powerTick, this::drawPower);
        // Reduce output immediately, but never increase it before the next successful debit.
        long paid = Math.min(requested, energyUsage / groupCost);
        energyUsage = paid * groupCost;
        return paid;
    }

    private void drawPower() {
        if (supply == null) {
            return;
        }
        long rated = supply.getInputVoltage() * supply.getInputAmperage();
        long budget = Math.min(rated, supply.getEnergyStored());
        long next = Math.min(requestedGroups, budget / groupCost) * groupCost;
        if (next > 0 && supply.removeEnergy(next) != next) {
            next = 0;
        }
        if (energyUsage != next) {
            energyUsage = next;
            opticsChanged();
        }
    }

    protected final void stopRouting() {
        stopPower();
        getOpticalPorts().stopOutputs();
    }

    private void stopPower() {
        if (powerTick != null) {
            powerTick.unsubscribe();
            powerTick = null;
        }
        energyUsage = 0;
    }

    @Override
    public MachineUIPanelBuilder getPanelBuilder(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        return IMuiMachine.super.getPanelBuilder(data, syncManager, settings).attachInventory(false);
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings
    ) {
        mainWidget.child(getMainTextPanel(syncManager).margin(4, 2));
    }

    protected final BooleanSyncValue syncFormed(PanelSyncManager syncManager) {
        return syncManager.getOrCreateSyncHandler(
            "isFormed", BooleanSyncValue.class, () -> new BooleanSyncValue(this::isFormed)
        );
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = super.getWidgetsForDisplay(syncManager);
        var formed = syncFormed(syncManager);
        var usage = new LongSyncValue(this::getEnergyUsage);
        syncManager.syncValue("energyUsage", usage);
        widgets.add(
            Text.dynamic(
                () -> Component.translatable(
                    "gui.gtceu.machine.energy_using",
                    GTCommonComponents.euPerTick(usage.getLongValue())
                )
            ).asWidget()
                .setEnabledIf(widget -> formed.getBoolValue())
        );
        return widgets;
    }
}
