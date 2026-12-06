package org.leodreamer.sftcore.common.item.wildcard.feature;

import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternUIProvider;
import org.leodreamer.sftcore.common.item.wildcard.gui.WildcardSampleSlot;
import org.leodreamer.sftcore.common.item.wildcard.gui.WildcardSampleSyncValue;

import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.network.chat.Component;

import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.UITexture;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.EmptyWidget;
import brachy.modularui.widgets.layout.Flow;

import java.util.function.Supplier;

public abstract class WildcardComponentUI {

    /**
     * Add the content to the UI line
     */
    protected abstract void addLineContent(
        Flow row,
        PanelSyncManager syncManager,
        String lineSyncKey
    );

    /**
     * Background of this line
     */
    protected abstract int rowColor();

    protected UITexture rowBackground() {
        return GTGuiTextures.BUTTON.withColorOverride(rowColor());
    }

    /**
     * Generate a tooltip to the wildcard item
     */
    public abstract Component createTooltip();

    /**
     * Save callback
     */
    public void onSave() {}

    public IWidget createLine(
        Runnable onRemove,
        PanelSyncManager syncManager,
        String lineSyncKey
    ) {
        var row = Flow.row()
            .width(WildcardPatternUIProvider.ROW_WIDTH)
            .height(24)
            .padding(3)
            .childPadding(2)
            .background(rowBackground());

        // content
        addLineContent(row, syncManager, lineSyncKey);

        // stretch
        var spacer = new EmptyWidget();
        spacer.resizer().expanded(true);
        row.child(spacer);

        // remove
        var remove = WildcardPatternUIProvider.createButton(14, GTGuiTextures.BUTTON_CLEAR_GRID, onRemove)
            .height(14)
            .background(GTGuiTextures.BUTTON)
            .hoverBackground(GTGuiTextures.BUTTON);
        row.child(remove);
        return row;
    }

    protected <T extends CustomItemStackHandler> WildcardSampleSyncValue registerSampleSlot(
        Supplier<T> sampleSlot,
        Class<T> handlerType,
        PanelSyncManager syncManager,
        String lineSyncKey
    ) {
        var handler = syncManager.getOrCreateSyncHandler(
            lineSyncKey + "_" + handlerType.getSimpleName(),
            WildcardSampleSyncValue.class,
            () -> new WildcardSampleSyncValue(sampleSlot.get())
        );
        var itemHandler = handler.getStorage();
        if (!handlerType.isInstance(itemHandler)) {
            throw new IllegalStateException(
                "Sample slot " + lineSyncKey + " expected " + handlerType.getName() +
                    ", got " + itemHandler.getClass().getName()
            );
        }
        return handler;
    }

    protected <T extends CustomItemStackHandler> T sampleSlotHandler(
        WildcardSampleSyncValue syncHandler,
        Class<T> handlerType
    ) {
        return handlerType.cast(syncHandler.getStorage());
    }

    protected IWidget createSampleSlot(WildcardSampleSyncValue syncHandler) {
        return new WildcardSampleSlot(syncHandler);
    }
}
