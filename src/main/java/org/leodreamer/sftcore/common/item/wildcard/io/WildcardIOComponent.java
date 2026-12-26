package org.leodreamer.sftcore.common.item.wildcard.io;

import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternUIProvider;
import org.leodreamer.sftcore.integration.ae2.gui.AEIngredientSlot;
import org.leodreamer.sftcore.integration.ae2.gui.AEMuiStyle;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.client.gui.Icon;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.StringValue;
import brachy.modularui.widget.EmptyWidget;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.layout.Flow;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.regex.Pattern;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public abstract class WildcardIOComponent {

    public static final Codec<WildcardIOComponent> CODEC = Codec.STRING.partialDispatch(
        "id", component -> DataResult.success(component.id()),
        id -> switch (id) {
            case "simple" -> DataResult.success(SimpleIOComponent.CODEC.fieldOf("value"));
            case "tag_prefix" -> DataResult.success(TagIOComponent.CODEC.fieldOf("value"));
            default -> DataResult.error(() -> "Unknown wildcard IO component: " + id);
        }
    );

    private static final Pattern AMOUNT_PATTERN = Pattern.compile("[0-9]*");

    private String amount;
    @Nullable
    private AEKey sample;

    protected WildcardIOComponent(long amount) {
        this.amount = Long.toString(amount);
    }

    public final ParentWidget<?> createEditor(Consumer<WildcardIOComponent> onRemove) {
        sample = createSample();
        var label = createLabel();
        label.resizer().expanded(true);
        var row = Flow.row().widthRel(1).height(23).padding(3, 3, 3, 2).childPadding(2)
            .crossAxisAlignment(Alignment.CrossAxis.CENTER)
            .background(AEMuiStyle.BUTTON_DISABLED.withColorOverride(rowColor()))
            .child(new AEIngredientSlot(() -> sample, stack -> {
                var key = stack == null ? null : stack.what();
                if (setSample(key)) {
                    sample = key;
                }
            }))
            .child(label)
            .child(Text.str("×").asWidget().size(7, 16).textAlign(Alignment.Center).color(0xFFCCCCCC))
            .child(
                AEMuiStyle.textField().size(50, 16)
                    .value(new StringValue.Dynamic(() -> amount, value -> amount = value))
                    .setPattern(AMOUNT_PATTERN).setMaxLength(18).autoUpdateOnChange(true)
                    .setTextAlignment(Alignment.Center)
            )
            .child(
                WildcardPatternUIProvider.createButton(
                    14, AEMuiStyle.icon(Icon.CLEAR).asIcon().size(8), () -> onRemove.accept(this)
                ).height(14)
            );
        return new ParentWidget<>().widthRel(1).height(24).child(row);
    }

    public abstract String id();

    public abstract WildcardIOComponent copy();

    public abstract boolean isEmpty();

    public abstract @Nullable GenericStack apply(Material material);

    public abstract Component createTooltip();

    protected abstract boolean setSample(@Nullable AEKey stack);

    protected abstract @Nullable AEKey createSample();

    protected IWidget createLabel() {
        return new EmptyWidget();
    }

    protected abstract int rowColor();

    protected final long getAmount() {
        try {
            return Math.max(1, Long.parseLong(amount));
        } catch (NumberFormatException ignored) {
            return 1;
        }
    }
}
