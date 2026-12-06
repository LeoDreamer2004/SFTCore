package org.leodreamer.sftcore.common.item.wildcard.feature;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.Color;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.value.sync.StringSyncValue;
import brachy.modularui.widgets.ToggleButton;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import lombok.Getter;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

@DataGenScanned
public abstract class WildcardFilterComponent extends WildcardComponentUI implements Predicate<Material> {

    @Getter
    protected boolean whitelist;

    protected WildcardFilterComponent(boolean whitelist) {
        this.whitelist = whitelist;
    }

    @RegisterLanguage("[Whitelist]")
    private static final String WHITELIST_KEY = "item.sftcore.wildcard_pattern.tooltip.filter.whitelist";

    @RegisterLanguage("[Blacklist]")
    private static final String BLACKLIST_KEY = "item.sftcore.wildcard_pattern.tooltip.filter.blacklist";

    @RegisterLanguage("Whitelist")
    private static final String WHITELIST_BUTTON_TOOLTIP = "item.sftcore.wildcard_pattern.ui.filter.whitelist";

    @RegisterLanguage("Blacklist")
    private static final String BLACKLIST_BUTTON_TOOLTIP = "item.sftcore.wildcard_pattern.ui.filter.blacklist";

    public MutableComponent whitelistTooltip() {
        return Component.translatable(isWhitelist() ? WHITELIST_KEY : BLACKLIST_KEY)
            .withStyle(ChatFormatting.GRAY);
    }

    protected IWidget createWhitelistButton(Flow row, PanelSyncManager syncManager, String key) {
        var whitelistValue = syncManager.getOrCreateSyncHandler(
            key + "_whitelist", BooleanSyncValue.class,
            () -> new BooleanSyncValue(this::isWhitelist, value -> whitelist = value).allowC2S()
        );
        whitelistValue.setChangeListener(() -> row.background(rowBackground()));
        return new ToggleButton().size(14)
            .value(whitelistValue)
            .overlay(false, Text.str("B").scale(0.65f))
            .overlay(true, Text.str("W").scale(0.65f))
            .tooltipDynamic(
                tooltip -> tooltip.addLine(
                    Text.lang(whitelist ? WHITELIST_BUTTON_TOOLTIP : BLACKLIST_BUTTON_TOOLTIP)
                )
            );
    }

    protected TextFieldWidget detailField(
        Supplier<String> getter,
        Consumer<String> setter,
        PanelSyncManager syncManager,
        String key
    ) {
        return new TextFieldWidget()
            .size(84, 16)
            .value(
                syncManager.getOrCreateSyncHandler(
                    key + "_detail", StringSyncValue.class,
                    () -> new StringSyncValue(getter, setter).allowC2S()
                )
            )
            .setMaxLength(96)
            .autoUpdateOnChange(true)
            .setTextAlignment(Alignment.Center)
            .setTextColor(Color.WHITE.main);
    }
}
