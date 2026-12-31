package org.leodreamer.sftcore.common.machine.trait;

import org.leodreamer.sftcore.api.feature.IRecipeHandlerCache;
import org.leodreamer.sftcore.api.recipe.cache.RecipeHandlerCache;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapabilityVersions;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerGroup;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;

import lombok.Getter;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class SlotRestrictedRecipeHolder implements IRecipeCapabilityHolder, IRecipeHandlerCache {

    private final IRecipeCapabilityHolder original;
    @Getter
    private final RecipeHandlerList selectedInputSlot;
    private final RecipeHandlerCache handlerCache = new RecipeHandlerCache();
    private final RecipeCapabilityVersions recipeVersions = new RecipeCapabilityVersions();
    private int originalTopology;
    private RecipeHandlerGroup selectedGroup;
    private final Map<IO, List<RecipeHandlerList>> originalHandlers = new EnumMap<>(IO.class);
    private final Map<IO, Map<RecipeCapability<?>, List<IRecipeHandler<?>>>> originalFlatMaps = new EnumMap<>(IO.class);
    private final Map<RecipeHandlerList, Boolean> bypass = new IdentityHashMap<>();
    @Getter
    private final Map<IO, List<RecipeHandlerList>> capabilitiesProxy = new EnumMap<>(IO.class);

    private final Map<IO, Map<RecipeCapability<?>, List<IRecipeHandler<?>>>> capabilitiesFlat = new EnumMap<>(IO.class);

    public SlotRestrictedRecipeHolder(
        IRecipeCapabilityHolder original,
        RecipeHandlerList selectedInputSlot
    ) {
        this.original = original;
        this.selectedInputSlot = selectedInputSlot;
        rebuild();
    }

    public SlotRestrictedRecipeHolder refresh() {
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
