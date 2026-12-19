package org.leodreamer.sftcore.mixin.gregtech.xei;

import org.leodreamer.sftcore.client.gui.recipe.GTRecipePanel;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeViewerWidget;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = GTRecipeViewerWidget.class, remap = false)
public abstract class GTRecipeViewerWidgetMixin {

    @Shadow
    private int tier;
    @Shadow
    private GTRecipe modifiedRecipe;

    @Unique
    private GTRecipePanel sftcore$panel;

    @Inject(method = "loadContentIntoSlots", at = @At("HEAD"))
    private void sftcore$refreshPanel(CallbackInfo ci) {
        if (sftcore$panel == null) {
            sftcore$panel = new GTRecipePanel((GTRecipeViewerWidget) (Object) this, modifiedRecipe, tier);
        } else {
            sftcore$panel.update(modifiedRecipe, tier);
        }
    }

    /**
     * @author LeoDreamer
     * @reason Render integrated requirements once, delegating the remaining conditions and modifiers to GTM.
     */
    @Overwrite
    private void buildAdditionalRecipeContent() {
        sftcore$panel.addRequirements(modifiedRecipe);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void sftcore$placeControls(GTRecipe recipe, CallbackInfo ci) {
        sftcore$panel.finish();
    }
}
