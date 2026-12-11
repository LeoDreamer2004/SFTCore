package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.api.feature.IMEPatternBufferCache;
import org.leodreamer.sftcore.api.feature.IRecipeHandlerCache;
import org.leodreamer.sftcore.common.advancement.SFTCriteriaTriggers;
import org.leodreamer.sftcore.common.machine.trait.SlotRestrictedRecipeHolder;

import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.ActionResult;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = RecipeLogic.class, remap = false)
public abstract class RecipeLogicMixin extends MachineTrait {

    @Shadow
    @Nullable
    public List<GTRecipe> lastFailedMatches;

    @Shadow
    @Nullable
    protected GTRecipe lastRecipe;

    @Shadow
    @Nullable
    protected GTRecipe lastUnrolledRecipe;

    @Shadow
    @Nullable
    protected GTRecipe lastOriginRecipe;

    @Shadow
    protected boolean recipeDirty;

    @Shadow
    public abstract IRecipeLogicMachine getRLMachine();

    @Shadow
    protected abstract ActionResult checkRecipe(GTRecipe recipe);

    @Shadow
    protected abstract ActionResult matchRecipe(GTRecipe recipe);

    @Shadow
    public abstract void setupRecipe(GTRecipe recipe);

    @Shadow
    public abstract Iterator<GTRecipe> searchRecipe();

    @Shadow
    protected abstract void handleSearchingRecipes(Iterator<GTRecipe> matches);

    @Shadow
    protected abstract void clearFailureReason();

    @Shadow
    protected abstract void recordFailureReason(
        @Nullable GTRecipe recipe,
        @Nullable Component reason,
        double score
    );

    @Shadow
    private RecipeLogic.Status status;

    @Unique
    private MultiblockPartMachine[] sftcore$parts = new MultiblockPartMachine[0];
    @Unique
    private List<IMEPatternBufferCache> sftcore$buffers = List.of();
    @Unique
    private final Map<IMEPatternBufferCache, SlotRestrictedRecipeHolder[]> sftcore$slotHolders = new IdentityHashMap<>();

    @Inject(method = "resetRecipeLogic", at = @At("TAIL"))
    private void sftcore$clearPatternHolders(CallbackInfo ci) {
        sftcore$clearPatternHolders();
    }

    @Override
    public void onMachineUnload() {
        super.onMachineUnload();
        sftcore$clearPatternHolders();
    }

    @Unique
    private void sftcore$clearPatternHolders() {
        sftcore$parts = new MultiblockPartMachine[0];
        sftcore$buffers = List.of();
        sftcore$slotHolders.clear();
        if (getMachine() instanceof IRecipeHandlerCache cached) {
            cached.sftcore$getRecipeHandlerCache().clear();
        }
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

        if (recipe == null || recipe.id == null) {
            return;
        }

        SFTCriteriaTriggers.RECIPE_EXECUTED.trigger(getMachine(), recipe.id);
    }

    /**
     * @author LeoDreamer
     * @reason cache optimization for pattern buffer
     */
    @Overwrite
    public void findAndHandleRecipe() {
        lastFailedMatches = null;
        clearFailureReason();

        // Keep the fast unrolled recipe so ranged ingredients are rolled again per run.
        var previousRecipe = lastUnrolledRecipe;
        if (!recipeDirty && previousRecipe != null) {
            var lastCheck = checkRecipe(previousRecipe);
            if (lastCheck.isSuccess()) {
                lastRecipe = null;
                lastUnrolledRecipe = null;
                lastOriginRecipe = null;
                setupRecipe(previousRecipe);
                recipeDirty = false;
                return;
            }
            recordFailureReason(previousRecipe, lastCheck.reason(), Double.POSITIVE_INFINITY);
        }

        lastRecipe = null;
        lastUnrolledRecipe = null;
        lastOriginRecipe = null;

        var buffers = sftcore$getPatternBuffers();

        if (buffers.isEmpty()) {
            handleSearchingRecipes(searchRecipe());
            sftcore$syncLastRecipes();
            recipeDirty = false;
            return;
        }

        // Use our cached pattern
        if (sftcore$tryCachedPatternRecipes(buffers)) {
            recipeDirty = false;
            return;
        }

        sftcore$searchRecipesAndUpdatePatternCache(buffers);

        sftcore$syncLastRecipes();
        recipeDirty = false;
    }

    @Unique
    private void sftcore$syncLastRecipes() {
        syncDataHolder.markClientSyncFieldDirty("lastUnrolledRecipe");
    }

    @Unique
    private List<IMEPatternBufferCache> sftcore$getPatternBuffers() {
        var machine = getMachine();

        if (!(machine instanceof MultiblockControllerMachine controller) || !controller.isFormed()) {
            if (sftcore$parts.length != 0) {
                sftcore$clearPatternHolders();
            }
            return List.of();
        }

        var parts = controller.getParts();
        boolean unchanged = parts.size() == sftcore$parts.length;
        for (int i = 0; unchanged && i < parts.size(); i++) {
            unchanged = parts.get(i) == sftcore$parts[i];
        }
        if (unchanged) {
            return sftcore$buffers;
        }
        sftcore$parts = parts.toArray(MultiblockPartMachine[]::new);
        sftcore$slotHolders.clear();
        var result = new ArrayList<IMEPatternBufferCache>();
        for (var part : sftcore$parts) {
            if (part instanceof IMEPatternBufferCache cache) {
                result.add(cache);
            }
        }

        sftcore$buffers = result;
        return sftcore$buffers;
    }

    @Unique
    private boolean sftcore$tryCachedPatternRecipes(List<IMEPatternBufferCache> caches) {
        for (var cache : caches) {

            for (int slot = 0; slot < cache.sftcore$getSlotCount(); slot++) {
                var cached = cache.sftcore$getCachedRecipe(slot);

                if (cached == null) {
                    continue;
                }

                if (!cache.sftcore$hasInternalContent(slot)) {
                    continue;
                }

                // A temporary shortage does not invalidate the recipe associated with this worker slot.
                if (sftcore$tryRecipeFromSlot(cache, slot, cached, false)) {
                    return true;
                }
            }
        }

        return false;
    }

    @Unique
    private void sftcore$searchRecipesAndUpdatePatternCache(List<IMEPatternBufferCache> caches) {
        var matches = searchRecipe();

        while (matches.hasNext()) {
            var match = matches.next();

            for (var cache : caches) {

                for (int slot = 0; slot < cache.sftcore$getSlotCount(); slot++) {
                    if (!cache.sftcore$hasInternalContent(slot)) {
                        continue;
                    }

                    if (sftcore$tryRecipeFromSlot(cache, slot, match, true)) {
                        return;
                    }
                }
            }

            var matchResult = matchRecipe(match);
            if (!matchResult.isSuccess()) {
                recordFailureReason(match, matchResult.reason(), matchResult.score());
                continue;
            }

            if (lastFailedMatches == null) {
                lastFailedMatches = new ArrayList<>();
            }

            lastFailedMatches.add(match);
        }
    }

    @Unique
    private boolean sftcore$tryRecipeFromSlot(
        IMEPatternBufferCache cache,
        int slot,
        GTRecipe originRecipe,
        boolean updateCacheOnSuccess
    ) {
        var slotHandler = cache.sftcore$getSlotHandler(slot);
        if (slotHandler == null) {
            return false;
        }

        var modified = getRLMachine().fullModifyRecipe(originRecipe.copy());
        if (modified == null) {
            return false;
        }

        var self = (RecipeLogic) (Object) this;
        var conditionResult = RecipeHelper.checkConditions(modified, self);
        if (!conditionResult.isSuccess()) {
            RecipeLogic.putFailureReason(self, originRecipe, conditionResult.reason(), conditionResult.score());
            return false;
        }

        var holders = sftcore$slotHolders.get(cache);
        int count = cache.sftcore$getSlotCount();
        if (holders == null || holders.length != count) {
            holders = new SlotRestrictedRecipeHolder[count];
            sftcore$slotHolders.put(cache, holders);
        }
        var restrictedHolder = holders[slot];
        if (restrictedHolder == null || restrictedHolder.getSelectedInputSlot() != slotHandler) {
            restrictedHolder = new SlotRestrictedRecipeHolder(getRLMachine(), slotHandler);
            holders[slot] = restrictedHolder;
        }
        var matchResult = RecipeHelper.matchContents(restrictedHolder.refresh(), modified);

        if (!matchResult.isSuccess()) {
            return false;
        }

        setupRecipe(modified);

        if (lastRecipe != null && status == RecipeLogic.Status.WORKING) {
            lastOriginRecipe = originRecipe;

            if (updateCacheOnSuccess) {
                cache.sftcore$setCachedRecipe(slot, originRecipe);
            }

            return true;
        }

        return false;
    }
}
