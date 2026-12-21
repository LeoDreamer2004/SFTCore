package org.leodreamer.sftcore.common.item;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.gui.monitor.WirelessMonitorSettings;
import org.leodreamer.sftcore.api.gui.monitor.WirelessMonitorUI;
import org.leodreamer.sftcore.common.data.SFTDataComponents;

import com.gregtechceu.gtceu.api.mui.IItemUIHolder;
import com.gregtechceu.gtceu.common.item.behavior.TooltipBehavior;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.EnumSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.layout.Flow;

import java.util.function.BiFunction;
import java.util.function.Function;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class WirelessEnergyTerminalBehavior extends TooltipBehavior implements IItemUIHolder {

    @Accent(SKY)
    @RegisterLanguage("Right-click in the air: View stored energy and power flow on the wireless grid")
    private static final String MONITOR = "item.sftcore.wireless_energy_terminal.tooltip.monitor";

    public WirelessEnergyTerminalBehavior() {
        super(Component.translatable(MONITOR));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public ModularPanel<?> buildUI(PlayerInventoryGuiData<?> data, PanelSyncManager syncManager, UISettings settings) {
        var stack = data.getUsedItemStack();
        var player = data.getPlayer();
        var monitor = WirelessMonitorUI.build(
            syncManager, player.level(), player::getUUID, 128,
            option(stack, WirelessMonitorSettings::statistics, WirelessMonitorSettings::withStatistics),
            option(stack, WirelessMonitorSettings::format, WirelessMonitorSettings::withFormat),
            option(stack, WirelessMonitorSettings::status, WirelessMonitorSettings::withStatus),
            option(stack, WirelessMonitorSettings::sorting, WirelessMonitorSettings::withSorting)
        );
        return ModularPanel.defaultPanel("wireless_energy_terminal", WirelessMonitorUI.TEXT_WIDTH + 24, 178)
            .background(GTGuiTextures.BACKGROUND).child(
                Flow.column().margin(7).childPadding(4).widthRel(1).heightRel(1)
                    .child(Text.of(stack.getHoverName()).asWidget().horizontalCenter())
                    .child(monitor)
            );
    }

    private static <T extends Enum<T>> EnumSyncValue<T> option(
        ItemStack stack, Function<WirelessMonitorSettings, T> read,
        BiFunction<WirelessMonitorSettings, T, WirelessMonitorSettings> write
    ) {
        var component = SFTDataComponents.WIRELESS_MONITOR.get();
        var defaults = WirelessMonitorSettings.DEFAULT;
        return new EnumSyncValue<>(
            read.apply(defaults).getDeclaringClass(),
            () -> read.apply(stack.getOrDefault(component, defaults)),
            value -> stack.update(component, defaults, value, write)
        );
    }
}
