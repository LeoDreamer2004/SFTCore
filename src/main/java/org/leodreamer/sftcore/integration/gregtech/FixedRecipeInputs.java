package org.leodreamer.sftcore.integration.gregtech;

import org.leodreamer.sftcore.api.recipe.cache.RecipeHandlerCache;

import com.gregtechceu.gtceu.api.capability.recipe.*;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.ActionResult;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

/** Matches fixed inputs without allocating a capability map for every port visited by RecipeRunner. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class FixedRecipeInputs {

    private FixedRecipeInputs() {}

    /** A null result delegates to GTM before any input has been consumed. */
    public static @Nullable ActionResult tryTransfer(
        IRecipeCapabilityHolder holder, GTRecipe recipe, Map<RecipeCapability<?>, List<Content>> contents,
        boolean simulated
    ) {
        if (
            !(holder instanceof WorkableElectricMultiblockMachine) || recipe.groupColor != -1 ||
                !recipe.ingredientActions.isEmpty() || contents.size() > 2
        ) {
            return null;
        }
        var items = contents.get(ItemRecipeCapability.CAP);
        var fluids = contents.get(FluidRecipeCapability.CAP);
        if (contents.size() != (items == null ? 0 : 1) + (fluids == null ? 0 : 1)) {
            return null;
        }
        var routes = RecipeHandlerCache.getRoutes(holder, IO.IN, false);
        if (routes == null) {
            return null;
        }
        var buses = prepare(routes.get(ItemRecipeCapability.CAP), items);
        var tanks = prepare(routes.get(FluidRecipeCapability.CAP), fluids);
        if (buses == null || tanks == null || !buses.transfer(recipe, true) || !tanks.transfer(recipe, true)) {
            return null;
        }
        if (!simulated) {
            // A handler that changed during commit must never cause a second withdrawal through GTM.
            if (!buses.transfer(recipe, false)) {
                return insufficient(ItemRecipeCapability.CAP);
            }
            if (!tanks.transfer(recipe, false)) {
                return insufficient(FluidRecipeCapability.CAP);
            }
        }
        return ActionResult.SUCCESS;
    }

    private static @Nullable Input prepare(
        @Nullable List<IRecipeHandler<?>> ports, @Nullable List<Content> entries
    ) {
        if (entries == null) {
            return Input.EMPTY;
        }
        if (entries.isEmpty() || ports == null || ports.isEmpty()) {
            return null;
        }
        for (var entry : entries) {
            if (entry.chance() != entry.maxChance() || MachineRecipeIO.isRanged(entry)) {
                return null;
            }
        }
        if (entries.size() == 1) {
            return new Input(ports, List.of(entries.getFirst().content()));
        }
        var values = new ArrayList<>(entries.size());
        for (var entry : entries) {
            values.add(entry.content());
        }
        return new Input(ports, values);
    }

    private static ActionResult insufficient(RecipeCapability<?> cap) {
        return ActionResult.fail(
            Component.translatable("gui.gtceu.recipe.insufficient_in").append(": ").append(cap.getName()), cap, IO.IN
        );
    }

    private record Input(List<IRecipeHandler<?>> ports, List<?> values) {

        private static final Input EMPTY = new Input(List.of(), List.of());

        private boolean transfer(GTRecipe recipe, boolean simulate) {
            var left = values;
            for (int i = 0; i < ports.size(); i++) {
                var handler = ports.get(i);
                if (handler.getTotalContentAmount() == 0 && !handler.getCapability().skipEmptyContentCheck()) {
                    continue;
                }
                // Keep GTM's per-handler content copies, extraction callbacks and consumed input tracking.
                left = handler.handleRecipe(IO.IN, recipe, left, simulate);
                if (left.isEmpty()) {
                    return true;
                }
            }
            return left.isEmpty();
        }
    }
}
