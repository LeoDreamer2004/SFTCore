package org.leodreamer.sftcore.mixin.ponder;

import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderBloom;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.GuiGraphics;

import com.llamalad7.mixinextras.sugar.Local;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.ui.PonderUI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = PonderUI.class, remap = false)
public abstract class PonderUIMixin {

    @Inject(
        method = "renderScene", at = @At(
            value = "INVOKE", target = "Lnet/createmod/catnip/render/SuperRenderTypeBuffer;draw()V",
            ordinal = 0, shift = At.Shift.AFTER
        )
    )
    private void sftcore$renderBloom(
        GuiGraphics graphics, int mouseX, int mouseY, int i, float partialTicks, CallbackInfo ci,
        @Local(name = "scene") PonderScene scene
    ) {
        PonderBloom.render(scene, graphics.pose(), partialTicks);
    }
}
