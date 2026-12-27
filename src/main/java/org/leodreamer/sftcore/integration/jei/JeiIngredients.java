package org.leodreamer.sftcore.integration.jei;

import org.leodreamer.sftcore.util.SearchUtils;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import me.ramidzkh.mekae2.ae2.MekanismKey;
import mekanism.api.chemical.ChemicalStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Stream;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class JeiIngredients {

    private JeiIngredients() {}

    static Stream<GenericStack> items(SizedIngredient ingredient) {
        return SearchUtils.getIngredientItems(ingredient.ingredient())
            .map(stack -> new GenericStack(AEItemKey.of(stack), ingredient.count()));
    }

    static Stream<GenericStack> fluids(SizedFluidIngredient ingredient) {
        return Arrays.stream(ingredient.getFluids()).map(GenericStack::fromFluidStack).filter(Objects::nonNull);
    }

    static @Nullable AEKey key(Object ingredient) {
        var stack = toGenericStack(ingredient);
        return stack == null ? null : stack.what();
    }

    static @Nullable GenericStack toGenericStack(Object ingredient) {
        return switch (ingredient) {
            case ItemStack stack -> stack.isEmpty() ? null : GenericStack.fromItemStack(stack);
            case FluidStack stack -> stack.isEmpty() ? null : GenericStack.fromFluidStack(stack);
            case ChemicalStack stack -> stack.isEmpty() ? null :
                new GenericStack(MekanismKey.of(stack), stack.getAmount());
            default -> null;
        };
    }
}
