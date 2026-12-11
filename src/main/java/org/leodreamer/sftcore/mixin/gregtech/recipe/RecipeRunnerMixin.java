package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.api.feature.IRecipeHandlerCache;
import org.leodreamer.sftcore.api.recipe.cache.RecipeHandlerCache;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerGroup;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeRunner;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = RecipeRunner.class, remap = false)
public abstract class RecipeRunnerMixin {

    @Shadow
    @Final
    private IO io;
    @Shadow
    @Final
    private Map<IO, List<RecipeHandlerList>> capabilityProxies;
    @Unique
    private RecipeHandlerCache sftcore$handlerCache;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void sftcore$attachCache(
        GTRecipe recipe, IO io, boolean tick, IRecipeCapabilityHolder holder,
        Map<RecipeCapability<?>, Object2IntMap<?>> chanceCaches, boolean simulated, CallbackInfo ci
    ) {
        if (holder instanceof IRecipeHandlerCache cached) {
            sftcore$handlerCache = cached.sftcore$getRecipeHandlerCache();
        }
    }

    @Redirect(method = "handleContents", at = @At(value = "NEW", target = "java/util/HashMap"))
    private HashMap<RecipeHandlerGroup, List<RecipeHandlerList>> sftcore$reuseGroups() {
        return sftcore$handlerCache == null ? new HashMap<>() :
            sftcore$handlerCache.getGroups(io, capabilityProxies.getOrDefault(io, List.of()));
    }

    @WrapWithCondition(
        method = "handleContents", at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/recipe/RecipeHelper;addToRecipeHandlerMap(Lcom/gregtechceu/gtceu/api/machine/trait/recipe/RecipeHandlerGroup;Lcom/gregtechceu/gtceu/api/machine/trait/recipe/RecipeHandlerList;Ljava/util/Map;)V"
        )
    )
    private boolean sftcore$skipCachedGroupBuilding(
        RecipeHandlerGroup group, RecipeHandlerList handler, Map<RecipeHandlerGroup, List<RecipeHandlerList>> groups
    ) {
        return sftcore$handlerCache == null;
    }
}
