package org.leodreamer.sftcore.common.event;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.config.SFTServerConfig;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

import net.minecraft.core.registries.BuiltInRegistries;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class RecipeDurationEvents {

    private RecipeDurationEvents() {}

    // The initial recipe load precedes the world's server config. Reloads apply the multiplier at staging.
    @SubscribeEvent
    public static void onServerStart(ServerAboutToStartEvent event) {
        var manager = event.getServer().getRecipeManager();
        for (var holder : manager.getRecipes()) {
            if (holder.value() instanceof GTRecipe recipe) {
                scale(recipe);
            }
        }
        // GregTech keeps converted vanilla recipes outside the recipe manager.
        for (var type : BuiltInRegistries.RECIPE_TYPE) {
            if (type instanceof GTRecipeType gtType) {
                for (var proxies : gtType.getProxyRecipes().values()) {
                    for (var proxy : proxies) {
                        scale(proxy.value());
                    }
                }
            }
        }
    }

    public static void scale(GTRecipe recipe) {
        if (!recipe.getInputEUt().isEmpty()) {
            recipe.duration = Math.max(1, (int) (recipe.duration * SFTServerConfig.DURATION_MULTIPLIER.getAsDouble()));
        }
    }
}
