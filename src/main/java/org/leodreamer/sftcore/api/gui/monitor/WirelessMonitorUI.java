package org.leodreamer.sftcore.api.gui.monitor;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.Color;
import brachy.modularui.value.sync.EnumSyncValue;
import brachy.modularui.value.sync.GenericSyncValue;
import brachy.modularui.value.sync.InteractionSyncHandler;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.ListWidget;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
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

    @RegisterLanguage("Science")
    private static final String SCIENCE = "sftcore.machine.wireless_energy_monitor.tooltip.science";

    @RegisterLanguage("Team")
    private static final String TEAM = "sftcore.machine.wireless_energy_monitor.tooltip.team";

    @RegisterLanguage("Unit")
    private static final String UNIT = "sftcore.machine.wireless_energy_monitor.tooltip.unit";

    private int lastSecond = -1;
    private Component cached = Component.empty();

    private WirelessMonitorUI() {}

    public static Flow build(
        PanelSyncManager syncManager, @Nullable Level level, Supplier<@Nullable UUID> owner, int height,
        EnumSyncValue<Statistics> scope, EnumSyncValue<Format> format, EnumSyncValue<Status> status,
        @Nullable EnumSyncValue<Sorting> sorting
    ) {
        var panel = new WirelessMonitorUI();
        var scopeButton = panel.cycle(syncManager, scope);
        var formatButton = panel.cycle(syncManager, format);
        var statusButton = panel.cycle(syncManager, status);
        var buttons = sorting == null ? options(scopeButton, formatButton, statusButton) :
            options(scopeButton, formatButton, statusButton, panel.cycle(syncManager, sorting));
        var display = GenericSyncValue.<RegistryFriendlyByteBuf, Component>builder(Component.class)
            .getter(() -> {
                var id = owner.get();
                if (!(level instanceof ServerLevel serverLevel) || id == null) {
                    return Component.empty();
                }
                int second = serverLevel.getServer().getTickCount() / 20;
                if (panel.lastSecond != second) {
                    panel.lastSecond = second;
                    var text = new WirelessMonitorText(
                        scope.getValue(), format.getValue(), status.getValue(),
                        sorting == null ? Sorting.ASCENDING : sorting.getValue()
                    );
                    panel.cached = text.render(serverLevel, id, sorting == null);
                }
                return panel.cached;
            }).serializer(ComponentSerialization.STREAM_CODEC).deserializer(ComponentSerialization.STREAM_CODEC)
            .copyImmutable().equalsDefault().build();
        syncManager.syncValue("monitor", display);

        return Flow.column().width(TEXT_WIDTH + 8).height(height + 24).childPadding(4).child(buttons).child(
            new ListWidget<>().width(TEXT_WIDTH + 8).height(height)
                .crossAxisAlignment(Alignment.CrossAxis.START).background(GTGuiTextures.DISPLAY).child(
                    new TextWidget<>(Text.dynamic(display::getValue))
                        .width(TEXT_WIDTH).maxWidth(TEXT_WIDTH).color(Color.WHITE.main).margin(4)
                )
        );
    }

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

    private <E extends Enum<E>> ButtonWidget<?> cycle(PanelSyncManager syncManager, EnumSyncValue<E> value) {
        var type = value.getEnumClass();
        syncManager.syncValue(type.getSimpleName(), value.changeListener(() -> lastSecond = -1));
        return option(value::getValue).syncHandler(new InteractionSyncHandler().setOnMousePressed(mouse -> {
            if (!syncManager.isClient()) {
                var values = type.getEnumConstants();
                value.setValue(values[(value.getValue().ordinal() + 1) % values.length], true, true);
            }
        }));
    }

    public static Component label(Enum<?> value) {
        return switch (value) {
            case Statistics scope -> scope == Statistics.TEAM ?
                Component.translatable(TEAM).withStyle(ChatFormatting.GOLD) :
                Component.translatable(GLOBAL).withStyle(ChatFormatting.YELLOW);
            case Format format -> format == Format.UNIT ?
                Component.translatable(UNIT).withStyle(ChatFormatting.RED) :
                Component.translatable(SCIENCE).withStyle(ChatFormatting.AQUA);
            case Status status -> switch (status) {
                case ALL -> Component.translatable(ALL).withStyle(ChatFormatting.GREEN);
                case IN -> Component.translatable(IN).withStyle(ChatFormatting.BLUE);
                case OUT -> Component.translatable(OUT).withStyle(ChatFormatting.DARK_RED);
            };
            case Sorting sorting -> sorting == Sorting.ASCENDING ?
                Component.translatable(ASCENDING).withStyle(ChatFormatting.GREEN) :
                Component.translatable(DESCENDING).withStyle(ChatFormatting.RED);
            default -> throw new IllegalArgumentException("Unsupported monitor option: " + value);
        };
    }
}
