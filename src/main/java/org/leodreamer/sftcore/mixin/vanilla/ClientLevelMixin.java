package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.common.data.SFTDimensions;
import org.leodreamer.sftcore.common.dimension.personal.SkySettings;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {

    @Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
    private void personalSky(Vec3 pos, float partialTick, CallbackInfoReturnable<Vec3> cir) {
        var level = (ClientLevel) (Object) this;
        if (SFTDimensions.isPersonal(level)) {
            float sun = Mth.cos(level.getTimeOfDay(partialTick) * Mth.TWO_PI);
            float light = Mth.clamp(sun * 2 + 0.5f, 0.08f, 1);
            cir.setReturnValue(Vec3.fromRGB24(SkySettings.color(level)).scale(light));
        }
    }
}
