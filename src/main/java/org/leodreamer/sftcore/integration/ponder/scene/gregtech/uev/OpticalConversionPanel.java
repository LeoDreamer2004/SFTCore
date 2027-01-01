package org.leodreamer.sftcore.integration.ponder.scene.gregtech.uev;

import org.leodreamer.sftcore.api.optics.OpticalBand;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.utils.lang.GTCommonComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import brachy.modularui.screen.ModularPanel;
import brachy.modularui.utils.Alignment;
import brachy.modularui.widgets.TextWidget;

import java.util.function.IntSupplier;

import static com.gregtechceu.gtceu.api.GTValues.V;
import static com.gregtechceu.gtceu.api.GTValues.ZPM;
import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;
import static org.leodreamer.sftcore.api.optics.OpticalBand.IR;
import static org.leodreamer.sftcore.api.optics.OpticalFlux.SOURCE_FLUX;

final class OpticalConversionPanel {

    static final int ADJUST_TICK = 45;

    private OpticalConversionPanel() {}

    static ModularPanel<?> weights(IntSupplier tick) {
        var panel = new ModularPanel<>("ponder_optical_weights").size(178, 96).background(GTGuiTextures.DISPLAY);
        panel.child(header("side", 6, 34)).child(header("port", 40, 40))
            .child(header("flux", 80, 50)).child(header("weight", 130, 42));

        // As in the controller UI, the directions are relative to a player facing the machine.
        row(panel, 18, FRONT, IO.IN, () -> SOURCE_FLUX);
        row(panel, 36, RIGHT, IO.OUT, () -> tick.getAsInt() < ADJUST_TICK ? 32 : 16);
        row(panel, 54, BACK, IO.NONE, () -> 0);
        row(panel, 72, LEFT, IO.OUT, () -> tick.getAsInt() < ADJUST_TICK ? 32 : 48);
        panel.child(
            new TextWidget<>("1").color(0xFFFFFFFF).size(40, 16).pos(131, 36)
                .background(GTGuiTextures.SLOT_DARK).textAlign(Alignment.Center)
        );
        panel.child(
            new TextWidget<>(
                () -> tick.getAsInt() < ADJUST_TICK ?
                    Component.literal("1") : Component.literal("3").withStyle(ChatFormatting.YELLOW)
            )
                .color(0xFFFFFFFF).size(40, 16).pos(131, 72).background(GTGuiTextures.SLOT_DARK)
                .textAlign(Alignment.Center)
        );
        return panel;
    }

    private static TextWidget<?> header(String column, int x, int width) {
        return new TextWidget<>(Component.translatable("sftcore.optics.splitter." + column)).color(0xFFAAAAAA)
            .size(width, 12).pos(x, 4).textAlign(Alignment.CenterLeft);
    }

    private static void row(ModularPanel<?> panel, int y, RelativeDirection side, IO port, IntSupplier flux) {
        var color = switch (port) {
            case IN -> ChatFormatting.AQUA;
            case OUT -> ChatFormatting.GREEN;
            default -> ChatFormatting.DARK_GRAY;
        };
        panel.child(
            new TextWidget<>(side.getDescription()).color(0xFFFFFFFF)
                .size(34, 16).pos(6, y).textAlign(Alignment.CenterLeft)
        );
        panel.child(
            new TextWidget<>(port.getName().copy().withStyle(color))
                .size(40, 16).pos(40, y).textAlign(Alignment.CenterLeft)
        );
        if (port != IO.NONE) {
            panel.child(
                new TextWidget<>(() -> Component.literal(flux.getAsInt() + " Φ"))
                    .color(0xFFFFFFFF).size(50, 16).pos(80, y).textAlign(Alignment.CenterLeft)
            );
        }
    }

    static ModularPanel<?> conversion(OpticalBand target) {
        int cost = Math.toIntExact(target.wattsPerFlux() / IR.wattsPerFlux());
        var rule = Component.literal(cost + " Φ ").append(IR.label()).append(" → 1 Φ ").append(target.label())
            .append(" × " + SOURCE_FLUX / cost);
        var power = Component.translatable("gui.gtceu.machine.energy_using", GTCommonComponents.euPerTick(V[ZPM]));
        return new ModularPanel<>("ponder_optical_conversion").size(162, 40).background(GTGuiTextures.DISPLAY)
            .child(new TextWidget<>(rule).color(0xFFFFFFFF).size(152, 13).pos(5, 5).textAlign(Alignment.Center))
            .child(new TextWidget<>(power).color(0xFFFFFFFF).size(152, 13).pos(5, 22).textAlign(Alignment.Center));
    }
}
