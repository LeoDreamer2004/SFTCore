package org.leodreamer.sftcore.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanel;
import com.gregtechceu.gtceu.common.machine.multiblock.part.MaintenanceHatchPartMachine;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.sync.FloatSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class ConfigurableAutoMaintenanceHatchPartMachine extends MaintenanceHatchPartMachine
    implements IMuiMachine {

    public static final float MAX_DURATION_MULTIPLIER = 5f;
    public static final float MIN_DURATION_MULTIPLIER = 0.2f;

    public ConfigurableAutoMaintenanceHatchPartMachine(BlockEntityCreationInfo info) {
        super(info, GTValues.IV, true);
    }

    public ConfigurableAutoMaintenanceHatchPartMachine(BlockEntityCreationInfo info, int tier) {
        super(info, tier, true);
    }

    @Override
    public boolean isFullAuto() {
        return true;
    }

    @Override
    public void setTaped(boolean isTaped) {}

    @Override
    public boolean isTaped() {
        return false;
    }

    @Override
    public byte startProblems() {
        return NO_PROBLEMS;
    }

    @Override
    public byte getMaintenanceProblems() {
        return NO_PROBLEMS;
    }

    @Override
    public void setMaintenanceProblems(byte problems) {}

    @Override
    public int getTimeActive() {
        return 0;
    }

    @Override
    public void setTimeActive(int time) {}

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
        UISettings settings
    ) {
        var duration = new FloatSyncValue(this::getDurationMultiplier, this::setDurationMultiplier).allowC2S();
        syncManager.syncValue("durationMultiplier", duration);
        mainWidget.child(
            Flow.col()
                .coverChildren(MachineUIPanel.DEFAULT_CONTENT_WIDTH, MachineUIPanel.DEFAULT_CONTENT_HEIGHT)
                .crossAxisAlignment(Alignment.CrossAxis.START)
                .child(
                    Flow.col()
                        .coverChildren()
                        .padding(5).paddingLeft(0).marginLeft(5)
                        .child(
                            Flow.row().coverChildren().childPadding(5)
                                .child(
                                    Text.lang("gui.gtceu.machine.maintenance.configurable_duration.modify").asWidget()
                                )
                                .child(
                                    new TextFieldWidget()
                                        .setNumbersDouble(() -> MIN_DURATION_MULTIPLIER, () -> MAX_DURATION_MULTIPLIER)
                                        .setDefaultNumber(1).value(duration)
                                )
                        )
                        .child(
                            new TextWidget<>(Text.dynamic(() -> getTimeWidget(duration.getFloatValue())))
                                .leftRel(0)
                        )
                )
        );
    }

    @Override
    public void setDurationMultiplier(float durationMultiplier) {
        super.setDurationMultiplier(
            Mth.clamp(
                durationMultiplier, MIN_DURATION_MULTIPLIER, MAX_DURATION_MULTIPLIER
            )
        );
    }

    private Component getTimeWidget(float durationMultiplier) {
        Component tooltip;
        if (durationMultiplier == 1.0) {
            tooltip = Component
                .translatable("gui.gtceu.machine.maintenance.configurable_duration.unchanged_description");
        } else {
            tooltip = Component.translatable(
                "gui.gtceu.machine.maintenance.configurable_duration.changed_description",
                FormattingUtil.formatNumber2Places(durationMultiplier)
            );
        }
        return Component.translatable(
            "gui.gtceu.machine.maintenance.configurable_duration",
            FormattingUtil.formatNumber2Places(durationMultiplier)
        )
            .setStyle(Style.EMPTY.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, tooltip)));
    }
}
