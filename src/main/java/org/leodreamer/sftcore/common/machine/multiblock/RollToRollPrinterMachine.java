package org.leodreamer.sftcore.common.machine.multiblock;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class RollToRollPrinterMachine extends WorkableElectricMultiblockMachine {

    public static final int MAX_STATIONS = 4;
    public static final char PRINT_HEAD = 'A';

    @RegisterLanguage("Stations: %1$s/%2$s  Speed: %1$s×")
    private static final String STATIONS = "gui.sftcore.roll_to_roll_printer.stations";

    public RollToRollPrinterMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    private int stationCount() {
        if (!isFormed()) {
            return 0;
        }
        // Patterns are shared between printers, but each controller counts its own matched print heads.
        var head = getDefaultStructurePattern().getPredicates().get(PRINT_HEAD).predicates().getFirst();
        return getDefaultPatternState().getContext().getGlobalCount(head);
    }

    public static ModifierFunction stationSpeed(MetaMachine machine, GTRecipe ignored) {
        if (!(machine instanceof RollToRollPrinterMachine printer)) {
            return RecipeModifier.nullWrongType(RollToRollPrinterMachine.class, machine);
        }
        int stations = printer.stationCount();
        return stations <= 1 ? ModifierFunction.IDENTITY : ModifierFunction.builder()
            .durationMultiplier(1.0 / stations)
            .build();
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = super.getWidgetsForDisplay(syncManager);
        var stations = syncManager.getOrCreateSyncHandler(
            "printStations", IntSyncValue.class, () -> new IntSyncValue(this::stationCount)
        );
        widgets.add(
            Text.dynamic(
                () -> Component.translatable(
                    STATIONS,
                    Component.literal(Integer.toString(stations.getIntValue())).withStyle(ChatFormatting.AQUA),
                    MAX_STATIONS
                ).withStyle(ChatFormatting.GRAY)
            ).asWidget().setEnabledIf(widget -> stations.getIntValue() > 0)
        );
        return widgets;
    }
}
