package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.SFTCore;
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

    public static void register(IEventBus bus) {
        CONDITIONS.register(bus);
    }
}
