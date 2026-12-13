package org.leodreamer.sftcore.integration.ponder.api.gregtech;

import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.level.material.Fluids;

import brachy.modularui.drawable.progress.ProgressDrawable;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.value.ObjectValue;
import brachy.modularui.widgets.FluidDisplayWidget;
import brachy.modularui.widgets.ProgressWidget;
import brachy.modularui.widgets.layout.Flow;
import net.createmod.ponder.api.level.PonderLevel;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.function.IntSupplier;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public enum PonderBoilerPanel implements ShowMUIInstruction.PanelFactory {

    HEATING,
    DRYING,
    COOLING;

    @Override
    public ModularPanel<?> build(PonderLevel level, IntSupplier tick) {
        // The bronze boiler starts generating steam at 100 out of 500 heat.
        IntSupplier progress = () -> Math.clamp(tick.getAsInt(), 0, 60);
        var row = Flow.row().coverChildren().padding(6).childPadding(6)
            .child(tank(() -> new FluidStack(Fluids.WATER, switch (this) {
                case HEATING -> 100;
                case DRYING -> 100 - progress.getAsInt() * 100 / 60;
                case COOLING -> 0;
            })))
            .child(tank(() -> GTMaterials.Steam.getFluid(switch (this) {
                case HEATING -> Math.max(0, progress.getAsInt() - 12) * 2;
                case DRYING -> 96;
                case COOLING -> 0;
            })))
            .child(
                new ProgressWidget().size(14, 54)
                    .texture(
                        GTGuiTextures.PROGRESS_BAR_BOILER_EMPTY_BRONZE,
                        GTGuiTextures.PROGRESS_BAR_BOILER_HEAT, ProgressDrawable.Direction.UP
                    )
                    .clientValue(() -> switch (this) {
                        case HEATING -> progress.getAsInt() / 60.0;
                        case DRYING -> 1;
                        case COOLING -> 1 - progress.getAsInt() / 60.0;
                    })
            );
        return new ModularPanel<>("ponder_boiler").background(GTGuiTextures.BACKGROUND_BRONZE)
            .child(row).coverChildren();
    }

    private static FluidDisplayWidget tank(Supplier<FluidStack> stack) {
        return new FluidDisplayWidget().size(14, 54).background(GTGuiTextures.FLUID_SLOT)
            .value(new ObjectValue.Dynamic<>(FluidStack.class, stack, null)).capacity(100).displayAmount(false);
    }
}
