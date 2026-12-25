package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.api.feature.IRecipeHandlerCache;
import org.leodreamer.sftcore.common.advancement.SFTCriteriaTriggers;
import org.leodreamer.sftcore.integration.gregtech.MultiblockRecipeParts;

import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.ActionResult;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

/** Hooks shared by default and machine-specific recipe logic, including distillation and assembly lines. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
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

    @Shadow
    protected abstract ActionResult matchRecipe(GTRecipe recipe);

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
        if (!(getMachine() instanceof MultiblockRecipeParts.Source source)) {
            return;
        }
        var parts = source.sftcore$getRecipeParts();
        if (parts == null || parts.patterns() == null) {
            return;
        }

        var logic = (RecipeLogic) (Object) this;
        lastOriginRecipe = parts.patterns().find(logic, this::matchRecipe);
        syncDataHolder.markClientSyncFieldDirty("lastUnrolledRecipe");
        recipeDirty = false;
        ci.cancel();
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
