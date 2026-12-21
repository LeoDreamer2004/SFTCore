package org.leodreamer.sftcore.mixin.ae2.crafting;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.integration.ae2.progress.ProcessingTracker;
import org.leodreamer.sftcore.integration.ftbquests.CraftingReceipts;

import appeng.api.config.Actionable;
import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.crafting.execution.CraftingCpuLogic;
import appeng.me.cluster.implementations.CraftingCPUCluster;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CraftingCpuLogic.class, remap = false)
public abstract class CraftingCpuLogicMixin implements ProcessingTracker.Cpu {

    @Unique
    private final ProcessingTracker sftcore$tracker = new ProcessingTracker();

    @Override
    public ProcessingTracker sftcore$tracker() {
        return sftcore$tracker;
    }

    @WrapOperation(
        method = "executeCrafting",
        at = @At(
            value = "INVOKE",
            target = "Lappeng/api/networking/crafting/ICraftingProvider;pushPattern(Lappeng/api/crafting/IPatternDetails;[Lappeng/api/stacks/KeyCounter;)Z"
        )
    )
    private boolean sftcore$trackDelivery(
        ICraftingProvider provider, IPatternDetails pattern, KeyCounter[] inputs, Operation<Boolean> original
    ) {
        boolean accepted = original.call(provider, pattern, inputs);
        if (accepted) {
            sftcore$tracker.dispatched(provider, pattern);
        }
        return accepted;
    }

    @Inject(method = { "finishJob", "readFromNBT" }, at = @At("HEAD"))
    private void sftcore$clearDeliveries(CallbackInfo ci) {
        sftcore$tracker.clear();
    }

    // The requester can reject a final output even though AE2 already removed it from waitingFor.
    @Inject(
        method = "insert",
        at = @At(value = "INVOKE", target = "Lappeng/me/cluster/implementations/CraftingCPUCluster;markDirty()V")
    )
    private void sftcore$onReturned(AEKey what, long amount, Actionable type, CallbackInfoReturnable<Long> cir) {
        if (getWaitingFor(what) == 0) {
            sftcore$tracker.completed(what);
        }
    }

    @Shadow
    @Final
    CraftingCPUCluster cluster;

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
        var receipts = CraftingReceipts.find(cluster.getGrid());
        if (receipts != null) {
            receipts.record(what, getStored(what));
        }
    }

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
