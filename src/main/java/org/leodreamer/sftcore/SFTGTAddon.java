package org.leodreamer.sftcore;

import org.leodreamer.sftcore.common.data.SFTRecipes;

import com.gregtechceu.gtceu.api.addon.GTAddon;
import com.gregtechceu.gtceu.api.addon.IGTAddon;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;

import net.minecraft.data.recipes.RecipeOutput;

@GTAddon(SFTCore.MOD_ID)
public class SFTGTAddon implements IGTAddon {

    @Override
    public GTRegistrate getRegistrate() {
        return SFTCore.REGISTRATE;
    }

    @Override
    public void addRecipes(RecipeOutput provider) {
        SFTRecipes.init(provider);
    }
}
