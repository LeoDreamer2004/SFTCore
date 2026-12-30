package org.leodreamer.sftcore.common.data.recipe.machine;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.recipe.utils.SFTVanillaRecipeHelper;

import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.data.recipe.GTCraftingComponents;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.ItemStack;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.ELECTRIC_MOTOR_UV;
import static com.gregtechceu.gtceu.common.data.GTItems.ROBOT_ARM_MV;
import static com.gregtechceu.gtceu.common.data.GTMachines.HULL;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.SPOOLING_RECIPES;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.SFTItems.ARAMID_FIBER;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;

public final class CasingRecipes {

    private CasingRecipes() {}

    public static void init(RecipeOutput provider) {
        machineHulls(provider);
        functionalCasings(provider);
        industrialCasings(provider);
        heatingCoils(provider);
    }

    private static void machineHulls(RecipeOutput provider) {
        SFTVanillaRecipeHelper.addShapedRecipe("lv_machine_hull")
            .pattern("   ", "ABA", "CDC")
            .arg('A', plate, Nickel)
            .arg('B', plate, Steel)
            .arg('C', cableGtSingle, Tin)
            .arg('D', GTBlocks.MACHINE_CASING_LV)
            .output((ItemStack) GTCraftingComponents.HULL.get(LV))
            .save(provider);

        // GT's europium and PBI assembler route remains available before zirconium recovery.
        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("silver_zirconium_uhv_hull"))
            .inputItems(GTBlocks.MACHINE_CASING_UHV)
            .inputItems(cableGtSingle, SILVER_ZIRCONIUM_COPPER, 2)
            .inputFluids(PEEK, L)
            .outputItems(HULL[UHV])
            .duration(40).EUt(VA[LV])
            .save(provider);
    }

    private static void functionalCasings(RecipeOutput provider) {
        SFTVanillaRecipeHelper.addShapedRecipe("multi_functional_casing_crafting")
            .pattern("BhB", "BAB", "BCB")
            .arg('A', frameGt, Aluminium)
            .arg('B', plateDouble, Aluminium)
            .arg('C', ROBOT_ARM_MV)
            .output(MULTI_FUNCTIONAL_CASING.asStack(2))
            .save(provider);

        ASSEMBLER_RECIPES
            .recipeBuilder(SFTCore.id("multi_functional_casing_assembler"))
            .outputItems(MULTI_FUNCTIONAL_CASING, 2)
            .inputItems(plateDouble, Aluminium, 6)
            .inputItems(frameGt, Aluminium, 1)
            .inputItems(ROBOT_ARM_MV)
            .circuitMeta(6)
            .duration(90)
            .EUt(VA[MV])
            .save(provider);
    }

    private static void industrialCasings(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(PRECISION_SERVO_CASING.getId())
            .inputItems(PRECISION_PROCESSING_CASING, 2)
            .inputItems(gearSmall, ECLIPSE_STEEL, 8)
            .inputItems(ELECTRIC_MOTOR_UV, 2)
            .inputItems(springSmall, STARWEAVE, 8)
            .inputFluids(PFPE, 500)
            .outputItems(PRECISION_SERVO_CASING, 2)
            .duration(480).EUt(VA[UV])
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(LAMINAR_FLOW_GLASS.getId())
            .inputItems(CHEMICAL_GRADE_GLASS, 2)
            .inputItems(foil, POLYIMIDE, 8)
            .inputItems(foil, PHASE_SILICIDE, 4)
            .inputItems(foil, FLUORORUBBER, 16)
            .outputItems(LAMINAR_FLOW_GLASS, 2)
            .duration(240).EUt(VA[ZPM])
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(CRYOGENIC_INSULATION_CASING.getId())
            .inputItems(ALUMINUM_2090_CASING, 2)
            .inputItems(foil, Aluminium, 32)
            .inputItems(ARAMID_FIBER, 8)
            .inputItems(frameGt, PEEK, 2)
            .outputItems(CRYOGENIC_INSULATION_CASING, 2)
            .duration(360).EUt(VA[ZPM])
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(COUNTERFLOW_HEAT_EXCHANGER.getId())
            .inputItems(COOLANT_PIPE_CASING, 2)
            .inputItems(HEAT_SINK_CASING, 2)
            .inputItems(foil, SILVER_ZIRCONIUM_COPPER, 16)
            .inputFluids(SolderingAlloy, 2 * L)
            .outputItems(COUNTERFLOW_HEAT_EXCHANGER, 2)
            .duration(360).EUt(VA[UV])
            .save(provider);
    }

    private static void heatingCoils(RecipeOutput provider) {
        SPOOLING_RECIPES.recipeBuilder(SFTCore.id("coil_tungsten_rhenium"))
            .inputItems(wireGtDouble, TUNGSTEN_RHENIUM, 8)
            .inputItems(foil, EVERBURN_ALLOY, 8)
            .inputFluids(Tritanium, L)
            .outputItems(COIL_TUNGSTEN_RHENIUM)
            .EUt(VA[UHV]).duration(1000)
            .addMaterialInfo(true, true)
            .save(provider);
    }
}
