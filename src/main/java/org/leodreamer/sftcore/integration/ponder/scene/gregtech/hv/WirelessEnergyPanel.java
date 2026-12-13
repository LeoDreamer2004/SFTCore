package org.leodreamer.sftcore.integration.ponder.scene.gregtech.hv;

import org.leodreamer.sftcore.api.gui.monitor.Format;
import org.leodreamer.sftcore.api.gui.monitor.Sorting;
import org.leodreamer.sftcore.api.gui.monitor.Statistics;
import org.leodreamer.sftcore.api.gui.monitor.Status;
import org.leodreamer.sftcore.api.gui.monitor.WirelessMonitorUI;
import org.leodreamer.sftcore.common.item.WirelessEnergyBindingToolBehavior;
import org.leodreamer.sftcore.common.machine.WirelessEnergyMonitor;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.ShowMUIInstruction;
import org.leodreamer.sftcore.util.NumberFormatting;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import brachy.modularui.screen.ModularPanel;
import brachy.modularui.utils.Alignment;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;
import net.createmod.ponder.api.level.PonderLevel;

import java.util.function.IntSupplier;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

/** A local sample of the monitor. Never read or drain the player's server grid during playback. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
record WirelessEnergyPanel(BlockPos binding, long stored, long input, long output, Status filter)
    implements ShowMUIInstruction.PanelFactory {

    long storedAfter(int ticks) {
        return Math.max(0, stored + (input - output) * ticks);
    }

    @Override
    public ModularPanel<?> build(PonderLevel level, IntSupplier tick) {
        var source = MetaMachine.getMachine(level, binding);
        long rate = WirelessEnergyBindingToolBehavior.getRate(source).longValueExact();
        long power = switch (filter) {
            case IN -> input;
            case OUT -> output;
            case ALL -> input - output;
        };
        var options = WirelessMonitorUI.options(
            WirelessMonitorUI.option(Statistics::getDefaultValue),
            WirelessMonitorUI.option(Format::getDefaultValue),
            WirelessMonitorUI.option(() -> filter),
            WirelessMonitorUI.option(Sorting::getDefaultValue)
        );
        var readout = Flow.column().coverChildren().padding(5).childPadding(2).background(GTGuiTextures.DISPLAY)
            .child(
                line(() -> reading(WirelessEnergyMonitor.TOOLTIP_1, storedAfter(tick.getAsInt()), ChatFormatting.AQUA))
            )
            .child(
                line(
                    () -> reading(
                        WirelessEnergyMonitor.TOOLTIP_2, rate, rate == 0 ? ChatFormatting.RED : ChatFormatting.YELLOW
                    )
                )
            )
            .child(
                line(
                    () -> Component
                        .translatable(WirelessEnergyMonitor.TOOLTIP_NET_POWER, WirelessMonitorUI.label(filter))
                )
            )
            .child(
                line(
                    () -> reading(
                        WirelessEnergyMonitor.TOOLTIP_NOW, power, power < 0 ? ChatFormatting.RED : ChatFormatting.GREEN
                    )
                )
            );
        return new ModularPanel<>("ponder_wireless_energy").background(GTGuiTextures.BACKGROUND)
            .child(
                Flow.column().width(WirelessMonitorUI.TEXT_WIDTH + 10).coverChildrenHeight().child(options)
                    .child(readout).margin(5)
            )
            .coverChildren();
    }

    private static TextWidget<?> line(Supplier<Component> text) {
        return new TextWidget<>(text).size(WirelessMonitorUI.TEXT_WIDTH, 11).color(0xFFFFFFFF)
            .textAlign(Alignment.CenterLeft);
    }

    private static Component reading(String key, long amount, ChatFormatting color) {
        return Component.translatable(
            key, Component.literal(FormattingUtil.formatNumbers(amount)).withStyle(color),
            NumberFormatting.voltageAmperage(amount).stripTrailingZeros().toPlainString(),
            NumberFormatting.voltageName(amount)
        );
    }
}
