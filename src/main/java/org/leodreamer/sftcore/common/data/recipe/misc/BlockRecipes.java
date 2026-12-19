package org.leodreamer.sftcore.common.data.recipe.misc;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.common.data.recipe.utils.SFTVanillaRecipeHelper;

import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;

import appeng.core.definitions.AEItems;
import dev.ftb.mods.ftbquests.registry.ModItems;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.frameGt;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.plateDouble;
import static com.gregtechceu.gtceu.common.data.GTItems.ELECTRIC_MOTOR_LV;
import static com.gregtechceu.gtceu.common.data.GTItems.ROBOT_ARM_MV;
import static com.gregtechceu.gtceu.common.data.GTMachines.HULL;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Aluminium;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static org.leodreamer.sftcore.common.data.SFTBlocks.ME_QUEST_DETECTOR;
import static org.leodreamer.sftcore.common.data.SFTBlocks.MULTI_FUNCTIONAL_CASING;

public final class BlockRecipes {

    public static void init(RecipeOutput provider) {
        SFTVanillaRecipeHelper.addShapedRecipe(ME_QUEST_DETECTOR.getId().getPath())
            .pattern("IFI", "FBF", "IFI")
            .arg('I', Items.IRON_INGOT)
            .arg('F', AEItems.FLUIX_CRYSTAL.asItem())
            .arg('B', ModItems.BOOK.get())
            .output(ME_QUEST_DETECTOR.asStack())
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("multi_functional_casing_crafting")
            .pattern("BhB", "BAB", "BCB")
            .arg('A', new MaterialEntry(frameGt, Aluminium))
            .arg('B', new MaterialEntry(plateDouble, Aluminium))
            .arg('C', ROBOT_ARM_MV)
            .output(MULTI_FUNCTIONAL_CASING.asStack(3))
            .save(provider);

        ASSEMBLER_RECIPES
            .recipeBuilder(SFTCore.id("multi_functional_casing_assembler"))
            .outputItems(MULTI_FUNCTIONAL_CASING, 3)
            .inputItems(plateDouble, Aluminium, 6)
            .inputItems(frameGt, Aluminium, 1)
            .inputItems(ROBOT_ARM_MV)
            .circuitMeta(6)
            .duration(90)
            .EUt(VA[MV])
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("mechanical_pattern_hatch")
            .pattern(" A ", " B ", " C ")
            .arg('A', Items.CHEST)
            .arg('B', HULL[LV])
            .arg('C', ELECTRIC_MOTOR_LV)
            .output(SFTPartMachines.MECHANICAL_PATTERN_HATCH.asStack())
            .save(provider);
    }
}
