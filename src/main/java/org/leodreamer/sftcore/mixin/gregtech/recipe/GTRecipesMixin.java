package org.leodreamer.sftcore.mixin.gregtech.recipe;

import com.gregtechceu.gtceu.common.data.GTRecipes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GTRecipes.class, remap = false)
public abstract class GTRecipesMixin {

    @Inject(method = "recipeRemoval", at = @At("HEAD"), cancellable = true)
    private static void sftcore$disableRecipeRemoval(CallbackInfo ci) {
        GTRecipes.RECIPE_FILTERS.clear();
        ci.cancel();
    }
}
