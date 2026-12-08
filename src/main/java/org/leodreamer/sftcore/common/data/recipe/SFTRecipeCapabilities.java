package org.leodreamer.sftcore.common.data.recipe;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.recipe.capability.ChemicalRecipeCapability;
import org.leodreamer.sftcore.api.recipe.capability.StressRecipeCapability;

import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SFTRecipeCapabilities {

    private static final DeferredRegister<RecipeCapability<?>> CAPABILITIES = DeferredRegister
        .create(GTRegistries.Keys.RECIPE_CAPABILITY, SFTCore.MOD_ID);

    public static void register(IEventBus bus) {
        CAPABILITIES.register("stress", () -> StressRecipeCapability.CAP);
        CAPABILITIES.register("chemical", () -> ChemicalRecipeCapability.CAP);
        CAPABILITIES.register(bus);
    }
}
