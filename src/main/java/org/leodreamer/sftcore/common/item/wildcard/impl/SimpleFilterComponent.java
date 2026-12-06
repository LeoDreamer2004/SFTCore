package org.leodreamer.sftcore.common.item.wildcard.impl;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.item.wildcard.feature.WildcardFilterComponent;
import org.leodreamer.sftcore.common.item.wildcard.handler.GTMaterialHandler;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.layout.Flow;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

@DataGenScanned
public class SimpleFilterComponent extends WildcardFilterComponent {

    public static final Codec<SimpleFilterComponent> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
            GTMaterialHandler.MATERIAL_CODEC.optionalFieldOf("material", Optional.empty())
                .forGetter(component -> Optional.ofNullable(component.material)),
            Codec.BOOL.optionalFieldOf("whitelist", false)
                .forGetter(component -> component.whitelist)
        ).apply(instance, (material, whitelist) -> new SimpleFilterComponent(material.orElse(null), whitelist))
    );

    @Getter
    @Nullable
    private Material material;
    private GTMaterialHandler example;
    private static final int GROUP_BG_WHITE = 0xFF44AAFF;
    private static final int GROUP_BG_BLACK = 0xFF4852FF;

    @RegisterLanguage("Material")
    public static final String LABEL = "item.sftcore.wildcard_pattern.ui.filter.material";

    public static SimpleFilterComponent empty() {
        return new SimpleFilterComponent(null, false);
    }

    public SimpleFilterComponent(@Nullable Material material, boolean whitelist) {
        super(whitelist);
        this.material = material;
    }

    @Override
    public boolean test(Material material) {
        if (this.material == null) {
            return true;
        }
        return whitelist == (this.material == material);
    }

    @Override
    protected void addLineContent(
        Flow row,
        PanelSyncManager syncManager,
        String lineSyncKey
    ) {
        var sampleSyncHandler = registerSampleSlot(
            () -> new GTMaterialHandler(material), GTMaterialHandler.class, syncManager, lineSyncKey
        );
        this.example = sampleSlotHandler(sampleSyncHandler, GTMaterialHandler.class);
        row.child(createSampleSlot(sampleSyncHandler));
        row.child(
            Text.dynamic(() -> Component.literal(getMaterialString(this.example.getMaterial())))
                .asWidget().width(80).height(16)
        );
        row.child(createWhitelistButton(row, syncManager, lineSyncKey));
    }

    @Override
    public void onSave() {
        material = example == null ? material : example.getMaterial();
    }

    @Override
    public Component createTooltip() {
        return whitelistTooltip().append(" ").append(Component.translatable(LABEL))
            .append(Component.literal(" " + getMaterialString(material)).withStyle(ChatFormatting.BLUE));
    }

    @RegisterLanguage("No material")
    private static final String NO_MATERIAL = "item.sftcore.wildcard_pattern.filter.simple.no_material";

    private static String getMaterialString(@Nullable Material material) {
        if (material == null) {
            return Component.translatable(NO_MATERIAL).getString();
        }

        return material.getLocalizedName().getString();
    }

    @Override
    protected int rowColor() {
        return whitelist ? GROUP_BG_WHITE : GROUP_BG_BLACK;
    }
}
