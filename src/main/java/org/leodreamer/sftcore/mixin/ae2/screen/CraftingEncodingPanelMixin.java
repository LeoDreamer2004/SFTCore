package org.leodreamer.sftcore.mixin.ae2.screen;

import org.leodreamer.sftcore.integration.ae2.feature.ISendToAssemblyMatrix;
import org.leodreamer.sftcore.integration.ae2.gui.AutoUploadButton;

import appeng.client.gui.WidgetContainer;
import appeng.client.gui.me.items.CraftingEncodingPanel;
import appeng.client.gui.me.items.EncodingModePanel;
import appeng.client.gui.me.items.PatternEncodingTermScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CraftingEncodingPanel.class)
public abstract class CraftingEncodingPanelMixin extends EncodingModePanel {

    @Unique
    private AutoUploadButton sftcore$transferToMatrixBtn;

    private CraftingEncodingPanelMixin(PatternEncodingTermScreen<?> screen, WidgetContainer widgets) {
        super(screen, widgets);
    }

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void initWithNewBtn(PatternEncodingTermScreen<?> screen, WidgetContainer widgets, CallbackInfo ci) {
        sftcore$transferToMatrixBtn = new AutoUploadButton((ISendToAssemblyMatrix) menu);
        widgets.add("craftingAutoTransfer", sftcore$transferToMatrixBtn);
    }

    @Inject(method = "setVisible", at = @At("TAIL"), remap = false)
    private void setVisibleWithNewBtn(boolean visible, CallbackInfo ci) {
        sftcore$transferToMatrixBtn.visible = visible;
        sftcore$transferToMatrixBtn.active = visible;
    }
}
