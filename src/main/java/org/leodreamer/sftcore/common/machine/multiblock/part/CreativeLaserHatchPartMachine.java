package org.leodreamer.sftcore.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.IDataInfoProvider;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanel;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableLaserContainer;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.item.behavior.PortableScannerBehavior;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.Color;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.InteractionSyncHandler;
import brachy.modularui.value.sync.LongSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import com.google.common.math.LongMath;
import lombok.Getter;

import java.util.Collections;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static net.minecraft.ChatFormatting.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CreativeLaserHatchPartMachine extends TieredIOPartMachine implements IDataInfoProvider, IMuiMachine {

    private static final int MIN_LASER_TIER = GTValues.IV;

    @SaveField
    private final NotifiableLaserContainer buffer;

    protected TickableSubscription energySubscription;

    private long maxEnergy;

    @SaveField
    private long voltage;

    @SaveField
    @Getter
    private int amps = 1;

    @SaveField
    private int setTier = GTValues.VNF.length - 1;

    public CreativeLaserHatchPartMachine(BlockEntityCreationInfo holder) {
        super(holder, GTValues.MAX, IO.IN);
        this.voltage = GTValues.VEX[this.setTier];
        this.maxEnergy = LongMath.saturatedMultiply(this.voltage, this.amps);
        this.buffer = this
            .attachTrait(NotifiableLaserContainer.receiverContainer(this.maxEnergy, this.voltage, this.amps));
    }

    @Override
    public void onUnload() {
        super.onUnload();
        if (energySubscription != null) {
            energySubscription.unsubscribe();
            energySubscription = null;
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        energySubscription = subscribeServerTick(energySubscription, this::refillEnergy);
        refillEnergy();
    }

    protected void refillEnergy() {
        if (this.buffer.getInputVoltage() != this.voltage || this.buffer.getInputAmperage() != this.amps) {
            this.maxEnergy = LongMath.saturatedMultiply(this.voltage, this.amps);
            this.buffer.resetBasicInfo(this.maxEnergy, this.voltage, this.amps, 0, 0);
            this.buffer.setEnergyStored(0);
        }
        if (this.buffer.getEnergyStored() < this.maxEnergy) {
            this.buffer.setEnergyStored(this.maxEnergy);
        }
    }

    @Override
    public boolean canShared(MultiblockControllerMachine controller, String substructureName) {
        return false;
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings
    ) {
        var voltageValue = new LongSyncValue(() -> this.voltage, value -> {
            this.voltage = Math.max(8192L, value);
            this.setTier = GTUtil.getTierByVoltage(this.voltage);
        }).allowC2S();
        var ampsValue = new IntSyncValue(() -> this.amps, value -> this.amps = Math.max(0, value)).allowC2S();
        var tierValue = new IntSyncValue(() -> this.setTier, this::setVoltageTier).allowC2S();
        syncManager.syncValue("creative_laser_voltage", voltageValue);
        syncManager.syncValue("creative_laser_amps", ampsValue);
        syncManager.syncValue("creative_laser_tier", tierValue);
        mainWidget
            .child(
                Flow.column().width(MachineUIPanel.DEFAULT_CONTENT_WIDTH).height(96).padding(7).childPadding(5)
                    .child(
                        Flow.row().height(18).child(createTierButton(tierValue, -1))
                            .child(
                                Text.dynamic(() -> Component.literal(getTierName(tierValue.getIntValue()))).asWidget()
                                    .expanded().textAlign(Alignment.Center).verticalCenter()
                            ).child(createTierButton(tierValue, 1))
                    )
                    .child(
                        Flow.row().height(18)
                            .child(Text.lang("gtceu.creative.energy.voltage").asWidget().width(62).verticalCenter())
                            .child(
                                new TextFieldWidget().height(18).expanded().value(voltageValue)
                                    .setNumbersLong(() -> 8192L, () -> Long.MAX_VALUE)
                                    .setTextAlignment(Alignment.Center).setTextColor(Color.WHITE.main)
                            )
                    )
                    .child(
                        Flow.row().height(18)
                            .child(Text.lang("gtceu.creative.energy.amperage").asWidget().width(62).verticalCenter())
                            .child(createAmpButton(-1))
                            .child(
                                new TextFieldWidget().height(18).expanded().value(ampsValue)
                                    .setNumbers(0, Integer.MAX_VALUE).setTextAlignment(Alignment.Center)
                                    .setTextColor(Color.WHITE.main)
                            ).child(createAmpButton(1))
                    )
            );
    }

    private ButtonWidget<?> createTierButton(IntSyncValue tierValue, int offset) {
        return new ButtonWidget<>().size(18).background(GuiTextures.MC_BUTTON)
            .overlay(Text.str(offset < 0 ? "<" : ">").color(Color.WHITE.main)).onMousePressed((context, button) -> {
                tierValue.setValue(Mth.clamp(tierValue.getIntValue() + offset, MIN_LASER_TIER, getMaxLaserTier()));
                return true;
            });
    }

    private ButtonWidget<?> createAmpButton(int offset) {
        return new ButtonWidget<>().size(18).background(GuiTextures.MC_BUTTON)
            .overlay(Text.str(offset < 0 ? "-" : "+").color(Color.WHITE.main)).syncHandler(
                new InteractionSyncHandler().setOnMousePressed(mouse -> this.amps = Math.max(0, this.amps + offset))
            );
    }

    private void setVoltageTier(int tier) {
        this.setTier = Mth.clamp(tier, MIN_LASER_TIER, getMaxLaserTier());
        this.voltage = GTValues.VEX[this.setTier];
    }

    private String getTierName(int tier) {
        int index = Mth.clamp(tier, MIN_LASER_TIER, getMaxLaserTier());
        return GTValues.VNF[index];
    }

    private static int getMaxLaserTier() {
        return Math.min(GTValues.VEX.length, GTValues.VNF.length) - 1;
    }

    @Override
    public List<Component> getDataInfo(PortableScannerBehavior.DisplayMode mode) {
        if (
            mode == PortableScannerBehavior.DisplayMode.SHOW_ALL ||
                mode == PortableScannerBehavior.DisplayMode.SHOW_ELECTRICAL_INFO
        ) {
            return Collections.singletonList(
                Component
                    .literal(String.format("%d/%d EU", this.buffer.getEnergyStored(), this.buffer.getEnergyCapacity()))
            );
        }
        return List.of();
    }
}
