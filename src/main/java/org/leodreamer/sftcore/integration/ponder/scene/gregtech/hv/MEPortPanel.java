package org.leodreamer.sftcore.integration.ponder.scene.gregtech.hv;

import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.machines.GTAEMachines;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.integration.ae2.gui.AEGuiHelper;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.level.ItemLike;

import appeng.core.definitions.AEBlocks;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.ItemDisplayWidget;

import java.util.function.IntSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

/** Compare the drive with the two config/stock pairs, in batches of the soda ash recipe. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class MEPortPanel {

    private MEPortPanel() {}

    static ModularPanel<?> inputs(boolean stocking, IntSupplier network, IntSupplier available) {
        var panel = new ModularPanel<>("ponder_me_input").size(112, 65).background(GTGuiTextures.BACKGROUND);
        panel.child(icon(AEBlocks.DRIVE, 16));
        panel.child(slot(false, network, true).pos(7, 32));
        panel.child(slot(true, network, true).pos(25, 32));

        panel.child(icon(stocking ? GTAEMachines.STOCKING_IMPORT_BUS_ME : GTAEMachines.ITEM_IMPORT_BUS_ME, 57));
        panel.child(icon(stocking ? GTAEMachines.STOCKING_IMPORT_HATCH_ME : GTAEMachines.FLUID_IMPORT_HATCH_ME, 84));
        for (int i = 0; i < 2; i++) {
            boolean fluid = i == 1;
            int x = 57 + 27 * i;
            var background = fluid ? GTGuiTextures.FLUID_SLOT : GTGuiTextures.SLOT;
            panel.child(
                slot(fluid, () -> 2, !stocking).background(background, GTGuiTextures.CONFIG_ARROW_DARK).pos(x, 23)
            );
            panel.child(slot(fluid, available, true).pos(x, 41));
        }
        return panel;
    }

    static ModularPanel<?> buffer(boolean stocking) {
        var panel = new ModularPanel<>("ponder_me_buffer").size(84, 65).background(GTGuiTextures.BACKGROUND);
        panel.child(icon(stocking ? SFTPartMachines.ME_STOCKING_IMPORT_BUFFER : SFTPartMachines.ME_IMPORT_BUFFER, 34));
        for (int i = 0; i < 4; i++) {
            int x = 6 + i * 18;
            boolean fluid = i == 1;
            boolean used = i < 2;
            var background = fluid ? GTGuiTextures.FLUID_SLOT : GTGuiTextures.SLOT;
            panel.child(
                slot(fluid, () -> used ? 2 : 0, !stocking)
                    .background(background, GTGuiTextures.CONFIG_ARROW_DARK).pos(x, 23)
            );
            panel.child(slot(fluid, () -> used ? (stocking ? 5 : 2) : 0, true).pos(x, 41));
        }
        return panel;
    }

    private static ItemDisplayWidget icon(ItemLike block, int x) {
        return new ItemDisplayWidget().item(block.asItem().getDefaultInstance()).pos(x, 4);
    }

    private static Widget<?> slot(boolean fluid, IntSupplier batches, boolean showAmount) {
        var dust = ChemicalHelper.get(TagPrefix.dust, GTMaterials.SodiumHydroxide);
        var gas = GTMaterials.CarbonDioxide.value().getFluid(1000);
        return new Widget<>().size(18).background(GTGuiTextures.SLOT_DARK)
            .overlay((context, x, y, width, height, theme) -> {
                int count = batches.getAsInt();
                if (count <= 0) {
                    return;
                }
                var graphics = context.getGraphics();
                if (fluid) {
                    AEGuiHelper.drawFluid(graphics, gas, x + 1, y + 1, 16, 16);
                } else {
                    graphics.renderItem(dust, x + 1, y + 1);
                }
                if (showAmount) {
                    AEGuiHelper.drawAmountOverlay(graphics, count * (fluid ? 1000L : 6L), x + 1, y + 1);
                }
            });
    }
}
