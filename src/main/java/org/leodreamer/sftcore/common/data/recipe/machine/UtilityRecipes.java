package org.leodreamer.sftcore.common.data.recipe.machine;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTBlocks;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.data.SFTTools;
import org.leodreamer.sftcore.common.data.recipe.utils.SFTVanillaRecipeHelper;
import org.leodreamer.sftcore.integration.Integrations;
import org.leodreamer.sftcore.util.RLUtils;

import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;

import appeng.core.definitions.AEParts;
import com.simibubi.create.AllItems;
import mekanism.common.registries.MekanismItems;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.ingot;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.plate;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.plateDouble;
import static com.gregtechceu.gtceu.common.data.GTItems.CARBON_FIBER_PLATE;
import static com.gregtechceu.gtceu.common.data.GTItems.EMITTER_HV;
import static com.gregtechceu.gtceu.common.data.GTItems.FIELD_GENERATOR_HV;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static net.minecraft.world.item.Items.DIAMOND;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.HURRY_UP_RECIPES;

public final class UtilityRecipes {

    private UtilityRecipes() {}

    public static void init(RecipeOutput provider) {
        terminals(provider);
        tools(provider);
        timeAcceleration(provider);
        voidPortal(provider);
    }

    private static void terminals(RecipeOutput provider) {
        SFTVanillaRecipeHelper.addShapedRecipe("terminal")
            .pattern("AAA", "ABA", "AAA")
            .arg('A', AllItems.PRECISION_MECHANISM)
            .arg('B', AEParts.TERMINAL)
            .output(GTItems.TERMINAL.asStack())
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("advanced_terminal")
            .pattern("AAD", "CBC", "AAD")
            .arg('A', DIAMOND)
            .arg('B', GTItems.TERMINAL)
            .arg('C', CustomTags.ULV_CIRCUITS)
            .arg('D', plate, Steel)
            .output(SFTItems.ADVANCED_TERMINAL.asStack())
            .save(provider);
    }

    private static void tools(RecipeOutput provider) {
        SFTVanillaRecipeHelper.addShapedRecipe("order")
            .pattern(" A ", " B ", " C ")
            .arg('A', ingot, Aluminium)
            .arg('B', Items.PAPER)
            .arg('C', ItemTags.PLANKS)
            .output(SFTItems.ORDER)
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("vajra")
            .pattern("PEP", "CFC", "RCR")
            .arg('E', EMITTER_HV)
            .arg('F', FIELD_GENERATOR_HV)
            .arg('P', plate, BlackSteel)
            .arg('R', plateDouble, Steel)
            .arg('C', CARBON_FIBER_PLATE)
            .output(SFTTools.getVajra())
            .save(provider);
    }

    private static void timeAcceleration(RecipeOutput provider) {
        var torcherino = RLUtils.getItemById(Integrations.TORCHERINO, "torcherino");
        if (torcherino != null) {
            HURRY_UP_RECIPES
                .recipeBuilder(SFTCore.id("hurry_up"))
                .outputItems(torcherino, 2)
                .inputItems(MekanismItems.ANTIMATTER_PELLET)
                .inputItems(Items.TORCH, 64)
                .inputFluids(AquaRegia.getFluid(8000))
                .duration(3000)
                .EUt(VA[HV])
                .save(provider);

            HURRY_UP_RECIPES
                .recipeBuilder(SFTCore.id("time_bottle"))
                .outputItems(SFTItems.TIME_BOTTLE)
                .inputItems(torcherino, 9)
                .inputItems(GTBlocks.INDUSTRIAL_TNT, 64)
                .inputFluids(Polyethylene.getFluid(L * 32))
                .duration(6000)
                .EUt(VA[EV])
                .save(provider);
        }
    }

    private static void voidPortal(RecipeOutput provider) {
        SFTVanillaRecipeHelper.addShapedRecipe("void_portal")
            .pattern("GGG", "GDG", "GGG")
            .arg('G', Items.GOLD_INGOT)
            .arg('D', Items.DIAMOND_BLOCK)
            .output(SFTBlocks.VOID_PORTAL)
            .save(provider);
    }
}
