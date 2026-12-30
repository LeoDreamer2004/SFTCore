package org.leodreamer.sftcore.common.data.recipe.resource;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Item;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Water;
import static net.minecraft.world.item.Items.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.GREENHOUSE_RECIPES;

public final class GreenhouseRecipes {

    private GreenhouseRecipes() {}

    public static void init(RecipeOutput provider) {
        greenhouse(
            provider, "rubber", GTBlocks.RUBBER_SAPLING.get().asItem(), false, GTBlocks.RUBBER_LOG.asItem(), 32,
            GTItems.STICKY_RESIN.asItem(), 8, GTBlocks.RUBBER_SAPLING.asItem(), 4
        );
        greenhouse(
            provider, "rubber_boost", GTBlocks.RUBBER_SAPLING.get().asItem(), true, GTBlocks.RUBBER_LOG.asItem(), 64,
            GTItems.STICKY_RESIN.asItem(), 16, GTBlocks.RUBBER_SAPLING.asItem(), 4
        );
        greenhouse(provider, "oak", OAK_SAPLING, false, OAK_LOG, 64, OAK_SAPLING, 4);
        greenhouse(provider, "oak_boost", OAK_SAPLING, true, OAK_LOG, 64, OAK_LOG, 64, OAK_SAPLING, 4);
        greenhouse(provider, "birch", BIRCH_SAPLING, false, BIRCH_LOG, 64, BIRCH_SAPLING, 4);
        greenhouse(provider, "birch_boost", BIRCH_SAPLING, true, BIRCH_LOG, 64, BIRCH_LOG, 64, BIRCH_SAPLING, 4);
        greenhouse(provider, "dark_oak", DARK_OAK_SAPLING, false, DARK_OAK_LOG, 64, DARK_OAK_SAPLING, 4);
        greenhouse(
            provider, "dark_oak_boost", DARK_OAK_SAPLING, true, DARK_OAK_LOG, 64, DARK_OAK_LOG, 64, DARK_OAK_SAPLING, 4
        );
        greenhouse(provider, "spruce", SPRUCE_SAPLING, false, SPRUCE_LOG, 64, SPRUCE_SAPLING, 4);
        greenhouse(provider, "spruce_boost", SPRUCE_SAPLING, true, SPRUCE_LOG, 64, SPRUCE_LOG, 64, SPRUCE_SAPLING, 4);
        greenhouse(provider, "jungle", JUNGLE_SAPLING, false, JUNGLE_LOG, 64, JUNGLE_SAPLING, 4);
        greenhouse(provider, "jungle_boost", JUNGLE_SAPLING, true, JUNGLE_LOG, 64, JUNGLE_LOG, 64, JUNGLE_SAPLING, 4);
        greenhouse(provider, "acacia", ACACIA_SAPLING, false, ACACIA_LOG, 64, ACACIA_SAPLING, 4);
        greenhouse(provider, "acacia_boost", ACACIA_SAPLING, true, ACACIA_LOG, 64, ACACIA_LOG, 64, ACACIA_SAPLING, 4);
        greenhouse(provider, "cherry", CHERRY_SAPLING, false, CHERRY_LOG, 64, CHERRY_SAPLING, 4);
        greenhouse(provider, "cherry_boost", CHERRY_SAPLING, true, CHERRY_LOG, 64, CHERRY_LOG, 64, CHERRY_SAPLING, 4);
        greenhouse(provider, "mangrove", MANGROVE_PROPAGULE, false, MANGROVE_LOG, 64, MANGROVE_PROPAGULE, 4);
        greenhouse(
            provider, "mangrove_boost", MANGROVE_PROPAGULE, true, MANGROVE_LOG, 64, MANGROVE_LOG, 64,
            MANGROVE_PROPAGULE, 4
        );
        greenhouse(provider, "sugar_cane", SUGAR_CANE, false, SUGAR_CANE, 24);
        greenhouse(provider, "sugar_cane_boost", SUGAR_CANE, true, SUGAR_CANE, 48);
        greenhouse(provider, "kelp", KELP, false, KELP, 24);
        greenhouse(provider, "kelp_boost", KELP, true, KELP, 48);
        greenhouse(provider, "bamboo", BAMBOO, false, BAMBOO, 24);
        greenhouse(provider, "bamboo_boost", BAMBOO, true, BAMBOO, 48);
        greenhouse(provider, "cactus", CACTUS, false, CACTUS, 24);
        greenhouse(provider, "cactus_boost", CACTUS, true, CACTUS, 48);
        greenhouse(provider, "wheat", WHEAT_SEEDS, false, WHEAT, 16, WHEAT_SEEDS, 4);
        greenhouse(provider, "wheat_boost", WHEAT_SEEDS, true, WHEAT, 32, WHEAT_SEEDS, 4);
        greenhouse(provider, "potato", POTATO, false, POTATO, 24);
        greenhouse(provider, "potato_boost", POTATO, true, POTATO, 48);
        greenhouse(provider, "carrot", CARROT, false, CARROT, 24);
        greenhouse(provider, "carrot_boost", CARROT, true, CARROT, 48);
        greenhouse(provider, "beetroot", BEETROOT_SEEDS, false, BEETROOT, 16, BEETROOT_SEEDS, 4);
        greenhouse(provider, "beetroot_boost", BEETROOT_SEEDS, true, BEETROOT, 32, BEETROOT_SEEDS, 4);
        greenhouse(provider, "melon", MELON_SEEDS, false, MELON, 16, MELON_SEEDS, 4);
        greenhouse(provider, "melon_boost", MELON_SEEDS, true, MELON, 32, MELON_SEEDS, 4);
        greenhouse(provider, "pumpkin", PUMPKIN_SEEDS, false, PUMPKIN, 16, PUMPKIN_SEEDS, 4);
        greenhouse(provider, "pumpkin_boost", PUMPKIN_SEEDS, true, PUMPKIN, 32, PUMPKIN_SEEDS, 4);
        greenhouse(provider, "nether_wart", NETHER_WART, false, NETHER_WART, 12);
        greenhouse(provider, "nether_wart_boost", NETHER_WART, true, NETHER_WART, 24);
        greenhouse(provider, "red_mushroom", RED_MUSHROOM, false, RED_MUSHROOM, 12);
        greenhouse(provider, "red_mushroom_boost", RED_MUSHROOM, true, RED_MUSHROOM, 24);
        greenhouse(provider, "brown_mushroom", BROWN_MUSHROOM, false, BROWN_MUSHROOM, 12);
    }

    private static void greenhouse(
        RecipeOutput provider,
        String id,
        Item input,
        boolean boost,
        Object... outputs
    ) {
        if (outputs.length % 2 != 0) {
            SFTCore.LOGGER.error("outputs must be even, like item, amount, item, amount");
            return;
        }

        var builder = GREENHOUSE_RECIPES
            .recipeBuilder(SFTCore.id(id))
            .circuitMeta(boost ? 2 : 1)
            .notConsumable(input)
            .inputFluids(Water.getFluid(1000))
            .duration(boost ? 300 : 600)
            .EUt(VA[MV]);

        for (int i = 0; i < outputs.length; i += 2) {
            if (outputs[i] instanceof Item item && outputs[i + 1] instanceof Integer amount) {
                builder.outputItems(item, amount);
            } else {
                SFTCore.LOGGER.error(
                    "Invalid output format: expected Item and Integer, got {} and {}",
                    outputs[i].getClass(),
                    outputs[i + 1].getClass()
                );
                return;
            }
        }
        if (boost) {
            builder.inputItems(BONE_MEAL, 4);
        }
        builder.save(provider);
    }
}
