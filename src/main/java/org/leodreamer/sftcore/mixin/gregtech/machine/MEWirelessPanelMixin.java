package org.leodreamer.sftcore.mixin.gregtech.machine;

import org.leodreamer.sftcore.integration.ae2.gui.WirelessMEPanel;

import com.gregtechceu.gtceu.integration.ae2.machine.*;
import com.gregtechceu.gtceu.integration.ae2.machine.feature.IGridConnectedMachine;

import net.minecraft.MethodsReturnNonnullByDefault;

import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.PanelSyncManager;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(
    value = {
        MEInputBusPartMachine.class, MEInputHatchPartMachine.class, MEOutputBusPartMachine.class,
        MEOutputHatchPartMachine.class, MEPatternBufferPartMachine.class
    }, remap = false
)
public abstract class MEWirelessPanelMixin {

    @ModifyArg(
        method = "buildMainUI",
        at = @At(
            value = "INVOKE",
            target = "Lbrachy/modularui/widgets/layout/Flow;child(Lbrachy/modularui/api/widget/IWidget;)Lbrachy/modularui/api/widget/IParentWidget;",
            ordinal = 0
        )
    )
    private IWidget sftcore$wirelessStatus(IWidget original, @Local(argsOnly = true) PanelSyncManager syncManager) {
        return WirelessMEPanel.header((IGridConnectedMachine) this, syncManager);
    }
}
