package org.leodreamer.sftcore.common.machine;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.gui.monitor.*;
import org.leodreamer.sftcore.api.wireless.energy.WirelessEnergyContainer;
import org.leodreamer.sftcore.api.wireless.energy.feature.IWirelessMonitor;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanelBuilder;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.value.sync.StringSyncValue;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.layout.Flow;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.stream.Collectors;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class WirelessEnergyMonitor extends MetaMachine implements IMuiMachine, IWirelessMonitor {

    @RegisterLanguage("Total Energy: %s EU (%s A %s§r)")
    public static final String TOOLTIP_1 = "sftcore.machine.wireless_energy_monitor.tooltip.1";

    @RegisterLanguage("Single Transfer Limit：%s EU/t (%s A %s§r)")
    public static final String TOOLTIP_2 = "sftcore.machine.wireless_energy_monitor.tooltip.2";

    @RegisterLanguage("Last minute: §a%s EU/t (%s A %s§r)")
    public static final String TOOLTIP_LAST_MINUTE = "sftcore.machine.wireless_energy_monitor.tooltip.last_minute";

    @RegisterLanguage("Last hour: §a%s EU/t (%s A %s§r)")
    public static final String TOOLTIP_LAST_HOUR = "sftcore.machine.wireless_energy_monitor.tooltip.last_hour";

    @RegisterLanguage("Last day: §a%s EU/t (%s A %s§r)")
    public static final String TOOLTIP_LAST_DAY = "sftcore.machine.wireless_energy_monitor.tooltip.last_day";

    @RegisterLanguage("Now: §a%s EU/t (%sA %s§r)")
    public static final String TOOLTIP_NOW = "sftcore.machine.wireless_energy_monitor.tooltip.now";

    @RegisterLanguage("You will never be satisfied with this for the rest of your life")
    public static final String TOOLTIP_TIME_TO_FILL = "sftcore.machine.wireless_energy_monitor.tooltip.time_to_fill";

    @RegisterLanguage("Average Net Power: %s")
    public static final String TOOLTIP_NET_POWER = "sftcore.machine.wireless_monitor.tooltip.net_power";

    @RegisterLanguage("Average Net CWU: %s")
    public static final String TOOLTIP_NET_CWU = "sftcore.machine.wireless_monitor.tooltip.net_cwu";

    @Getter
    @Setter
    private WirelessEnergyContainer wirelessEnergyContainerCache;

    @SaveField
    private Statistics statistics;

    @SaveField
    private Format format;

    @SaveField
    private Status powerStatus;

    @SaveField
    private Sorting sortingRules;

    public WirelessEnergyMonitor(BlockEntityCreationInfo holder) {
        super(holder);
        this.statistics = Statistics.getDefaultValue();
        this.format = Format.getDefaultValue();
        this.powerStatus = Status.getDefaultValue();
        this.sortingRules = Sorting.getDefaultValue();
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
        var display = new StringSyncValue(() -> "", this::buildDisplayString);
        syncManager.syncValue("wireless_energy_monitor_display", display);
        mainWidget.child(
            Flow.column().width(WirelessMonitorUI.TEXT_WIDTH + 8).height(136).childPadding(4).child(createButtons())
                .child(
                    WirelessMonitorUI.display(display, 112)
                )
        );
    }

    private String buildDisplayString() {
        return getDisplayText(statistics, format, powerStatus, sortingRules).stream().map(Component::getString)
            .collect(Collectors.joining("\n"));
    }

    private Flow createButtons() {
        return WirelessMonitorUI.options(
            WirelessMonitorUI.cycle(() -> statistics, value -> statistics = value),
            WirelessMonitorUI.cycle(() -> format, value -> format = value),
            WirelessMonitorUI.cycle(() -> powerStatus, value -> powerStatus = value),
            WirelessMonitorUI.cycle(() -> sortingRules, value -> sortingRules = value)
        );
    }

    @Override
    @Nullable
    public UUID getUUID() {
        return this.getOwnerUUID();
    }

    @Override
    public boolean display() {
        return false;
    }

    @Override
    public @Nullable Level getMonitorLevel() {
        return this.getLevel();
    }
}
