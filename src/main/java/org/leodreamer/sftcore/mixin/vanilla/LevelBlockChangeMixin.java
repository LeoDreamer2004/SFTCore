package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.api.feature.IBlockChangeVersion;

import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Level.class)
public abstract class LevelBlockChangeMixin implements IBlockChangeVersion {

    @Unique
    private long sftcore$blockChangeVersion;
    @Unique
    private int sftcore$blockChangeDepth;

    @Inject(method = "markAndNotifyBlock", at = @At("HEAD"), remap = false)
    private void sftcore$beginBlockChange(CallbackInfo ci) {
        sftcore$blockChangeVersion++;
        sftcore$blockChangeDepth++;
    }

    @Inject(method = "markAndNotifyBlock", at = @At("RETURN"), remap = false)
    private void sftcore$endBlockChange(CallbackInfo ci) {
        sftcore$blockChangeDepth--;
    }

    @Override
    public long sftcore$getBlockChangeVersion() {
        return sftcore$blockChangeDepth == 0 ? -1 : sftcore$blockChangeVersion;
    }
}
