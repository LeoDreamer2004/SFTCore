package org.leodreamer.sftcore.integration.ponder.api.gregtech;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;

import brachy.modularui.screen.ModularPanel;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.ObjectValue;
import brachy.modularui.widgets.FluidDisplayWidget;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;
import net.createmod.ponder.api.level.PonderLevel;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.function.IntSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

/** Slow down one ten-tick steam cycle, with equal starting volumes on both sides. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record PonderTurbinePanel(int workTicks) implements ShowMUIInstruction.PanelFactory {

    private static final int CAPACITY = 2560;

    @Override
    public ModularPanel<?> build(PonderLevel level, IntSupplier tick) {
        var row = Flow.row().coverChildren().padding(5).childPadding(6)
            .child(turbine(GTValues.LV, tick)).child(turbine(GTValues.MV, tick));
        return new ModularPanel<>("ponder_turbines").background(GTGuiTextures.BACKGROUND).child(row).coverChildren();
    }

    private Flow turbine(int tier, IntSupplier tick) {
        int power = (int) GTValues.V[tier];
        IntSupplier remaining = () -> CAPACITY - 2 * power * 10 * Math.clamp(tick.getAsInt(), 0, workTicks) / workTicks;
        var steam = new ObjectValue.Dynamic<>(
            FluidStack.class, () -> GTMaterials.Steam.getFluid(remaining.getAsInt()), null
        );
        return Flow.column().coverChildren()
            .child(new TextWidget<>(GTValues.VN[tier] + " " + power + " EU/t").size(70, 12).textAlign(Alignment.Center))
            .child(
                new FluidDisplayWidget().size(70, 30).background(GTGuiTextures.FLUID_SLOT)
                    .value(steam).capacity(CAPACITY).displayAmount(false)
            )
            .child(
                new TextWidget<>(() -> Component.literal(remaining.getAsInt() + " mB")).size(70, 12)
                    .textAlign(Alignment.Center)
            );
    }
}
