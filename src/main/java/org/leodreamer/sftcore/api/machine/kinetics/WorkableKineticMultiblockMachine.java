package org.leodreamer.sftcore.api.machine.kinetics;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanelBuilder;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifierList;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.GTMuiWidgets;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.value.sync.StringSyncValue;
import brachy.modularui.widget.ParentWidget;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.ArrayUtils;

import java.util.ArrayList;
import java.util.List;

@DataGenScanned
public class WorkableKineticMultiblockMachine extends WorkableMultiblockMachine implements IMuiMachine {

    @SaveField
    @Getter
    @Setter
    private boolean batchEnabled;

    public WorkableKineticMultiblockMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    public WorkableKineticMultiblockMachine(BlockEntityCreationInfo info, RecipeLogic recipeLogic) {
        super(info, recipeLogic);
    }

    @Override
    public WorkableKineticMultiblockMachine self() {
        return this;
    }

    @RegisterLanguage("Input RPM: %s RPM")
    static final String INPUT_RPM = "multiblock.sftcore.kinetic.input_rpm";

    @RegisterLanguage("Available Stress: %ssu")
    static final String AVAILABLE_STRESS = "multiblock.sftcore.kinetic.available_stress";

    @Override
    public MachineUIPanelBuilder getPanelBuilder(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        var builder = IMuiMachine.super.getPanelBuilder(data, syncManager, settings);
        if (
            !(getDefinition().getRecipeModifier() instanceof RecipeModifierList list) ||
                !ArrayUtils.contains(list.getModifiers(), GTRecipeModifiers.BATCH_MODE)
        ) {
            return builder;
        }
        return builder.rightConfigurators(
            right -> right.child(
                GTMuiWidgets.createToggleButton(
                    this::isBatchEnabled, this::setBatchEnabled,
                    GTGuiTextures.BUTTON_BATCH[0], GTGuiTextures.BUTTON_BATCH[1], "machine.gtceu.batching"
                )
            )
        );
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget,
        PosGuiData guiData,
        PanelSyncManager syncManager,
        UISettings settings
    ) {
        mainWidget.child(getMainTextPanel(syncManager).margin(4, 2));
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = new ArrayList<IWidget>();
        widgets.addAll(getKineticWidgets(syncManager));
        widgets.addAll(super.getWidgetsForDisplay(syncManager));
        return widgets;
    }

    private List<IWidget> getKineticWidgets(PanelSyncManager syncManager) {
        var isFormed = syncManager.getOrCreateSyncHandler(
            "isFormed",
            BooleanSyncValue.class,
            () -> new BooleanSyncValue(this::isFormed)
        );
        var rpm = syncManager.getOrCreateSyncHandler(
            "kineticInputRpm",
            StringSyncValue.class,
            () -> new StringSyncValue(
                () -> KineticRecipeHelper.format(KineticRecipeHelper.getMaxInputRPM(recipeLogic)),
                value -> {}
            )
        );
        var stress = syncManager.getOrCreateSyncHandler(
            "kineticAvailableStress",
            StringSyncValue.class,
            () -> new StringSyncValue(
                () -> KineticRecipeHelper.format(KineticRecipeHelper.getTotalAvailableStress(recipeLogic)),
                value -> {}
            )
        );

        return List.of(
            Text.dynamic(() -> Component.translatable(INPUT_RPM, rpm.getStringValue()).withStyle(ChatFormatting.GRAY))
                .asWidget()
                .setEnabledIf(widget -> isFormed.getBoolValue()),
            Text.dynamic(
                () -> Component.translatable(AVAILABLE_STRESS, stress.getStringValue())
                    .withStyle(ChatFormatting.GRAY)
            )
                .asWidget()
                .setEnabledIf(widget -> isFormed.getBoolValue())
        );
    }
}
