package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.api.recipe.cache.RecipeSearchCache;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.crafting.RecipeManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {

    @Inject(
        method = {
            "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            "replaceRecipes"
        },
        at = @At("HEAD"),
        require = 2
    )
    private void sftcore$invalidateRecipeCaches(CallbackInfo ci) {
        RecipeSearchCache.invalidateAll();
    }
}
