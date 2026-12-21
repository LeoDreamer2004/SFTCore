package org.leodreamer.sftcore.mixin.ae2.crafting;

import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternDecoder;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternLogic;
import org.leodreamer.sftcore.integration.ae2.feature.IPatternClear;
import org.leodreamer.sftcore.integration.ae2.logic.MemoryCardPatternInventoryProxy;
import org.leodreamer.sftcore.integration.ae2.progress.ProcessingTracker;

import com.gregtechceu.gtceu.api.machine.MetaMachine;

import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.entity.player.Player;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEKey;
import appeng.helpers.patternprovider.PatternProviderLogic;
import appeng.helpers.patternprovider.PatternProviderLogicHost;
import appeng.util.inv.AppEngInternalInventory;
import com.llamalad7.mixinextras.sugar.Local;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Set;

@Mixin(value = PatternProviderLogic.class, remap = false)
public abstract class PatternProviderLogicMixin implements IPatternClear, ProcessingTracker.Provider {

    @Shadow
    @Final
    private List<IPatternDetails> patterns;

    @Shadow
    @Final
    private Set<AEKey> patternInputs;

    @Shadow
    @Final
    private AppEngInternalInventory patternInventory;

    @Shadow
    @Final
    private PatternProviderLogicHost host;

    @Shadow
    protected abstract void clearPatternInventory(Player player);

    @Unique
    private @Nullable Direction sftcore$deliverySide;

    // Both the crafting-machine and inventory paths have selected their final side here.
    @Inject(
        method = "pushPattern",
        at = @At(
            value = "INVOKE",
            target = "Lappeng/helpers/patternprovider/PatternProviderLogic;onPushPatternSuccess(Lappeng/api/crafting/IPatternDetails;)V"
        )
    )
    private void sftcore$recordSide(CallbackInfoReturnable<Boolean> cir, @Local(ordinal = 0) Direction direction) {
        sftcore$deliverySide = direction;
    }

    @Override
    public @Nullable MetaMachine sftcore$deliveryTarget() {
        var side = sftcore$deliverySide;
        sftcore$deliverySide = null;
        var source = host.getBlockEntity();
        var level = source.getLevel();
        if (level == null || side == null) {
            return null;
        }
        var pos = source.getBlockPos().relative(side);
        return level.hasChunkAt(pos) ? MetaMachine.getMachine(level, pos) : null;
    }

    @Inject(
        method = "updatePatterns",
        at = @At(value = "INVOKE", target = "Ljava/util/Set;clear()V", shift = At.Shift.AFTER)
    )
    void decodeWildcardPattern(CallbackInfo ci) {
        var level = host.getBlockEntity().getLevel();
        if (level == null) {
            return;
        }
        for (var stack : patternInventory) {
            if (WildcardPatternDecoder.INSTANCE.isEncodedPattern(stack)) {
                WildcardPatternLogic.on(stack).generateAllPatterns(level)
                    .forEach(this::sftcore$updatePattern);
            }
        }
    }

    @Unique
    private void sftcore$updatePattern(@Nullable IPatternDetails details) {
        if (details != null) {
            patterns.add(details);
            for (var input : details.getInputs()) {
                for (var inputCandidate : input.getPossibleInputs()) {
                    patternInputs.add(inputCandidate.what().dropSecondary());
                }
            }
        }
    }

    /**
     * @author LeoDreamer
     * @reason Use the safe proxy
     */
    @Overwrite
    public void exportSettings(DataComponentMap.Builder output) {
        new MemoryCardPatternInventoryProxy(patternInventory).exportSettings(output);
    }

    @Unique
    @Override
    public void sftcore$clearPatterns(@Nullable Player player) {
        if (player != null) {
            clearPatternInventory(player);
        }
    }

    // No need to overwrite importSettings here as it is totally same.
}
