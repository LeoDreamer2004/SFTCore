package org.leodreamer.sftcore.integration.ae2.sync;

import org.leodreamer.sftcore.integration.ae2.feature.ISendToGTMachine;

import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.Nullable;

public record RecipeInfoPack(@Nullable ResourceLocation type, int circuit) {

    public static RecipeInfoPack pack(@Nullable ISendToGTMachine.RecipeInfo info) {
        if (info == null) {
            return new RecipeInfoPack(null, 0);
        }
        return new RecipeInfoPack(info.type().getId(), info.circuit());
    }

    public @Nullable ISendToGTMachine.RecipeInfo unpack() {
        if (type == null) {
            return null;
        }
        if (BuiltInRegistries.RECIPE_TYPE.get(type) instanceof GTRecipeType gtType) {
            return new ISendToGTMachine.RecipeInfo(gtType, circuit);
        }
        throw new IllegalArgumentException("Unknown GT recipe type: " + type);
    }
}
