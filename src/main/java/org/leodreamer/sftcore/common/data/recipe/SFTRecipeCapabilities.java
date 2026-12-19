package org.leodreamer.sftcore.common.data.recipe;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.recipe.capability.ChemicalRecipeCapability;
import org.leodreamer.sftcore.api.recipe.capability.StressRecipeCapability;

import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class SFTRecipeCapabilities {

    private SFTRecipeCapabilities() {}

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(GTRegistries.Keys.RECIPE_CAPABILITY, helper -> {
            helper.register(SFTCore.id("stress"), StressRecipeCapability.CAP);
            helper.register(SFTCore.id("chemical"), ChemicalRecipeCapability.CAP);
        });
    }
}
