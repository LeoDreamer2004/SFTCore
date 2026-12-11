package org.leodreamer.sftcore.mixin.gregtech.xei;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeViewerWidget;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.util.Mth;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = GTRecipeViewerWidget.class, remap = false)
public class GTRecipeViewerWidgetMixin {

    @Shadow
    private int tier;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void sftcore$addVoltageFrame(GTRecipe recipe, CallbackInfo ci) {
        ((GTRecipeViewerWidget) (Object) this).padding(2)
            .background((context, x, y, width, height, theme) -> {
                int color = GTValues.VCM[Mth.clamp(tier, 0, GTValues.VCM.length - 1)];
                int inner = color | 0x9F000000;
                int outer = 0x9F000000 | (int) ((color >> 16 & 255) * 0.7F) << 16 |
                    (int) ((color >> 8 & 255) * 0.7F) << 8 | (int) ((color & 255) * 0.7F);
                var graphics = context.getGraphics();
                graphics.fill(x, y, x + width, y + 1, outer);
                graphics.fill(x + 1, y + 1, x + width - 1, y + 2, inner);
                graphics.fill(x + 1, y + height - 2, x + width - 1, y + height - 1, inner);
                graphics.fill(x, y + height - 1, x + width, y + height, outer);
                graphics.fill(x, y + 1, x + 1, y + height - 1, outer);
                graphics.fill(x + 1, y + 2, x + 2, y + height - 2, inner);
                graphics.fill(x + width - 2, y + 2, x + width - 1, y + height - 2, inner);
                graphics.fill(x + width - 1, y + 1, x + width, y + height - 1, outer);
            });
    }
}
