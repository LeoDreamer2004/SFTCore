package org.leodreamer.sftcore.mixin.ae2.menu;

import org.leodreamer.sftcore.integration.ae2.progress.ProcessingStatus;
import org.leodreamer.sftcore.integration.ae2.progress.ProcessingTracker;

import net.minecraft.server.level.ServerLevel;

import appeng.me.cluster.implementations.CraftingCPUCluster;
import appeng.menu.guisync.GuiSync;
import appeng.menu.me.common.IncrementalUpdateHelper;
import appeng.menu.me.crafting.CraftingCPUMenu;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CraftingCPUMenu.class, remap = false)
public abstract class CraftingCPUMenuMixin implements ProcessingStatus.View {

    @Shadow
    private @Nullable CraftingCPUCluster cpu;

    @Shadow
    @Final
    private IncrementalUpdateHelper incrementalUpdateHelper;

    @Unique
    @GuiSync(151)
    public ProcessingStatus sftcore$processing = ProcessingStatus.EMPTY;

    @Override
    public ProcessingStatus sftcore$processingStatus() {
        return sftcore$processing;
    }

    // AE2 has assigned the entry serials and is about to sync the menu fields.
    @Inject(
        method = "broadcastChanges",
        at = @At(value = "INVOKE", target = "Lappeng/menu/AEBaseMenu;broadcastChanges()V")
    )
    private void sftcore$syncProcessing(CallbackInfo ci) {
        var menu = (CraftingCPUMenu) (Object) this;
        if (!(menu.getPlayer().level() instanceof ServerLevel level)) {
            return;
        }
        if (cpu == null) {
            sftcore$processing = ProcessingStatus.EMPTY;
        } else {
            var tracker = ((ProcessingTracker.Cpu) cpu.craftingLogic).sftcore$tracker();
            sftcore$processing = tracker.status(level.getServer(), incrementalUpdateHelper);
        }
    }
}
