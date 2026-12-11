package org.leodreamer.sftcore.mixin.gregtech.recipe;

import com.gregtechceu.gtceu.common.data.GTRecipes;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = GTRecipes.class, remap = false)
public abstract class GTRecipesMixin {

    @Inject(method = "recipeRemoval", at = @At("HEAD"), cancellable = true)
    private static void sftcore$disableRecipeRemoval(CallbackInfo ci) {
        GTRecipes.RECIPE_FILTERS.clear();
        ci.cancel();
    }
}
