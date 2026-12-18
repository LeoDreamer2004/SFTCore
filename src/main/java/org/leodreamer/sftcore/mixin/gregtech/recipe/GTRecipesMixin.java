package org.leodreamer.sftcore.mixin.gregtech.recipe;

import com.gregtechceu.gtceu.common.data.GTRecipes;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Consumer;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = GTRecipes.class, remap = false)
public abstract class GTRecipesMixin {

    // Keep GTM's ID filter and addon callbacks, but skip its default pack progression changes.
    @WrapWithCondition(
        method = "recipeRemoval",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/data/recipe/configurable/RecipeRemoval;init(Ljava/util/function/Consumer;)V"
        )
    )
    private static boolean sftcore$allowDefaultRemovals(Consumer<ResourceLocation> registry) {
        return false;
    }
}
