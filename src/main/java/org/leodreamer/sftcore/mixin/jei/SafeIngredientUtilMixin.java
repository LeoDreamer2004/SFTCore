package org.leodreamer.sftcore.mixin.jei;

import org.leodreamer.sftcore.client.molecule.MoleculeTooltipHandler;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.TooltipFlag;

import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.util.SafeIngredientUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = SafeIngredientUtil.class, remap = false)
public abstract class SafeIngredientUtilMixin {

    // JEI fluids and ModularUI's copied recipe tooltips can reach NeoForge without the original stack.
    @Inject(
        method = "getRichTooltip(Lmezz/jei/api/gui/builder/ITooltipBuilder;Lmezz/jei/api/runtime/IIngredientManager;Lmezz/jei/api/ingredients/IIngredientRenderer;Lmezz/jei/api/ingredients/ITypedIngredient;Lnet/minecraft/world/item/TooltipFlag;)V",
        at = @At("TAIL")
    )
    private static <T> void sftcore$addStructure(
        ITooltipBuilder tooltip, IIngredientManager ingredientManager, IIngredientRenderer<T> ingredientRenderer,
        ITypedIngredient<T> typedIngredient, TooltipFlag tooltipFlag, CallbackInfo ci
    ) {
        MoleculeTooltipHandler.onJeiIngredient(typedIngredient.getIngredient(), tooltip.getLines());
    }
}
