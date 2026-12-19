package org.leodreamer.sftcore.mixin.jei;

import org.leodreamer.sftcore.integration.jei.DeferredTooltipSearch;

import mezz.jei.gui.ingredients.IngredientFilter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = IngredientFilter.class, remap = false)
public abstract class IngredientFilterMixin {

    @Shadow
    public abstract void invalidateCache();

    @Shadow
    protected abstract void invalidateCandidateCache();

    @Shadow
    protected abstract void notifyListenersOfChange();

    @Inject(method = "<init>", at = @At("RETURN"))
    private void sftcore$refreshTooltipResults(CallbackInfo ci) {
        DeferredTooltipSearch.setRefresh(() -> {
            invalidateCache();
            invalidateCandidateCache();
            notifyListenersOfChange();
        });
    }
}
