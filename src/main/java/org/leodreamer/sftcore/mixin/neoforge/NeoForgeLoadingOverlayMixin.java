package org.leodreamer.sftcore.mixin.neoforge;

import com.llamalad7.mixinextras.sugar.Local;
import net.neoforged.neoforge.client.loading.NeoForgeLoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = NeoForgeLoadingOverlay.class, remap = false)
public abstract class NeoForgeLoadingOverlayMixin {

    @Unique
    private static final float SFTCORE_FADE_MS = 300.0F;

    @Unique
    private long sftcore$firstFrameMillis = -1L;

    @ModifyVariable(method = "render", at = @At("STORE"), ordinal = 1)
    private float sftcore$shortenFade(float elapsedSeconds, @Local long millis) {
        if (elapsedSeconds < 0.0F) {
            return elapsedSeconds;
        }
        // NeoForge starts its timer before initializing the screen. Start fading on its first frame.
        if (sftcore$firstFrameMillis < 0L) {
            sftcore$firstFrameMillis = millis;
        }
        // NeoForge fades during [1, 2] and removes the overlay at 2.
        return 1.0F + (millis - sftcore$firstFrameMillis) / SFTCORE_FADE_MS;
    }
}
