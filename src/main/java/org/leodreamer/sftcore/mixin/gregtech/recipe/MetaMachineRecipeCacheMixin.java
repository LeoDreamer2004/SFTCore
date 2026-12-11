package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.api.feature.IRecipeHandlerCache;
import org.leodreamer.sftcore.api.recipe.cache.RecipeHandlerCache;

import com.gregtechceu.gtceu.api.machine.MetaMachine;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = MetaMachine.class, remap = false)
public abstract class MetaMachineRecipeCacheMixin implements IRecipeHandlerCache {

    @Unique
    private RecipeHandlerCache sftcore$recipeHandlerCache;

    @Override
    public RecipeHandlerCache sftcore$getRecipeHandlerCache() {
        if (sftcore$recipeHandlerCache == null) {
            sftcore$recipeHandlerCache = new RecipeHandlerCache();
        }
        return sftcore$recipeHandlerCache;
    }

    @Inject(method = "onUnload", at = @At("TAIL"))
    private void sftcore$releaseRecipeCache(CallbackInfo ci) {
        sftcore$recipeHandlerCache = null;
    }
}
