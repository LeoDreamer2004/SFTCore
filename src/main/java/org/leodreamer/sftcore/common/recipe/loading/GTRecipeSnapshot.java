package org.leodreamer.sftcore.common.recipe.loading;

import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeSerializer;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.ingredient.EnergyStack;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntCircuitIngredient;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.crafting.Ingredient;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import net.neoforged.neoforge.common.crafting.IntersectionIngredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.crafting.SingleFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.TagFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

/** Copies supported GT recipes without resolving tags or sharing mutable state with the builder. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class GTRecipeSnapshot {

    private GTRecipeSnapshot() {}

    static @Nullable GTRecipe create(GTRecipe recipe) {
        if (
            recipe.getClass() != GTRecipe.class || recipe.getSerializer().getClass() != GTRecipeSerializer.class ||
                !recipe.conditions.isEmpty() || !recipe.ingredientActions.isEmpty() ||
                !recipe.inputChanceLogics.isEmpty() || !recipe.outputChanceLogics.isEmpty() ||
                !recipe.tickInputChanceLogics.isEmpty() || !recipe.tickOutputChanceLogics.isEmpty() ||
                recipe.duration < 0
        ) {
            return null;
        }

        var inputs = copyContents(recipe.inputs);
        var outputs = copyContents(recipe.outputs);
        var tickInputs = copyContents(recipe.tickInputs);
        var tickOutputs = copyContents(recipe.tickOutputs);
        if (inputs == null || outputs == null || tickInputs == null || tickOutputs == null) {
            return null;
        }

        // Keep the builder's NBT types. A JSON round trip can narrow numeric tags.
        var data = recipe.data.isEmpty() ? new CompoundTag() : recipe.data.copy();

        // As on the codec path, GTM assigns the winning holder's ID when staging the recipe.
        return new GTRecipe(
            recipe.recipeType, inputs, outputs, tickInputs, tickOutputs,
            Map.of(), Map.of(), Map.of(), Map.of(), List.of(), List.of(), data,
            recipe.duration, recipe.parallels, recipe.subtickParallels, recipe.batchParallels,
            recipe.recipeCategory, recipe.groupColor, recipe.keepSpoilingProgress
        );
    }

    private static @Nullable Map<RecipeCapability<?>, List<Content>> copyContents(
        Map<RecipeCapability<?>, List<Content>> contents
    ) {
        if (contents.isEmpty()) {
            return Map.of();
        }
        var result = new Object2ObjectArrayMap<RecipeCapability<?>, List<Content>>(contents.size());
        for (var entry : contents.entrySet()) {
            var list = new ArrayList<Content>(entry.getValue().size());
            for (var source : entry.getValue()) {
                var copy = copyIngredient(entry.getKey(), source.content());
                if (copy == null || source.chance() < 0 || source.maxChance() < 0) {
                    return null;
                }
                list.add(new Content(copy, source.chance(), source.maxChance()));
            }
            result.put(entry.getKey(), list);
        }
        return result;
    }

    private static @Nullable Object copyIngredient(RecipeCapability<?> capability, @Nullable Object value) {
        return switch (value) {
            case EnergyStack energy when capability == EURecipeCapability.CAP &&
                energy.voltage() >= 0 && energy.amperage() > 0 -> energy;
            case SizedIngredient item when capability == ItemRecipeCapability.CAP -> copyItem(item);
            case SizedFluidIngredient fluid when capability == FluidRecipeCapability.CAP -> copyFluid(fluid);
            case null, default -> null;
        };
    }

    private static @Nullable SizedFluidIngredient copyFluid(SizedFluidIngredient fluid) {
        var ingredient = fluid.ingredient();
        if (ingredient.getClass() == SingleFluidIngredient.class) {
            return new SizedFluidIngredient(
                new SingleFluidIngredient(((SingleFluidIngredient) ingredient).fluid()), fluid.amount()
            );
        }
        if (ingredient.getClass() == TagFluidIngredient.class) {
            return new SizedFluidIngredient(
                new TagFluidIngredient(((TagFluidIngredient) ingredient).tag()), fluid.amount()
            );
        }
        return null;
    }

    private static @Nullable SizedIngredient copyItem(SizedIngredient item) {
        var ingredient = item.ingredient();
        if (ingredient.isCustom()) {
            var custom = ingredient.getCustomIngredient();
            if (custom instanceof IntersectionIngredient(var children)) {
                return copyTagIntersection(children, item.count());
            }
            // GTM's circuit codec interns the configuration, but its vanilla wrapper has a per-load cache.
            return custom instanceof IntCircuitIngredient circuit && circuit.getClass() == IntCircuitIngredient.class ?
                new SizedIngredient(circuit.toVanilla(), item.count()) : null;
        }

        // Only copy the definition. getItems() can still see the previous reload's tags here.
        var values = ingredient.getValues();
        if (values.length != 1) {
            return null;
        }
        return switch (values[0]) {
            case Ingredient.TagValue(var tag) -> SizedIngredient.of(tag, item.count());
            // ItemValue uses SIMPLE_ITEM_CODEC. Count belongs to SizedIngredient.
            case Ingredient.ItemValue(var stack) when !stack.isEmpty() -> SizedIngredient
                .of(stack.getItem(), item.count());
            default -> null;
        };
    }

    private static @Nullable SizedIngredient copyTagIntersection(List<Ingredient> children, int count) {
        var copies = new ArrayList<Ingredient>(children.size());
        for (var child : children) {
            if (child.isCustom()) {
                return null;
            }
            var values = child.getValues();
            if (values.length != 1 || !(values[0] instanceof Ingredient.TagValue(var tag))) {
                return null;
            }
            copies.add(Ingredient.of(tag));
        }
        return new SizedIngredient(new IntersectionIngredient(copies).toVanilla(), count);
    }
}
