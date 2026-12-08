package org.leodreamer.sftcore.mixin.vanilla;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LightTexture.class)
public abstract class LightTextureMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @ModifyArg(
        method = "updateLightTexture",
        at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(FF)F", ordinal = 2),
        index = 0
    )
    private float sftcore$allowNegativeGamma(float minimum) {
        return Math.min(minimum, minecraft.options.gamma().get().floatValue());
    }
}
