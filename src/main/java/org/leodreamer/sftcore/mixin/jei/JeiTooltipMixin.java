package org.leodreamer.sftcore.mixin.jei;

import org.leodreamer.sftcore.client.gui.tooltip.AlloyTooltips;
import org.leodreamer.sftcore.integration.jei.JeiMeActions;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

import com.mojang.datafixers.util.Either;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.gui.JeiTooltip;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = JeiTooltip.class, remap = false)
public abstract class JeiTooltipMixin {

    @Shadow
    public abstract List<Either<FormattedText, TooltipComponent>> getLines();

    @Inject(method = "prepareForIngredientTooltip", at = @At("HEAD"))
    private <T> void sftcore$addMeStock(
        ITypedIngredient<T> typedIngredient, IIngredientRenderer<T> ingredientRenderer,
        IIngredientManager ingredientManager, CallbackInfoReturnable<JeiTooltip.TooltipRenderData> cir
    ) {
        JeiMeActions.appendTooltip((JeiTooltip) (Object) this, typedIngredient.getIngredient());
    }

    // JEI still has the typed ingredient here. Items follow NeoForge's normal gather event instead.
    @Inject(method = "prepareForIngredientTooltip", at = @At("RETURN"))
    private <T> void sftcore$prepareIngredient(
        ITypedIngredient<T> typedIngredient, IIngredientRenderer<T> ingredientRenderer,
        IIngredientManager ingredientManager, CallbackInfoReturnable<JeiTooltip.TooltipRenderData> cir
    ) {
        var data = cir.getReturnValue();
        if (data.itemStack().isEmpty()) {
            AlloyTooltips.prepareIngredient(typedIngredient.getIngredient(), getLines(), data.font());
        }
    }
}
