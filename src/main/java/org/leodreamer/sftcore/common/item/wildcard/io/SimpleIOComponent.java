package org.leodreamer.sftcore.common.item.wildcard.io;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ExtraCodecs;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import brachy.modularui.widgets.layout.Flow;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class SimpleIOComponent extends WildcardIOComponent {

    public static final Codec<SimpleIOComponent> CODEC = ExtraCodecs.optionalEmptyMap(
        GenericStack.CODEC.validate(
            stack -> stack.amount() > 0 ? DataResult.success(stack) :
                DataResult.error(() -> "Wildcard stack amount must be positive")
        )
    ).xmap(stack -> new SimpleIOComponent(stack.orElse(null)), component -> Optional.ofNullable(component.getStack()));

    @RegisterLanguage("Add Fixed Entry")
    public static final String LABEL = "item.sftcore.wildcard_pattern.ui.io.single";

    @RegisterLanguage("Empty")
    public static final String EMPTY_TOOLTIP = "item.sftcore.wildcard_pattern.tooltip.empty";

    @Nullable
    private AEKey key;

    public SimpleIOComponent(@Nullable GenericStack stack) {
        super(stack == null ? 1 : stack.amount());
        key = stack == null ? null : stack.what();
    }

    private @Nullable GenericStack getStack() {
        return key == null ? null : new GenericStack(key, getAmount());
    }

    @Override
    protected boolean setSample(@Nullable AEKey stack) {
        key = stack;
        return true;
    }

    @Override
    protected @Nullable AEKey createSample() {
        return key;
    }

    @Override
    protected void addLineContent(Flow row) {
        addAmountField(row, 80);
    }

    @Override
    protected int rowColor() {
        return 0xFF337777;
    }

    @Override
    public String id() {
        return "simple";
    }

    @Override
    public SimpleIOComponent copy() {
        return new SimpleIOComponent(getStack());
    }

    @Override
    public boolean isEmpty() {
        return key == null;
    }

    @Override
    public @Nullable GenericStack apply(Material material) {
        return getStack();
    }

    @Override
    public Component createTooltip() {
        var stack = getStack();
        if (stack == null) {
            return Component.translatable(EMPTY_TOOLTIP).withStyle(ChatFormatting.GRAY);
        }
        return stack.what().getDisplayName().copy().withStyle(ChatFormatting.YELLOW)
            .append(Component.literal(" x " + stack.amount()).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return this == other || other instanceof SimpleIOComponent component &&
            Objects.equals(getStack(), component.getStack());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getStack());
    }
}
