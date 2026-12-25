package org.leodreamer.sftcore.integration.gregtech;

import org.leodreamer.sftcore.api.recipe.cache.RecipeHandlerCache;
import org.leodreamer.sftcore.common.machine.multiblock.part.CreativeEnergyHatchPartMachine;

import com.gregtechceu.gtceu.api.capability.recipe.*;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.SimpleGeneratorMachine;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.api.machine.WorkableTieredMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableEnergyContainer;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableLaserContainer;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.RecipeAmperageEnergyContainer;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerGroupColor;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.recipe.ActionResult;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.ingredient.EnergyStack;
import com.gregtechceu.gtceu.api.recipe.ingredient.IRangedIngredient;

import net.minecraft.MethodsReturnNonnullByDefault;

import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MachineRecipeIO {

    private MachineRecipeIO() {}

    /** A single fixed EU transfer already checks capacity before committing. All other ticks stay with GTM. */
    public static @Nullable ActionResult tryEnergyTick(
        IRecipeCapabilityHolder holder, GTRecipe recipe, GTRecipe displayed
    ) {
        if (!holder.hasCapabilityProxies()) {
            return null;
        }
        // GTM simulates the running recipe but takes the actual tick amounts from the unrolled recipe.
        if (recipe.tickOutputs.isEmpty() && displayed.tickOutputs.isEmpty()) {
            var energy = fixedEnergy(recipe.tickInputs);
            if (
                energy != null && energy.equals(fixedEnergy(displayed.tickInputs)) &&
                    transferEnergy(holder, IO.IN, energy.getTotalEU(), false)
            ) {
                // GTM returns the result of the final, empty output step.
                return ActionResult.PASS_NO_CONTENTS;
            }
        } else if (recipe.tickInputs.isEmpty() && displayed.tickInputs.isEmpty()) {
            var energy = fixedEnergy(recipe.tickOutputs);
            if (
                energy != null && energy.equals(fixedEnergy(displayed.tickOutputs)) &&
                    transferEnergy(holder, IO.OUT, energy.getTotalEU(), false)
            ) {
                return ActionResult.SUCCESS;
            }
        }
        return null;
    }

    /** Handles only complete transfers. A false result leaves the entire operation to GTM. */
    public static boolean tryEnergyTransfer(
        IRecipeCapabilityHolder holder, IO io, Map<RecipeCapability<?>, List<Content>> contents, boolean simulated
    ) {
        var energy = fixedEnergy(contents);
        return energy != null && transferEnergy(holder, io, energy.getTotalEU(), simulated);
    }

    private static @Nullable EnergyStack fixedEnergy(Map<RecipeCapability<?>, List<Content>> contents) {
        if (contents.size() != 1) {
            return null;
        }
        var entries = contents.get(EURecipeCapability.CAP);
        if (entries == null || entries.size() != 1) {
            return null;
        }
        var entry = entries.getFirst();
        return entry.chance() == entry.maxChance() && entry.content() instanceof EnergyStack energy &&
            !energy.isEmpty() ? energy : null;
    }

    private static boolean transferEnergy(IRecipeCapabilityHolder holder, IO io, long eu, boolean simulated) {
        if (eu <= 0 || (io != IO.IN && io != IO.OUT)) {
            return false;
        }
        if (holder instanceof WorkableElectricMultiblockMachine machine) {
            if (io == IO.IN && machine instanceof MultiblockRecipeParts.Source source) {
                var parts = source.sftcore$getRecipeParts();
                if (parts != null && parts.hasEnergyInputs(machine)) {
                    return transferEnergy(parts.energyInputs(), io, eu, simulated);
                }
            }
            if (io == IO.OUT && machine.canVoidRecipeOutputs(EURecipeCapability.CAP)) {
                return false;
            }
            var routes = RecipeHandlerCache.getRoutes(holder, io, false);
            var ports = routes == null ? null : routes.get(EURecipeCapability.CAP);
            return ports != null && transferEnergy(ports, io, eu, simulated);
        }
        if (!(holder instanceof WorkableTieredMachine machine) || !supportsEnergyTransfer(machine, io)) {
            return false;
        }
        var container = machine.energyContainer;
        long stored = container.getEnergyStored();
        if ((io == IO.IN ? stored : container.getEnergyCapacity() - stored) < eu) {
            return false;
        }
        if (!simulated) {
            container.changeEnergy(io == IO.IN ? -eu : eu);
        }
        return true;
    }

    private static boolean transferEnergy(List<IRecipeHandler<?>> ports, IO io, long eu, boolean simulated) {
        // Check the whole request first. A fallback after the first withdrawal would charge that hatch twice.
        long remaining = eu;
        for (int i = 0; i < ports.size(); i++) {
            if (!(ports.get(i) instanceof NotifiableEnergyContainer container) || !standardTransfer(container)) {
                return false;
            }
            long available = availableEnergy(container, io);
            if (available < 0) {
                return false;
            }
            if (available < remaining) {
                remaining -= available;
                continue;
            }
            if (simulated) {
                return true;
            }
            if (remaining == eu) {
                container.changeEnergy(io == IO.IN ? -eu : eu);
            } else {
                distributeEnergy(ports, io, eu);
            }
            return true;
        }
        return false;
    }

    // Other subclasses may override recipe handling or expose a different amount to the recipe runner.
    private static boolean standardTransfer(NotifiableEnergyContainer container) {
        var type = container.getClass();
        return type == NotifiableEnergyContainer.class || type == RecipeAmperageEnergyContainer.class ||
            type == NotifiableLaserContainer.class ||
            type == CreativeEnergyHatchPartMachine.InfinityEnergyContainer.class;
    }

    private static long availableEnergy(NotifiableEnergyContainer container, IO io) {
        long stored = container.getEnergyStored();
        return io == IO.IN ? stored : container.getEnergyCapacity() - stored;
    }

    private static void distributeEnergy(List<IRecipeHandler<?>> ports, IO io, long remaining) {
        for (int i = 0; i < ports.size() && remaining > 0; i++) {
            var container = (NotifiableEnergyContainer) ports.get(i);
            long amount = Math.min(remaining, availableEnergy(container, io));
            if (amount > 0) {
                container.changeEnergy(io == IO.IN ? -amount : amount);
                remaining -= amount;
            }
        }
    }

    private static boolean supportsEnergyTransfer(WorkableTieredMachine machine, IO io) {
        boolean consumer = io == IO.IN && machine.getClass() == SimpleTieredMachine.class;
        boolean generator = io == IO.OUT && machine.getClass() == SimpleGeneratorMachine.class;
        if (!consumer && !generator) {
            return false;
        }
        var groups = machine.getCapabilitiesForIO(io);
        if (groups.size() != 1) {
            return false;
        }
        var group = groups.getFirst();
        if (group.getClass() != RecipeHandlerList.class || !RecipeHandlerGroupColor.UNDYED.equals(group.getGroup())) {
            return false;
        }
        var handlers = group.getCapability(EURecipeCapability.CAP);
        return handlers.size() == 1 && handlers.getFirst() == machine.energyContainer;
    }

    public static boolean canReuseForRestart(MetaMachine machine, GTRecipe recipe) {
        if (
            machine.getClass() != SimpleTieredMachine.class && machine.getClass() != SimpleGeneratorMachine.class &&
                !(machine instanceof WorkableElectricMultiblockMachine)
        ) {
            return false;
        }
        return recipe.ingredientActions.isEmpty() && hasFixedContents(recipe.inputs) &&
            hasFixedContents(recipe.outputs) && hasFixedContents(recipe.tickInputs) &&
            hasFixedContents(recipe.tickOutputs);
    }

    /** GTRecipe.equals only compares IDs. Modifiers can change quantities and duration between consecutive runs. */
    public static boolean sameDisplay(GTRecipe current, GTRecipe displayed) {
        return current.recipeType == displayed.recipeType && current.getId().equals(displayed.getId()) &&
            current.duration == displayed.duration && current.ocLevel == displayed.ocLevel &&
            current.parallels == displayed.parallels && current.subtickParallels == displayed.subtickParallels &&
            current.batchParallels == displayed.batchParallels && current.groupColor == displayed.groupColor &&
            current.recipeCategory == displayed.recipeCategory && current.outputModifier == displayed.outputModifier &&
            current.keepSpoilingProgress == displayed.keepSpoilingProgress && current.data.equals(displayed.data) &&
            current.inputs.equals(displayed.inputs) && current.outputs.equals(displayed.outputs) &&
            current.tickInputs.equals(displayed.tickInputs) && current.tickOutputs.equals(displayed.tickOutputs) &&
            current.conditions.equals(displayed.conditions) && displayed.ingredientActions.isEmpty() &&
            current.inputChanceLogics.equals(displayed.inputChanceLogics) &&
            current.outputChanceLogics.equals(displayed.outputChanceLogics) &&
            current.tickInputChanceLogics.equals(displayed.tickInputChanceLogics) &&
            current.tickOutputChanceLogics.equals(displayed.tickOutputChanceLogics);
    }

    private static boolean hasFixedContents(Map<RecipeCapability<?>, List<Content>> entries) {
        for (var entry : entries.entrySet()) {
            var cap = entry.getKey();
            if (cap != ItemRecipeCapability.CAP && cap != FluidRecipeCapability.CAP && cap != EURecipeCapability.CAP) {
                return false;
            }
            for (var content : entry.getValue()) {
                if (content.isChanced() || isRanged(content)) {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean isRanged(Content content) {
        return content.content() instanceof SizedIngredient item &&
            item.ingredient().getCustomIngredient() instanceof IRangedIngredient ||
            content.content() instanceof SizedFluidIngredient fluid &&
                fluid.ingredient() instanceof IRangedIngredient;
    }
}
