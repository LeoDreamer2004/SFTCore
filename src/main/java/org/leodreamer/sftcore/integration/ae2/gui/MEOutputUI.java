package org.leodreamer.sftcore.integration.ae2.gui;

import com.gregtechceu.gtceu.integration.ae2.gui.AEKeyStorageSyncHandler;
import com.gregtechceu.gtceu.integration.ae2.gui.ScrollPreservingGrid;
import com.gregtechceu.gtceu.integration.ae2.machine.feature.IGridConnectedMachine;
import com.gregtechceu.gtceu.integration.ae2.utils.KeyStorage;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import appeng.api.stacks.AmountFormat;
import appeng.api.stacks.GenericStack;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.DynamicLinkedSyncHandler;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.Widget;
import brachy.modularui.widget.scroll.VerticalScrollData;
import brachy.modularui.widgets.dynamic.DynamicWidget;
import brachy.modularui.widgets.layout.Flow;

import java.util.List;
import java.util.function.BiFunction;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MEOutputUI {

    private MEOutputUI() {}

    public static Flow build(
        PanelSyncManager syncManager, IGridConnectedMachine machine, KeyStorage buffer,
        BiFunction<List<GenericStack>, Integer, Widget<?>> icon
    ) {
        var isOnlineValue = new BooleanSyncValue(machine::isOnline, machine::setOnline);
        syncManager.syncValue("is_online", isOnlineValue);

        var flow = Flow.col().coverChildren();
        flow.child(
            Text.dynamic(
                () -> isOnlineValue.getBoolValue() ?
                    Component.translatable("gtceu.gui.me_network.online") :
                    Component.translatable("gtceu.gui.me_network.offline")
            )
                .asWidget().marginTop(2).marginBottom(4)
        );

        var storageSyncHandler = new AEKeyStorageSyncHandler(buffer);
        syncManager.syncValue("ae_output_display", storageSyncHandler);

        int[] savedScroll = { 0 };
        var dynamicHandler = new DynamicLinkedSyncHandler<>(storageSyncHandler)
            .widgetProvider((sm, value) -> {
                var col = Flow.col().leftRel(0.5f).coverChildrenHeight();
                var list = value.getValue();
                if (list.isEmpty()) {
                    return col.child(Text.lang("gtceu.gui.waiting_list_empty").asWidget());
                }
                col.child(Text.lang("gtceu.gui.waiting_list").asWidget().margin(0, 2));
                col.child(
                    new ScrollPreservingGrid(savedScroll)
                        .size(167, 67)
                        .scrollable(new VerticalScrollData())
                        .gridOfSizeWidth(
                            list.size(), 1, (x, y, index) -> Flow.row().coverChildrenHeight()
                                .child(icon.apply(list, index))
                                .child(
                                    Text.dynamic(() -> {
                                        var entry = list.get(index);
                                        return Component
                                            .literal(entry.what().formatAmount(entry.amount(), AmountFormat.FULL))
                                            .append(CommonComponents.SPACE)
                                            .append(entry.what().getDisplayName());
                                    }).asWidget().width(140).marginLeft(3)
                                )
                        )
                );
                return col;
            });

        flow.child(
            new DynamicWidget<>()
                .syncHandler(dynamicHandler)
                .size(167, 80)
        );

        return flow;
    }
}
