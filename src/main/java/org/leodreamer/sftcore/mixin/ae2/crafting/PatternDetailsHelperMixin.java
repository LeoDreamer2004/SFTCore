package org.leodreamer.sftcore.mixin.ae2.crafting;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.item.VirtualItemProviderBehavior;

import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = PatternDetailsHelper.class, remap = false)
public class PatternDetailsHelperMixin {

    @Inject(method = "isEncodedPattern", at = @At("HEAD"), cancellable = true, remap = false)
    private static void allowWildcardPatterns(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack.is(SFTItems.WILDCARD_PATTERN.asItem())) {
            cir.setReturnValue(true);
        }
    }

    @WrapMethod(method = "encodeProcessingPattern")
    private static ItemStack sftcore$markVirtualCircuits(
        List<GenericStack> sparseInputs, List<GenericStack> sparseOutputs, Operation<ItemStack> original
    ) {
        return original.call(sftcore$markVirtualCircuits(sparseInputs), sftcore$markVirtualCircuits(sparseOutputs));
    }

    @Unique
    private static List<GenericStack> sftcore$markVirtualCircuits(List<GenericStack> stacks) {
        List<GenericStack> marked = null;
        for (int i = 0; i < stacks.size(); i++) {
            var stack = stacks.get(i);
            if (
                stack == null || !(stack.what() instanceof AEItemKey item) ||
                    item.getItem() != SFTItems.VIRTUAL_ITEM_PROVIDER.asItem() ||
                    !IntCircuitBehaviour.isIntegratedCircuit(
                        VirtualItemProviderBehavior.getVirtualItem(item.getReadOnlyStack())
                    )
            ) {
                continue;
            }
            var key = AEItemKey.of(VirtualItemProviderBehavior.markVirtualItem(item.toStack()));
            if (item.equals(key)) {
                continue;
            }
            if (marked == null) {
                marked = new ArrayList<>(stacks);
            }
            marked.set(i, new GenericStack(key, stack.amount()));
        }
        return marked == null ? stacks : marked;
    }
}
