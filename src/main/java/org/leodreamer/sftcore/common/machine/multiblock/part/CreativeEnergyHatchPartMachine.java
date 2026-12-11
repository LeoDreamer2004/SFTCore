package org.leodreamer.sftcore.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.feature.IDataInfoProvider;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanel;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanelBuilder;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableEnergyContainer;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.ingredient.EnergyStack;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.item.behavior.PortableScannerBehavior;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CreativeEnergyHatchPartMachine extends TieredIOPartMachine implements IDataInfoProvider, IMuiMachine {

    @SaveField
    public final NotifiableEnergyContainer energyContainer;

    private long maxEnergy;

    @SaveField
    private long voltage;

    @SaveField
    @Getter
    private int amps = 1;

    @SaveField
    private int setTier = GTValues.VNF.length - 1;

    public CreativeEnergyHatchPartMachine(BlockEntityCreationInfo holder) {
        super(holder, GTValues.MAX, IO.IN);
        this.voltage = GTValues.VEX[setTier];
        this.maxEnergy = LongMath.saturatedMultiply(this.voltage, this.amps);
        this.energyContainer = attachTrait(
            new InfinityEnergyContainer(this.maxEnergy, this.voltage, this.amps)
        );
    }

    // ***** Initialization ******//
    @Override
    public MachineUIPanelBuilder getPanelBuilder(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        return IMuiMachine.super.getPanelBuilder(data, syncManager, settings).attachInventory(false);
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings
    ) {
        var voltageValue = new LongSyncValue(() -> this.voltage, value -> {
            setVoltage(Math.max(8L, value));
            this.setTier = GTUtil.getTierByVoltage(this.voltage);
        }).allowC2S();
        var ampsValue = new IntSyncValue(() -> this.amps, value -> setAmps(Math.max(0, value))).allowC2S();
        var tierValue = new IntSyncValue(() -> this.setTier, this::setVoltageTier).allowC2S();
        syncManager.syncValue("creative_energy_voltage", voltageValue);
        syncManager.syncValue("creative_energy_amps", ampsValue);
        syncManager.syncValue("creative_energy_tier", tierValue);
        mainWidget.child(
            Flow.column().width(MachineUIPanel.DEFAULT_CONTENT_WIDTH).height(96).padding(7).childPadding(5).child(
                Flow.row().height(18).child(createTierButton(tierValue, -1))
                    .child(
                        Text.dynamic(
                            () -> Component
                                .literal(GTValues.VNF[Mth.clamp(tierValue.getIntValue(), 0, GTValues.VNF.length - 1)])
                        ).asWidget().expanded().textAlign(Alignment.Center).verticalCenter()
                    ).child(createTierButton(tierValue, 1))
            ).child(
                Flow.row().height(18)
                    .child(Text.lang("gtceu.creative.energy.voltage").asWidget().width(62).verticalCenter()).child(
                        new TextFieldWidget().height(18).expanded().value(voltageValue)
                            .setNumbersLong(() -> 8L, () -> Long.MAX_VALUE).setTextAlignment(Alignment.Center)
                            .setTextColor(Color.WHITE.main)
                    )
            ).child(
                Flow.row().height(18)
                    .child(Text.lang("gtceu.creative.energy.amperage").asWidget().width(62).verticalCenter())
                    .child(createAmpButton(-1))
                    .child(
                        new TextFieldWidget().height(18).expanded().value(ampsValue).setNumbers(0, Integer.MAX_VALUE)
                            .setTextAlignment(Alignment.Center).setTextColor(Color.WHITE.main)
                    ).child(createAmpButton(1))
            )
        );
    }

    private ButtonWidget<?> createTierButton(IntSyncValue tierValue, int offset) {
        return new ButtonWidget<>().size(18).background(GuiTextures.MC_BUTTON)
            .overlay(Text.str(offset < 0 ? "<" : ">").color(Color.WHITE.main)).onMousePressed((context, button) -> {
                tierValue.setValue(Mth.clamp(tierValue.getIntValue() + offset, 0, GTValues.VNF.length - 1));
                return true;
            });
    }

    private ButtonWidget<?> createAmpButton(int offset) {
        return new ButtonWidget<>().size(18).background(GuiTextures.MC_BUTTON)
            .overlay(Text.str(offset < 0 ? "-" : "+").color(Color.WHITE.main)).syncHandler(
                new InteractionSyncHandler().setOnMousePressed(mouse -> setAmps(Math.max(0, this.amps + offset)))
            );
    }

    private void setVoltageTier(int tier) {
        this.setTier = Mth.clamp(tier, 0, GTValues.VNF.length - 1);
        setVoltage(GTValues.VEX[this.setTier]);
    }

    private void setVoltage(long voltage) {
        this.voltage = voltage;
        this.maxEnergy = LongMath.saturatedMultiply(this.voltage, this.amps);
        updateMachine();
    }

    private void setAmps(int amps) {
        this.amps = amps;
        this.maxEnergy = LongMath.saturatedMultiply(this.voltage, this.amps);
        updateMachine();
    }

    private void updateEnergyContainer() {
        this.maxEnergy = LongMath.saturatedMultiply(this.voltage, this.amps);
        this.energyContainer.resetBasicInfo(this.maxEnergy, this.voltage, this.amps, 0, 0);
        this.energyContainer.setEnergyStored(this.maxEnergy);
    }

    private void updateMachine() {
        updateEnergyContainer();
        if (getLevel() instanceof ServerLevel serverLevel) {
            serverLevel.getServer().execute(() -> {
                for (var c : getControllers()) {
                    if (c.isFormed()) {
                        c.invalidateStructure();
                        c.checkAndFormStructure();
                    }
                }
            });
        }
    }

    // ********** Misc **********//
    @Override
    public void onLoad() {
        super.onLoad();
        this.updateEnergyContainer();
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
            return Collections
                .singletonList(
                    Component.literal(
                        String
                            .format("%d/%d EU", energyContainer.getEnergyStored(), energyContainer.getEnergyCapacity())
                    )
                );
        }
        return List.of();
    }

    private static class InfinityEnergyContainer extends NotifiableEnergyContainer {

        private InfinityEnergyContainer(long capacity, long voltage, long amperage) {
            super(capacity, voltage, amperage, 0, 0);
        }

        @Override
        public List<EnergyStack> handleRecipeInner(
            IO io, @Nullable GTRecipe recipe, List<EnergyStack> left, boolean simulate
        ) {
            return super.handleRecipeInner(io, recipe, left, true);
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
