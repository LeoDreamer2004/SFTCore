package org.leodreamer.sftcore.common.data.recipe.machine;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.recipe.utils.SFTVanillaRecipeHelper;

import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.data.recipe.GTCraftingComponents;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.ItemStack;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.ELECTRIC_MOTOR_UV;
import static com.gregtechceu.gtceu.common.data.GTItems.ROBOT_ARM_MV;
import static com.gregtechceu.gtceu.common.data.GTItems.SENSOR_LuV;
import static com.gregtechceu.gtceu.common.data.GTMachines.HULL;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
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
        ASSEMBLY_LINE_RECIPES.recipeBuilder(PRECISION_SERVO_CASING.getId())
            .inputItems(frameGt, ECLIPSE_STEEL)
            .inputItems(ELECTRIC_MOTOR_UV)
            .inputItems(rodLong, ECLIPSIUM, 2)
            .inputItems(ring, ECLIPSIUM, 4)
            .inputItems(round, ECLIPSIUM, 8)
            .inputItems(gearSmall, ECLIPSE_STEEL, 4)
            .inputItems(springSmall, STARWEAVE, 4)
            .inputItems(screw, HAFNIUM_HIGH_ENTROPY_ALLOY, 8)
            .inputItems(SENSOR_LuV)
            .inputItems(wireFine, SILVER_ZIRCONIUM_COPPER, 8)
            .inputFluids(SolderingAlloy, L)
            .inputFluids(PFPE, 250)
            .outputItems(PRECISION_SERVO_CASING)
            .duration(240).EUt(VA[UV])
            .save(provider);

        FORMING_PRESS_RECIPES.recipeBuilder(LAMINAR_FLOW_GLASS.getId())
            .inputItems(plate, Glass, 12)
            .inputItems(wireFine, BorosilicateGlass, 32)
            .inputItems(rod, PEEK, 8)
            .inputItems(wireFine, POLYIMIDE, 16)
            .inputItems(foil, PHASE_SILICIDE, 4)
            .inputItems(foil, FLUORORUBBER, 16)
            .outputItems(LAMINAR_FLOW_GLASS, 2)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(180).EUt(VA[ZPM])
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(CRYOGENIC_INSULATION_CASING.getId())
            .inputItems(plateDouble, Aluminium, 8)
            .inputItems(foil, Aluminium, 32)
            .inputItems(ARAMID_FIBER, 8)
            .inputItems(frameGt, PEEK, 2)
            .inputItems(bolt, Titanium, 16)
            .inputFluids(FLUORORUBBER, 2 * L)
            .outputItems(CRYOGENIC_INSULATION_CASING, 2)
            .duration(300).EUt(VA[LuV])
            .save(provider);

        WELDER_RECIPES.recipeBuilder(COUNTERFLOW_HEAT_EXCHANGER.getId())
            .inputItems(pipeNormalFluid, Duranium, 4)
            .inputItems(pipeTinyFluid, NiobiumTitanium, 16)
            .inputItems(plateDouble, Copper, 8)
            .inputItems(foil, SILVER_ZIRCONIUM_COPPER, 16)
            .inputFluids(SolderingAlloy, 2 * L)
            .outputItems(COUNTERFLOW_HEAT_EXCHANGER, 2)
            .duration(210).EUt(VA[ZPM])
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
