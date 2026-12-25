package org.leodreamer.sftcore.integration.jei;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import me.ramidzkh.mekae2.ae2.MekanismKey;
import mekanism.api.chemical.ChemicalStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class JeiIngredients {

    private JeiIngredients() {}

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
