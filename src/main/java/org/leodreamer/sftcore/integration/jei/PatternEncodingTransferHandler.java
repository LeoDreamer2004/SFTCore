package org.leodreamer.sftcore.integration.jei;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.recipe.capability.ChemicalRecipeCapability;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.item.OrderBehavior;
import org.leodreamer.sftcore.common.item.VirtualItemProviderBehavior;
import org.leodreamer.sftcore.integration.ae2.feature.ISendToGTMachine;
import org.leodreamer.sftcore.integration.ae2.feature.IVirtualCatalystEncoding;
import org.leodreamer.sftcore.integration.jei.multiblock.MultiblockCategory;
import org.leodreamer.sftcore.util.SearchUtils;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.integration.modules.itemlists.EncodingHelper;
import appeng.menu.me.items.PatternEncodingTermMenu;
import me.ramidzkh.mekae2.ae2.MekanismKey;
import mekanism.api.chemical.ChemicalStack;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import mezz.jei.api.recipe.transfer.IUniversalRecipeTransferHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class PatternEncodingTransferHandler implements IUniversalRecipeTransferHandler<PatternEncodingTermMenu> {

    @RegisterLanguage("Recipe exceeds the pattern's slot limit")
    private static final String TOO_LARGE = "sftcore.jei.pattern.too_large";

    private final IRecipeTransferHandlerHelper helper;

    public PatternEncodingTransferHandler(IRecipeTransferHandlerHelper helper) {
        this.helper = helper;
    }

    @Override
    public Class<PatternEncodingTermMenu> getContainerClass() {
        return PatternEncodingTermMenu.class;
    }

    @Override
    public Optional<MenuType<PatternEncodingTermMenu>> getMenuType() {
        return Optional.empty();
    }

    @Override
    public @Nullable IRecipeTransferError transferRecipe(
        PatternEncodingTermMenu menu, Object displayedRecipe, IRecipeSlotsView slots,
        Player player, boolean maxTransfer, boolean doTransfer
    ) {
        var holder = displayedRecipe instanceof RecipeHolder<?> recipeHolder ? recipeHolder : null;
        var recipe = holder == null ? displayedRecipe : holder.value();
        if (holder != null && EncodingHelper.isSupportedCraftingRecipe(holder.value())) {
            if (recipe instanceof CraftingRecipe crafting && !crafting.canCraftInDimensions(3, 3)) {
                return helper.createUserErrorWithTooltip(Component.translatable(TOO_LARGE));
            }
            if (doTransfer) {
                clearGTRecipe(menu);
                EncodingHelper.encodeCraftingRecipe(menu, holder, List.of(), stack -> true);
            }
            return null;
        }

        if (recipe instanceof MultiblockMachineDefinition definition) {
            var materials = MultiblockCategory.orderInputs(definition, slots);
            var error = checkProcessingSlots(menu, materials.size(), 1);
            if (error == null && doTransfer) {
                var order = SFTItems.ORDER.asStack();
                OrderBehavior.setTarget(order, definition.asStack());
                var inputs = materials.entrySet().stream()
                    .map(entry -> List.of(new GenericStack(AEItemKey.of(entry.getKey()), entry.getValue()))).toList();
                clearGTRecipe(menu);
                EncodingHelper.encodeProcessingRecipe(menu, inputs, List.of(new GenericStack(AEItemKey.of(order), 1)));
            }
            return error;
        }

        var encoding = (IVirtualCatalystEncoding) menu;
        var data = recipe instanceof GTRecipe gtRecipe ?
            readGTRecipe(gtRecipe, encoding.sftcore$getVirtualCatalystsEnabled()) : readSlots(slots);
        if (data == null) {
            return helper.createInternalError();
        }
        var error = checkProcessingSlots(menu, data.inputs().size(), data.outputs().size());
        if (error == null && doTransfer) {
            ((ISendToGTMachine) menu).sftcore$setGTRecipeInfo(data.info());
            encoding.sftcore$setVirtualCatalysts(data.catalysts());
            EncodingHelper.encodeProcessingRecipe(menu, data.inputs(), data.outputs());
        }
        return error;
    }

    private @Nullable IRecipeTransferError checkProcessingSlots(PatternEncodingTermMenu menu, int inputs, int outputs) {
        if (inputs == 0 || outputs == 0) {
            return helper.createInternalError();
        }
        if (inputs > menu.getProcessingInputSlots().length || outputs > menu.getProcessingOutputSlots().length) {
            return helper.createUserErrorWithTooltip(Component.translatable(TOO_LARGE));
        }
        return null;
    }

    private static void clearGTRecipe(PatternEncodingTermMenu menu) {
        ((ISendToGTMachine) menu).sftcore$setGTRecipeInfo(null);
        ((IVirtualCatalystEncoding) menu).sftcore$setVirtualCatalysts(List.of());
    }

    private static @Nullable RecipeData readGTRecipe(GTRecipe recipe, boolean includeCatalysts) {
        var inputs = new ArrayList<List<GenericStack>>();
        var catalysts = new ArrayList<GenericStack>();
        int circuit = 0;
        for (var content : recipe.getInputContents(ItemRecipeCapability.CAP)) {
            var ingredient = SearchUtils.getFixedItemIngredient(content);
            if (ingredient == null) {
                return null;
            }
            if (content.chance() == 0) {
                var stack = SearchUtils.getFirstItem(ingredient.ingredient());
                if (stack.isEmpty()) {
                    if (includeCatalysts) {
                        return null;
                    }
                    continue;
                }
                if (stack.is(GTItems.PROGRAMMED_CIRCUIT.asItem())) {
                    circuit = IntCircuitBehaviour.getCircuitConfiguration(stack);
                }
                var virtual = VirtualItemProviderBehavior.createVirtualCatalyst(stack);
                catalysts.add(new GenericStack(AEItemKey.of(virtual), ingredient.count()));
            } else {
                var candidates = SearchUtils.getIngredientItems(ingredient.ingredient())
                    .map(stack -> new GenericStack(AEItemKey.of(stack), ingredient.count())).toList();
                if (candidates.isEmpty()) {
                    return null;
                }
                inputs.add(candidates);
            }
        }
        for (var content : recipe.getInputContents(FluidRecipeCapability.CAP)) {
            if (content.chance() > 0) {
                var ingredient = FluidRecipeCapability.CAP.of(content.content());
                var candidates = Arrays.stream(ingredient.getFluids())
                    .map(GenericStack::fromFluidStack).filter(Objects::nonNull).toList();
                if (candidates.isEmpty()) {
                    return null;
                }
                inputs.add(candidates);
            }
        }
        for (var content : recipe.getInputContents(ChemicalRecipeCapability.CAP)) {
            if (content.chance() > 0) {
                var stack = toGenericStack(ChemicalRecipeCapability.CAP.of(content.content()));
                if (stack == null) {
                    return null;
                }
                inputs.add(List.of(stack));
            }
        }
        if (includeCatalysts) {
            catalysts.forEach(stack -> inputs.add(List.of(stack)));
        }
        var outputs = readGTOutputs(recipe);
        if (outputs.isEmpty()) {
            return null;
        }
        return new RecipeData(inputs, outputs, new ISendToGTMachine.RecipeInfo(recipe.recipeType, circuit), catalysts);
    }

    // Reject the whole pattern if any required result cannot be represented in AE.
    private static List<GenericStack> readGTOutputs(GTRecipe recipe) {
        var outputs = new ArrayList<GenericStack>();
        for (var content : recipe.getOutputContents(ItemRecipeCapability.CAP)) {
            if (content.chance() > 0) {
                var ingredient = SearchUtils.getFixedItemIngredient(content);
                if (ingredient == null) {
                    return List.of();
                }
                var stack = SearchUtils.getFirstItem(ingredient.ingredient());
                if (stack.isEmpty()) {
                    return List.of();
                }
                outputs.add(new GenericStack(AEItemKey.of(stack), ingredient.count()));
            }
        }
        for (var content : recipe.getOutputContents(FluidRecipeCapability.CAP)) {
            if (content.chance() > 0) {
                var stacks = FluidRecipeCapability.CAP.of(content.content()).getFluids();
                var stack = stacks.length == 0 ? null : GenericStack.fromFluidStack(stacks[0]);
                if (stack == null) {
                    return List.of();
                }
                outputs.add(stack);
            }
        }
        for (var content : recipe.getOutputContents(ChemicalRecipeCapability.CAP)) {
            if (content.chance() > 0) {
                var stack = toGenericStack(ChemicalRecipeCapability.CAP.of(content.content()));
                if (stack == null) {
                    return List.of();
                }
                outputs.add(stack);
            }
        }
        return outputs;
    }

    private static RecipeData readSlots(IRecipeSlotsView slots) {
        var inputs = slots.getSlotViews(RecipeIngredientRole.INPUT).stream()
            .map(
                slot -> slot.getAllIngredients().map(ingredient -> toGenericStack(ingredient.getIngredient()))
                    .filter(Objects::nonNull).toList()
            )
            .filter(stacks -> !stacks.isEmpty()).toList();
        var outputs = slots.getSlotViews(RecipeIngredientRole.OUTPUT).stream()
            .map(
                slot -> slot.getDisplayedIngredient().map(ingredient -> toGenericStack(ingredient.getIngredient()))
                    .orElse(null)
            )
            .filter(Objects::nonNull).toList();
        return new RecipeData(inputs, outputs, null, List.of());
    }

    private static @Nullable GenericStack toGenericStack(Object ingredient) {
        return switch (ingredient) {
            case ItemStack stack -> stack.isEmpty() ? null : GenericStack.fromItemStack(stack);
            case FluidStack stack -> stack.isEmpty() ? null : GenericStack.fromFluidStack(stack);
            case ChemicalStack stack -> stack.isEmpty() ? null :
                new GenericStack(MekanismKey.of(stack), stack.getAmount());
            default -> null;
        };
    }

    private record RecipeData(
        List<List<GenericStack>> inputs, List<GenericStack> outputs,
        @Nullable ISendToGTMachine.RecipeInfo info, List<GenericStack> catalysts
    ) {}
}
