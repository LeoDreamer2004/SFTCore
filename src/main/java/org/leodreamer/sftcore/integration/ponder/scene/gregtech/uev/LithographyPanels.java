package org.leodreamer.sftcore.integration.ponder.scene.gregtech.uev;

import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.ShowMUIInstruction;

import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.screen.ModularPanel;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.ObjectValue;
import brachy.modularui.widgets.ItemDisplayWidget;
import brachy.modularui.widgets.TextWidget;
import net.createmod.ponder.api.level.PonderLevel;

import java.util.function.IntSupplier;

import static org.leodreamer.sftcore.common.data.SFTItems.OPTICAL_INTERCONNECT_PHOTOMASK;
import static org.leodreamer.sftcore.common.data.SFTItems.PHOTONIC_CIRCUIT_PHOTOMASK;

final class LithographyPanels {

    private LithographyPanels() {}

    static ShowMUIInstruction.PanelFactory arms(OpticalFlux first, OpticalFlux second) {
        return (level, tick) -> new ModularPanel<>("ponder_beam_balance").size(138, 26)
            .background(GTGuiTextures.BACKGROUND)
            .child(arm(first).pos(6, 7))
            .child(
                new TextWidget<>(first.equals(second) ? "=" : "≠").size(14, 12).pos(62, 7)
                    .color(first.equals(second) ? 0xFF006633 : 0xFFAA0000).textAlign(Alignment.Center)
            )
            .child(arm(second).pos(76, 7));
    }

    private static TextWidget<?> arm(OpticalFlux light) {
        var label = Component.literal(light.flux() + " Φ ").append(light.band().panelLabel());
        return new TextWidget<>(label).size(56, 12).textAlign(Alignment.Center);
    }

    static ModularPanel<?> masks(PonderLevel level, IntSupplier tick) {
        var panel = new ModularPanel<>("ponder_optical_masks").size(48, 48).background(GTGuiTextures.BACKGROUND);
        var other = OPTICAL_INTERCONNECT_PHOTOMASK.asStack();
        var mask = PHOTONIC_CIRCUIT_PHOTOMASK.asStack();
        for (int i = 0; i < 4; i++) {
            int slot = i;
            var icon = new ObjectValue.Dynamic<>(ItemStack.class, () -> switch (slot) {
                case 0 -> other;
                case 1 -> tick.getAsInt() < 28 ? ItemStack.EMPTY : mask;
                default -> ItemStack.EMPTY;
            }, null);
            panel.child(
                new ItemDisplayWidget().item(icon).background(GTGuiTextures.SLOT)
                    .pos(6 + 18 * (i % 2), 6 + 18 * (i / 2))
            );
        }
        return panel;
    }
}
