package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.api.feature.IRecipeSearchCache;
import org.leodreamer.sftcore.api.recipe.cache.RecipeSearchCache;

import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableRecipeHandlerTrait;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = NotifiableRecipeHandlerTrait.class, remap = false)
public abstract class NotifiableRecipeHandlerTraitMixin implements IRecipeSearchCache {

    @Unique
    private RecipeSearchCache sftcore$searchCache;

    @Override
    public @Nullable RecipeSearchCache sftcore$getRecipeSearchCache() {
        // Overrides may expose live external inventories without local content-change notifications.
        var type = ((Object) this).getClass();
        if (type != NotifiableItemStackHandler.class && type != NotifiableFluidTank.class) {
            return null;
        }
        if (sftcore$searchCache == null) {
            sftcore$searchCache = new RecipeSearchCache();
        }
        return sftcore$searchCache;
    }

    @Inject(method = "notifyListeners", at = @At("HEAD"))
    private void sftcore$invalidateSearch(CallbackInfo ci) {
        if (sftcore$searchCache != null) {
            sftcore$searchCache.invalidate();
        }
    }
}
