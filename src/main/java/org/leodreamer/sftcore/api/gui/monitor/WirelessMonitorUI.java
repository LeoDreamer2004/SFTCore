package org.leodreamer.sftcore.api.gui.monitor;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.Color;
import brachy.modularui.value.sync.InteractionSyncHandler;
import brachy.modularui.value.sync.StringSyncValue;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.ListWidget;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;

import java.util.function.Consumer;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class WirelessMonitorUI {

    public static final int TEXT_WIDTH = 220;

    @RegisterLanguage("Global")
    private static final String GLOBAL = "sftcore.machine.wireless_energy_monitor.tooltip.all";

    @RegisterLanguage("Ascending")
    private static final String ASCENDING = "sftcore.machine.wireless_energy_monitor.tooltip.ascending";

    @RegisterLanguage("Descending")
    private static final String DESCENDING = "sftcore.machine.wireless_energy_monitor.tooltip.descendingorder";

    @RegisterLanguage("ALL")
    private static final String ALL = "sftcore.machine.wireless_energy_monitor.tooltip.power_all";

    @RegisterLanguage("IN")
    private static final String IN = "sftcore.machine.wireless_energy_monitor.tooltip.power_in";

    @RegisterLanguage("OUT")
    private static final String OUT = "sftcore.machine.wireless_energy_monitor.tooltip.power_out";

    @RegisterLanguage("Power Interaction")
    private static final String POWER_STATUS = "sftcore.machine.wireless_energy_monitor.tooltip.powerinteraction";

    @RegisterLanguage("Science")
    private static final String SCIENCE = "sftcore.machine.wireless_energy_monitor.tooltip.science";

    @RegisterLanguage("Team")
    private static final String TEAM = "sftcore.machine.wireless_energy_monitor.tooltip.team";

    @RegisterLanguage("Unit")
    private static final String UNIT = "sftcore.machine.wireless_energy_monitor.tooltip.unit";

    private WirelessMonitorUI() {}

    public static Flow options(ButtonWidget<?>... buttons) {
        var row = Flow.row().widthRel(1).height(20).childPadding(2);
        int width = buttons.length == 3 ? 54 : 42;
        for (var button : buttons) {
            row.child(button.size(width, 18));
        }
        return row;
    }

    public static ButtonWidget<?> option(Supplier<? extends Enum<?>> getter) {
        return new ButtonWidget<>()
            .overlay(Text.dynamic(() -> label(getter.get())).fallbackStyle(ChatFormatting.WHITE).scale(0.55f));
    }

    public static <E extends Enum<E>> ButtonWidget<?> cycle(Supplier<E> getter, Consumer<E> setter) {
        return option(getter).syncHandler(new InteractionSyncHandler().setOnMousePressed(mouse -> {
            var current = getter.get();
            var values = current.getDeclaringClass().getEnumConstants();
            setter.accept(values[(current.ordinal() + 1) % values.length]);
        }));
    }

    public static ListWidget<?, ?> display(StringSyncValue value, int height) {
        return new ListWidget<>().width(TEXT_WIDTH + 8).height(height)
            .crossAxisAlignment(Alignment.CrossAxis.START).background(GTGuiTextures.DISPLAY).child(
                new TextWidget<>(Text.dynamic(() -> Component.literal(value.getStringValue())))
                    .width(TEXT_WIDTH).maxWidth(TEXT_WIDTH).color(Color.WHITE.main).margin(4)
            );
    }

    public static Component label(Enum<?> value) {
        String key = switch (value) {
            case Statistics statistics -> statistics == Statistics.TEAM ? TEAM : GLOBAL;
            case Format format -> format == Format.UNIT ? UNIT : SCIENCE;
            case Status status -> switch (status) {
                case ALL -> ALL;
                case IN -> IN;
                case OUT -> OUT;
            };
            case Sorting sorting -> sorting == Sorting.ASCENDING ? ASCENDING : DESCENDING;
            default -> throw new IllegalArgumentException("Unsupported monitor option: " + value);
        };
        return Component.translatable(key);
    }
}
