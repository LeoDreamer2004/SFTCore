package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.recipe.condition.ChemicalModulesCondition;
import org.leodreamer.sftcore.common.recipe.condition.MagneticFieldCondition;
import org.leodreamer.sftcore.common.recipe.condition.RPMCondition;

import com.gregtechceu.gtceu.api.recipe.condition.RecipeConditionType;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SFTRecipeConditions {

    private static final DeferredRegister<RecipeConditionType<?>> CONDITIONS = DeferredRegister
        .create(GTRegistries.Keys.RECIPE_CONDITION, SFTCore.MOD_ID);

    public static final DeferredHolder<RecipeConditionType<?>, RecipeConditionType<RPMCondition>> RPM = CONDITIONS
        .register(
            "rpm", () -> new RecipeConditionType<>(RPMCondition::new, RPMCondition.CODEC)
        );

    public static final DeferredHolder<RecipeConditionType<?>, RecipeConditionType<ChemicalModulesCondition>> CHEMICAL_MODULES = CONDITIONS
        .register(
            "chemical_modules",
            () -> new RecipeConditionType<>(ChemicalModulesCondition::new, ChemicalModulesCondition.CODEC)
        );

    public static final DeferredHolder<RecipeConditionType<?>, RecipeConditionType<MagneticFieldCondition>> MAGNETIC_FIELD = CONDITIONS
        .register(
            "magnetic_field",
            () -> new RecipeConditionType<>(MagneticFieldCondition::createDefault, MagneticFieldCondition.CODEC)
        );

    public static void register(IEventBus bus) {
        CONDITIONS.register(bus);
    }
}
