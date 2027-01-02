package org.leodreamer.sftcore.common.data.recipe.machine;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTBlocks.CASING_LAMINATED_GLASS;
import static com.gregtechceu.gtceu.common.data.GTBlocks.OPTICAL_PIPES;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMachines.HULL;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.*;

public final class OpticalConstructionRecipes {

    private OpticalConstructionRecipes() {}

    public static void init(RecipeOutput provider) {
        frames(provider);
        optics(provider);
        instruments(provider);
        photonicAlternatives(provider);
        interfaces(provider);
        beamControllers(provider);
        processingControllers(provider);
    }

    private static void frames(RecipeOutput provider) {
        WELDER_RECIPES.recipeBuilder(OPTICAL_ISOLATION_CASING.getId())
            .inputItems(frameGt, TungstenSteel)
            .inputItems(plateDouble, TungstenCarbide, 2)
            .inputItems(plate, SiliconeRubber, 4)
            .inputItems(ARAMID_FIBER, 8)
            .inputFluids(SolderingAlloy, 2 * L)
            .outputItems(OPTICAL_ISOLATION_CASING)
            .duration(240).EUt(VA[LuV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(CLEANROOM_LITHOGRAPHY_CASING.getId())
            .inputItems(OPTICAL_ISOLATION_CASING)
            .inputItems(plateDouble, Iridium, 2)
            .inputItems(plate, PEEK, 2)
            .inputItems(foil, Platinum, 8)
            .inputItems(foil, POLYIMIDE, 8)
            .inputItems(ring, SiliconeRubber, 4)
            .inputFluids(Polytetrafluoroethylene, 3 * L)
            .outputItems(CLEANROOM_LITHOGRAPHY_CASING)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(300).EUt(VA[ZPM]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(LASER_CAVITY_CASING.getId())
            .inputItems(OPTICAL_ISOLATION_CASING)
            .inputItems(plateDouble, Iridium)
            .inputItems(plateDouble, Osmiridium, 2)
            .inputItems(foil, Osmium, 16)
            .inputItems(foil, Copper, 8)
            .inputItems(OPTICAL_PIPES[0])
            .inputFluids(SILVER_ZIRCONIUM_COPPER, 2 * L)
            .outputItems(LASER_CAVITY_CASING)
            .duration(330).EUt(VA[ZPM]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(OPTICAL_QUARTZ_GLASS.getId())
            .inputItems(CASING_LAMINATED_GLASS)
            .inputItems(Items.QUARTZ, 4)
            .inputItems(plate, Glass, 2)
            .inputItems(wireFine, BorosilicateGlass, 8)
            .inputItems(dust, ZIRCONIA, 2)
            .inputItems(dust, OPTICAL_CERIA)
            .inputFluids(GERMANOSILICATE_SOL, 250)
            .outputItems(OPTICAL_QUARTZ_GLASS)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(270).EUt(VA[LuV]).save(provider);

        WELDER_RECIPES.recipeBuilder(OPTICAL_FRAME.getId())
            .inputItems(frameGt, StainlessSteel)
            .inputItems(rodLong, TungstenSteel, 4)
            .inputItems(plateDouble, Tritanium)
            .inputItems(bolt, TungstenSteel, 8)
            .inputFluids(Osmiridium, L)
            .outputItems(OPTICAL_FRAME)
            .duration(270).EUt(VA[LuV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(OPTICAL_RAIL_BASE.getId())
            .inputItems(OPTICAL_FRAME)
            .inputItems(plateDouble, TungstenSteel, 2)
            .inputItems(rodLong, HSSS, 2)
            .inputItems(gearSmall, Osmiridium, 2)
            .inputItems(screw, TungstenCarbide, 8)
            .inputItems(ELECTRIC_MOTOR_LuV)
            .inputFluids(PFPE, 250)
            .outputItems(OPTICAL_RAIL_BASE)
            .duration(360).EUt(VA[LuV]).save(provider);

        FORMING_PRESS_RECIPES.recipeBuilder(OPTICAL_BREADBOARD.getId())
            .inputItems(OPTICAL_ISOLATION_CASING)
            .inputItems(plateDouble, StainlessSteel, 2)
            .inputItems(plate, PEEK, 2)
            .inputItems(springSmall, NiobiumTitanium, 4)
            .inputItems(bolt, TungstenSteel, 8)
            .outputItems(OPTICAL_BREADBOARD)
            .duration(240).EUt(VA[IV]).save(provider);

        WELDER_RECIPES.recipeBuilder(ANNEALING_HEARTH_BLOCK.getId())
            .inputItems(LASER_CAVITY_CASING)
            .inputItems(plateDouble, TungstenCarbide, 2)
            .inputItems(foil, TungstenSteel, 8)
            .inputItems(foil, TUNGSTEN_RHENIUM, 8)
            .inputFluids(EVERBURN_ALLOY, 2 * L)
            .outputItems(ANNEALING_HEARTH_BLOCK)
            .duration(390).EUt(VA[UV]).save(provider);
    }

    private static void optics(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(OPTICAL_FIBER_PIPE.getId())
            .inputItems(OPTICAL_QUARTZ_GLASS)
            .inputItems(OPTICAL_PIPES[0], 3)
            .inputItems(GLASS_TUBE, 6)
            .inputItems(foil, Platinum, 6)
            .inputItems(ARAMID_FIBER, 12)
            .inputFluids(Polytetrafluoroethylene, 3 * L)
            .outputItems(OPTICAL_FIBER_PIPE, 3)
            .duration(300).EUt(VA[LuV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(HIGH_REFLECTIVITY_MIRROR.getId())
            .inputItems(OPTICAL_QUARTZ_GLASS)
            .inputItems(foil, Silver, 8)
            .inputItems(foil, Platinum, 4)
            .inputItems(foil, Gold, 4)
            .inputFluids(CERIA_SLURRY, 250)
            .outputItems(HIGH_REFLECTIVITY_MIRROR)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(360).EUt(VA[ZPM]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(DICHROIC_SPLITTER_MIRROR.getId())
            .inputItems(HIGH_REFLECTIVITY_MIRROR, 2)
            .inputItems(OPTICAL_QUARTZ_GLASS)
            .inputItems(foil, Europium, 8)
            .inputItems(foil, PHASE_SILICIDE, 8)
            .inputItems(ring, Osmiridium, 2)
            .inputFluids(INDEX_MATCHING_GEL, 500)
            .outputItems(DICHROIC_SPLITTER_MIRROR)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(540).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(COLLIMATING_LENS_BLOCK.getId())
            .inputItems(OPTICAL_QUARTZ_GLASS, 2)
            .inputItems(OPTICAL_FRAME)
            .inputItems(gemExquisite, Diamond)
            .inputItems(lens, Sapphire, 2)
            .inputItems(ring, Osmiridium, 4)
            .inputFluids(CERIA_SLURRY, 500)
            .outputItems(COLLIMATING_LENS_BLOCK)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(420).EUt(VA[ZPM]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(LASER_GAIN_ROD.getId())
            .inputItems(OPTICAL_FIBER_PIPE, 2)
            .inputItems(gemExquisite, Ruby, 2)
            .inputItems(rodLong, HSSS, 2)
            .inputItems(wireFine, STARWEAVE, 8)
            .inputItems(EMITTER_ZPM)
            .inputFluids(Indium, L)
            .outputItems(LASER_GAIN_ROD)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(480).EUt(VA[UV]).save(provider);

        // A laser has four eight-segment rings. Each half-ring shares a single UHV driver.
        ASSEMBLER_RECIPES.recipeBuilder(LASER_PUMP_RING.getId())
            .inputItems(LASER_CAVITY_CASING, 4)
            .inputItems(EMITTER_UHV)
            .inputItems(EMITTER_UV, 4)
            .inputItems(VOLTAGE_COIL_UHV, 4)
            .inputItems(PRINTED_SMD_DIODE, 32)
            .inputItems(plate, ZIRCONIA, 16)
            .inputItems(wireFine, Platinum, 64)
            .inputFluids(DIAMOND_THERMAL_PASTE, 1000)
            .outputItems(LASER_PUMP_RING, 4)
            .duration(960).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(INFRARED_FOCUS_RING.getId())
            .inputItems(LASER_PUMP_RING)
            .inputItems(COLLIMATING_LENS_BLOCK)
            .inputItems(HIGH_REFLECTIVITY_MIRROR)
            .inputItems(plate, ZINC_SELENIDE, 4)
            .inputItems(ring, Tritanium, 4)
            .inputItems(foil, TUNGSTEN_RHENIUM, 8)
            .inputFluids(Indium, 2 * L)
            .outputItems(INFRARED_FOCUS_RING)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(480).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(BEAM_HOMOGENIZER.getId())
            .inputItems(OPTICAL_QUARTZ_GLASS, 2)
            .inputItems(COLLIMATING_LENS_BLOCK)
            .inputItems(lens, Diamond, 4)
            .inputItems(foil, Platinum, 8)
            .inputItems(wireFine, BorosilicateGlass, 16)
            .inputFluids(INDEX_MATCHING_GEL, 500)
            .outputItems(BEAM_HOMOGENIZER, 2)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(450).EUt(VA[UV]).save(provider);
    }

    private static void instruments(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(OPTICAL_MONITOR.getId())
            .inputItems(COVER_SCREEN)
            .inputItems(SENSOR_ZPM)
            .inputItems(OPTICAL_FIBER_PIPE)
            .inputItems(CustomTags.ZPM_CIRCUITS, 2)
            .inputItems(PRINTED_SMD_RESISTOR, 4)
            .inputItems(wireFine, SILVER_ZIRCONIUM_COPPER, 8)
            .inputFluids(ANISOTROPIC_CONDUCTIVE_ADHESIVE, 125)
            .outputItems(OPTICAL_MONITOR)
            .duration(330).EUt(VA[ZPM]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(KINEMATIC_MIRROR_MOUNT.getId())
            .inputItems(OPTICAL_FRAME)
            .inputItems(OPTICAL_RAIL_BASE)
            .inputItems(ELECTRIC_PISTON_ZPM)
            .inputItems(gearSmall, RhodiumPlatedPalladium, 2)
            .inputItems(springSmall, STARWEAVE, 4)
            .inputItems(screw, Osmiridium, 8)
            .inputFluids(PFPE, 250)
            .outputItems(KINEMATIC_MIRROR_MOUNT)
            .duration(390).EUt(VA[ZPM]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(IRIS_DIAPHRAGM.getId())
            .inputItems(OPTICAL_FRAME)
            .inputItems(ring, HSSS, 2)
            .inputItems(foil, TungstenSteel, 16)
            .inputItems(foil, TANTALUM_HAFNIUM_CARBIDE, 8)
            .inputItems(gearSmall, HSSS, 4)
            .inputItems(ELECTRIC_MOTOR_ZPM)
            .inputFluids(PFPE, 125)
            .outputItems(IRIS_DIAPHRAGM)
            .duration(300).EUt(VA[ZPM]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(OBJECTIVE_BARREL.getId())
            .inputItems(COLLIMATING_LENS_BLOCK, 3)
            .inputItems(IRIS_DIAPHRAGM)
            .inputItems(OPTICAL_RAIL_BASE)
            .inputItems(plateDouble, Iridium, 2)
            .inputItems(screw, Tritanium, 8)
            .inputItems(PIEZOELECTRIC_FILM, 8)
            .inputFluids(FLUORORUBBER, 2 * L)
            .outputItems(OBJECTIVE_BARREL)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(480).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(MOTORIZED_FILTER_WHEEL.getId())
            .inputItems(DICHROIC_SPLITTER_MIRROR, 2)
            .inputItems(OPTICAL_FRAME)
            .inputItems(ELECTRIC_MOTOR_ZPM)
            .inputItems(rotor, HSSS)
            .inputItems(gearSmall, Osmiridium, 4)
            .inputItems(SENSOR_ZPM)
            .inputFluids(PFPE, 500)
            .outputItems(MOTORIZED_FILTER_WHEEL)
            .duration(480).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(PIEZO_FLEXURE_STAGE.getId())
            .inputItems(OPTICAL_RAIL_BASE)
            .inputItems(PIEZOELECTRIC_FILM, 8)
            .inputItems(ELECTRIC_PISTON_UV)
            .inputItems(springSmall, SILVER_ZIRCONIUM_COPPER, 8)
            .inputItems(rodLong, Tritanium, 2)
            .inputItems(foil, POLYIMIDE, 8)
            .inputFluids(PFPE, 250)
            .outputItems(PIEZO_FLEXURE_STAGE)
            .duration(420).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(WAFER_DICING_HEAD.getId())
            .inputItems(PIEZO_FLEXURE_STAGE)
            .inputItems(ELECTRIC_MOTOR_UV, 2)
            .inputItems(toolHeadBuzzSaw, Duranium)
            .inputItems(plate, TungstenCarbide, 4)
            .inputItems(dust, Diamond, 4)
            .inputItems(gearSmall, HSSS, 4)
            .inputItems(SENSOR_ZPM)
            .inputFluids(NANOSILVER_PASTE, 250)
            .outputItems(WAFER_DICING_HEAD)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(440).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(WAFER_STAGE.getId())
            .inputItems(OPTICAL_BREADBOARD, 3)
            .inputItems(PIEZO_FLEXURE_STAGE, 2)
            .inputItems(ROBOT_ARM_UV)
            .inputItems(SENSOR_UV)
            .inputItems(plateDouble, Tritanium, 3)
            .inputItems(PIEZOELECTRIC_FILM, 12)
            .inputItems(CustomTags.UV_CIRCUITS, 3)
            .inputItems(wireFine, STARWEAVE, 24)
            .inputFluids(PFPE, 750)
            .outputItems(WAFER_STAGE, 3)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(780).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(CRYSTAL_OVEN_MOUNT.getId())
            .inputItems(OPTICAL_FRAME)
            .inputItems(ANNEALING_HEARTH_BLOCK)
            .inputItems(SENSOR_ZPM)
            .inputItems(plate, ZIRCONIA, 6)
            .inputItems(wireGtDouble, TUNGSTEN_RHENIUM, 4)
            .inputItems(foil, EVERBURN_ALLOY, 8)
            .inputFluids(SolderingAlloy, 2 * L)
            .outputItems(CRYSTAL_OVEN_MOUNT)
            .duration(420).EUt(VA[ZPM]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(COOLED_BEAM_DUMP.getId())
            .inputItems(LASER_CAVITY_CASING)
            .inputItems(plateDouble, Copper, 4)
            .inputItems(plate, BISMUTH_TELLURIDE, 4)
            .inputItems(pipeTinyFluid, Copper, 8)
            .inputItems(ELECTRIC_PUMP_ZPM)
            .inputItems(VOLTAGE_COIL_UHV)
            .inputItems(foil, TANTALUM_HAFNIUM_CARBIDE, 8)
            .inputFluids(DIAMOND_THERMAL_PASTE, 500)
            .outputItems(COOLED_BEAM_DUMP)
            .duration(480).EUt(VA[UHV]).save(provider);
    }

    private static void photonicAlternatives(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(COLLIMATING_LENS_BLOCK.getId().withSuffix("_from_grating"))
            .inputItems(GRATING_COUPLER)
            .inputItems(OPTICAL_FRAME, 2)
            .inputItems(OPTICAL_QUARTZ_GLASS, 2)
            .inputItems(ring, Osmiridium, 4)
            .inputFluids(CERIA_SLURRY, 250)
            .outputItems(COLLIMATING_LENS_BLOCK, 2)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(390).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(LASER_GAIN_ROD.getId().withSuffix("_from_gain_chip"))
            .inputItems(GAIN_CHIP)
            .inputItems(OPTICAL_FIBER_PIPE, 4)
            .inputItems(rodLong, HSSS, 4)
            .inputItems(wireFine, STARWEAVE, 8)
            .inputItems(EMITTER_ZPM)
            .inputFluids(Indium, L)
            .outputItems(LASER_GAIN_ROD, 2)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(450).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(OPTICAL_MONITOR.getId().withSuffix("_from_detector_film"))
            .inputItems(DETECTOR_FILM)
            .inputItems(COVER_SCREEN, 2)
            .inputItems(OPTICAL_FIBER_PIPE, 2)
            .inputItems(CustomTags.ZPM_CIRCUITS, 2)
            .inputItems(PRINTED_SMD_RESISTOR, 4)
            .inputItems(wireFine, SILVER_ZIRCONIUM_COPPER, 8)
            .inputFluids(ANISOTROPIC_CONDUCTIVE_ADHESIVE, 125)
            .outputItems(OPTICAL_MONITOR, 2)
            .duration(300).EUt(VA[UV]).save(provider);
    }

    private static void interfaces(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(INPUT_PORT.getId())
            .inputItems(HULL[UEV]).inputItems(OPTICAL_FIBER_PIPE, 2)
            .inputItems(SENSOR_UHV).inputItems(IRIS_DIAPHRAGM)
            .outputItems(INPUT_PORT).duration(200).EUt(VA[UHV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(OUTPUT_PORT.getId())
            .inputItems(HULL[UEV]).inputItems(OPTICAL_FIBER_PIPE, 2)
            .inputItems(EMITTER_UHV).inputItems(IRIS_DIAPHRAGM)
            .outputItems(OUTPUT_PORT).duration(200).EUt(VA[UHV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(MASK_HATCH.getId())
            .inputItems(CLEANROOM_LITHOGRAPHY_CASING).inputItems(ROBOT_ARM_UHV)
            .inputItems(PIEZO_FLEXURE_STAGE).inputItems(OPTICAL_QUARTZ_GLASS)
            .outputItems(MASK_HATCH).duration(200).EUt(VA[UHV]).save(provider);
    }

    private static void beamControllers(RecipeOutput provider) {
        // Long beam paths can repeat these passive stages without additional UEV circuits.
        passiveController(provider, TURNING_MIRROR, CLEANROOM_LITHOGRAPHY_CASING, HIGH_REFLECTIVITY_MIRROR);
        passiveController(provider, COLLIMATING_STATION, OPTICAL_ISOLATION_CASING, COLLIMATING_LENS_BLOCK);

        ASSEMBLER_RECIPES.recipeBuilder(ACTIVE_BEAM_SPLITTER.getId())
            .inputItems(CLEANROOM_LITHOGRAPHY_CASING, 2)
            .inputItems(DICHROIC_SPLITTER_MIRROR, 2)
            .inputItems(OPTICAL_MONITOR)
            .inputItems(SENSOR_UEV)
            .inputItems(CustomTags.UHV_CIRCUITS, 2)
            .inputFluids(SolderingAlloy, 4 * L)
            .outputItems(ACTIVE_BEAM_SPLITTER)
            .duration(360).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(MASTER_OSCILLATOR_LASER.getId())
            .inputItems(LASER_CAVITY_CASING, 2)
            .inputItems(LASER_GAIN_ROD, 2)
            .inputItems(OPTICAL_MONITOR)
            .inputItems(EMITTER_UEV)
            .inputItems(CustomTags.UHV_CIRCUITS, 2)
            .inputFluids(SolderingAlloy, 4 * L)
            .outputItems(MASTER_OSCILLATOR_LASER)
            .duration(360).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(FREQUENCY_CONVERSION_TOWER.getId())
            .inputItems(CLEANROOM_LITHOGRAPHY_CASING, 3)
            .inputItems(NONLINEAR_CRYSTAL_BLOCK, 3)
            .inputItems(CRYSTAL_OVEN_MOUNT)
            .inputItems(OPTICAL_MONITOR)
            .inputItems(SENSOR_UEV)
            .inputItems(ELECTRIC_PISTON_UEV)
            .inputItems(CustomTags.UEV_CIRCUITS)
            .inputFluids(SolderingAlloy, 8 * L)
            .outputItems(FREQUENCY_CONVERSION_TOWER)
            .duration(600).EUt(VA[UHV]).save(provider);
    }

    private static void passiveController(
        RecipeOutput provider, MachineEntry<MultiblockMachineDefinition> machine, ItemLike casing, ItemLike optics
    ) {
        ASSEMBLER_RECIPES.recipeBuilder(machine.getId())
            .inputItems(casing).inputItems(optics).inputItems(OPTICAL_MONITOR)
            .inputItems(ELECTRIC_MOTOR_UEV)
            .inputItems(CustomTags.UHV_CIRCUITS)
            .inputFluids(SolderingAlloy, 2 * L)
            .outputItems(machine)
            .duration(180).EUt(VA[UHV]).save(provider);
    }

    private static void processingControllers(RecipeOutput provider) {
        processor(INTERFERENCE_WRITER, CLEANROOM_LITHOGRAPHY_CASING, KINEMATIC_MIRROR_MOUNT)
            .inputItems(SENSOR_UEV, 2)
            .inputItems(ELECTRIC_PISTON_UEV)
            .save(provider);

        processor(PROJECTION_STEPPER, CLEANROOM_LITHOGRAPHY_CASING, OBJECTIVE_BARREL)
            .inputItems(ROBOT_ARM_UEV)
            .inputItems(SENSOR_UEV)
            .save(provider);

        processor(LASER_DIRECT_WRITER, OPTICAL_ISOLATION_CASING, PIEZO_FLEXURE_STAGE)
            .inputItems(EMITTER_UEV)
            .inputItems(ELECTRIC_PISTON_UEV, 2)
            .save(provider);

        processor(LASER_ANNEALING_FURNACE, LASER_CAVITY_CASING, ANNEALING_HEARTH_BLOCK)
            .inputItems(CONVEYOR_MODULE_UEV)
            .inputItems(SENSOR_UEV)
            .save(provider);

        processor(PHOTOCHEMICAL_REACTION_MODULE, CLEANROOM_LITHOGRAPHY_CASING, BEAM_HOMOGENIZER)
            .inputItems(ELECTRIC_PUMP_UEV, 2)
            .inputItems(SENSOR_UEV)
            .save(provider);

        processor(LASER_ZONE_REFINER, OPTICAL_ISOLATION_CASING, INFRARED_FOCUS_RING)
            .inputItems(ELECTRIC_PISTON_UEV, 2)
            .inputItems(SENSOR_UEV)
            .save(provider);
    }

    private static GTRecipeBuilder processor(
        MachineEntry<MultiblockMachineDefinition> machine, ItemLike casing, ItemLike optics
    ) {
        return ASSEMBLER_RECIPES.recipeBuilder(machine.getId())
            .inputItems(casing, 4).inputItems(optics, 2).inputItems(OPTICAL_MONITOR, 2)
            .inputItems(CustomTags.UEV_CIRCUITS, 2)
            .inputFluids(SolderingAlloy, 16 * L)
            .outputItems(machine)
            .duration(900).EUt(VA[UHV]);
    }
}
