package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.api.feature.IRecipeHandlerCache;
import org.leodreamer.sftcore.common.advancement.SFTCriteriaTriggers;
import org.leodreamer.sftcore.integration.gregtech.MultiblockRecipeParts;
import org.leodreamer.sftcore.integration.gregtech.PatternRecipeSearch;

import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hooks shared by default and machine-specific recipe logic, including distillation and assembly lines. */
@Mixin(value = RecipeLogic.class, remap = false)
public abstract class RecipeLogicMixin extends MachineTrait {

    @Shadow
    @Nullable
    protected GTRecipe lastRecipe;

    @Shadow
    @Nullable
    protected GTRecipe lastOriginRecipe;

    @Shadow
    protected boolean recipeDirty;

    @Unique
    private @Nullable PatternRecipeSearch sftcore$patternSearch() {
        if (!(getMachine() instanceof MultiblockRecipeParts.Source source)) {
            return null;
        }
        var parts = source.sftcore$getRecipeParts();
        return parts == null ? null : parts.patterns();
    }

    @Inject(method = "resetRecipeLogic", at = @At("TAIL"))
    private void sftcore$clearRecipeHandlers(CallbackInfo ci) {
        if (getMachine() instanceof IRecipeHandlerCache cached) {
            cached.sftcore$getRecipeHandlerCache().clear();
        }
    }

    // GTM has already tried the previous recipe here. A cached slot can avoid opening a new recipe iterator.
    @Inject(
        method = "findAndHandleRecipe", at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/machine/trait/recipe/RecipeLogic;searchRecipe()Ljava/util/Iterator;"
        ), cancellable = true
    )
    private void sftcore$searchPatternSlots(CallbackInfo ci) {
        var patterns = sftcore$patternSearch();
        if (patterns == null) {
            return;
        }
        var cached = patterns.tryCached((RecipeLogic) (Object) this);
        if (cached == null) {
            return;
        }
        lastOriginRecipe = cached;
        syncDataHolder.markClientSyncFieldDirty("lastUnrolledRecipe");
        recipeDirty = false;
        ci.cancel();
    }

    // Let GTM track empty searches and failures. Check slot isolation on both initial attempts and retries.
    @WrapOperation(
        method = { "handleSearchingRecipes", "serverTick" }, at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/machine/trait/recipe/RecipeLogic;checkMatchedRecipeAvailable(Lcom/gregtechceu/gtceu/api/recipe/GTRecipe;)Z"
        )
    )
    private boolean sftcore$tryPatternSlot(RecipeLogic logic, GTRecipe recipe, Operation<Boolean> original) {
        var patterns = sftcore$patternSearch();
        if (patterns == null) {
            return original.call(logic, recipe);
        }
        if (!patterns.tryCandidate(logic, recipe)) {
            return false;
        }
        lastOriginRecipe = recipe;
        logic.lastFailedMatches = null;
        return true;
    }

    @Inject(
        method = "onRecipeFinish",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/machine/trait/recipe/RecipeLogic;handleRecipeIO(Lcom/gregtechceu/gtceu/api/recipe/GTRecipe;Lcom/gregtechceu/gtceu/api/capability/recipe/IO;)Lcom/gregtechceu/gtceu/api/recipe/ActionResult;",
            shift = At.Shift.AFTER
        )
    )
    private void sftcore$triggerAdvancementWhenRecipeExecuted(CallbackInfo ci) {
        var recipe = this.lastOriginRecipe != null ? this.lastOriginRecipe : this.lastRecipe;
        var id = recipe == null ? null : recipe.getId();
        if (id != null) {
            SFTCriteriaTriggers.RECIPE_EXECUTED.trigger(getMachine(), id);
        }
    }
}
