package org.leodreamer.sftcore.common.item.wildcard;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.integration.ae2.gui.AEMuiStyle;

import com.gregtechceu.gtceu.api.mui.IItemUIHolder;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.SingleChildWidget;
import brachy.modularui.widgets.ButtonWidget;

import java.util.function.Consumer;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class WildcardPatternUIProvider implements IItemUIHolder {

    public static final String PANEL_NAME = "wildcard_pattern";
    public static final String EDITOR_NAME = "wildcard_pattern_editor";
    public static final String TRANSFER_ACTION = "wildcard_pattern_transfer";
    private static final String SAVE_ACTION = "wildcard_pattern_save";
    private static final String DATA_ACTION = "wildcard_pattern_data";
    private static final String MATERIAL_ACTION = "wildcard_pattern_material";

    private final ItemStack stack;
    private final Consumer<ItemStack> onSave;
    private final WildcardPatternLogic logic;
    private WildcardPatternEditor editor;
    private WildcardMaterialFilter filter;
    private IWidget mainPage;

    @RegisterLanguage("Save")
    public static final String SAVE_LABEL = "item.sftcore.wildcard_pattern.ui.save";

    @RegisterLanguage("Inputs and outputs must each contain at least one wildcard tag!")
    static final String TAG_REQUIRED = "item.sftcore.wildcard_pattern.ui.tag_required";

    public WildcardPatternUIProvider(ItemStack stack, Consumer<ItemStack> onSave) {
        this.stack = stack;
        this.onSave = onSave;
        this.logic = WildcardPatternLogic.on(stack);
    }

    @Override
    public ModularPanel<?> buildUI(
        PlayerInventoryGuiData<?> guiData, PanelSyncManager syncManager, UISettings settings
    ) {
        syncManager.registerServerSyncedAction(SAVE_ACTION, packet -> {
            var data = WildcardPatternData.STREAM_CODEC.decode(packet);
            logic.setData(new WildcardPatternData(data.inputs(), data.outputs(), logic.getData().blacklist()));
            onSave.accept(stack);
            syncManager.callSyncedAction(
                DATA_ACTION, buffer -> WildcardPatternData.STREAM_CODEC.encode(buffer, logic.getData())
            );
        });
        syncManager.registerServerSyncedAction(MATERIAL_ACTION, packet -> {
            var material = GTRegistries.MATERIALS.get(packet.readResourceLocation());
            boolean enabled = packet.readBoolean();
            if (material == null || !logic.setMaterialEnabled(material, enabled)) {
                return;
            }
            onSave.accept(stack);
            syncManager.callSyncedAction(
                DATA_ACTION, buffer -> WildcardPatternData.STREAM_CODEC.encode(buffer, logic.getData())
            );
        });
        syncManager.registerClientSyncedAction(DATA_ACTION, packet -> {
            var data = WildcardPatternData.STREAM_CODEC.decode(packet);
            logic.setData(data);
            filter.refresh();
            editor.refresh();
        });
        // Recipe transfer only fills the client draft; the Save action remains authoritative.
        syncManager.registerClientSyncedAction(
            TRANSFER_ACTION, packet -> editor.setDraft(WildcardPatternData.STREAM_CODEC.decode(packet))
        );
        var panel = new ModularPanel<>(PANEL_NAME);
        if (!syncManager.isClient()) {
            syncManager.addOpenListener(
                player -> syncManager.callSyncedAction(
                    DATA_ACTION, buffer -> WildcardPatternData.STREAM_CODEC.encode(buffer, logic.getData())
                )
            );
            return panel;
        }

        filter = new WildcardMaterialFilter(logic, (material, enabled) -> {
            editor.refresh();
            syncManager.callSyncedAction(MATERIAL_ACTION, buffer -> {
                buffer.writeResourceLocation(material.getResourceLocation());
                buffer.writeBoolean(enabled);
            });
        });
        var page = new SingleChildWidget<>().coverChildren();
        editor = new WildcardPatternEditor(
            logic, () -> showPage(page, filter.createWidget(() -> showPage(page, mainPage)))
        );
        mainPage = editor.createWidget(
            data -> syncManager
                .callSyncedAction(SAVE_ACTION, buffer -> WildcardPatternData.STREAM_CODEC.encode(buffer, data))
        );
        panel.background(IDrawable.EMPTY).disableHoverBackground().child(page.child(mainPage)).coverChildren();
        return panel;
    }

    private static void showPage(SingleChildWidget<?> page, IWidget content) {
        page.getContext().removeFocus();
        page.child(content);
    }

    public static ButtonWidget<?> createButton(int width, IDrawable label, Runnable action) {
        return AEMuiStyle.button(width, label, action);
    }
}
