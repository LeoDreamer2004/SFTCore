package org.leodreamer.sftcore.integration.ponder.api.gregtech;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.recipe.OverclockingLogic;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.MethodsReturnNonnullByDefault;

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

import javax.annotation.ParametersAreNonnullByDefault;

/** Compare one batch at successive voltages, using the recipe synced by the server. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record PonderOverclockPanel(PonderGTRecipePanel base, OverclockingLogic logic, int lastTier)
    implements ShowMUIInstruction.PanelFactory {

    @Override
    public @Nullable ModularPanel<?> build(PonderLevel level, IntSupplier tick) {
        var recipe = base.recipe(level);
        if (recipe == null) {
            return null;
        }
        long power = recipe.getInputEUt().getTotalEU();
        int firstTier = GTUtil.getTierByVoltage(power);
        var column = Flow.column().coverChildren().padding(6).childPadding(3);
        for (int tier = firstTier; tier <= lastTier; tier++) {
            var params = new OverclockingLogic.OCParams(power, recipe.duration, tier - firstTier, 1);
            var result = logic.runOverclockingLogic(params, GTValues.V[tier]).toModifier().apply(recipe);
            if (result == null) {
                continue;
            }
            long eut = result.getInputEUt().getTotalEU();
            int duration = result.duration;
            String equation = GTValues.VN[tier] + "   " + eut + " EU/t × " + duration + " t = " +
                FormattingUtil.formatNumbers(eut * duration) + " EU";
            column.child(new TextWidget<>(equation).size(196, 11).textAlign(Alignment.CenterLeft))
                .child(
                    new ProgressWidget().size(196, 6)
                        .texture(
                            new Rectangle().color(0xFF343941), new Rectangle().color(0xFF68D1BB),
                            ProgressDrawable.Direction.RIGHT
                        )
                        .clientValue(
                            () -> Math.clamp(
                                (tick.getAsInt() - base.insertTicks()) * (double) recipe.duration /
                                    (base.workTicks() * duration),
                                0.0, 1.0
                            )
                        )
                );
        }
        return new ModularPanel<>("ponder_overclock").background(GTGuiTextures.BACKGROUND).child(column)
            .coverChildren();
    }
}
