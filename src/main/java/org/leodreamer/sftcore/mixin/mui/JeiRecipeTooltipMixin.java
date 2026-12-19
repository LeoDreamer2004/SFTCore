package org.leodreamer.sftcore.mixin.mui;

import org.leodreamer.sftcore.client.gui.tooltip.ModularTooltips;
import org.leodreamer.sftcore.common.config.SFTClientConfig;

import brachy.modularui.integration.jei.recipe.ModularUIJeiCategory;
import brachy.modularui.screen.ModularScreen;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@Mixin(value = ModularUIJeiCategory.UIWrapperWidget.class, remap = false)
public abstract class JeiRecipeTooltipMixin {

    @Shadow
    @Final
    private ModularScreen screen;

    // ModularUI copies only the lines. Restore the displayed ingredient so JEI can render a typed tooltip.
    @Inject(method = "getTooltip", at = @At("TAIL"))
    private void sftcore$restoreIngredient(
        ITooltipBuilder tooltipBuilder, double mouseX, double mouseY, CallbackInfo ci
    ) {
        if (!SFTClientConfig.ALLOY_TOOLTIPS.getAsBoolean() || tooltipBuilder.getLines().isEmpty()) {
            return;
        }
        var context = screen.getContext();
        if (context.getUISettings().drawTooltipExternally()) {
            var ingredient = ModularTooltips.hoveredIngredient(context);
            if (ingredient != null) {
                tooltipBuilder.setIngredient(ingredient);
            }
        }
    }
}
