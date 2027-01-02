package org.leodreamer.sftcore.integration.gregtech;

import org.leodreamer.sftcore.api.feature.IMEPatternBufferCache;
import org.leodreamer.sftcore.api.feature.IRecipeHandlerCache;
import org.leodreamer.sftcore.api.recipe.cache.RecipeHandlerCache;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapabilityVersions;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerGroup;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;

import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Checks cached slots first, then tries recipe candidates in GTM's search order. */
public final class PatternRecipeSearch {

    private final Buffer[] buffers;

    public PatternRecipeSearch(List<IMEPatternBufferCache> parts) {
        buffers = parts.stream().map(Buffer::new).toArray(Buffer[]::new);
    }

    public @Nullable GTRecipe tryCached(RecipeLogic logic) {
        for (var buffer : buffers) {
            var cached = buffer.tryCached(logic);
            if (cached != null) {
                return cached;
            }
        }

        return null;
    }

    public boolean tryCandidate(RecipeLogic logic, GTRecipe candidate) {
        for (var buffer : buffers) {
            if (buffer.tryCandidate(logic, candidate)) {
                return true;
            }
        }
        return false;
    }

    private static final class Buffer {

        private final IMEPatternBufferCache part;
        private SlotView[] holders;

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
                holders = new SlotView[size];
            }
            var holder = holders[slot];
            if (holder == null || holder.selectedInputSlot != handler) {
                holder = new SlotView(machine, handler);
                holders[slot] = holder;
            }
            var match = RecipeHelper.matchContents(holder.refresh(), modified);
            if (!match.isSuccess()) {
                RecipeLogic.putFailureReason(logic, recipe, match.reason(), match.score());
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

    private static final class SlotView implements IRecipeCapabilityHolder, IRecipeHandlerCache {

        private final IRecipeCapabilityHolder original;
        private final RecipeHandlerList selectedInputSlot;
        private final RecipeHandlerCache handlerCache = new RecipeHandlerCache();
        private final RecipeCapabilityVersions recipeVersions = new RecipeCapabilityVersions();
        private int originalTopology;
        private RecipeHandlerGroup selectedGroup;
        private final Map<IO, List<RecipeHandlerList>> originalHandlers = new EnumMap<>(IO.class);
        private final Map<IO, Map<RecipeCapability<?>, List<IRecipeHandler<?>>>> originalFlatMaps = new EnumMap<>(
            IO.class
        );
        private final Map<RecipeHandlerList, Boolean> bypass = new IdentityHashMap<>();
        @Getter
        private final Map<IO, List<RecipeHandlerList>> capabilitiesProxy = new EnumMap<>(IO.class);

        private final Map<IO, Map<RecipeCapability<?>, List<IRecipeHandler<?>>>> capabilitiesFlat = new EnumMap<>(
            IO.class
        );

        private SlotView(IRecipeCapabilityHolder original, RecipeHandlerList selectedInputSlot) {
            this.original = original;
            this.selectedInputSlot = selectedInputSlot;
            rebuild();
        }

        private SlotView refresh() {
            var proxies = original.getCapabilitiesProxy();
            if (
                originalTopology != original.getRecipeVersions().topologyVersion ||
                    selectedGroup != selectedInputSlot.getGroup() || proxies.size() != originalHandlers.size()
            ) {
                rebuild();
                return this;
            }
            for (var entry : proxies.entrySet()) {
                var current = entry.getValue();
                var previous = originalHandlers.get(entry.getKey());
                if (
                    previous == null || previous.size() != current.size() ||
                        originalFlatMaps.get(entry.getKey()) != original.getCapabilitiesFlat().get(entry.getKey())
                ) {
                    rebuild();
                    return this;
                }
                for (int i = 0; i < current.size(); i++) {
                    var handler = current.get(i);
                    if (
                        handler != previous.get(i) ||
                            handler.doesCapabilityBypassDistinct() != bypass.get(handler)
                    ) {
                        rebuild();
                        return this;
                    }
                }
            }
            return this;
        }

        private void rebuild() {
            originalTopology = original.getRecipeVersions().topologyVersion;
            selectedGroup = selectedInputSlot.getGroup();
            recipeVersions.topologyVersion++;
            handlerCache.clear();
            capabilitiesProxy.clear();
            capabilitiesFlat.clear();
            originalHandlers.clear();
            originalFlatMaps.clear();
            bypass.clear();
            for (var entry : original.getCapabilitiesProxy().entrySet()) {
                var io = entry.getKey();
                originalHandlers.put(io, new ArrayList<>(entry.getValue()));
                originalFlatMaps.put(io, original.getCapabilitiesFlat().get(io));

                for (var handlerList : entry.getValue()) {
                    bypass.put(handlerList, handlerList.doesCapabilityBypassDistinct());
                    if (io != IO.IN || handlerList == selectedInputSlot || handlerList.doesCapabilityBypassDistinct()) {
                        include(handlerList);
                    }
                }
            }

            if (!capabilitiesProxy.getOrDefault(IO.IN, List.of()).contains(selectedInputSlot)) {
                include(selectedInputSlot);
            }
        }

        // The machine owns these lists. addHandlerList would redirect their version tracking and subscribe again.
        private void include(RecipeHandlerList list) {
            if (list == RecipeHandlerList.NO_DATA) {
                return;
            }
            var io = list.getHandlerIO();
            capabilitiesProxy.computeIfAbsent(io, ignored -> new ArrayList<>()).add(list);
            var flat = capabilitiesFlat.computeIfAbsent(io, ignored -> new IdentityHashMap<>());
            list.getHandlerMap().forEach(
                (cap, handlers) -> flat.computeIfAbsent(cap, ignored -> new ArrayList<>())
                    .addAll(handlers)
            );
        }

        @Override
        public RecipeCapabilityVersions getRecipeVersions() {
            // Contents are shared, but GTM's cached groups belong to this slot alone.
            var source = original.getRecipeVersions();
            recipeVersions.inputVersion = source.inputVersion;
            recipeVersions.outputVersion = source.outputVersion;
            return recipeVersions;
        }

        @Override
        public RecipeHandlerCache sftcore$getRecipeHandlerCache() {
            return handlerCache;
        }

        @Override
        public Map<IO, Map<RecipeCapability<?>, List<IRecipeHandler<?>>>> getCapabilitiesFlat() {
            return capabilitiesFlat;
        }
    }
}
