package org.leodreamer.sftcore.integration.gregtech;

import org.leodreamer.sftcore.api.feature.IMEPatternBufferCache;
import org.leodreamer.sftcore.common.machine.trait.SlotRestrictedRecipeHolder;

import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.ActionResult;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import javax.annotation.ParametersAreNonnullByDefault;

/** Checks cached slots first, then tries recipe candidates in GTM's search order. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PatternRecipeSearch {

    private final Buffer[] buffers;

    public PatternRecipeSearch(List<IMEPatternBufferCache> parts) {
        buffers = parts.stream().map(Buffer::new).toArray(Buffer[]::new);
    }

    public @Nullable GTRecipe find(RecipeLogic logic, Function<GTRecipe, ActionResult> matchRecipe) {
        for (var buffer : buffers) {
            var cached = buffer.tryCached(logic);
            if (cached != null) {
                return cached;
            }
        }

        var candidates = logic.searchRecipe();
        while (candidates.hasNext()) {
            var candidate = candidates.next();
            for (var buffer : buffers) {
                if (buffer.tryCandidate(logic, candidate)) {
                    return candidate;
                }
            }
            var match = matchRecipe.apply(candidate);
            if (!match.isSuccess()) {
                RecipeLogic.putFailureReason(logic, candidate, match.reason(), match.score());
                continue;
            }
            if (logic.lastFailedMatches == null) {
                logic.lastFailedMatches = new ArrayList<>();
            }
            logic.lastFailedMatches.add(candidate);
        }
        return null;
    }

    private static final class Buffer {

        private final IMEPatternBufferCache part;
        private SlotRestrictedRecipeHolder[] holders;

        private Buffer(IMEPatternBufferCache part) {
            this.part = part;
        }

        private @Nullable GTRecipe tryCached(RecipeLogic logic) {
            for (int slot = 0; slot < part.sftcore$getSlotCount(); slot++) {
                if (part.sftcore$isSlotEmpty(slot)) {
                    continue;
                }
                // A temporary shortage must not evict the recipe associated with the slot.
                var cached = part.sftcore$getCachedRecipe(slot);
                if (cached != null && trySlot(logic, slot, cached)) {
                    return cached;
                }
            }
            return null;
        }

        private boolean tryCandidate(RecipeLogic logic, GTRecipe recipe) {
            for (int slot = 0; slot < part.sftcore$getSlotCount(); slot++) {
                if (!part.sftcore$isSlotEmpty(slot) && trySlot(logic, slot, recipe)) {
                    return true;
                }
            }
            return false;
        }

        private boolean trySlot(RecipeLogic logic, int slot, GTRecipe recipe) {
            var handler = part.sftcore$getSlotHandler(slot);
            if (handler == null) {
                return false;
            }
            var machine = logic.getRLMachine();
            var modified = machine.fullModifyRecipe(recipe.copy());
            if (modified == null) {
                return false;
            }
            var conditions = RecipeHelper.checkConditions(modified, logic);
            if (!conditions.isSuccess()) {
                RecipeLogic.putFailureReason(logic, recipe, conditions.reason(), conditions.score());
                return false;
            }

            int size = part.sftcore$getSlotCount();
            if (holders == null || holders.length != size) {
                holders = new SlotRestrictedRecipeHolder[size];
            }
            var holder = holders[slot];
            if (holder == null || holder.getSelectedInputSlot() != handler) {
                holder = new SlotRestrictedRecipeHolder(machine, handler);
                holders[slot] = holder;
            }
            if (!RecipeHelper.matchContents(holder.refresh(), modified).isSuccess()) {
                return false;
            }

            logic.setupRecipe(modified);
            if (logic.getLastRecipe() == null || !logic.isWorking()) {
                return false;
            }
            part.sftcore$setCachedRecipe(slot, recipe);
            return true;
        }
    }
}
