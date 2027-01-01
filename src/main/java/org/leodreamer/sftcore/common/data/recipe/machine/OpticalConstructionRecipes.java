package org.leodreamer.sftcore.common.data.recipe.machine;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.ItemProviderEntry;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTBlocks.CASING_LAMINATED_GLASS;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.SFTItems.PIEZOELECTRIC_FILM;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.*;

public final class OpticalConstructionRecipes {

    private OpticalConstructionRecipes() {}

    public static void init(RecipeOutput provider) {
        frames(provider);
        optics(provider);
        instruments(provider);
        interfaces(provider);
        controllers(provider);
    }

    private static GTRecipeBuilder assemble(ItemProviderEntry<?, ?> output, int count) {
        return ASSEMBLER_RECIPES.recipeBuilder(output.getId()).outputItems(output, count)
            .duration(200).EUt(VA[ZPM]);
    }

    private static void frames(RecipeOutput provider) {
        assemble(OPTICAL_ISOLATION_CASING, 8)
            .inputItems(frameGt, TungstenSteel, 2).inputItems(plate, TungstenCarbide, 4)
            .inputItems(plate, SiliconeRubber, 8).inputFluids(SolderingAlloy, 2 * L).save(provider);
        assemble(CLEANROOM_LITHOGRAPHY_CASING, 8)
            .inputItems(OPTICAL_ISOLATION_CASING, 8).inputItems(foil, Platinum, 16)
            .inputFluids(Polytetrafluoroethylene, 4 * L).save(provider);
        assemble(LASER_CAVITY_CASING, 8)
            .inputItems(OPTICAL_ISOLATION_CASING, 8).inputItems(plate, Iridium, 4)
            .inputItems(foil, Copper, 16).save(provider);
        assemble(OPTICAL_QUARTZ_GLASS, 16)
            .inputItems(CASING_LAMINATED_GLASS, 8).inputItems(Items.QUARTZ, 16)
            .inputFluids(Glass, 8 * L).save(provider);
        assemble(OPTICAL_FRAME, 8)
            .inputItems(frameGt, StainlessSteel, 2).inputItems(rod, TungstenSteel, 8)
            .inputItems(bolt, TungstenSteel, 16).save(provider);
        assemble(OPTICAL_RAIL_BASE, 8)
            .inputItems(OPTICAL_FRAME, 4).inputItems(plate, TungstenSteel, 8)
            .inputItems(ELECTRIC_MOTOR_LuV).save(provider);
        assemble(OPTICAL_BREADBOARD, 8)
            .inputItems(OPTICAL_ISOLATION_CASING, 4).inputItems(plate, StainlessSteel, 8)
            .inputItems(bolt, TungstenSteel, 16).save(provider);
        assemble(ANNEALING_HEARTH_BLOCK, 4)
            .inputItems(LASER_CAVITY_CASING, 4).inputItems(plate, TungstenCarbide, 8)
            .inputItems(foil, TungstenSteel, 16).save(provider);
    }

    private static void optics(RecipeOutput provider) {
        assemble(OPTICAL_FIBER_PIPE, 16)
            .inputItems(OPTICAL_QUARTZ_GLASS, 4).inputItems(GLASS_TUBE, 16)
            .inputItems(foil, Platinum, 8).inputFluids(Polytetrafluoroethylene, 2 * L).save(provider);
        assemble(HIGH_REFLECTIVITY_MIRROR, 4)
            .inputItems(OPTICAL_QUARTZ_GLASS, 4).inputItems(foil, Platinum, 8)
            .inputItems(foil, Gold, 8).save(provider);
        assemble(DICHROIC_SPLITTER_MIRROR, 2)
            .inputItems(HIGH_REFLECTIVITY_MIRROR, 2).inputItems(OPTICAL_QUARTZ_GLASS, 2)
            .inputItems(foil, Europium, 4).save(provider);
        assemble(COLLIMATING_LENS_BLOCK, 4)
            .inputItems(OPTICAL_QUARTZ_GLASS, 8).inputItems(OPTICAL_FRAME, 4)
            .inputItems(gemExquisite, Diamond).save(provider);
        assemble(NONLINEAR_CRYSTAL_BLOCK, 9)
            .inputItems(OPTICAL_QUARTZ_GLASS, 9).inputItems(gemExquisite, Sapphire, 3)
            .inputItems(FIELD_GENERATOR_ZPM).save(provider);
        TUNED_CRYSTALS.forEach(
            (band, crystal) -> assemble(crystal, 3)
                .inputItems(NONLINEAR_CRYSTAL_BLOCK, 3).circuitMeta(band.ordinal() + 1).save(provider)
        );
        assemble(LASER_GAIN_ROD, 4)
            .inputItems(OPTICAL_FIBER_PIPE, 4).inputItems(gemExquisite, Ruby, 4)
            .inputItems(EMITTER_ZPM).save(provider);
        assemble(LASER_PUMP_RING, 8)
            .inputItems(LASER_CAVITY_CASING, 8).inputItems(EMITTER_UV, 2)
            .inputItems(wireFine, Platinum, 32).inputFluids(SolderingAlloy, 4 * L).EUt(VA[UV]).save(provider);
        assemble(INFRARED_FOCUS_RING, 8)
            .inputItems(LASER_PUMP_RING, 8).inputItems(COLLIMATING_LENS_BLOCK, 4)
            .inputItems(HIGH_REFLECTIVITY_MIRROR, 4).EUt(VA[UV]).save(provider);
        assemble(BEAM_HOMOGENIZER, 8)
            .inputItems(OPTICAL_QUARTZ_GLASS, 8).inputItems(COLLIMATING_LENS_BLOCK, 2)
            .inputItems(foil, Platinum, 4).save(provider);
    }

    private static void instruments(RecipeOutput provider) {
        assemble(OPTICAL_MONITOR, 4)
            .inputItems(COVER_SCREEN, 4).inputItems(SENSOR_ZPM)
            .inputItems(OPTICAL_FIBER_PIPE, 4).inputItems(CustomTags.ZPM_CIRCUITS, 2).save(provider);
        assemble(KINEMATIC_MIRROR_MOUNT, 4)
            .inputItems(OPTICAL_FRAME, 4).inputItems(OPTICAL_RAIL_BASE, 2)
            .inputItems(ELECTRIC_PISTON_ZPM).save(provider);
        assemble(IRIS_DIAPHRAGM, 2)
            .inputItems(OPTICAL_FRAME, 2).inputItems(foil, TungstenSteel, 16)
            .inputItems(ELECTRIC_MOTOR_ZPM).save(provider);
        assemble(OBJECTIVE_BARREL, 2)
            .inputItems(COLLIMATING_LENS_BLOCK, 6).inputItems(IRIS_DIAPHRAGM, 2)
            .inputItems(OPTICAL_RAIL_BASE, 2).save(provider);
        assemble(MOTORIZED_FILTER_WHEEL, 2)
            .inputItems(DICHROIC_SPLITTER_MIRROR, 4).inputItems(OPTICAL_FRAME, 2)
            .inputItems(ELECTRIC_MOTOR_ZPM).save(provider);
        assemble(PIEZO_FLEXURE_STAGE, 4)
            .inputItems(OPTICAL_RAIL_BASE, 4).inputItems(PIEZOELECTRIC_FILM, 8)
            .inputItems(ELECTRIC_PISTON_UV).EUt(VA[UV]).save(provider);
        assemble(WAFER_STAGE, 9)
            .inputItems(OPTICAL_BREADBOARD, 9).inputItems(PIEZO_FLEXURE_STAGE, 2)
            .inputItems(ROBOT_ARM_UV).inputItems(SENSOR_UV).EUt(VA[UV]).save(provider);
        assemble(CRYSTAL_OVEN_MOUNT, 4)
            .inputItems(OPTICAL_FRAME, 4).inputItems(ANNEALING_HEARTH_BLOCK, 2)
            .inputItems(SENSOR_ZPM).save(provider);
        assemble(COOLED_BEAM_DUMP, 2)
            .inputItems(LASER_CAVITY_CASING, 2).inputItems(plate, Copper, 8)
            .inputItems(ELECTRIC_PUMP_ZPM).save(provider);
    }

    private static void interfaces(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(INPUT_PORT.getId())
            .inputItems(OPTICAL_ISOLATION_CASING).inputItems(OPTICAL_FIBER_PIPE, 2)
            .inputItems(SENSOR_UV).inputItems(IRIS_DIAPHRAGM)
            .outputItems(INPUT_PORT).duration(200).EUt(VA[UV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(OUTPUT_PORT.getId())
            .inputItems(OPTICAL_ISOLATION_CASING).inputItems(OPTICAL_FIBER_PIPE, 2)
            .inputItems(EMITTER_UV).inputItems(IRIS_DIAPHRAGM)
            .outputItems(OUTPUT_PORT).duration(200).EUt(VA[UV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(MASK_HATCH.getId())
            .inputItems(CLEANROOM_LITHOGRAPHY_CASING).inputItems(ROBOT_ARM_UV)
            .inputItems(PIEZO_FLEXURE_STAGE).inputItems(OPTICAL_QUARTZ_GLASS)
            .outputItems(MASK_HATCH).duration(200).EUt(VA[UV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(TRANSFER_HATCH.getId())
            .inputItems(CLEANROOM_LITHOGRAPHY_CASING, 2).inputItems(CONVEYOR_MODULE_UV, 2)
            .inputItems(OPTICAL_RAIL_BASE, 2).inputItems(SENSOR_UV)
            .outputItems(TRANSFER_HATCH, 2).duration(200).EUt(VA[UV]).save(provider);
    }

    private static void controllers(RecipeOutput provider) {
        controller(TURNING_MIRROR, OPTICAL_ISOLATION_CASING, HIGH_REFLECTIVITY_MIRROR).save(provider);
        controller(ACTIVE_BEAM_SPLITTER, OPTICAL_ISOLATION_CASING, DICHROIC_SPLITTER_MIRROR).save(provider);
        controller(COLLIMATING_STATION, OPTICAL_ISOLATION_CASING, COLLIMATING_LENS_BLOCK).save(provider);
        controller(MASTER_OSCILLATOR_LASER, LASER_CAVITY_CASING, LASER_GAIN_ROD).save(provider);
        controller(FREQUENCY_CONVERSION_TOWER, LASER_CAVITY_CASING, NONLINEAR_CRYSTAL_BLOCK).save(provider);
        controller(INTERFERENCE_WRITER, CLEANROOM_LITHOGRAPHY_CASING, KINEMATIC_MIRROR_MOUNT).save(provider);
        controller(PROJECTION_STEPPER, CLEANROOM_LITHOGRAPHY_CASING, OBJECTIVE_BARREL).save(provider);
        controller(LASER_DIRECT_WRITER, CLEANROOM_LITHOGRAPHY_CASING, PIEZO_FLEXURE_STAGE).save(provider);
        controller(LASER_ANNEALING_FURNACE, LASER_CAVITY_CASING, ANNEALING_HEARTH_BLOCK).save(provider);
        controller(PHOTOCHEMICAL_FLOW_CELL, CLEANROOM_LITHOGRAPHY_CASING, BEAM_HOMOGENIZER).save(provider);
        controller(LASER_ZONE_REFINER, OPTICAL_ISOLATION_CASING, INFRARED_FOCUS_RING).save(provider);
    }

    private static GTRecipeBuilder controller(
        MachineEntry<MultiblockMachineDefinition> machine,
        BlockEntry<Block> casing, BlockEntry<Block> component
    ) {
        return ASSEMBLER_RECIPES.recipeBuilder(machine.getId())
            .inputItems(casing, 4).inputItems(component, 2).inputItems(OPTICAL_MONITOR)
            .inputItems(CustomTags.UHV_CIRCUITS, 2).inputItems(FIELD_GENERATOR_UV)
            .inputFluids(SolderingAlloy, 8 * L).outputItems(machine).duration(600).EUt(VA[UV]);
    }
}
