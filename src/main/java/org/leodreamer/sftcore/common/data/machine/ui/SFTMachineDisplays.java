package org.leodreamer.sftcore.common.data.machine.ui;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.multiblock.AdditionalDisplayWidgetProvider;
import com.gregtechceu.gtceu.api.machine.multiblock.CoilWorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.IntSyncValue;

import java.util.Collections;
import java.util.function.Function;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class SFTMachineDisplays {

    public static AdditionalDisplayWidgetProvider coilMachineTempDisplay(
        Function<CoilWorkableElectricMultiblockMachine, Integer> tempFunc
    ) {
        return (controller, syncManager) -> {
            if (!(controller instanceof CoilWorkableElectricMultiblockMachine coilMachine)) {
                return Collections.emptyList();
            }
            var isFormed = syncManager.getOrCreateSyncHandler(
                "sftcoreIsFormed", BooleanSyncValue.class,
                () -> new BooleanSyncValue(controller::isFormed)
            );
            var temperature = syncManager.getOrCreateSyncHandler(
                "sftcoreCoilTemperature", IntSyncValue.class,
                () -> new IntSyncValue(() -> tempFunc.apply(coilMachine))
            );
            return Collections.singletonList(
                Text.dynamic(
                    () -> Component.translatable(
                        "gtceu.multiblock.blast_furnace.max_temperature",
                        Component.literal(FormattingUtil.formatNumbers(temperature.getIntValue()) + "K")
                            .setStyle(Style.EMPTY.withColor(ChatFormatting.RED))
                    )
                ).asWidget().setEnabledIf(widget -> isFormed.getBoolValue())
            );
        };
    }

    public static final AdditionalDisplayWidgetProvider simpleCoilDisplay = coilMachineTempDisplay(
        coilMachine -> coilMachine.getCoilType().getCoilTemperature()
    );

    public static final AdditionalDisplayWidgetProvider ebfCoilDisplay = coilMachineTempDisplay(
        coilMachine -> coilMachine.getCoilType().getCoilTemperature() +
            100 * Math.max(0, coilMachine.getTier() - GTValues.MV)
    );
}
