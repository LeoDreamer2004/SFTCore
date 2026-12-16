package org.leodreamer.sftcore.integration.ponder.scene.gregtech.zpm;

import com.gregtechceu.gtceu.common.machine.multiblock.electric.research.HPCAMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ObjectHolderMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.hpca.HPCAComponentPartMachine;
import com.gregtechceu.gtceu.common.machine.trait.hpca.HPCAComponentTrait;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;

import brachy.modularui.drawable.progress.ProgressDrawable;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.widgets.ItemDisplayWidget;
import brachy.modularui.widgets.ProgressWidget;
import brachy.modularui.widgets.TextWidget;
import net.createmod.ponder.api.level.PonderLevel;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.function.IntSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class ResearchPanels {

    private ResearchPanels() {}

    static @Nullable ModularPanel<?> array(PonderLevel level) {
        if (!(level.getBlockEntity(ResearchScenes.ARRAY) instanceof HPCAMachine array)) {
            return null;
        }
        var panel = new ModularPanel<>("ponder_hpca").size(183, 66).background(GTGuiTextures.BACKGROUND);
        var components = new ArrayList<HPCAComponentTrait>();
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                var pos = ResearchScenes.GRID.offset(1 - col, 1 - row, 0);
                if (!(level.getBlockEntity(pos) instanceof HPCAComponentPartMachine part)) {
                    return null;
                }
                components.add(part.getHpcaComponentTrait());
                panel.child(part.getComponentIcon().asWidget().size(18).pos(6 + col * 18, 6 + row * 18));
            }
        }
        var grid = new HPCAMachine.HPCAGridHandler(array);
        grid.onStructureForm(components);
        int demand = grid.getMaxCoolingDemand();
        int cooling = grid.getMaxCoolingAmount();
        return panel
            .child(new TextWidget<>(grid.getMaxCWUt() + " CWU/t").pos(65, 8))
            .child(new TextWidget<>(grid.getMaxEUt() + " EU/t").pos(65, 21))
            .child(
                new TextWidget<>(Component.translatable("gtceu.multiblock.hpca.info_cooling_demand", demand, cooling))
                    .color(demand > cooling ? 0xFFAA0000 : 0xFF006633).pos(65, 34)
            )
            .child(new TextWidget<>(grid.getMaxCoolantDemand() + " mB/t").pos(65, 47));
    }

    static ModularPanel<?> comparison(PonderLevel ignored, IntSupplier tick) {
        var panel = new ModularPanel<>("ponder_research_speed").size(132, 46).background(GTGuiTextures.BACKGROUND);
        for (int row = 0; row < 2; row++) {
            int rate = row == 0 ? 8 : 16;
            int y = 8 + row * 18;
            panel.child(new TextWidget<>(rate + " CWU/t").pos(8, y));
            panel.child(
                new ProgressWidget().size(54, 5).pos(70, y + 2)
                    .texture(GTGuiTextures.PROGRESS_BAR_RESEARCH_STATION_1, ProgressDrawable.Direction.RIGHT)
                    .clientValue(() -> Math.clamp((tick.getAsInt() - 8) * rate / (8.0 * 84), 0, 1))
            );
        }
        return panel;
    }

    static @Nullable ModularPanel<?> holder(PonderLevel level) {
        if (!(level.getBlockEntity(ResearchScenes.HOLDER) instanceof ObjectHolderMachine part)) {
            return null;
        }
        return new ModularPanel<>("ponder_object_holder").size(144, 72).background(GTGuiTextures.BACKGROUND)
            .child(new ItemDisplayWidget().item(part.getDataItem(false)).background(GTGuiTextures.SLOT).pos(6, 27))
            .child(GTGuiTextures.PROGRESS_BAR_RESEARCH_STATION_BASE.asWidget().size(84, 60).pos(30, 6))
            .child(new ItemDisplayWidget().item(part.getHeldItem(false)).background(GTGuiTextures.SLOT).pos(120, 27));
    }
}
