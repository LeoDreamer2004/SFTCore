package org.leodreamer.sftcore.common.item.wildcard;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.integration.ae2.gui.AEMuiStyle;

import com.gregtechceu.gtceu.api.mui.IItemUIHolder;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.SingleChildWidget;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.layout.Flow;
import com.mojang.blaze3d.platform.InputConstants;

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
    private static final int COLUMN_WIDTH = 158;
    private static final int COLUMN_GAP = 8;
    private static final int CONTENT_WIDTH = COLUMN_WIDTH * 2 + COLUMN_GAP;

    private final ItemStack stack;
    private final Consumer<ItemStack> onSave;
    private final WildcardPatternLogic logic;
    private WildcardIOEditor input;
    private WildcardIOEditor output;
    private WildcardPatternPreview preview;
    private WildcardMaterialFilter filter;
    private boolean initialized;

    @RegisterLanguage("Save")
    public static final String SAVE_LABEL = "item.sftcore.wildcard_pattern.ui.save";

    @RegisterLanguage("Inputs and outputs must each contain at least one wildcard tag!")
    private static final String TAG_REQUIRED = "item.sftcore.wildcard_pattern.ui.tag_required";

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
            if (!initialized) {
                input.setComponents(data.inputs());
                output.setComponents(data.outputs());
                initialized = true;
            }
            filter.refresh();
            preview.refresh();
        });
        // Recipe transfer only fills the client draft; the Save action remains authoritative.
        syncManager.registerClientSyncedAction(TRANSFER_ACTION, packet -> {
            var data = WildcardPatternData.STREAM_CODEC.decode(packet);
            input.setComponents(data.inputs());
            output.setComponents(data.outputs());
        });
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
            preview.refresh();
            syncManager.callSyncedAction(MATERIAL_ACTION, buffer -> {
                buffer.writeResourceLocation(material.getResourceLocation());
                buffer.writeBoolean(enabled);
            });
        });
        var page = new SingleChildWidget<>().coverChildren();
        var mainPage = Flow.column().background(AEMuiStyle.PANEL).padding(6).childPadding(4).coverChildren();
        preview = new WildcardPatternPreview(
            CONTENT_WIDTH, logic, () -> showPage(page, filter.createWidget(() -> showPage(page, mainPage)))
        );
        input = new WildcardIOEditor(COLUMN_WIDTH);
        output = new WildcardIOEditor(COLUMN_WIDTH);

        var editor = Flow.row().name(EDITOR_NAME).coverChildren().childPadding(COLUMN_GAP)
            .child(input.createWidget(WildcardIOEditor.INPUT_TITLE))
            .child(output.createWidget(WildcardIOEditor.OUTPUT_TITLE))
            .setEnabledIf(widget -> initialized);
        var footer = Flow.row().width(CONTENT_WIDTH).height(18)
            .mainAxisAlignment(Alignment.MainAxis.CENTER)
            .child(createSaveButton(syncManager));
        panel.background(IDrawable.EMPTY)
            .disableHoverBackground()
            .child(page.child(mainPage.child(preview.createWidget()).child(editor).child(footer)))
            .coverChildren();
        return panel;
    }

    private boolean canSave() {
        return initialized && input.hasWildcardTag() && output.hasWildcardTag();
    }

    private ButtonWidget<?> createSaveButton(PanelSyncManager syncManager) {
        return new ButtonWidget<>()
            .size(80, 18)
            .overlay(Text.lang(SAVE_LABEL).scale(0.8f).color(() -> canSave() ? 0xFFFFFFFF : 0xFFA0A0A0))
            .background(
                (context, x, y, width, height, theme) -> (canSave() ? AEMuiStyle.BUTTON : AEMuiStyle.BUTTON_DISABLED)
                    .draw(context, x, y, width, height, theme)
            )
            .hoverBackground(
                (
                    context, x, y, width, height, theme
                ) -> (canSave() ? AEMuiStyle.BUTTON_HOVERED : AEMuiStyle.BUTTON_DISABLED)
                    .draw(context, x, y, width, height, theme)
            )
            .onMousePressed((context, button) -> {
                if (button != InputConstants.MOUSE_BUTTON_LEFT || !canSave()) {
                    return false;
                }
                var data = new WildcardPatternData(
                    input.getComponents(), output.getComponents(), logic.getData().blacklist()
                );
                syncManager
                    .callSyncedAction(SAVE_ACTION, buffer -> WildcardPatternData.STREAM_CODEC.encode(buffer, data));
                input.removeEmpty();
                output.removeEmpty();
                return true;
            })
            .tooltipAutoUpdate(true)
            .tooltipDynamic(tooltip -> {
                if (!canSave()) {
                    tooltip.addLine(Component.translatable(TAG_REQUIRED).withStyle(ChatFormatting.RED));
                }
            });
    }

    private static void showPage(SingleChildWidget<?> page, IWidget content) {
        page.getContext().removeFocus();
        page.child(content);
    }

    public static ButtonWidget<?> createButton(int width, IDrawable label, Runnable action) {
        return AEMuiStyle.button(width, label, action);
    }
}
