package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.common.config.SFTServerConfig;
import org.leodreamer.sftcore.common.event.RecipeDurationEvents;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.lookup.RecipeAdditionHandler;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = RecipeAdditionHandler.class, remap = false)
public abstract class RecipeAdditionHandlerMixin {

    // GTM may rebuild a recipe several times before staging the final instance.
    @Inject(method = "addStaging", at = @At("HEAD"))
    private void sftcore$scaleDuration(GTRecipe recipe, CallbackInfo ci) {
        if (SFTServerConfig.SPEC.isLoaded()) {
            RecipeDurationEvents.scale(recipe);
        }
    }
}
