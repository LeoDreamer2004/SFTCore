package org.leodreamer.sftcore.common.data.recipe.electronics;

import org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes;
import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import com.tterrag.registrate.util.entry.ItemEntry;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.ROLL_TO_ROLL_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.WAFER_FABRICATION_RECIPES;

public final class WaferRecipes {

    private static final int WAFERS_PER_MASK_RUN = 4;
    private static final int FLUID_PER_WAFER = 250;

    private WaferRecipes() {}

    public static void init(RecipeOutput provider) {
        boules(provider);
        organicSubstrates(provider);
        new ChipLine(
            ORGANIC_SEMICONDUCTOR_WAFER, MOLECULAR_CPU_WAFER, MOLECULAR_CPU_CHIP, MOLECULAR_CPU_PHOTOMASK, 4, UV
        ).engrave(provider, CustomTags.LIGHT_BLUE_LENS);
        new ChipLine(
            NEUTRONIUM_WAFER, MEMORY_CONTROLLER_WAFER, MEMORY_CONTROLLER_CHIP, MEMORY_CONTROLLER_PHOTOMASK, 8, LuV
        ).engrave(provider, CustomTags.MAGENTA_LENS);
        new ChipLine(
            QUBIT_CENTRAL_PROCESSING_UNIT_WAFER, OPTICAL_INTERCONNECT_WAFER, OPTICAL_INTERCONNECT_CHIP,
            OPTICAL_INTERCONNECT_PHOTOMASK, 4, ZPM
        ).deposit(provider, GERMANOSILICATE_SOL);
    }

    private static void boules(RecipeOutput provider) {
        SFTRecipeBuilder.of("semiconductor/boule", SFTRecipeTypes.SEMICONDUCTOR_BLAST_RECIPES)
            .inputItems(dust, Silicon, 56)
            .inputItems(dustSmall, GalliumArsenide)
            .outputItems(SILICON_BOULE, 2)
            .circuitMeta(2)
            .blastFurnaceTemp(1784)
            .duration(6000)
            .EUt(VA[MV])
            .save(provider);

        SFTRecipeBuilder.of("semiconductor/phosphorus_boule", SFTRecipeTypes.SEMICONDUCTOR_BLAST_RECIPES)
            .inputItems(block, Silicon, 14)
            .inputItems(dust, Phosphorus, 8)
            .inputItems(dustSmall, GalliumArsenide, 2)
            .inputFluids(Nitrogen.getFluid(8000))
            .outputItems(PHOSPHORUS_BOULE, 2)
            .blastFurnaceTemp(2484)
            .duration(8000)
            .EUt(VA[HV])
            .save(provider);

        SFTRecipeBuilder.of("semiconductor/naquadah_boule", SFTRecipeTypes.SEMICONDUCTOR_BLAST_RECIPES)
            .inputItems(block, Silicon, 28)
            .inputItems(ingot, Naquadah)
            .inputItems(dust, GalliumArsenide)
            .inputFluids(Argon.getFluid(8000))
            .outputItems(NAQUADAH_BOULE, 2)
            .blastFurnaceTemp(5400)
            .duration(10000)
            .EUt(VA[EV])
            .save(provider);

        SFTRecipeBuilder.of("semiconductor/neutronium_boule", SFTRecipeTypes.SEMICONDUCTOR_BLAST_RECIPES)
            .inputItems(block, Silicon, 56)
            .inputItems(ingot, Neutronium, 4)
            .inputItems(dust, GalliumArsenide, 2)
            .inputFluids(Xenon.getFluid(8000))
            .outputItems(NEUTRONIUM_BOULE, 2)
            .blastFurnaceTemp(6484)
            .duration(12000)
            .EUt(VA[IV])
            .save(provider);
    }

    private static void organicSubstrates(RecipeOutput provider) {
        CHEMICAL_RECIPES.recipeBuilder(ORGANIC_SEMICONDUCTOR_WAFER.getId())
            .inputItems(foil, POLYIMIDE, 4)
            .inputItems(foil, Gold, 2)
            .inputFluids(DOPED_SEMICONDUCTOR_INK, 500)
            .inputFluids(DIELECTRIC_INK, 250)
            .inputFluids(PHOTORESIST, 250)
            .outputItems(ORGANIC_SEMICONDUCTOR_WAFER)
            .cleanroom(CleanroomType.CLEANROOM)
            .EUt(VA[UV])
            .duration(600)
            .save(provider);

        ROLL_TO_ROLL_RECIPES.recipeBuilder(ORGANIC_SEMICONDUCTOR_WAFER.getId())
            .inputItems(foil, POLYIMIDE, 8)
            .inputItems(foil, Gold, 4)
            .inputFluids(DOPED_SEMICONDUCTOR_INK, 1000)
            .inputFluids(DIELECTRIC_INK, 500)
            .inputFluids(PHOTORESIST, 500)
            .inputFluids(CONDUCTIVE_INK, 250)
            .outputItems(ORGANIC_SEMICONDUCTOR_WAFER, 4)
            .EUt(VA[UHV])
            .duration(400)
            .save(provider);
    }

    static void photomask(
        RecipeOutput provider, ItemEntry<ComponentItem> wafer, ItemEntry<ComponentItem> mask, int tier
    ) {
        ASSEMBLER_RECIPES.recipeBuilder(mask.getId())
            .inputItems(wafer)
            .inputItems(plate, Glass, 2)
            .inputItems(plate, PHASE_SILICIDE, 2)
            .inputItems(foil, TANTALUM_HAFNIUM_CARBIDE, 4)
            .inputFluids(PHOTORESIST, 250)
            .outputItems(mask)
            .cleanroom(CleanroomType.CLEANROOM)
            .EUt(VA[tier])
            .duration(600)
            .save(provider);
    }

    private record ChipLine(
        ItemEntry<ComponentItem> substrate, ItemEntry<ComponentItem> wafer,
        ItemEntry<ComponentItem> chip, ItemEntry<ComponentItem> mask, int chipsPerWafer, int tier
    ) {

        void engrave(RecipeOutput provider, TagKey<Item> lens) {
            LASER_ENGRAVER_RECIPES.recipeBuilder(wafer.getId())
                .inputItems(substrate)
                .notConsumable(lens)
                .outputItems(wafer)
                .cleanroom(CleanroomType.CLEANROOM)
                .EUt(VA[tier])
                .duration(900)
                .save(new WaferRecipeOutput(provider));
            finish(provider, ELECTRONIC_GRADE_SOLVENT);
        }

        void deposit(RecipeOutput provider, MaterialRegistryEntry sol) {
            CHEMICAL_RECIPES.recipeBuilder(wafer.getId())
                .inputItems(substrate)
                .inputFluids(sol, FLUID_PER_WAFER)
                .outputItems(wafer)
                .cleanroom(CleanroomType.CLEANROOM)
                .EUt(VA[tier])
                .duration(1200)
                .save(new WaferRecipeOutput(provider));
            finish(provider, sol);
        }

        private void finish(RecipeOutput provider, MaterialRegistryEntry fluid) {
            CUTTER_RECIPES.recipeBuilder(chip.getId())
                .inputItems(wafer)
                .outputItems(chip, chipsPerWafer)
                .cleanroom(CleanroomType.CLEANROOM)
                .EUt(VA[tier])
                .duration(900)
                .save(new WaferRecipeOutput(provider));

            photomask(provider, wafer, mask, UV);

            WAFER_FABRICATION_RECIPES.recipeBuilder(chip.getId())
                .inputItems(substrate, WAFERS_PER_MASK_RUN)
                .notConsumable(mask.asStack())
                .inputFluids(PHOTORESIST, WAFERS_PER_MASK_RUN * WaferRecipeOutput.RESIST_PER_BATCH)
                .inputFluids(fluid, FLUID_PER_WAFER * WAFERS_PER_MASK_RUN)
                .outputItems(chip, WaferRecipeOutput.CHIP_YIELD.apply(WAFERS_PER_MASK_RUN * chipsPerWafer))
                .cleanroom(CleanroomType.CLEANROOM)
                .EUt(VA[UHV])
                .duration(600)
                .save(provider);
        }
    }
}
