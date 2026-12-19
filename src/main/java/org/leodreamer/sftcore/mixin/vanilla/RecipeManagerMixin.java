package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.api.recipe.cache.RecipeSearchCache;
import org.leodreamer.sftcore.common.config.SFTStartupConfig;
import org.leodreamer.sftcore.common.recipe.loading.DirectRecipeMap;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;

import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.neoforged.neoforge.common.conditions.WithConditions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.Optional;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {

    @Unique
    private static final String SFTCORE_APPLY = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V";

    @WrapMethod(method = SFTCORE_APPLY)
    private void sftcore$loadRecipes(
        Map<ResourceLocation, JsonElement> object, ResourceManager resourceManager, ProfilerFiller profiler,
        Operation<Void> original
    ) {
        // Script integrations and the developer dump require the complete JSON representation.
        boolean direct = SFTStartupConfig.SKIP_GT_RECIPE_SERIALIZATION.getAsBoolean() &&
            !GTCEu.Mods.isKubeJSLoaded() && !ConfigHolder.INSTANCE.dev.dumpRecipes;
        original.call(direct ? new DirectRecipeMap(object) : object, resourceManager, profiler);
    }

    @WrapOperation(
        method = SFTCORE_APPLY,
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/serialization/Codec;parse(Lcom/mojang/serialization/DynamicOps;Ljava/lang/Object;)Lcom/mojang/serialization/DataResult;"
        )
    )
    private DataResult<Optional<WithConditions<Recipe<?>>>> sftcore$decodeRecipe(
        Codec<Optional<WithConditions<Recipe<?>>>> codec, DynamicOps<JsonElement> ops, Object input,
        Operation<DataResult<Optional<WithConditions<Recipe<?>>>>> original,
        @Local(argsOnly = true) Map<ResourceLocation, JsonElement> recipes, @Local ResourceLocation id
    ) {
        if (recipes instanceof DirectRecipeMap direct && input instanceof JsonElement json) {
            var recipe = direct.resolve(id, json);
            if (recipe != null) {
                return DataResult.success(Optional.of(new WithConditions<>(recipe)));
            }
        }
        return original.call(codec, ops, input);
    }

    @Inject(method = { SFTCORE_APPLY, "replaceRecipes" }, at = @At("HEAD"), require = 2)
    private void sftcore$invalidateRecipeCaches(CallbackInfo ci) {
        RecipeSearchCache.invalidateAll();
    }
}
