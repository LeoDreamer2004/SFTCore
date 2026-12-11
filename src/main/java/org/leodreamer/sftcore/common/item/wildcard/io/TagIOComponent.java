package org.leodreamer.sftcore.common.item.wildcard.io;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.integration.ae2.item.GenericGTTag;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.Color;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class TagIOComponent extends WildcardIOComponent {

    public static final Codec<TagIOComponent> CODEC = RecordCodecBuilder.<TagIOComponent>create(
        instance -> instance.group(
            GenericGTTag.CODEC.optionalFieldOf("tag", GenericGTTag.EMPTY).forGetter(component -> component.tag),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("amount", 1).forGetter(TagIOComponent::getTagAmount)
        ).apply(instance, TagIOComponent::new)
    ).validate(component -> {
        var tag = component.tag;
        boolean valid = tag.equals(GenericGTTag.EMPTY) || switch (tag.type()) {
            case ITEM -> tag.itemTag() != null;
            case FLUID -> ResourceLocation.tryParse(tag.value()) != null && tag.fluidTag() != null;
        };
        return valid ? DataResult.success(component) : DataResult.error(() -> "Unknown wildcard tag: " + tag.value());
    });

    @RegisterLanguage("Add Wildcard Tag")
    public static final String LABEL = "item.sftcore.wildcard_pattern.ui.io.tag";

    private GenericGTTag tag;

    public TagIOComponent(GenericGTTag tag, int amount) {
        super(amount);
        this.tag = tag;
    }

    private int getTagAmount() {
        return (int) Math.min(Integer.MAX_VALUE, getAmount());
    }

    @Override
    protected boolean setSample(@Nullable AEKey stack) {
        var value = GenericGTTag.fromKey(stack);
        if (stack != null && value.equals(GenericGTTag.EMPTY)) {
            return false;
        }
        tag = value;
        return true;
    }

    @Override
    protected @Nullable AEKey createSample() {
        if (!tag.equals(GenericGTTag.EMPTY)) {
            var iron = tag.toGenericStack(GTMaterials.Iron.value(), 1);
            if (iron != null) {
                return iron.what();
            }
            for (var material : GTRegistries.MATERIALS) {
                var stack = tag.toGenericStack(material, 1);
                if (stack != null) {
                    return stack.what();
                }
            }
        }
        return null;
    }

    @Override
    protected void addLineContent(Flow row) {
        row.child(
            new TextWidget<>(Text.dynamic(() -> TagTranslation.translate(tag)))
                .size(38, 16).maxWidth(38).textAlign(Alignment.Center).color(Color.WHITE.main)
                .tooltipDynamic(tooltip -> tooltip.addLine(Text.dynamic(() -> TagTranslation.translate(tag))))
        );
        addAmountField(row, 50);
    }

    @Override
    protected int rowColor() {
        return 0xFF9933FF;
    }

    @Override
    public String id() {
        return "tag_prefix";
    }

    @Override
    public TagIOComponent copy() {
        return new TagIOComponent(tag, getTagAmount());
    }

    @Override
    public boolean isEmpty() {
        return tag.equals(GenericGTTag.EMPTY);
    }

    @Override
    public @Nullable GenericStack apply(Material material) {
        return isEmpty() ? null : tag.toGenericStack(material, getTagAmount());
    }

    @Override
    public Component createTooltip() {
        return TagTranslation.translate(tag).withStyle(ChatFormatting.LIGHT_PURPLE)
            .append(Component.literal(" x " + getTagAmount()).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return this == other || other instanceof TagIOComponent component && tag.equals(component.tag) &&
            getTagAmount() == component.getTagAmount();
    }

    @Override
    public int hashCode() {
        return Objects.hash(tag, getTagAmount());
    }
}
