package org.leodreamer.sftcore.mixin.advancedae;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.integration.ftbquests.CraftingReceipts;

import appeng.api.config.Actionable;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import net.pedroksl.advanced_ae.common.cluster.AdvCraftingCPU;
import net.pedroksl.advanced_ae.common.logic.AdvCraftingCPULogic;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AdvCraftingCPULogic.class, remap = false)
public abstract class AdvCraftingCpuLogicMixin {

    @Shadow
    @Final
    AdvCraftingCPU cpu;

    @Shadow
    @Nullable
    public abstract GenericStack getFinalJobOutput();

    @Shadow
    public abstract long getWaitingFor(AEKey template);

    @Shadow
    public abstract long getStored(AEKey template);

    @Shadow
    protected abstract void finishJob(boolean success);

    @Inject(
        method = "insert",
        at = @At(
            value = "INVOKE",
            target = "Lappeng/crafting/inv/ListCraftingInventory;insert(Lappeng/api/stacks/AEKey;JLappeng/api/config/Actionable;)V",
            shift = At.Shift.AFTER
        )
    )
    private void sftcore$onIntermediate(AEKey what, long amount, Actionable type, CallbackInfoReturnable<Long> cir) {
        var receipts = CraftingReceipts.find(cpu.getGrid());
        if (receipts != null) {
            receipts.record(what, getStored(what));
        }
    }

    @Inject(
        method = "tickCraftingLogic",
        at = @At(
            value = "INVOKE",
            target = "Lnet/pedroksl/advanced_ae/common/logic/AdvCraftingCPULogic;executeCrafting(ILappeng/me/service/CraftingService;Lappeng/api/networking/energy/IEnergyService;Lnet/minecraft/world/level/Level;)I",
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
            cpu.updateOutput(null);
        }
    }
}
