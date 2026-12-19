package org.leodreamer.sftcore.mixin.ae2.crafting;

import org.leodreamer.sftcore.integration.ftbquests.CraftingReceipts;

import appeng.api.networking.IGrid;
import appeng.api.networking.crafting.ICraftingPlan;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.GenericStack;
import appeng.crafting.execution.CraftingCpuHelper;
import appeng.crafting.inv.ListCraftingInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CraftingCpuHelper.class, remap = false)
public abstract class CraftingCpuHelperMixin {

    // Both CPU implementations reserve inputs here. A failed extraction has already rolled back.
    @Inject(method = "tryExtractInitialItems", at = @At("RETURN"))
    private static void sftcore$onReservedFluids(
        ICraftingPlan plan, IGrid grid, ListCraftingInventory cpuInventory, IActionSource src,
        CallbackInfoReturnable<GenericStack> cir
    ) {
        if (cir.getReturnValue() != null) {
            return;
        }
        var detector = CraftingReceipts.find(grid);
        if (detector != null) {
            for (var entry : cpuInventory.list) {
                if (entry.getKey() instanceof AEFluidKey fluid) {
                    detector.record(fluid, entry.getLongValue());
                }
            }
        }
    }
}
