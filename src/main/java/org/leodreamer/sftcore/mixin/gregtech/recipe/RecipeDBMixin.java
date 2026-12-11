package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.api.feature.IRecipeSearchCache;
import org.leodreamer.sftcore.api.recipe.cache.RecipeSearchCache;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.recipe.lookup.RecipeDB;
import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.AbstractMapIngredient;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = RecipeDB.class, remap = false)
public abstract class RecipeDBMixin {

    @Inject(method = "fromHolder", at = @At("HEAD"), cancellable = true)
    private void sftcore$reuseSearchInputs(
        IRecipeCapabilityHolder holder, CallbackInfoReturnable<List<List<AbstractMapIngredient>>> cir
    ) {
        var handlers = holder.getCapabilitiesFlat().getOrDefault(IO.IN, Map.of());
        if (handlers.isEmpty()) {
            cir.setReturnValue(null);
            return;
        }
        var inputs = new ArrayList<List<AbstractMapIngredient>>(handlers.size() * 8);
        for (var entry : handlers.entrySet()) {
            var cap = entry.getKey();
            if (!cap.isRecipeSearchFilter()) {
                continue;
            }
            for (var handler : entry.getValue()) {
                var cache = handler instanceof IRecipeSearchCache cached ? cached.sftcore$getRecipeSearchCache() : null;
                inputs.addAll(cache == null ? RecipeSearchCache.convert(handler, cap) : cache.get(handler, cap));
            }
        }
        cir.setReturnValue(inputs.isEmpty() ? null : inputs);
    }
}
