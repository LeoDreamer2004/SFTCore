package org.leodreamer.sftcore.common.item.wildcard;

import org.leodreamer.sftcore.integration.ae2.gui.AEMuiStyle;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.utils.Alignment;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.layout.Flow;
import com.mojang.blaze3d.platform.InputConstants;

import java.util.function.Consumer;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.item.wildcard.WildcardPatternUIProvider.EDITOR_NAME;
import static org.leodreamer.sftcore.common.item.wildcard.WildcardPatternUIProvider.SAVE_LABEL;
import static org.leodreamer.sftcore.common.item.wildcard.WildcardPatternUIProvider.TAG_REQUIRED;

/** The editor owns the draft. Only the saved pattern feeds the preview. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class WildcardPatternEditor {

    private static final int COLUMN_WIDTH = 158;
    private static final int COLUMN_GAP = 8;
    private static final int CONTENT_WIDTH = COLUMN_WIDTH * 2 + COLUMN_GAP;

    private final WildcardIOEditor input = new WildcardIOEditor(COLUMN_WIDTH);
    private final WildcardIOEditor output = new WildcardIOEditor(COLUMN_WIDTH);
    private final WildcardPatternLogic logic;
    private final WildcardPatternPreview preview;
    private boolean initialized;

    public WildcardPatternEditor(WildcardPatternLogic logic, Runnable openFilter) {
        this.logic = logic;
        preview = new WildcardPatternPreview(CONTENT_WIDTH, logic, openFilter);
    }

    public void refresh() {
        if (!initialized) {
            setDraft(logic.getData());
            initialized = true;
        }
        preview.refresh();
    }

    public void setDraft(WildcardPatternData data) {
        input.setComponents(data.inputs());
        output.setComponents(data.outputs());
    }

    public IWidget createWidget(Consumer<WildcardPatternData> save) {
        var editor = Flow.row().name(EDITOR_NAME).coverChildren().childPadding(COLUMN_GAP)
            .child(input.createWidget(WildcardIOEditor.INPUT_TITLE))
            .child(output.createWidget(WildcardIOEditor.OUTPUT_TITLE))
            .setEnabledIf(widget -> initialized);
        var footer = Flow.row().width(CONTENT_WIDTH).height(18)
            .mainAxisAlignment(Alignment.MainAxis.CENTER)
            .child(createSaveButton(save));
        return Flow.column().background(AEMuiStyle.PANEL).padding(6).childPadding(4).coverChildren()
            .child(preview.createWidget()).child(editor).child(footer);
    }

    private boolean canSave() {
        return initialized && input.hasWildcardTag() && output.hasWildcardTag();
    }

    private ButtonWidget<?> createSaveButton(Consumer<WildcardPatternData> save) {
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
                save.accept(data);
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
}
