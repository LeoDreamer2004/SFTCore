package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.api.recipe.cache.RecipeSearchCache;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeRemovals;

import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.google.gson.JsonElement;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;
import java.util.Map;

@Mixin(RecipeManager.class)
public class RecipeManagerMixin {

    @Shadow
    @Final
    private HolderLookup.Provider registries;

    @Shadow
    private Map<ResourceLocation, RecipeHolder<?>> byName;

    @Shadow
    private Multimap<RecipeType<?>, RecipeHolder<?>> byType;

    @Inject(
        method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
        at = @At("HEAD")
    )
    private void sftcore$invalidateRecipeCaches(
        Map<ResourceLocation, JsonElement> json, ResourceManager resourceManager,
        ProfilerFiller profiler, CallbackInfo ci
    ) {
        RecipeSearchCache.invalidateAll();
    }

    @Inject(method = "replaceRecipes", at = @At("HEAD"))
    private void sftcore$invalidateReplacedRecipes(CallbackInfo ci) {
        RecipeSearchCache.invalidateAll();
    }

    @Inject(
        method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
        at = @At("TAIL")
    )
    private void sftcore$removeRecipes(
        Map<ResourceLocation, JsonElement> json, ResourceManager resourceManager,
        ProfilerFiller profiler, CallbackInfo ci
    ) {
        var removed = new HashSet<ResourceLocation>();
        byName.forEach((id, holder) -> {
            if (SFTRecipeRemovals.shouldRemove(id, holder.value(), registries)) {
                removed.add(id);
            }
        });
        if (removed.isEmpty()) {
            return;
        }
        var names = ImmutableMap.<ResourceLocation, RecipeHolder<?>>builder();
        var types = ImmutableMultimap.<RecipeType<?>, RecipeHolder<?>>builder();
        byName.forEach((id, holder) -> {
            if (!removed.contains(id)) {
                names.put(id, holder);
                types.put(holder.value().getType(), holder);
            }
        });
        byName = names.build();
        byType = types.build();
    }
}
