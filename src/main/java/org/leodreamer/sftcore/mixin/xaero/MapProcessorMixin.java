package org.leodreamer.sftcore.mixin.xaero;

import net.minecraft.client.multiplayer.ClientLevel;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xaero.map.MapProcessor;

import java.util.concurrent.locks.LockSupport;

@Pseudo
@Mixin(value = MapProcessor.class, remap = false)
public abstract class MapProcessorMixin {

    @Unique
    private static final long SFTCORE_MAP_FRAME_NANOS = 1_600_000L;

    @Shadow
    private long renderStartTime;

    @Shadow
    @Nullable
    private ClientLevel world;
    @Shadow
    @Nullable
    private ClientLevel newWorld;
    @Shadow
    @Nullable
    public ClientLevel mainWorld;

    // Only the skipped-world render path polls nanoTime. Leave the deadline check and reset to Xaero.
    @ModifyExpressionValue(
        method = "resetRenderStartTime", at = @At(
            value = "INVOKE", target = "Ljava/lang/System;nanoTime()J"
        )
    )
    private long sftcore$parkUntilFrameDeadline(long now) {
        long remaining = SFTCORE_MAP_FRAME_NANOS - (now - renderStartTime);
        if (renderStartTime == -1L || remaining <= 0) {
            return now;
        }
        LockSupport.parkNanos(remaining);
        return Thread.currentThread().isInterrupted() ? renderStartTime + SFTCORE_MAP_FRAME_NANOS : System.nanoTime();
    }

    // The map runner finishes saving asynchronously after logout, not on dimension changes.
    @Inject(method = "run", at = @At("RETURN"))
    private void sftcore$releaseWorlds(CallbackInfo ci) {
        world = newWorld = mainWorld = null;
        var processor = (MapProcessor) (Object) this;
        processor.getWorldDataHandler().prepareSingleplayer(null, processor);
    }
}
