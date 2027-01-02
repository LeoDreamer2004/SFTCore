package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.api.feature.IRecipeHandlerCache;
import org.leodreamer.sftcore.api.recipe.RecipeInterlock;
import org.leodreamer.sftcore.common.advancement.SFTCriteriaTriggers;
import org.leodreamer.sftcore.common.data.SFTDimensions;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.MagneticFields;
import org.leodreamer.sftcore.common.machine.multiblock.space.HabitatMachine;
import org.leodreamer.sftcore.common.machine.multiblock.space.SpaceNetwork;
import org.leodreamer.sftcore.integration.gregtech.MultiblockRecipeParts;
import org.leodreamer.sftcore.integration.gregtech.PatternRecipeSearch;

import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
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

    @Shadow
    protected abstract void clearFailureReason();

    @Shadow
    protected abstract void recordFailureReason(@Nullable GTRecipe recipe, @Nullable Component reason, double score);

    // Guard the subscribed callback rather than serverTick: miners and several other logics override it.
    @ModifyArg(
        method = "updateTickSubscription", at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/machine/MetaMachine;subscribeServerTick(Lcom/gregtechceu/gtceu/api/machine/TickableSubscription;Ljava/lang/Runnable;)Lcom/gregtechceu/gtceu/api/machine/TickableSubscription;"
        ), index = 1
    )
    private Runnable sftcore$requirePressure(Runnable tick) {
        var machine = getMachine();
        if (
            !(machine.getLevel() instanceof ServerLevel level) || !SFTDimensions.isVacuum(level) ||
                machine instanceof SpaceNetwork.Member
        ) {
            return tick;
        }
        var logic = (RecipeLogic) (Object) this;
        return () -> {
            if (HabitatMachine.isPressurized(level, machine.getBlockPos())) {
                if (logic.getBestFailureReason() == HabitatMachine.VACUUM_REASON) {
                    clearFailureReason();
                }
                tick.run();
                return;
            }
            // Keep an idle machine idle: its cached last recipe may already have delivered its outputs.
            if (logic.isWorking()) {
                RecipeInterlock.pause(logic, HabitatMachine.VACUUM_REASON);
            }
            if (logic.getBestFailureReason() != HabitatMachine.VACUUM_REASON) {
                clearFailureReason();
                recordFailureReason(lastRecipe, HabitatMachine.VACUUM_REASON, Double.POSITIVE_INFINITY);
            }
        };
    }

    // A bonus step pays its full tick I/O. An unaffordable bonus must not trigger GT's power-loss regression.
    @WrapOperation(
        method = "serverTick", at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/machine/trait/recipe/RecipeLogic;handleRecipeWorking()V"
        )
    )
    private void sftcore$superfieldStep(RecipeLogic logic, Operation<Void> original) {
        int progress = logic.getProgress();
        original.call(logic);
        if (
            lastRecipe != null && !lastRecipe.conditions.isEmpty() && logic.isWorking() &&
                logic.getProgress() > progress && logic.getProgress() < logic.getDuration() &&
                MagneticFields.accelerates(getMachine(), lastRecipe) &&
                RecipeHelper.matchTickRecipe(logic.getRLMachine(), lastRecipe).isSuccess()
        ) {
            original.call(logic);
        }
    }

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
    private boolean sftcore$tryPatternSlot(RecipeLogic logic, GTRecipe match, Operation<Boolean> original) {
        var patterns = sftcore$patternSearch();
        if (patterns == null) {
            return original.call(logic, match);
        }
        if (!patterns.tryCandidate(logic, match)) {
            return false;
        }
        lastOriginRecipe = match;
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
