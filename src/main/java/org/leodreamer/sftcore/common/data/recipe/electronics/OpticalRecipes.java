package org.leodreamer.sftcore.common.data.recipe.electronics;

import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static org.leodreamer.sftcore.api.optics.OpticalBand.*;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.PHOTORESIST;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.*;

/** Commissioning recipes. Optical input and output are sustained rates for the entire cycle. */
public final class OpticalRecipes {

    private OpticalRecipes() {}

    public static void init(RecipeOutput provider) {
        SFTRecipeBuilder.of("infrared", MASTER_OSCILLATOR_LASER_RECIPES)
            .inputFluids(DistilledWater.getFluid(1000))
            .outputLight(IR, OpticalFlux.SOURCE_FLUX)
            .EUt(VA[UHV]).duration(200).save(provider);

        SFTRecipeBuilder.of("logic_wafer", INTERFERENCE_WRITER_RECIPES)
            .minimumLight(VIS, 2)
            .inputItems(SILICON_WAFER).outputItems(INTEGRATED_LOGIC_CIRCUIT_WAFER)
            .EUt(VA[ZPM]).duration(200).save(provider);

        SFTRecipeBuilder.of("optical_interconnect", PROJECTION_STEPPER_RECIPES)
            .inputLight(VIS, 16)
            .inputItems(QUBIT_CENTRAL_PROCESSING_UNIT_WAFER)
            .notConsumable(OPTICAL_INTERCONNECT_PHOTOMASK.asStack())
            .inputFluids(PHOTORESIST.getFluid(250))
            .outputItems(OPTICAL_INTERCONNECT_WAFER)
            .EUt(VA[UV]).duration(200).save(provider);

        SFTRecipeBuilder.of("cpu_wafer", LASER_DIRECT_WRITER_RECIPES)
            .inputLight(NUV, 1)
            .inputItems(SILICON_WAFER).outputItems(CENTRAL_PROCESSING_UNIT_WAFER)
            .EUt(VA[ZPM]).duration(200).save(provider);

        SFTRecipeBuilder.of("annealed_copper", LASER_ANNEALING_FURNACE_RECIPES)
            .minimumLight(IR, 1)
            .inputItems(Items.COPPER_INGOT).outputItems(ingot, AnnealedCopper)
            .EUt(VA[ZPM]).duration(100).save(provider);

        SFTRecipeBuilder.of("photolysis", PHOTOCHEMICAL_REACTION_MODULE_RECIPES)
            .minimumLight(NUV, 1)
            .inputFluids(HydrogenPeroxide.getFluid(1000))
            .outputFluids(DistilledWater.getFluid(1000))
            .EUt(VA[ZPM]).duration(100).save(provider);

        SFTRecipeBuilder.of("silicon", LASER_ZONE_REFINER_RECIPES)
            .minimumLight(IR, 4)
            .inputItems(dust, Silicon).outputItems(ingot, Silicon)
            .duration(100).save(provider);
    }
}
