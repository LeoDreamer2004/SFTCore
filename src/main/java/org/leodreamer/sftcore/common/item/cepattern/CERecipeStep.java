package org.leodreamer.sftcore.common.item.cepattern;

import org.leodreamer.sftcore.integration.IntegrateMods;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

import appeng.api.stacks.GenericStack;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.crafter.MechanicalCraftingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * A general adapter step for create recipes
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record CERecipeStep(
    ResourceLocation id,
    ResourceLocation typeId,
    String titleKey,
    ItemStack machineIcon,
    List<SizedIngredient> itemInputs,
    List<SizedFluidIngredient> fluidInputs,
    List<ProcessingOutput> itemOutputs,
    List<FluidStack> fluidOutputs,
    int duration
) {

    public static Optional<CERecipeStep> fromRecipe(RecipeHolder<?> holder, HolderLookup.Provider registries) {
        var recipe = holder.value();
        return switch (recipe) {
            case ProcessingRecipe<?, ?> processingRecipe -> Optional.of(from(holder.id(), processingRecipe));
            case MechanicalCraftingRecipe mechanicalCraftingRecipe -> Optional
                .of(from(holder.id(), mechanicalCraftingRecipe, registries));
            case SequencedAssemblyRecipe sequencedAssemblyRecipe -> Optional
                .of(from(holder.id(), sequencedAssemblyRecipe));
            default -> Optional.empty();
        };
    }

    public static Optional<CERecipeStep> fromId(ResourceLocation id, Level level) {
        var recipe = level.getRecipeManager().byKey(id);
        return recipe.flatMap(holder -> fromRecipe(holder, level.registryAccess()));
    }

    public Component typeName() {
        return Component.translatable(titleKey);
    }

    public @Nullable GenericStack primaryResult() {
        for (var output : itemOutputs) {
            var stack = GenericStack.fromItemStack(output.getStack());
            if (stack != null && output.getChance() > 0) {
                return stack;
            }
        }
        for (var output : fluidOutputs) {
            var stack = GenericStack.fromFluidStack(output);
            if (stack != null) {
                return stack;
            }
        }
        return null;
    }

    private static CERecipeStep from(ResourceLocation id, ProcessingRecipe<?, ?> recipe) {
        var type = recipe.getTypeInfo();
        return new CERecipeStep(
            id,
            type.getId(),
            titleKey(type),
            machineIcon(type),
            sizedInputs(recipe.getIngredients(), 1),
            recipe.getFluidIngredients(),
            recipe.getRollableResults(),
            recipe.getFluidResults(),
            Math.max(1, recipe.getProcessingDuration())
        );
    }

    private static CERecipeStep from(
        ResourceLocation id, MechanicalCraftingRecipe recipe, HolderLookup.Provider registries
    ) {
        var output = recipe.getResultItem(registries);
        var outputs = output.isEmpty() ? List.<ProcessingOutput>of() :
            List.of(new ProcessingOutput(output.copy(), 1.0F));
        var type = AllRecipeTypes.MECHANICAL_CRAFTING;
        return new CERecipeStep(
            id,
            type.getId(),
            titleKey(type),
            machineIcon(type),
            sizedInputs(recipe.getIngredients(), 1),
            List.of(),
            outputs,
            List.of(),
            100
        );
    }

    private static CERecipeStep from(ResourceLocation id, SequencedAssemblyRecipe recipe) {
        var itemInputs = new ArrayList<Ingredient>();
        var fluidInputs = new ArrayList<SizedFluidIngredient>();
        int loops = Math.max(1, recipe.getLoops());
        int duration = 0;

        for (var sequencedRecipe : recipe.getSequence()) {
            duration += Math.max(1, sequencedRecipe.getRecipe().getProcessingDuration());
            var assembly = sequencedRecipe.getAsAssemblyRecipe();
            assembly.addAssemblyIngredients(itemInputs);
            assembly.addAssemblyFluidIngredients(fluidInputs);
        }
        var inputs = new ArrayList<SizedIngredient>();
        inputs.add(new SizedIngredient(recipe.getIngredient(), 1));
        inputs.addAll(sizedInputs(itemInputs, loops));
        fluidInputs
            .replaceAll(ingredient -> new SizedFluidIngredient(ingredient.ingredient(), ingredient.amount() * loops));

        var itemOutputs = normalizeSequencedOutputs(recipe.resultPool);
        var type = AllRecipeTypes.SEQUENCED_ASSEMBLY;
        return new CERecipeStep(
            id,
            type.getId(),
            titleKey(type),
            machineIcon(type),
            inputs,
            fluidInputs,
            itemOutputs,
            List.of(),
            Math.max(1, duration * loops)
        );
    }

    private static List<SizedIngredient> sizedInputs(List<Ingredient> ingredients, int multiplier) {
        return ingredients.stream().filter(ingredient -> !ingredient.isEmpty())
            .map(ingredient -> new SizedIngredient(ingredient, multiplier)).toList();
    }

    private static List<ProcessingOutput> normalizeSequencedOutputs(List<ProcessingOutput> resultPool) {
        float totalWeight = 0.0F;
        for (var output : resultPool) {
            if (!output.getStack().isEmpty() && output.getChance() > 0.0F) {
                totalWeight += output.getChance();
            }
        }
        if (totalWeight <= 0.0F) {
            return List.of();
        }

        var outputs = new ArrayList<ProcessingOutput>();
        for (var output : resultPool) {
            if (output.getStack().isEmpty() || output.getChance() <= 0.0F) {
                continue;
            }
            outputs.add(new ProcessingOutput(output.getStack().copy(), output.getChance() / totalWeight));
        }
        return outputs;
    }

    private static String titleKey(IRecipeTypeInfo type) {
        var typeId = type.getId();
        if (!IntegrateMods.CREATE.equals(typeId.getNamespace())) {
            return typeId.toLanguageKey("recipe_type");
        }
        String name = type instanceof AllRecipeTypes createType ? switch (createType) {
            case COMPACTING -> "packing";
            case CUTTING -> "sawing";
            case EMPTYING -> "draining";
            case FILLING -> "spout_filling";
            case SPLASHING -> "fan_washing";
            case HAUNTING -> "fan_haunting";
            default -> createType.getId().getPath();
        } : typeId.getPath();
        return IntegrateMods.CREATE + ".recipe." + name;
    }

    private static ItemStack machineIcon(IRecipeTypeInfo type) {
        if (!(type instanceof AllRecipeTypes createType)) {
            return AllBlocks.COGWHEEL.asStack();
        }
        return switch (createType) {
            case PRESSING -> AllBlocks.MECHANICAL_PRESS.asStack();
            case MIXING, COMPACTING, BASIN -> AllBlocks.MECHANICAL_MIXER.asStack();
            case DEPLOYING, ITEM_APPLICATION -> AllBlocks.DEPLOYER.asStack();
            case FILLING, EMPTYING -> AllBlocks.SPOUT.asStack();
            case CRUSHING -> AllBlocks.CRUSHING_WHEEL.asStack();
            case MILLING -> AllBlocks.MILLSTONE.asStack();
            case CUTTING -> AllBlocks.MECHANICAL_SAW.asStack();
            case SPLASHING, HAUNTING -> AllBlocks.ENCASED_FAN.asStack();
            case MECHANICAL_CRAFTING -> AllBlocks.MECHANICAL_CRAFTER.asStack();
            case SEQUENCED_ASSEMBLY -> AllBlocks.MECHANICAL_ARM.asStack();
            default -> AllBlocks.COGWHEEL.asStack();
        };
    }
}
