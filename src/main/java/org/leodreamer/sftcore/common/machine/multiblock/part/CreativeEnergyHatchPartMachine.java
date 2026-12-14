package org.leodreamer.sftcore.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.feature.IDataInfoProvider;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanel;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanelBuilder;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableEnergyContainer;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableLaserContainer;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.item.behavior.PortableScannerBehavior;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.Color;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.LongSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import com.google.common.math.LongMath;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CreativeEnergyHatchPartMachine extends TieredIOPartMachine implements IDataInfoProvider, IMuiMachine {

    private final NotifiableEnergyContainer energyContainer;
    private final int minTier;

    @SaveField
    private long voltage = GTValues.VEX[GTValues.MAX_TRUE];

    @SaveField
    private int amps = 1;

    public CreativeEnergyHatchPartMachine(BlockEntityCreationInfo holder, boolean laser) {
        super(holder, GTValues.MAX, IO.IN);
        minTier = laser ? GTValues.IV : GTValues.ULV;
        energyContainer = attachTrait(
            laser ? NotifiableLaserContainer.receiverContainer(voltage, voltage, amps) :
                new InfinityEnergyContainer(voltage, voltage, amps)
        );
    }

    @Override
    public boolean canShared(MultiblockControllerMachine controller, String substructureName) {
        return !(energyContainer instanceof NotifiableLaserContainer);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        updateContainer();
        if (energyContainer instanceof NotifiableLaserContainer) {
            subscribeServerTick(() -> energyContainer.setEnergyStored(energyContainer.getEnergyCapacity()));
        }
    }

    private void updateContainer() {
        long capacity = LongMath.saturatedMultiply(voltage, amps);
        energyContainer.resetBasicInfo(capacity, voltage, amps, 0, 0);
        energyContainer.setEnergyStored(capacity);
    }

    private void configure(long newVoltage, int newAmps) {
        newVoltage = Math.max(GTValues.VEX[minTier], newVoltage);
        newAmps = Math.max(0, newAmps);
        if (voltage == newVoltage && amps == newAmps) {
            return;
        }
        voltage = newVoltage;
        amps = newAmps;
        updateContainer();
        if (!isRemote()) {
            setChanged();
            for (var controller : getControllers()) {
                if (controller.isFormed()) {
                    controller.invalidateStructure();
                    controller.checkAndFormStructure();
                }
            }
        }
    }

    @Override
    public MachineUIPanelBuilder getPanelBuilder(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        return IMuiMachine.super.getPanelBuilder(data, syncManager, settings).attachInventory(false);
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings
    ) {
        var voltageValue = new LongSyncValue(() -> voltage, value -> configure(value, amps)).allowC2S();
        var ampsValue = new IntSyncValue(() -> amps, value -> configure(voltage, value)).allowC2S();
        syncManager.syncValue("creative_energy_voltage", voltageValue);
        syncManager.syncValue("creative_energy_amps", ampsValue);
        mainWidget.child(
            Flow.column().width(MachineUIPanel.DEFAULT_CONTENT_WIDTH).height(96).padding(7).childPadding(5).child(
                Flow.row().height(18).child(createTierButton(voltageValue, -1))
                    .child(
                        Text.dynamic(
                            () -> Component
                                .literal(GTValues.VNF[GTUtil.getOCTierByVoltage(voltageValue.getLongValue())])
                        ).asWidget().expanded().textAlign(Alignment.Center).verticalCenter()
                    ).child(createTierButton(voltageValue, 1))
            ).child(
                Flow.row().height(18)
                    .child(Text.lang("gtceu.creative.energy.voltage").asWidget().width(62).verticalCenter()).child(
                        new TextFieldWidget().height(18).expanded().value(voltageValue)
                            .setNumbersLong(() -> GTValues.VEX[minTier], () -> Long.MAX_VALUE)
                            .setTextAlignment(Alignment.Center)
                            .setTextColor(Color.WHITE.main)
                    )
            ).child(
                Flow.row().height(18)
                    .child(Text.lang("gtceu.creative.energy.amperage").asWidget().width(62).verticalCenter())
                    .child(createAmpButton(ampsValue, -1))
                    .child(
                        new TextFieldWidget().height(18).expanded().value(ampsValue).setNumbers(0, Integer.MAX_VALUE)
                            .setTextAlignment(Alignment.Center).setTextColor(Color.WHITE.main)
                    ).child(createAmpButton(ampsValue, 1))
            )
        );
    }

    private ButtonWidget<?> createTierButton(LongSyncValue value, int offset) {
        return button(offset < 0 ? "<" : ">", () -> {
            int tier = GTUtil.getOCTierByVoltage(value.getLongValue());
            value.setValue(GTValues.VEX[Mth.clamp(tier + offset, minTier, GTValues.MAX_TRUE)]);
        });
    }

    private static ButtonWidget<?> createAmpButton(IntSyncValue value, int offset) {
        return button(
            offset < 0 ? "-" : "+",
            () -> value.setValue(Math.clamp((long) value.getIntValue() + offset, 0, Integer.MAX_VALUE))
        );
    }

    private static ButtonWidget<?> button(String label, Runnable action) {
        return new ButtonWidget<>().size(18).background(GuiTextures.MC_BUTTON)
            .overlay(Text.str(label).color(Color.WHITE.main)).onMousePressed((context, button) -> {
                action.run();
                return true;
            });
    }

    @Override
    public int tintColor(int index) {
        if (index == 2) {
            return GTValues.VC[getTier()];
        }
        return super.tintColor(index);
    }

    @Override
    public List<Component> getDataInfo(PortableScannerBehavior.DisplayMode mode) {
        if (
            mode == PortableScannerBehavior.DisplayMode.SHOW_ALL ||
                mode == PortableScannerBehavior.DisplayMode.SHOW_ELECTRICAL_INFO
        ) {
            return List.of(
                Component.literal(energyContainer.getEnergyStored() + "/" + energyContainer.getEnergyCapacity() + " EU")
            );
        }
        return List.of();
    }

    private static class InfinityEnergyContainer extends NotifiableEnergyContainer {

        private InfinityEnergyContainer(long capacity, long voltage, long amperage) {
            super(capacity, voltage, amperage, 0, 0);
        }

        @Override
        public long changeEnergy(long energyToAdd) {
            long stored = getEnergyStored();
            long updated = Math.clamp(LongMath.saturatedAdd(stored, energyToAdd), 0L, getEnergyCapacity());
            return updated - stored;
        }

        @Override
        public void checkOutputSubscription() {}

        @Override
        public void serverTick() {}

        @Override
        public long acceptEnergyFromNetwork(Direction side, long voltage, long amperage) {
            return 0;
        }

        @Override
        public boolean outputsEnergy(Direction side) {
            return false;
        }

        @Override
        public boolean inputsEnergy(Direction side) {
            return false;
        }
    }
}
