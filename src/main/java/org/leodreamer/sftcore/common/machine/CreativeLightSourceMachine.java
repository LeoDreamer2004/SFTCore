package org.leodreamer.sftcore.common.machine;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.common.machine.multiblock.optical.OpticalWorkableMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine.Mode;
import org.leodreamer.sftcore.common.optics.OpticalBeam;
import org.leodreamer.sftcore.common.optics.OpticalNetwork;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanel;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanelBuilder;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.Color;
import brachy.modularui.value.sync.EnumSyncValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.ToggleButton;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Locale;

import static org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine.PORT_MODE;

@DataGenScanned
public final class CreativeLightSourceMachine extends MetaMachine implements IMuiMachine {

    @RegisterLanguage("Flux (Φ)")
    private static final String FLUX = "sftcore.optics.source.flux";
    @RegisterLanguage("Frequency")
    private static final String FREQUENCY = "sftcore.optics.source.frequency";

    private static final double LIGHT_SPEED_NM_PER_PS = 299_792.458;

    @SaveField
    private OpticalBand band = OpticalBand.IR;
    @SaveField
    private int flux = OpticalWorkableMachine.SOURCE_FLUX;
    private @Nullable OpticalBeam beam;

    public CreativeLightSourceMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    public @Nullable OpticalBeam beam() {
        return beam;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        refresh(getFrontFacing());
    }

    @Override
    public void onUnload() {
        beam = null;
        OpticalNetwork.changed(getLevel(), getBlockPos(), getFrontFacing().getAxis());
        super.onUnload();
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        OpticalNetwork.changed(getLevel(), getBlockPos(), oldFacing.getAxis());
        refresh(newFacing);
    }

    private void configure(OpticalBand newBand, int newFlux) {
        newFlux = Math.max(0, newFlux);
        if (band == newBand && flux == newFlux) {
            return;
        }
        band = newBand;
        flux = newFlux;
        if (!isRemote()) {
            setChanged();
            refresh(getFrontFacing());
        }
    }

    private void refresh(Direction facing) {
        if (isRemote()) {
            return;
        }
        beam = flux > 0 ? OpticalBeam.source(new OpticalFlux(band, flux), getBlockPos(), facing) : null;
        var mode = beam == null ? Mode.CLOSED : Mode.lit(band);
        var state = getRenderState();
        if (state.getValue(PORT_MODE) != mode) {
            setRenderState(state.setValue(PORT_MODE, mode));
        }
        OpticalNetwork.changed(getLevel(), getBlockPos(), facing.getAxis());
    }

    @Override
    public MachineUIPanelBuilder getPanelBuilder(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        return IMuiMachine.super.getPanelBuilder(data, syncManager, settings).attachInventory(false)
            .addDefaultConfigurators(false);
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings
    ) {
        var amount = new IntSyncValue(() -> flux, value -> configure(band, value)).allowC2S();
        var frequency = new EnumSyncValue<>(OpticalBand.class, () -> band, value -> configure(value, flux)).allowC2S();
        syncManager.syncValue("flux", amount);
        syncManager.syncValue("frequency", frequency);

        var readings = new EnumMap<OpticalBand, Reading>(OpticalBand.class);
        var buttons = Flow.row().height(18).childPadding(2);
        for (var option : OpticalBand.values()) {
            readings.put(option, Reading.of(option));
            buttons.child(bandButton(frequency, option));
        }

        mainWidget.child(
            Flow.column().width(MachineUIPanel.DEFAULT_CONTENT_WIDTH).height(94).padding(7).childPadding(5)
                .child(
                    Flow.row().height(18)
                        .child(Text.lang(FLUX).asWidget().expanded().verticalCenter())
                        .child(fluxButton(amount, -1))
                        .child(
                            new TextFieldWidget().size(70, 18).value(amount).setNumbers(0, Integer.MAX_VALUE)
                                .setTextAlignment(Alignment.Center).setTextColor(Color.WHITE.main)
                        )
                        .child(fluxButton(amount, 1))
                )
                .child(
                    Flow.row().height(12)
                        .child(Text.lang(FREQUENCY).asWidget().verticalCenter())
                        .child(
                            Text.dynamic(() -> readings.get(frequency.getValue()).frequency()).asWidget().expanded()
                                .textAlign(Alignment.CenterRight).verticalCenter()
                        )
                )
                .child(buttons)
                .child(
                    Text.dynamic(() -> readings.get(frequency.getValue()).description()).asWidget()
                        .widthRel(1).height(18).textAlign(Alignment.Center).color(Color.WHITE.main)
                        .background(GTGuiTextures.DISPLAY)
                )
        );
    }

    private record Reading(Component frequency, Component description) {

        private static Reading of(OpticalBand band) {
            double terahertz = LIGHT_SPEED_NM_PER_PS / band.getWavelengthNm();
            String format = band == OpticalBand.SXR ? "~%.2f THz" : "%.2f THz";
            return new Reading(Component.literal(String.format(Locale.ROOT, format, terahertz)), band.description());
        }
    }

    private static ToggleButton bandButton(EnumSyncValue<OpticalBand> frequency, OpticalBand option) {
        return new ToggleButton().height(18).expanded().valueWrapped(frequency, option.ordinal())
            .background(GuiTextures.MC_BUTTON).background(true, GTGuiTextures.DISPLAY)
            .hoverBackground(false, GuiTextures.MC_BUTTON_HOVERED)
            .hoverBackground(true, GTGuiTextures.DISPLAY)
            .overlay(false, Text.str(option.name()).color(Color.WHITE.main))
            .overlay(true, Text.of(option.label()));
    }

    private static ButtonWidget<?> fluxButton(IntSyncValue amount, int step) {
        return new ButtonWidget<>().size(18).background(GuiTextures.MC_BUTTON)
            .overlay(Text.str(step < 0 ? "-" : "+").color(Color.WHITE.main))
            .onMousePressed((context, button) -> {
                amount.setValue(Math.clamp((long) amount.getIntValue() + step, 0, Integer.MAX_VALUE));
                return true;
            });
    }
}
