package org.leodreamer.sftcore.common.item.cepattern;

import org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes;
import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.chance.logic.ChanceLogic;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.crafting.pattern.AEProcessingPattern;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import lombok.AccessLevel;
import lombok.Getter;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.*;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Compiled recipe from {@link CEPatternData} for GT & AE integration.
 * <p>
 * Note: all the chance outputs are using {@link ChanceLogic#OR} here,
 * simulating the {@link ChanceLogic#XOR} for recipes like assembly.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class CECompiledRecipe {

    public static final float REQUIRED_RPM = 64.0F;
    public static final float STRESS_PER_STEP = 1024.0F;

    @Getter(AccessLevel.PACKAGE)
    private final Map<Ingredient, SizedIngredient> itemInputs = new LinkedHashMap<>();
    @Getter(AccessLevel.PACKAGE)
    private final Map<AEItemKey, ItemStack> itemOutputs = new LinkedHashMap<>();
    @Getter(AccessLevel.PACKAGE)
    private final List<ChancedItemOutput> chancedItemOutputs = new ArrayList<>();
    @Getter(AccessLevel.PACKAGE)
    private final Map<FluidIngredient, SizedFluidIngredient> fluidInputs = new LinkedHashMap<>();
    @Getter(AccessLevel.PACKAGE)
    private final Map<AEFluidKey, FluidStack> fluidOutputs = new LinkedHashMap<>();
    private int duration;
    private int weightedSteps;

    CECompiledRecipe(CERecipeStep recipe) {
        addRecipe(recipe, 1);
    }

    public CECompiledRecipe(Level level, CEPatternData data) {
        for (int i = 0; i < data.size(); i++) {
            var recipe = CERecipeStep.fromId(data.recipeIds().get(i), level).orElse(null);
            if (recipe == null) {
                continue;
            }

            addRecipe(recipe, data.multipliers().get(i));
        }
        // Only guaranteed outputs can cancel inputs, regardless of recipe insertion order.
        cancelIntermediateItems();
        cancelIntermediateFluids();
    }

    private void addRecipe(CERecipeStep recipe, int multiplier) {
        weightedSteps += multiplier;
        duration += Math.max(1, recipe.duration()) * multiplier;
        recipe.itemInputs().forEach(ingredient -> addItemInput(ingredient, multiplier));
        recipe.fluidInputs().forEach(ingredient -> addFluidInput(ingredient, multiplier));
        recipe.itemOutputs().forEach(output -> addItemOutput(output, multiplier));
        recipe.fluidOutputs().forEach(stack -> addFluidOutput(stack, multiplier));
    }

    private boolean isEmpty() {
        return itemInputs.isEmpty() && itemOutputs.isEmpty() && chancedItemOutputs.isEmpty() &&
            fluidInputs.isEmpty() && fluidOutputs.isEmpty();
    }

    // --- IO ---

    private void addItemInput(SizedIngredient ingredient, int multiplier) {
        if (ingredient.ingredient().isEmpty()) {
            return;
        }
        itemInputs.merge(
            ingredient.ingredient(), new SizedIngredient(ingredient.ingredient(), ingredient.count() * multiplier),
            (oldValue, newValue) -> new SizedIngredient(oldValue.ingredient(), oldValue.count() + newValue.count())
        );
    }

    private void addFluidInput(SizedFluidIngredient ingredient, int multiplier) {
        if (ingredient.ingredient().isEmpty()) {
            return;
        }
        fluidInputs.merge(
            ingredient.ingredient(),
            new SizedFluidIngredient(ingredient.ingredient(), ingredient.amount() * multiplier),
            (
                oldValue, newValue
            ) -> new SizedFluidIngredient(oldValue.ingredient(), oldValue.amount() + newValue.amount())
        );
    }

    private void addItemOutput(ProcessingOutput output, int multiplier) {
        var stack = output.getStack();
        if (stack.isEmpty()) {
            return;
        }
        float chance = output.getChance();
        if (chance >= 1.0F) {
            var copied = stack.copy();
            copied.setCount(copied.getCount() * multiplier);
            var key = AEItemKey.of(copied);
            if (key == null) {
                return;
            }
            itemOutputs.merge(key, copied, (oldValue, newValue) -> {
                oldValue.grow(newValue.getCount());
                return oldValue;
            });
        } else if (chance > 0.0F) {
            int maxChance = ChanceLogic.getMaxChancedValue();
            int gtChance = Math.clamp(Math.round(chance * maxChance), 1, maxChance - 1);
            var copied = stack.copy();
            copied.setCount(copied.getCount() * multiplier);
            chancedItemOutputs.add(new ChancedItemOutput(copied, gtChance));
        }
    }

    private void addFluidOutput(FluidStack stack, int multiplier) {
        if (stack.isEmpty()) {
            return;
        }
        var copied = stack.copy();
        copied.setAmount(copied.getAmount() * multiplier);
        var key = AEFluidKey.of(copied);
        if (key == null) {
            return;
        }
        fluidOutputs.merge(key, copied, (oldValue, newValue) -> {
            oldValue.grow(newValue.getAmount());
            return oldValue;
        });
    }

    private void cancelIntermediateItems() {
        var inputs = itemInputs.entrySet().iterator();
        while (inputs.hasNext()) {
            var entry = inputs.next();
            var input = entry.getValue();
            int remaining = input.count();
            var outputs = itemOutputs.values().iterator();
            while (remaining > 0 && outputs.hasNext()) {
                var output = outputs.next();
                if (!input.ingredient().test(output)) {
                    continue;
                }
                int consumed = Math.min(remaining, output.getCount());
                remaining -= consumed;
                output.shrink(consumed);
                if (output.isEmpty()) {
                    outputs.remove();
                }
            }
            if (remaining == 0) {
                inputs.remove();
            } else if (remaining != input.count()) {
                entry.setValue(new SizedIngredient(input.ingredient(), remaining));
            }
        }
    }

    private void cancelIntermediateFluids() {
        var inputs = fluidInputs.entrySet().iterator();
        while (inputs.hasNext()) {
            var entry = inputs.next();
            var input = entry.getValue();
            int remaining = input.amount();
            var outputs = fluidOutputs.values().iterator();
            while (remaining > 0 && outputs.hasNext()) {
                var output = outputs.next();
                if (!input.ingredient().test(output)) {
                    continue;
                }
                int consumed = Math.min(remaining, output.getAmount());
                remaining -= consumed;
                output.shrink(consumed);
                if (output.isEmpty()) {
                    outputs.remove();
                }
            }
            if (remaining == 0) {
                inputs.remove();
            } else if (remaining != input.amount()) {
                entry.setValue(new SizedFluidIngredient(input.ingredient(), remaining));
            }
        }
    }

    // --- AE Integration ---

    public ItemStack makeAEProcessingPattern() {
        if (isEmpty()) {
            return ItemStack.EMPTY;
        }

        var inputs = toPatternInputs();
        var outputs = toPatternOutputs();
        if (
            inputs.isEmpty() || outputs.isEmpty() || inputs.size() > AEProcessingPattern.MAX_INPUT_SLOTS ||
                outputs.size() > AEProcessingPattern.MAX_OUTPUT_SLOTS
        ) {
            return ItemStack.EMPTY;
        }

        try {
            return PatternDetailsHelper.encodeProcessingPattern(inputs, outputs);
        } catch (IllegalArgumentException ignored) {
            return ItemStack.EMPTY;
        }
    }

    private List<GenericStack> toPatternInputs() {
        var inputs = new ArrayList<GenericStack>();
        itemInputs.values().stream()
            .map(CECompiledRecipe::toGenericStack)
            .filter(Objects::nonNull)
            .forEach(inputs::add);
        fluidInputs.values().stream()
            .map(CECompiledRecipe::toGenericStack)
            .filter(Objects::nonNull)
            .forEach(inputs::add);
        return inputs;
    }

    private List<GenericStack> toPatternOutputs() {
        var outputs = new ArrayList<GenericStack>();
        itemOutputs.values().stream()
            .map(GenericStack::fromItemStack)
            .filter(Objects::nonNull)
            .forEach(outputs::add);
        chancedItemOutputs.stream()
            .map(ChancedItemOutput::stack)
            .map(GenericStack::fromItemStack)
            .filter(Objects::nonNull)
            .forEach(outputs::add);
        fluidOutputs.values().stream()
            .map(GenericStack::fromFluidStack)
            .filter(Objects::nonNull)
            .forEach(outputs::add);
        return outputs;
    }

    private static @Nullable GenericStack toGenericStack(SizedIngredient ingredient) {
        var stacks = ingredient.getItems();
        if (stacks.length == 0 || stacks[0].isEmpty() || ingredient.count() <= 0) {
            return null;
        }
        var stack = stacks[0].copy();
        stack.setCount(ingredient.count());
        return GenericStack.fromItemStack(stack);
    }

    private static @Nullable GenericStack toGenericStack(SizedFluidIngredient ingredient) {
        var stacks = ingredient.getFluids();
        if (stacks.length == 0 || stacks[0].isEmpty()) {
            return null;
        }
        return GenericStack.fromFluidStack(stacks[0]);
    }

    // --- GT Integration ---

    public @Nullable GTRecipe toGTRecipe(ResourceLocation id) {
        if (isEmpty()) {
            return null;
        }

        var builder = SFTRecipeBuilder.of(id, SFTRecipeTypes.MECHANICAL_BOX_RECIPES);

        for (var input : itemInputs.values()) {
            builder.input(ItemRecipeCapability.CAP, input);
        }
        for (var input : fluidInputs.values()) {
            builder.input(FluidRecipeCapability.CAP, input);
        }
        for (var output : itemOutputs.values()) {
            builder.outputItems(output.copy());
        }
        for (var output : chancedItemOutputs) {
            builder.chancedOutput(output.stack().copy(), output.chance());
        }
        for (var stack : fluidOutputs.values()) {
            builder.outputFluids(stack.copy());
        }

        builder.duration(duration)
            .inputRPM(REQUIRED_RPM)
            .inputStress(STRESS_PER_STEP * weightedSteps);

        return builder.build();
    }

    record ChancedItemOutput(ItemStack stack, int chance) {}
}
