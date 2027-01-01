package org.leodreamer.sftcore.common.data.recipe;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.api.recipe.capability.ChemicalRecipeCapability;
import org.leodreamer.sftcore.api.recipe.capability.OpticalRecipeCapability;
import org.leodreamer.sftcore.api.recipe.capability.StressRecipeCapability;
import org.leodreamer.sftcore.api.recipe.content.MapChemicalStackIngredient;
import org.leodreamer.sftcore.api.recipe.content.MapOpticalIngredient;

import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.MapIngredientTypeManager;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import mekanism.api.chemical.ChemicalStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;

@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class SFTRecipeCapabilities {

    private SFTRecipeCapabilities() {}

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(GTRegistries.Keys.RECIPE_CAPABILITY, helper -> {
            helper.register(SFTCore.id("optical_flux"), OpticalRecipeCapability.CAP);
            helper.register(SFTCore.id("stress"), StressRecipeCapability.CAP);
            helper.register(SFTCore.id("chemical"), ChemicalRecipeCapability.CAP);
        });
    }

    @SubscribeEvent
    public static void registerLookupIngredients(FMLCommonSetupEvent event) {
        event.enqueueWork(
            () -> MapIngredientTypeManager.registerMapIngredient(OpticalFlux.class, MapOpticalIngredient::keys)
        );
        event.enqueueWork(
            () -> MapIngredientTypeManager.registerMapIngredient(
                ChemicalStack.class,
                stack -> List.of(new MapChemicalStackIngredient(stack.getChemical()))
            )
        );
    }
}
