package org.leodreamer.sftcore.common.item.advterminal;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.item.advterminal.AdvTerminalSettings.Option;
import org.leodreamer.sftcore.util.TagUtils;

import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.drawable.Icon;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.Color;
import brachy.modularui.value.StringValue;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.InteractionSyncHandler;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.ListWidget;
import brachy.modularui.widgets.ToggleButton;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class AdvTerminalUI {

    private AdvTerminalUI() {}

    @RegisterLanguage("§bAdvanced Terminal")
    private static final String TITLE = "item.sftcore.advanced_terminal.setting.title";

    @RegisterLanguage("Number of repetitions of the structure")
    private static final String REPEAT_LABEL = "item.sftcore.advanced_terminal.setting.1";

    @RegisterLanguage(
        "Used to set the number of repetitions for the placement of repeating parts in structures like distillation towers, assembly lines, etc."
    )
    private static final String REPEAT_TOOLTIP = "item.sftcore.advanced_terminal.setting.1.tooltip";

    @RegisterLanguage("No Hatch mode")
    private static final String NO_HATCH_LABEL = "item.sftcore.advanced_terminal.setting.2";

    @RegisterLanguage("Skip optional hatches and buses. Positions that require a part are still filled.")
    private static final String NO_HATCH_TOOLTIP = "item.sftcore.advanced_terminal.setting.2.tooltip";

    @RegisterLanguage("Replace mode")
    private static final String REPLACE_LABEL = "item.sftcore.advanced_terminal.setting.3";

    @RegisterLanguage("Replace existing tiered blocks with the selected tiers where the structure allows it.")
    private static final String REPLACE_TOOLTIP = "item.sftcore.advanced_terminal.setting.3.tooltip";

    @RegisterLanguage("Use AE Items")
    private static final String USE_AE_LABEL = "item.sftcore.advanced_terminal.setting.4";

    @RegisterLanguage("Use materials from a linked wireless terminal before searching your inventory.")
    private static final String USE_AE_TOOLTIP = "item.sftcore.advanced_terminal.setting.4.tooltip";

    @RegisterLanguage("Mirror Building")
    private static final String FLIP_LABEL = "item.sftcore.advanced_terminal.setting.5";

    @RegisterLanguage("Mirror the structure for both preview and construction.")
    private static final String FLIP_TOOLTIP = "item.sftcore.advanced_terminal.setting.5.tooltip";

    @RegisterLanguage("Dismantle mode")
    private static final String DEMOLITION_LABEL = "item.sftcore.advanced_terminal.setting.6";

    @RegisterLanguage("Dismantle matching blocks within the configured repetitions. The controller stays in place.")
    private static final String DEMOLITION_TOOLTIP = "item.sftcore.advanced_terminal.setting.6.tooltip";

    public static ModularPanel<?> build(ItemStack stack, PanelSyncManager syncManager) {
        return ModularPanel.defaultPanel("advanced_terminal", 176, 226).background(GTGuiTextures.BACKGROUND).child(
            Flow.column().margin(7).childPadding(3).widthRel(1).heightRel(1)
                .child(Text.lang(TITLE).asWidget().horizontalCenter().marginBottom(3))
                .child(createNumberRow(stack, syncManager))
                .child(createToggleRow(stack, syncManager, Option.NO_HATCH, NO_HATCH_LABEL, NO_HATCH_TOOLTIP))
                .child(createToggleRow(stack, syncManager, Option.REPLACE, REPLACE_LABEL, REPLACE_TOOLTIP))
                .child(createToggleRow(stack, syncManager, Option.USE_AE, USE_AE_LABEL, USE_AE_TOOLTIP))
                .child(createToggleRow(stack, syncManager, Option.FLIP, FLIP_LABEL, FLIP_TOOLTIP))
                .child(
                    createToggleRow(stack, syncManager, Option.DISMANTLE, DEMOLITION_LABEL, DEMOLITION_TOOLTIP)
                )
                .child(createTierBlockList(stack, syncManager))
        );
    }

    private static IWidget createNumberRow(ItemStack stack, PanelSyncManager syncManager) {
        var value = new IntSyncValue(
            () -> AdvTerminalSettings.repeats(TagUtils.getTag(stack)), v -> AdvTerminalSettings.setRepeats(stack, v)
        ).allowC2S();
        syncManager.syncValue(AdvTerminalSettings.REPEATS, value);
        return Flow.row().widthRel(1).height(20)
            .child(Text.lang(REPEAT_LABEL).asWidget().expanded().tooltip(t -> t.addLine(Text.lang(REPEAT_TOOLTIP))))
            .child(
                new TextFieldWidget().width(42).height(18)
                    .value(new StringValue.Dynamic(value::getStringValue, value::setStringValue))
                    .setNumbers(0, AdvTerminalSettings.MAX_REPEATS)
                    .setTextAlignment(Alignment.Center).setTextColor(Color.WHITE.main)
            );
    }

    private static IWidget createToggleRow(
        ItemStack stack, PanelSyncManager syncManager, Option option, String labelKey, String tooltipKey
    ) {
        var value = new BooleanSyncValue(
            () -> option.read(TagUtils.getTag(stack)), v -> option.write(stack, v)
        ).allowC2S();
        syncManager.syncValue(option.getKey(), value);
        return Flow.row().widthRel(1).height(18)
            .child(Text.lang(labelKey).asWidget().expanded().tooltip(t -> t.addLine(Text.lang(tooltipKey)))).child(
                new ToggleButton().size(18).value(value).background(GuiTextures.MC_BUTTON)
                    .background(true, GuiTextures.MC_BUTTON_PRESSED).overlay(
                        Text.dynamic(() -> Component.translatable(value.getBoolValue() ? "options.on" : "options.off"))
                            .fallbackStyle(ChatFormatting.WHITE).scale(0.55f)
                    )
            );
    }

    private static IWidget createTierBlockList(ItemStack stack, PanelSyncManager syncManager) {
        var list = new ListWidget<>().widthRel(1).height(68).childSeparator(Icon.EMPTY_2PX)
            .crossAxisAlignment(Alignment.CrossAxis.START).background(GTGuiTextures.DISPLAY);
        for (var category : TierBlockCategory.values()) {
            if (!category.getBlocks().isEmpty()) {
                list.child(createTierBlockRow(stack, syncManager, category));
            }
        }
        return list;
    }

    private static IWidget createTierBlockRow(
        ItemStack stack, PanelSyncManager syncManager, TierBlockCategory category
    ) {
        var value = new IntSyncValue(
            () -> AdvTerminalSettings.tier(TagUtils.getTag(stack), category),
            v -> AdvTerminalSettings.setTier(stack, category, v)
        ).allowC2S();
        syncManager.syncValue("tier_block_" + category.getId(), value);
        return Flow.row().widthRel(1).height(18).child(Text.lang(category.getLabel()).asWidget().expanded())
            .child(new ButtonWidget<>().size(42, 18).overlay(Text.dynamic(() -> {
                int tier = value.getIntValue();
                return Component.literal(tier <= 0 ? "-" : Integer.toString(tier));
            }).fallbackStyle(ChatFormatting.WHITE))
                .syncHandler(new InteractionSyncHandler().setOnMousePressed(mouse -> {
                    int tier = value.getIntValue();
                    value.setIntValue(tier >= category.getBlocks().size() ? 0 : tier + 1, true, true);
                }))
            );
    }
}
