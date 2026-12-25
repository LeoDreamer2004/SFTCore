package org.leodreamer.sftcore.common.machine.trait;

import org.leodreamer.sftcore.integration.gregtech.MachineRecipeIO;

import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.ActionResult;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

/** Default machine logic. GTM owns the tick loop, conditions, failure handling and completion. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class SFTRecipeLogic extends RecipeLogic {

    // Custom availability checks can have side effects, e.g. interrupting an engine without lubricant.
    private static final ClassValue<Boolean> CAN_COALESCE = new ClassValue<>() {

        @Override
        protected Boolean computeValue(Class<?> type) {
            try {
                var owner = type.getMethod("isRecipeLogicAvailable").getDeclaringClass();
                return owner == IRecipeLogicMachine.class || owner == WorkableMultiblockMachine.class;
            } catch (NoSuchMethodException | SecurityException ignored) {
                return false;
            }
        }
    };

    /** Structure and status changes still call updateTickSubscription directly. Only merge handler wakeups. */
    public static Runnable energyHandlerListener(
        IRecipeLogicMachine machine, RecipeHandlerList handlers, Runnable original
    ) {
        if (
            handlers.hasCapability(EURecipeCapability.CAP) &&
                machine.getRecipeLogic() instanceof SFTRecipeLogic logic &&
                CAN_COALESCE.get(logic.getMachine().getClass())
        ) {
            return logic::wakeIfIdle;
        }
        return original;
    }

    private void wakeIfIdle() {
        if (subscription == null || !subscription.isStillSubscribed()) {
            updateTickSubscription();
        }
    }

    @Override
    public ActionResult handleTickRecipe(GTRecipe recipe) {
        if (!recipe.hasTick()) {
            return ActionResult.SUCCESS;
        }
        if (lastUnrolledRecipe != null) {
            var result = MachineRecipeIO.tryEnergyTick(getRLMachine(), recipe, lastUnrolledRecipe);
            if (result != null) {
                return result;
            }
        }
        return super.handleTickRecipe(recipe);
    }

    @Override
    public void setupRecipe(GTRecipe recipe) {
        if (!getRLMachine().beforeWorking(recipe)) {
            setStatus(Status.IDLE);
            consecutiveRecipes = 0;
            progress = 0;
            duration = 0;
            isActive = false;
            syncDataHolder.resyncAllFields();
            return;
        }

        if (lastRecipe != null && !recipe.equals(lastRecipe)) {
            chanceCaches.clear();
        }
        // A restart supplies a fresh per-machine result. Never run the registry recipe or the display copy in place.
        boolean fixedRestart = alwaysTryModifyRecipe && recipe == lastRecipe && lastOriginRecipe != null &&
            recipe != lastOriginRecipe && recipe != lastUnrolledRecipe &&
            MachineRecipeIO.canReuseForRestart(getMachine(), recipe);
        if (!fixedRestart || lastUnrolledRecipe == null || !MachineRecipeIO.sameDisplay(recipe, lastUnrolledRecipe)) {
            lastUnrolledRecipe = recipe.copy();
            syncDataHolder.markClientSyncFieldDirty("lastUnrolledRecipe");
        }
        var running = fixedRestart ? recipe : RecipeHelper.doPrerolls(recipe, chanceCaches);
        startingRecipe = running;
        consumedInputs.clear();
        if (!handleRecipeIO(running, IO.IN).isSuccess()) {
            lastRecipe = null;
            lastUnrolledRecipe = null;
            syncDataHolder.markClientSyncFieldDirty("lastUnrolledRecipe");
            return;
        }

        clearFailureReason();
        recipeDirty = false;
        lastRecipe = running;
        setStatus(Status.WORKING);
        progress = 0;
        duration = running.duration;
        isActive = true;
        syncDataHolder.resyncAllFields();
    }
}
