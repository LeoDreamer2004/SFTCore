package org.leodreamer.sftcore.integration.ponder.api.gregtech;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.item.capability.ElectricItem;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import brachy.modularui.drawable.Rectangle;
import brachy.modularui.drawable.progress.ProgressDrawable;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.ObjectValue;
import brachy.modularui.widgets.ItemDisplayWidget;
import brachy.modularui.widgets.ProgressWidget;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;
import net.createmod.ponder.api.level.PonderLevel;

import java.util.function.IntSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

/** A short snapshot of the LV machine's buffer at a constant net EU/t. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record PonderEnergyBuffer(int initial, int net) implements ShowMUIInstruction.PanelFactory {

    @Override
    public ModularPanel<?> build(PonderLevel level, IntSupplier tick) {
        return panel(tick, (int) GTValues.V[GTValues.LV] * 64, 94, Flow.column());
    }

    public ShowMUIInstruction.PanelFactory withBatteries(ItemLike cell, int count) {
        return (level, tick) -> {
            var stack = new ItemStack(cell);
            if (!(GTCapabilityHelper.getElectricItem(stack) instanceof ElectricItem battery)) {
                return null;
            }
            int capacity = Math.toIntExact(battery.getMaxCharge() * count);
            var value = new ObjectValue.Dynamic<>(ItemStack.class, () -> {
                battery.setCharge(stored(tick, capacity) / count);
                return stack;
            }, null);
            var slots = Flow.row().coverChildren();
            for (int i = 0; i < 4; i++) {
                var slot = new ItemDisplayWidget().background(GTGuiTextures.SLOT);
                slots.child(i < count ? slot.item(value) : slot.item(ItemStack.EMPTY));
            }
            return panel(tick, capacity, 118, Flow.column().child(slots));
        };
    }

    private int stored(IntSupplier tick, int capacity) {
        return Math.clamp(initial + (long) net * tick.getAsInt(), 0, capacity);
    }

    private ModularPanel<?> panel(IntSupplier tick, int capacity, int width, Flow column) {
        column.coverChildren().padding(5)
            .child(
                new TextWidget<>(() -> Component.literal(stored(tick, capacity) + " / " + capacity + " EU"))
                    .size(width, 12).textAlign(Alignment.Center)
            )
            .child(
                new ProgressWidget().size(width, 8)
                    .texture(
                        new Rectangle().color(0xFF343941),
                        new Rectangle().verticalGradient(0xFFFFEC75, 0xFFE49A14), ProgressDrawable.Direction.RIGHT
                    )
                    .clientValue(() -> stored(tick, capacity) / (double) capacity)
            );
        return new ModularPanel<>("ponder_energy").background(GTGuiTextures.BACKGROUND).child(column).coverChildren();
    }
}
