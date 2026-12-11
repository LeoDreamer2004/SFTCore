package org.leodreamer.sftcore.common.event;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.recipe.cache.RecipeSearchCache;

import net.minecraft.MethodsReturnNonnullByDefault;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class RecipeCacheEvents {

    private RecipeCacheEvents() {}

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        RecipeSearchCache.invalidateAll();
    }
}
