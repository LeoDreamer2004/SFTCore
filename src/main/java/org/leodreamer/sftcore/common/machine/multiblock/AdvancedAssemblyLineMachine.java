package org.leodreamer.sftcore.common.machine.multiblock;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.expandable.ExpandableMultiblockMachine;
import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeModifiers;
import org.leodreamer.sftcore.common.machine.multiblock.part.HugeBusPartMachine;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.ActionResult;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ParallelHatchPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;

import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class AdvancedAssemblyLineMachine extends ExpandableMultiblockMachine {

    public static final int BASE_PARALLELS = 16;
    public static final double POWER = 0.8;
    public static final double DURATION = 0.5;

    @RegisterLanguage("Check the item and quantity in input bus %s")
    private static final String CHECK_BUS = "machine.sftcore.advanced_assembly_line.check_bus";

    private List<NotifiableItemStackHandler> inputs = List.of();

    public AdvancedAssemblyLineMachine(BlockEntityCreationInfo info) {
        super(info, new AssemblyLogic());
    }

    @Override
    public void formStructure(String name) {
        super.formStructure(name);
        // All item buses lie on one straight run. Distance from the controller also handles mirrored builds.
        inputs = getParts().stream()
            .filter(part -> part.getDefinition() == SFTPartMachines.HUGE_ITEM_IMPORT_BUS[GTValues.ULV].get())
            .sorted(Comparator.comparingInt(part -> part.getBlockPos().distManhattan(getBlockPos())))
            .map(part -> ((HugeBusPartMachine) part).getInventory()).toList();
    }

    @Override
    public void invalidateStructure(String name) {
        super.invalidateStructure(name);
        inputs = List.of();
    }

    @Override
    public void onPartUnload() {
        super.onPartUnload();
        inputs = List.of();
    }

    public static ModifierFunction assemble(MetaMachine machine, GTRecipe recipe) {
        if (!(machine instanceof AdvancedAssemblyLineMachine line)) {
            return RecipeModifier.nullWrongType(AdvancedAssemblyLineMachine.class, machine);
        }
        int limit = line.getParallelHatch().map(ParallelHatchPartMachine::getCurrentParallel).orElse(BASE_PARALLELS);
        int parallels = line.orderedLimit(recipe, limit);
        if (parallels > 1) {
            // Matching equal ingredients as a pooled inventory can borrow stock from the next station.
            parallels = ParallelLogic.getMaxByInput(line, recipe, parallels, List.of(ItemRecipeCapability.CAP));
        }
        if (parallels <= 0) {
            return ModifierFunction.cancel(Component.translatable("gui.gtceu.recipe.insufficient_in"));
        }
        parallels = ParallelLogic.limitByOutputMerging(line, recipe, parallels, line::canVoidRecipeOutputs, List.of());
        if (parallels <= 0) {
            return ModifierFunction.cancel(Component.translatable("gui.gtceu.recipe.insufficient_out"));
        }
        if (parallels == 1) {
            return ModifierFunction.IDENTITY;
        }
        return ModifierFunction.builder()
            .modifyAllContents(ContentModifier.multiplier(parallels))
            .eutMultiplier(parallels)
            .parallels(parallels)
            .build();
    }

    public static ModifierFunction overclock(MetaMachine machine, GTRecipe recipe) {
        boolean lowLoss = machine instanceof AdvancedAssemblyLineMachine line && line.getExpansionTier() >= 2 &&
            RecipeHelper.getRecipeEUtTier(recipe) <= GTValues.UV;
        return (lowLoss ? SFTRecipeModifiers.OC_HALF_PERFECT : GTRecipeModifiers.OC_NON_PERFECT)
            .getModifier(machine, recipe);
    }

    private int orderedLimit(GTRecipe recipe, int limit) {
        var items = recipe.getInputContents(ItemRecipeCapability.CAP);
        if (items.size() > inputs.size()) {
            return 0;
        }
        for (int i = 0; i < items.size(); i++) {
            var content = items.get(i);
            var ingredient = ItemRecipeCapability.CAP.of(content.content());
            var stack = inputs.get(i).getStackInSlot(0);
            if (!ingredient.test(stack)) {
                RecipeLogic.putFailureReason(this, recipe, Component.translatable(CHECK_BUS, i + 1));
                return 0;
            }
            if (content.chance() == content.maxChance()) {
                limit = Math.min(limit, stack.getCount() / ingredient.count());
            }
        }
        return limit;
    }

    private static final class AssemblyLogic extends RecipeLogic {

        @Override
        public AdvancedAssemblyLineMachine getMachine() {
            return (AdvancedAssemblyLineMachine) super.getMachine();
        }

        @Override
        protected List<Class<?>> validMachineClasses() {
            return List.of(AdvancedAssemblyLineMachine.class);
        }

        @Override
        protected ActionResult matchRecipe(GTRecipe recipe) {
            var match = super.matchRecipe(recipe);
            if (!match.isSuccess()) {
                return match;
            }
            // Cached recipes must respect station order even when the modifier is not run again.
            return getMachine().orderedLimit(recipe, 1) > 0 ? ActionResult.SUCCESS : ActionResult.FAIL_NO_REASON;
        }

        @Override
        protected ActionResult handleRecipeIO(GTRecipe recipe, IO io) {
            if (io != IO.IN) {
                return super.handleRecipeIO(recipe, io);
            }
            if (!handleStations(recipe, true)) {
                return ActionResult.FAIL_NO_REASON;
            }
            // All fluids share one unrestricted hatch. GTM handles them, power and all outputs as usual.
            var remaining = new HashMap<>(recipe.inputs);
            remaining.remove(ItemRecipeCapability.CAP);
            var result = RecipeHelper.handleRecipe(getMachine(), recipe, io, remaining, chanceCaches, false, false);
            if (!result.isSuccess()) {
                return result;
            }
            return handleStations(recipe, false) ? ActionResult.SUCCESS : ActionResult.FAIL_NO_REASON;
        }

        private boolean handleStations(GTRecipe recipe, boolean simulate) {
            var items = recipe.getInputContents(ItemRecipeCapability.CAP);
            var buses = getMachine().inputs;
            if (items.size() > buses.size()) {
                return false;
            }
            var pending = new ArrayList<SizedIngredient>(1);
            for (int i = 0; i < items.size(); i++) {
                var content = items.get(i);
                if (content.chance() == 0) {
                    continue;
                }
                pending.add(ItemRecipeCapability.CAP.of(content.content()));
                if (!buses.get(i).handleRecipeInner(IO.IN, recipe, pending, simulate).isEmpty()) {
                    return false;
                }
            }
            return true;
        }
    }
}
