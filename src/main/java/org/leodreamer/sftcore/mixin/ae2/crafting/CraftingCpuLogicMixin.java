package org.leodreamer.sftcore.mixin.ae2.crafting;

import org.leodreamer.sftcore.common.data.SFTItems;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.crafting.execution.CraftingCpuLogic;
import appeng.me.cluster.implementations.CraftingCPUCluster;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CraftingCpuLogic.class, remap = false)
public abstract class CraftingCpuLogicMixin {

    @Shadow
    @Final
    CraftingCPUCluster cluster;

    @Shadow
    @Nullable
    public abstract GenericStack getFinalJobOutput();

    @Shadow
    public abstract long getWaitingFor(AEKey template);

    @Shadow
    protected abstract void finishJob(boolean success);

    @Inject(
        method = "tickCraftingLogic",
        at = @At(
            value = "INVOKE",
            target = "Lappeng/crafting/execution/CraftingCpuLogic;executeCrafting(ILappeng/me/service/CraftingService;Lappeng/api/networking/energy/IEnergyService;Lnet/minecraft/world/level/Level;)I",
            shift = At.Shift.AFTER
        )
    )
    private void sftcore$completeDispatchedOrder(CallbackInfo ci) {
        var finish = getFinalJobOutput();
        if (
            finish != null && finish.what() instanceof AEItemKey finishKey &&
                finishKey.getItem() == SFTItems.ORDER.asItem() && getWaitingFor(finishKey) >= finish.amount()
        ) {
            finishJob(true);
            cluster.updateOutput(null);
        }
    }
}
