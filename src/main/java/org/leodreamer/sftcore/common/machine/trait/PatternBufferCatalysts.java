package org.leodreamer.sftcore.common.machine.trait;

import org.leodreamer.sftcore.common.data.SFTDataComponents;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.item.VirtualItemProviderBehavior;

import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;
import com.gregtechceu.gtceu.common.machine.trait.ProgrammableCircuitSlotTrait;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.utils.GTMath;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

/** One reusable set of virtual inputs per worker, kept out of extractable and refundable stock. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PatternBufferCatalysts {

    public interface Slot {

        PatternBufferCatalysts sftcore$getCatalysts();
    }

    private final List<GenericStack> providers = new ArrayList<>();
    private final List<ItemStack> items = new ArrayList<>();

    public void clear() {
        providers.clear();
        items.clear();
    }

    public boolean accept(AEKey key, long amount) {
        if (
            amount <= 0 || !(key instanceof AEItemKey item) || item.getItem() != SFTItems.VIRTUAL_ITEM_PROVIDER.get() ||
                !item.getReadOnlyStack().has(SFTDataComponents.VIRTUAL_ITEM)
        ) {
            return false;
        }
        var catalyst = VirtualItemProviderBehavior.getVirtualItem(item.getReadOnlyStack());
        if (catalyst.isEmpty()) {
            return false;
        }
        providers.add(new GenericStack(key, amount));
        items.add(catalyst.copyWithCount(GTMath.saturatedCast(amount)));
        return true;
    }

    public List<GenericStack> providers() {
        return providers;
    }

    public List<ItemStack> items() {
        return items;
    }

    /**
     * GTM drops non-consumables from the debit request. Restore them for worker selection so identical
     * raw inputs in another slot cannot win the second pass with a different circuit.
     */
    public static Map<RecipeCapability<?>, List<Object>> selectionInputs(
        GTRecipe recipe, Map<RecipeCapability<?>, List<Object>> contents
    ) {
        var inputs = recipe.getInputContents(ItemRecipeCapability.CAP);
        if (inputs.stream().noneMatch(input -> input.chance() == 0)) {
            return contents;
        }
        var selection = new Reference2ObjectOpenHashMap<>(contents);
        var required = new ArrayList<>(contents.getOrDefault(ItemRecipeCapability.CAP, List.of()));
        for (var input : inputs) {
            if (input.chance() == 0) {
                required.add(input.content());
            }
        }
        selection.put(ItemRecipeCapability.CAP, required);
        return selection;
    }

    /** A null result rejects this worker before its shared circuit or catalysts are tried. */
    public @Nullable Map<RecipeCapability<?>, List<Object>> match(
        GTRecipe recipe, Map<RecipeCapability<?>, List<Object>> contents, ProgrammableCircuitSlotTrait circuit
    ) {
        if (items.isEmpty()) {
            return contents;
        }
        var requested = contents.get(ItemRecipeCapability.CAP);
        if (requested == null) {
            return null;
        }
        var remaining = new ArrayList<>(requested);
        for (var stack : items) {
            if (
                IntCircuitBehaviour.isIntegratedCircuit(stack) &&
                    (!circuit.isEnabled() || !circuit.isControllerAllowsCircuits() ||
                        !ConfigHolder.INSTANCE.machines.ghostCircuit)
            ) {
                return null;
            }
            if (CatalystItemStackHandler.isConsumed(recipe, stack) || !matchCatalyst(recipe, remaining, stack)) {
                return null;
            }
        }
        var result = new Reference2ObjectOpenHashMap<>(contents);
        if (remaining.isEmpty()) {
            result.remove(ItemRecipeCapability.CAP);
        } else {
            result.put(ItemRecipeCapability.CAP, remaining);
        }
        return result;
    }

    private static boolean matchCatalyst(GTRecipe recipe, List<Object> remaining, ItemStack stack) {
        for (var input : recipe.getInputContents(ItemRecipeCapability.CAP)) {
            if (input.chance() != 0) {
                continue;
            }
            var ingredient = (SizedIngredient) input.content();
            if (
                ingredient.count() <= stack.getCount() && ingredient.ingredient().test(stack) &&
                    remaining.remove(ingredient)
            ) {
                return true;
            }
        }
        return false;
    }
}
