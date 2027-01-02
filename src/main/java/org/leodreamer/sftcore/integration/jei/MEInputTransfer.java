package org.leodreamer.sftcore.integration.jei;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.recipe.capability.ChemicalRecipeCapability;
import org.leodreamer.sftcore.common.machine.simple.me.MEInputBuffer;
import org.leodreamer.sftcore.integration.ae2.gui.MEInputConfigSync;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntProviderFluidIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntProviderIngredient;
import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Recipe;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

import javax.annotation.ParametersAreNonnullByDefault;

@DataGenScanned
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MEInputTransfer {

    @RegisterLanguage("Stock ×1   Ctrl ×16   Shift ×64")
    private static final String AMOUNTS = "sftcore.jei.me_input.amounts";
    @RegisterLanguage("Configure input types only")
    private static final String TYPES = "sftcore.jei.me_input.types";
    @RegisterLanguage("Configure chemicals separately in a chemical input hatch")
    private static final String CHEMICALS = "sftcore.jei.me_input.chemicals";
    @RegisterLanguage("Cannot determine a fixed input for this recipe")
    private static final String UNRESOLVED = "sftcore.jei.me_input.unresolved";

    private final MEInputConfigSync input;
    private final int batches;
    private final Set<AEKey> configured = new HashSet<>();
    private final Map<AEKey, Long> targets = new LinkedHashMap<>();
    private int circuit = MEInputConfigSync.NO_CIRCUIT;
    private boolean chemicals;

    private MEInputTransfer(MEInputConfigSync input, int batches) {
        this.input = input;
        this.batches = batches;
        for (int i = 0; i < MEInputBuffer.SIZE; i++) {
            var stack = input.getClientConfig(i);
            if (stack != null) {
                configured.add(stack.what());
            }
        }
    }

    static @Nullable IRecipeTransferError transfer(
        MEInputConfigSync input, Object recipe, IRecipeSlotsView slots, boolean maxTransfer, boolean doTransfer,
        IRecipeTransferHandlerHelper helper
    ) {
        if (!(recipe instanceof Recipe<?>)) {
            return helper.createInternalError();
        }
        // JEI always passes false for maxTransfer when previewing the button.
        boolean max = maxTransfer || !doTransfer && Screen.hasShiftDown();
        var transfer = new MEInputTransfer(input, max ? 64 : Screen.hasControlDown() ? 16 : 1);
        var inputs = slots.getSlotViews(RecipeIngredientRole.INPUT);
        boolean resolved = recipe instanceof GTRecipe gt ? transfer.readGT(gt, inputs) : transfer.readSlots(inputs);
        if (!resolved) {
            return helper.createUserErrorWithTooltip(Component.translatable(UNRESOLVED));
        }
        if (transfer.targets.isEmpty() && transfer.circuit == MEInputConfigSync.NO_CIRCUIT) {
            return transfer.chemicals ? helper.createUserErrorWithTooltip(Component.translatable(CHEMICALS)) :
                helper.createInternalError();
        }
        var error = input.transfer(transfer.targets, transfer.circuit, doTransfer);
        if (error != null) {
            return helper.createUserErrorWithTooltip(error);
        }
        return doTransfer ? null : new Hint(input.stocking(), transfer.chemicals);
    }

    private boolean readGT(GTRecipe recipe, List<IRecipeSlotView> slots) {
        chemicals = !recipe.getInputContents(ChemicalRecipeCapability.CAP).isEmpty();
        // Stock the upper bound of ranged inputs without rolling the recipe or changing its sampled count.
        int index = 0;
        for (var content : recipe.getInputContents(ItemRecipeCapability.CAP)) {
            var ingredient = ItemRecipeCapability.CAP.of(content.content());
            if (ingredient.ingredient().getCustomIngredient() instanceof IntProviderIngredient ranged) {
                ingredient = new SizedIngredient(ranged.getInner(), ranged.getMaxRoll());
            }
            if (!add(JeiIngredients.items(ingredient), slots, index++, content.chance() == 0)) {
                return false;
            }
        }
        for (var content : recipe.getInputContents(FluidRecipeCapability.CAP)) {
            var ingredient = FluidRecipeCapability.CAP.of(content.content());
            if (ingredient.ingredient() instanceof IntProviderFluidIngredient ranged) {
                ingredient = new SizedFluidIngredient(ranged.getInner(), ranged.getMaxRoll());
            }
            if (!add(JeiIngredients.fluids(ingredient), slots, index++, content.chance() == 0)) {
                return false;
            }
        }
        return true;
    }

    private boolean readSlots(List<IRecipeSlotView> slots) {
        for (int i = 0; i < slots.size(); i++) {
            var slot = slots.get(i);
            if (slot.isEmpty()) {
                continue;
            }
            var candidates = slot.getAllIngredients()
                .map(ingredient -> JeiIngredients.toGenericStack(ingredient.getIngredient())).filter(Objects::nonNull);
            if (!add(candidates, slots, i, false)) {
                return false;
            }
        }
        return true;
    }

    private boolean add(Stream<GenericStack> candidates, List<IRecipeSlotView> slots, int index, boolean catalyst) {
        var shown = index < slots.size() ? slots.get(index).getDisplayedIngredient()
            .map(ingredient -> JeiIngredients.key(ingredient.getIngredient())).orElse(null) : null;
        var stack = choose(candidates, shown);
        if (stack == null) {
            return false;
        }
        var key = stack.what();
        if (!(key instanceof AEItemKey || key instanceof AEFluidKey)) {
            chemicals = true;
            return true;
        }
        if (catalyst && key instanceof AEItemKey item && input.hasCircuitSlot()) {
            var physical = item.toStack();
            if (IntCircuitBehaviour.isIntegratedCircuit(physical)) {
                int number = IntCircuitBehaviour.getCircuitConfiguration(physical);
                if (circuit != MEInputConfigSync.NO_CIRCUIT && circuit != number) {
                    return false;
                }
                circuit = number;
                return true;
            }
        }
        if (input.stocking()) {
            targets.put(key, 1L);
        } else {
            targets.merge(key, catalyst ? stack.amount() : stack.amount() * batches, Long::sum);
        }
        return true;
    }

    private @Nullable GenericStack choose(Stream<GenericStack> candidates, @Nullable AEKey shown) {
        // Reuse a matching filter before considering JEI's rotating display or the first tag entry.
        GenericStack choice = null;
        var iterator = candidates.iterator();
        while (iterator.hasNext()) {
            var candidate = iterator.next();
            var key = candidate.what();
            if (configured.contains(key) || targets.containsKey(key)) {
                return candidate;
            }
            if (choice == null || key.equals(shown)) {
                choice = candidate;
                if (configured.isEmpty() && targets.isEmpty() && (shown == null || key.equals(shown))) {
                    return choice;
                }
            }
        }
        return choice;
    }

    public record Hint(boolean stocking, boolean chemicals) implements IRecipeTransferError {

        @Override
        public Type getType() {
            return Type.COSMETIC;
        }

        @Override
        public int getButtonHighlightColor() {
            return 0;
        }

        @Override
        public void getTooltip(ITooltipBuilder tooltip) {
            tooltip.add(Component.translatable(stocking ? TYPES : AMOUNTS));
            if (chemicals) {
                tooltip.add(Component.translatable(CHEMICALS));
            }
        }
    }
}
