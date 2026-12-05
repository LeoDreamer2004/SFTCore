package org.leodreamer.sftcore.mixin.ae2.crafting;

import org.leodreamer.sftcore.integration.emi.recipe.SFTEmiPatternHandler;

import appeng.integration.modules.emi.EmiEncodePatternHandler;
import appeng.menu.me.items.PatternEncodingTermMenu;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.handler.EmiCraftContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EmiEncodePatternHandler.class, remap = false)
public class EmiEncodePatternHandlerMixin<T extends PatternEncodingTermMenu> {

    @Inject(method = "craft", at = @At("TAIL"))
    private void handleEmiRecipe(
        EmiRecipe recipe,
        EmiCraftContext<T> context,
        CallbackInfoReturnable<Boolean> cir
    ) {
        SFTEmiPatternHandler.handleEmiRecipe(recipe, context);
    }
}
