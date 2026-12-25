package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.integration.ae2.logic.MEOutputRouting;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.IContentSerializer;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = { ItemRecipeCapability.class, FluidRecipeCapability.class }, remap = false)
public abstract class MEOutputParallelMixin<T> extends RecipeCapability<T> {

    protected MEOutputParallelMixin(
        ResourceLocation id,
        int color,
        boolean doRenderSlot,
        int sortIndex,
        IContentSerializer<T> serializer
    ) {
        super(id, color, doRenderSlot, sortIndex, serializer);
    }

    // After GTM's custom parallel, empty output and missing capability checks.
    @Inject(
        method = "limitMaxParallelByOutput", at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/capability/recipe/IRecipeCapabilityHolder;getCapabilitiesFlat(Lcom/gregtechceu/gtceu/api/capability/recipe/IO;Lcom/gregtechceu/gtceu/api/capability/recipe/RecipeCapability;)Ljava/util/List;"
        ), cancellable = true
    )
    private void sftcore$checkMEOutput(
        IRecipeCapabilityHolder holder, GTRecipe recipe, int multiplier, boolean tick,
        CallbackInfoReturnable<Integer> cir
    ) {
        int parallel = MEOutputRouting.tryParallel(holder, recipe, this, multiplier, tick);
        if (parallel > 0) {
            cir.setReturnValue(parallel);
        }
    }
}
