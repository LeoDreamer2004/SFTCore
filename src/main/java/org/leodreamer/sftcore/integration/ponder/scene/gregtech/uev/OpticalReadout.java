package org.leodreamer.sftcore.integration.ponder.scene.gregtech.uev;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.utils.lang.GTCommonComponents;

import net.minecraft.network.chat.Component;

import brachy.modularui.drawable.Rectangle;
import brachy.modularui.drawable.progress.ProgressDrawable;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.utils.Alignment;
import brachy.modularui.widgets.ProgressWidget;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;
import net.createmod.ponder.api.level.PonderLevel;
import org.jetbrains.annotations.Nullable;

import java.util.function.IntSupplier;

import static org.leodreamer.sftcore.api.optics.OpticalBand.IR;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.MASTER_OSCILLATOR_LASER_RECIPES;

final class OpticalReadout {

    private OpticalReadout() {}

    static ModularPanel<?> spectrum() {
        var rows = Flow.column().coverChildren().padding(6).childPadding(2);
        for (var band : OpticalBand.values()) {
            rows.child(
                Flow.row().coverChildren()
                    .child(field(band.label(), 25))
                    .child(field(band.description(), 135))
                    .child(field(Component.literal(band.maxRange() + " m"), 42))
            );
        }
        return new ModularPanel<>("optical_spectrum").background(GTGuiTextures.DISPLAY).child(rows).coverChildren();
    }

    static @Nullable ModularPanel<?> oscillator(
        PonderLevel level, IntSupplier tick, int copies, int overclocks, int flux
    ) {
        var recipe = new PonderGTRecipePanel(MASTER_OSCILLATOR_LASER_RECIPES, SFTCore.id("infrared")).recipe(level);
        if (recipe == null) {
            return null;
        }
        var water = PonderGTRecipePanel.fluid(recipe.getInputContents(FluidRecipeCapability.CAP).getFirst());
        long power = recipe.getInputEUt().getTotalEU() * copies << (overclocks * 2);
        int duration = Math.max(1, recipe.duration >> overclocks);
        var input = Component.literal(copies * water.getAmount() + " mB ").append(water.getHoverName());
        var cost = GTCommonComponents.euPerTick(power).append(" × " + duration + " t");
        var rows = Flow.column().coverChildren().padding(6).childPadding(3)
            .child(field(input, 146)).child(field(cost, 146))
            .child(
                new ProgressWidget().size(146, 5)
                    .texture(
                        new Rectangle().color(0xFF343941), new Rectangle().color(0xFF68D1BB),
                        ProgressDrawable.Direction.RIGHT
                    )
                    .clientValue(() -> (tick.getAsInt() % duration + 1.0) / duration)
            )
            .child(field(new OpticalFlux(IR, flux).display(), 146));
        return new ModularPanel<>("optical_oscillator").background(GTGuiTextures.DISPLAY).child(rows).coverChildren();
    }

    private static TextWidget<?> field(Component value, int width) {
        return new TextWidget<>(value).color(0xFFFFFFFF).size(width, 12).textAlign(Alignment.CenterLeft);
    }
}
