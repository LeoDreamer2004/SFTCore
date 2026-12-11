package org.leodreamer.sftcore.common.machine;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.gui.monitor.Format;
import org.leodreamer.sftcore.api.gui.monitor.Statistics;
import org.leodreamer.sftcore.api.gui.monitor.Status;
import org.leodreamer.sftcore.api.gui.monitor.WirelessMonitorUI;
import org.leodreamer.sftcore.api.wireless.cwu.WirelessCWUContainer;
import org.leodreamer.sftcore.api.wireless.cwu.feature.IWirelessMonitor;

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
public class WirelessCWUMonitor extends MetaMachine implements IMuiMachine, IWirelessMonitor {

    @RegisterLanguage("Total CWU: %s CWU")
    public static final String TOOLTIP_1 = "sftcore.machine.wireless_cwu_monitor.tooltip.1";

    @RegisterLanguage("Last minute: %s CWU")
    public static final String TOOLTIP_LAST_MINUTE = "sftcore.machine.wireless_cwu_monitor.tooltip.last_minute";

    @RegisterLanguage("Last hour: %s CWU")
    public static final String TOOLTIP_LAST_HOUR = "sftcore.machine.wireless_cwu_monitor.tooltip.last_hour";

    @RegisterLanguage("Last day: %s CWU")
    public static final String TOOLTIP_LAST_DAY = "sftcore.machine.wireless_cwu_monitor.tooltip.last_day";

    @RegisterLanguage("Now: %s CWU")
    public static final String TOOLTIP_NOW = "sftcore.machine.wireless_cwu_monitor.tooltip.now";

    @Getter
    @Setter
    private WirelessCWUContainer wirelessCWUContainerCache;

    @SaveField
    private Statistics statistics;

    @SaveField
    private Format format;

    @SaveField
    private Status cwuStatus;

    public WirelessCWUMonitor(BlockEntityCreationInfo holder) {
        super(holder);
        this.statistics = Statistics.getDefaultValue();
        this.format = Format.getDefaultValue();
        this.cwuStatus = Status.getDefaultValue();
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
        syncManager.syncValue("wireless_cwu_monitor_display", display);
        mainWidget.child(
            Flow.column().width(WirelessMonitorUI.TEXT_WIDTH + 8).height(126).childPadding(4).child(createButtons())
                .child(
                    WirelessMonitorUI.display(display, 102)
                )
        );
    }

    private String buildDisplayString() {
        return getDisplayText(statistics, format, cwuStatus).stream().map(Component::getString)
            .collect(Collectors.joining("\n"));
    }

    private Flow createButtons() {
        return WirelessMonitorUI.options(
            WirelessMonitorUI.cycle(() -> statistics, value -> statistics = value),
            WirelessMonitorUI.cycle(() -> format, value -> format = value),
            WirelessMonitorUI.cycle(() -> cwuStatus, value -> cwuStatus = value)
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
        return getLevel();
    }
}
