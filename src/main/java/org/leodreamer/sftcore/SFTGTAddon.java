package org.leodreamer.sftcore;

import org.leodreamer.sftcore.common.data.SFTRecipes;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeRemovals;

import com.gregtechceu.gtceu.api.addon.GTAddon;
import com.gregtechceu.gtceu.api.addon.IGTAddon;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Consumer;

@GTAddon(SFTCore.MOD_ID)
public class SFTGTAddon implements IGTAddon {

    @Override
    public GTRegistrate getRegistrate() {
        return SFTCore.REGISTRATE;
    }

    @Override
    public boolean requiresHighTier() {
        return true;
    }

    @Override
    public void removeRecipes(Consumer<ResourceLocation> consumer) {
        SFTRecipeRemovals.init(consumer);
    }

    @Override
    public void addRecipes(RecipeOutput provider) {
        SFTRecipes.init(provider);
    }
}
