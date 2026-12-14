package org.leodreamer.sftcore.integration.ponder.api.ae2;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.GenericStack;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.annotation.ParametersAreNonnullByDefault;

/** Encodes the exact ordered inputs shown by a scene, including repeated entries. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PonderProcessingPattern {

    private PonderProcessingPattern() {}

    public static ItemStack encode(List<ItemStack> items, List<FluidStack> fluids, ItemStack result) {
        var inputs = new ArrayList<GenericStack>(items.size() + fluids.size());
        for (var item : items) {
            inputs.add(Objects.requireNonNull(GenericStack.fromItemStack(item), "Empty item in Ponder pattern"));
        }
        for (var fluid : fluids) {
            inputs.add(Objects.requireNonNull(GenericStack.fromFluidStack(fluid), "Empty fluid in Ponder pattern"));
        }
        var output = Objects.requireNonNull(GenericStack.fromItemStack(result), "Empty Ponder pattern result");
        return PatternDetailsHelper.encodeProcessingPattern(inputs, List.of(output));
    }
}
