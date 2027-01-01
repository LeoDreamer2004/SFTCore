package org.leodreamer.sftcore.common.data.machine.misc;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.pattern.MultiblockFileReader;
import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.api.registry.SFTMultiblockMachineBuilder;
import org.leodreamer.sftcore.client.model.OpticalMachineModels;
import org.leodreamer.sftcore.client.renderer.OpticalMachineRenderer;
import org.leodreamer.sftcore.common.block.OpticalComponentBlock.Profile;
import org.leodreamer.sftcore.common.block.TunedCrystalBlock;
import org.leodreamer.sftcore.common.machine.CreativeLightSourceMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.ActiveBeamSplitterMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.FrequencyConversionTowerMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.InterferenceWriterMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.LaserDirectWriterMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.LaserZoneRefinerMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.OpticalRecipeModifiers;
import org.leodreamer.sftcore.common.machine.multiblock.optical.OpticalRouterMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.OpticalWorkableMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.OpticalWorkableMachine.Role;
import org.leodreamer.sftcore.common.machine.multiblock.optical.ProjectionStepperMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.InlineWaferTransferHatchMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalMaskHatchMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalMonitorMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine.Mode;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MachineInstanceFactory;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAppearanceProvider;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.pattern.MultiblockPatternBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.GTBlocks;

import net.minecraft.world.level.block.Block;

import com.tterrag.registrate.util.entry.BlockEntry;

import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.*;
import static com.gregtechceu.gtceu.api.multiblock.Predicates.*;
import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.OC_NON_PERFECT;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.DUMMY_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.FURNACE_RECIPES;
import static org.leodreamer.sftcore.api.machine.pattern.RelativeBlockInfo.orientedBlock;
import static org.leodreamer.sftcore.api.registry.SFTRegistrate.REGISTRATE;
import static org.leodreamer.sftcore.common.block.OpticalComponentBlock.component;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.*;
import static org.leodreamer.sftcore.common.machine.multiblock.SFTPartAbility.*;
import static org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine.PORT_MODE;

@DataGenScanned
@SuppressWarnings("unused")
public final class SFTOpticalMachines {

    @RegisterLanguage("Front face only, right-click with a screwdriver to toggle shutter")
    private static final String SHUTTER = "sftcore.optics.port.hint";
    @RegisterLanguage("Set the frequency and flux of the front output. Set flux to 0 to switch off")
    private static final String LIGHT_SOURCE = "sftcore.optics.source.hint";
    @RegisterLanguage("Reusable photomasks with automated exchange")
    private static final String MASK = "sftcore.optics.mask.hint";
    @RegisterLanguage("Align two transfer hatches face to face")
    private static final String TRANSFER = "sftcore.optics.transfer.hint";
    @RegisterLanguage("Turns light 90°. Mirror the layout to reverse the turn or rotate the frame for vertical runs")
    private static final String TURN = "sftcore.optics.mirror.hint";
    @RegisterLanguage(
        "Fit at least one input and one output on any of the four sides. Fill unused ports with Optical Isolation Casings"
    )
    private static final String SPLIT = "sftcore.optics.splitter.hint";
    @RegisterLanguage("Same-band inputs are shared equally by default. Adjust output weights in the controller")
    private static final String MODE = "sftcore.optics.splitter.mode";
    @RegisterLanguage("64Φ IR or equivalent draws 1A EV across all outputs")
    private static final String SPLIT_POWER = "sftcore.optics.splitter.power";
    @RegisterLanguage("Restores full range for the current band")
    private static final String COLLIMATE = "sftcore.optics.collimator.hint";
    @RegisterLanguage("Infrared output: %s")
    private static final String LASER = "sftcore.optics.laser.hint";
    @RegisterLanguage("Match the crystals in each end column to its port's band. Keep the center column untuned")
    private static final String CRYSTALS = "sftcore.optics.tower.crystals";
    @RegisterLanguage("Flux per step: ÷4 up, ×4 down. Full range even for same-band output")
    private static final String CONVERSION = "sftcore.optics.tower.conversion";
    @RegisterLanguage("Automatically scales to available light and power. 64Φ IR or equivalent draws 1A ZPM")
    private static final String CONVERSION_POWER = "sftcore.optics.tower.power";
    @RegisterLanguage("Parallel limit scales with optical flux")
    private static final String PARALLEL = "sftcore.optics.process.hint";
    @RegisterLanguage("Both arms require the same band and flux. Imbalance pauses the batch")
    private static final String ARMS = "sftcore.optics.writer.hint";
    @RegisterLanguage("Continuous operation adds 1% speed per second, up to 2× from the next batch")
    private static final String EXPOSURE = "sftcore.optics.stepper.hint";
    @RegisterLanguage("Requires the exact recipe band")
    private static final String DIRECT = "sftcore.optics.direct.hint";
    @RegisterLanguage("Light only. Standard smelting uses 1Φ per parallel")
    private static final String SMELTING = "sftcore.optics.refiner.hint";
    @RegisterLanguage("Each band above %s halves duration and quadruples optical power")
    private static final String HEATING = "sftcore.optics.refiner.heating";

    public static final MachineEntry<MachineDefinition> OPTICAL_MONITOR = REGISTRATE
        .machine("optical_monitor", OpticalMonitorMachine::new)
        .rotationState(RotationState.ALL).tier(GTValues.UHV)
        .appearanceBlock(GTBlocks.MACHINE_CASING_UHV)
        .modelProperty(IS_FORMED, false)
        .modelProperty(OpticalMonitorMachine.LIGHT, 0)
        .model(OpticalMachineModels.monitor())
        .register();

    public static final MachineEntry<MachineDefinition> INPUT_PORT = port("optical_input_port", IO.IN);
    public static final MachineEntry<MachineDefinition> OUTPUT_PORT = port("optical_output_port", IO.OUT);

    public static final MachineEntry<MachineDefinition> CREATIVE_LIGHT_SOURCE = REGISTRATE
        .machine("creative_light_source", CreativeLightSourceMachine::new)
        .rotationState(RotationState.ALL).tier(GTValues.MAX)
        .tooltips(tips -> tips.description(LIGHT_SOURCE).creativeOnly())
        .modelProperty(PORT_MODE, Mode.IR)
        .model(OpticalMachineModels.port(OUTPUT_PORT.getId()))
        .register();

    public static final MachineEntry<MachineDefinition> MASK_HATCH = hatch(
        "optical_mask_hatch", OpticalMaskHatchMachine::new, OPTICAL_MASK, MASK
    );
    public static final MachineEntry<MachineDefinition> TRANSFER_HATCH = hatch(
        "inline_wafer_transfer_hatch", InlineWaferTransferHatchMachine::new, WAFER_TRANSFER, TRANSFER
    );

    public static final MachineEntry<MultiblockMachineDefinition> TURNING_MIRROR = router(
        "turning_mirror", OpticalRouterMachine::new
    )
        .allowFlip(true)
        .partAppearance(lithographyTrim(OpticalMonitorMachine.class))
        .tooltips(tips -> tips.description(TURN))
        .pattern(
            definition -> opticalPattern(definition)
                .where('Q', blocks(OPTICAL_FRAME.get()))
                .where('b', component(KINEMATIC_MIRROR_MOUNT.get(), Profile.FRONT))
                .where('m', component(HIGH_REFLECTIVITY_MIRROR.get(), Profile.XZ_POS))
                .where('I', orientedBlock(INPUT_PORT.getBlock(), RIGHT))
                .where('O', orientedBlock(OUTPUT_PORT.getBlock(), FRONT))
                .build()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> ACTIVE_BEAM_SPLITTER = router(
        "active_beam_splitter", ActiveBeamSplitterMachine::new
    )
        .partAppearance(lithographyTrim(OpticalMonitorMachine.class))
        .tooltips(tips -> tips.description(SPLIT).description(MODE).description(SPLIT_POWER))
        .pattern(
            definition -> opticalPattern(definition)
                .where('a', blocks(OPTICAL_BREADBOARD.get()))
                .where('b', component(KINEMATIC_MIRROR_MOUNT.get(), Profile.FRONT))
                .where('s', component(DICHROIC_SPLITTER_MIRROR.get(), Profile.XZ_POS))
                .where('E', abilities(PartAbility.INPUT_ENERGY))
                .where('M', autoAbilities(true, false, false).or(blocks(OPTICAL_ISOLATION_CASING.get())))
                .where(
                    'P',
                    blocks(OPTICAL_ISOLATION_CASING.get())
                        .and(abilities(INPUT_LIGHT).setMinGlobalLimited(1, 2))
                        .and(abilities(OUTPUT_LIGHT).setMinGlobalLimited(1, 2))
                )
                .build()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> COLLIMATING_STATION = router(
        "collimating_station", OpticalRouterMachine::new
    )
        .partAppearance(lithographyTrim(OpticalPortMachine.class))
        .tooltips(tips -> tips.description(COLLIMATE))
        .pattern(
            definition -> opticalPattern(definition)
                .where('L', component(COLLIMATING_LENS_BLOCK.get(), Profile.Z))
                .where('I', orientedBlock(INPUT_PORT.getBlock(), FRONT))
                .where('O', orientedBlock(OUTPUT_PORT.getBlock(), BACK))
                .build()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> MASTER_OSCILLATOR_LASER = machine(
        MASTER_OSCILLATOR_LASER_RECIPES, info -> new OpticalWorkableMachine(info, Role.SOURCE),
        CLEANROOM_LITHOGRAPHY_CASING
    )
        .noRecipeModifier()
        .partAppearance(
            (controller, part, side) -> part instanceof OpticalPortMachine ||
                PartAbility.INPUT_ENERGY.isApplicable(part.getBlockState().getBlock()) ?
                    OPTICAL_ISOLATION_CASING.getDefaultState() : CLEANROOM_LITHOGRAPHY_CASING.getDefaultState()
        )
        .tooltips(
            tips -> tips
                .description(LASER, new OpticalFlux(OpticalBand.IR, OpticalWorkableMachine.SOURCE_FLUX).display())
        )
        .pattern(
            definition -> opticalPattern(definition)
                .where('0', component(LASER_PUMP_RING.get(), Profile.TILE_0))
                .where('1', component(LASER_PUMP_RING.get(), Profile.TILE_1))
                .where('2', component(LASER_PUMP_RING.get(), Profile.TILE_2))
                .where('3', component(LASER_PUMP_RING.get(), Profile.TILE_3))
                .where('5', component(LASER_PUMP_RING.get(), Profile.TILE_5))
                .where('6', component(LASER_PUMP_RING.get(), Profile.TILE_6))
                .where('7', component(LASER_PUMP_RING.get(), Profile.TILE_7))
                .where('8', component(LASER_PUMP_RING.get(), Profile.TILE_8))
                .where('L', component(COLLIMATING_LENS_BLOCK.get(), Profile.X))
                .where('R', component(OPTICAL_RAIL_BASE.get(), Profile.X))
                .where(
                    'W', blocks(CLEANROOM_LITHOGRAPHY_CASING.get())
                        .and(abilities(PartAbility.IMPORT_FLUIDS).setExactLimit(1))
                )
                .where('a', component(KINEMATIC_MIRROR_MOUNT.get(), Profile.RIGHT))
                .where('b', component(KINEMATIC_MIRROR_MOUNT.get(), Profile.LEFT))
                .where('k', component(CRYSTAL_OVEN_MOUNT.get(), Profile.FRONT))
                .where('m', component(HIGH_REFLECTIVITY_MIRROR.get(), Profile.X))
                .where('x', component(COOLED_BEAM_DUMP.get(), Profile.LEFT))
                .where('z', component(LASER_GAIN_ROD.get(), Profile.X))
                .where('E', abilities(PartAbility.INPUT_ENERGY))
                .where('M', autoAbilities(true, false, false).or(blocks(CLEANROOM_LITHOGRAPHY_CASING.get())))
                .where('O', orientedBlock(OUTPUT_PORT.getBlock(), LEFT))
                .build()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> FREQUENCY_CONVERSION_TOWER = router(
        "frequency_conversion_tower", FrequencyConversionTowerMachine::new, CLEANROOM_LITHOGRAPHY_CASING
    )
        .rotationState(RotationState.NON_Y_AXIS).allowExtendedFacing(false)
        .tooltips(tips -> tips.description(CRYSTALS).description(CONVERSION).description(CONVERSION_POWER))
        .pattern(
            definition -> opticalPattern(definition)
                .where('K', TunedCrystalBlock.column(IO.IN))
                .where('R', component(OPTICAL_RAIL_BASE.get(), Profile.Y))
                .where('a', blocks(NONLINEAR_CRYSTAL_BLOCK.get()))
                .where('b', TunedCrystalBlock.column(IO.OUT))
                .where('c', blocks(OPTICAL_BREADBOARD.get()))
                .where('d', component(CRYSTAL_OVEN_MOUNT.get(), Profile.BACK))
                .where('k', component(CRYSTAL_OVEN_MOUNT.get(), Profile.FRONT))
                .where('E', abilities(PartAbility.INPUT_ENERGY))
                .where('I', orientedBlock(INPUT_PORT.getBlock(), FRONT))
                .where('M', autoAbilities(true, false, false).or(blocks(CLEANROOM_LITHOGRAPHY_CASING.get())))
                .where('O', orientedBlock(OUTPUT_PORT.getBlock(), BACK))
                .build()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> INTERFERENCE_WRITER = machine(
        INTERFERENCE_WRITER_RECIPES, InterferenceWriterMachine::new, CLEANROOM_LITHOGRAPHY_CASING
    )
        .tooltips(tips -> tips.description(ARMS).description(PARALLEL))
        .regressWhenWaiting(false)
        .recipeModifiers(true, OpticalRecipeModifiers::parallel, OC_NON_PERFECT)
        .pattern(
            definition -> opticalPattern(definition)
                .where('0', component(WAFER_STAGE.get(), Profile.TILE_0))
                .where('1', component(WAFER_STAGE.get(), Profile.TILE_1))
                .where('2', component(WAFER_STAGE.get(), Profile.TILE_2))
                .where('3', component(WAFER_STAGE.get(), Profile.TILE_3))
                .where('4', component(WAFER_STAGE.get(), Profile.TILE_4))
                .where('5', component(WAFER_STAGE.get(), Profile.TILE_5))
                .where('6', component(WAFER_STAGE.get(), Profile.TILE_6))
                .where('7', component(WAFER_STAGE.get(), Profile.TILE_7))
                .where('8', component(WAFER_STAGE.get(), Profile.TILE_8))
                .where('L', component(COLLIMATING_LENS_BLOCK.get(), Profile.Z))
                .where('R', component(OPTICAL_RAIL_BASE.get(), Profile.Y))
                .where('a', component(COLLIMATING_LENS_BLOCK.get(), Profile.Y))
                .where('b', component(OPTICAL_RAIL_BASE.get(), Profile.X))
                .where('c', blocks(OPTICAL_BREADBOARD.get()))
                .where('d', component(KINEMATIC_MIRROR_MOUNT.get(), Profile.FRONT))
                .where('e', component(HIGH_REFLECTIVITY_MIRROR.get(), Profile.XY_NEG))
                .where('g', component(HIGH_REFLECTIVITY_MIRROR.get(), Profile.XY_POS))
                .where('h', component(PIEZO_FLEXURE_STAGE.get(), Profile.FRONT))
                .where('j', component(HIGH_REFLECTIVITY_MIRROR.get(), Profile.XZ_NEG))
                .where('m', component(HIGH_REFLECTIVITY_MIRROR.get(), Profile.XZ_POS))
                .where('E', abilities(PartAbility.INPUT_ENERGY))
                .where('I', orientedBlock(INPUT_PORT.getBlock(), BACK))
                .where('M', autoAbilities(true, false, false).or(blocks(CLEANROOM_LITHOGRAPHY_CASING.get())))
                .where('U', orientedBlock(TRANSFER_HATCH.getBlock(), LEFT))
                .where('i', abilities(PartAbility.IMPORT_ITEMS).or(blocks(CLEANROOM_LITHOGRAPHY_CASING.get())))
                .where('o', abilities(PartAbility.EXPORT_ITEMS).or(blocks(CLEANROOM_LITHOGRAPHY_CASING.get())))
                .where('u', abilities(PartAbility.IMPORT_FLUIDS).or(blocks(CLEANROOM_LITHOGRAPHY_CASING.get())))
                .where('v', abilities(PartAbility.EXPORT_FLUIDS).or(blocks(CLEANROOM_LITHOGRAPHY_CASING.get())))
                .build()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> PROJECTION_STEPPER = machine(
        PROJECTION_STEPPER_RECIPES, ProjectionStepperMachine::new, CLEANROOM_LITHOGRAPHY_CASING
    )
        .tooltips(tips -> tips.description(EXPOSURE).description(PARALLEL))
        .recipeModifiers(
            true, OpticalRecipeModifiers::parallel, OC_NON_PERFECT, ProjectionStepperMachine::continuousSpeed
        )
        .pattern(
            definition -> opticalPattern(definition)
                .where('0', component(WAFER_STAGE.get(), Profile.TILE_0))
                .where('1', component(WAFER_STAGE.get(), Profile.TILE_1))
                .where('2', component(WAFER_STAGE.get(), Profile.TILE_2))
                .where('3', component(WAFER_STAGE.get(), Profile.TILE_3))
                .where('4', component(WAFER_STAGE.get(), Profile.TILE_4))
                .where('5', component(WAFER_STAGE.get(), Profile.TILE_5))
                .where('6', component(WAFER_STAGE.get(), Profile.TILE_6))
                .where('7', component(WAFER_STAGE.get(), Profile.TILE_7))
                .where('8', component(WAFER_STAGE.get(), Profile.TILE_8))
                .where('L', component(COLLIMATING_LENS_BLOCK.get(), Profile.Y))
                .where('R', component(OPTICAL_RAIL_BASE.get(), Profile.X))
                .where('a', blocks(OPTICAL_BREADBOARD.get()))
                .where('b', component(KINEMATIC_MIRROR_MOUNT.get(), Profile.FRONT))
                .where('d', component(IRIS_DIAPHRAGM.get(), Profile.Y))
                .where('g', component(OBJECTIVE_BARREL.get(), Profile.Y))
                .where('h', component(PIEZO_FLEXURE_STAGE.get(), Profile.FRONT))
                .where('j', component(MOTORIZED_FILTER_WHEEL.get(), Profile.Y))
                .where('E', abilities(PartAbility.INPUT_ENERGY))
                .where('H', orientedBlock(MASK_HATCH.getBlock(), LEFT))
                .where('I', orientedBlock(INPUT_PORT.getBlock(), UP))
                .where('M', autoAbilities(true, false, false).or(blocks(CLEANROOM_LITHOGRAPHY_CASING.get())))
                .where('T', orientedBlock(TRANSFER_HATCH.getBlock(), RIGHT))
                .where('U', orientedBlock(TRANSFER_HATCH.getBlock(), LEFT))
                .where('i', abilities(PartAbility.IMPORT_ITEMS).or(blocks(CLEANROOM_LITHOGRAPHY_CASING.get())))
                .where('o', abilities(PartAbility.EXPORT_ITEMS).or(blocks(CLEANROOM_LITHOGRAPHY_CASING.get())))
                .where('u', abilities(PartAbility.IMPORT_FLUIDS).or(blocks(CLEANROOM_LITHOGRAPHY_CASING.get())))
                .where('v', abilities(PartAbility.EXPORT_FLUIDS).or(blocks(CLEANROOM_LITHOGRAPHY_CASING.get())))
                .build()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> LASER_DIRECT_WRITER = machine(
        LASER_DIRECT_WRITER_RECIPES, LaserDirectWriterMachine::new, OPTICAL_ISOLATION_CASING
    )
        .tooltips(tips -> tips.description(DIRECT).description(PARALLEL))
        .recipeModifiers(true, LaserDirectWriterMachine::exactBand, OpticalRecipeModifiers::parallel, OC_NON_PERFECT)
        .pattern(
            definition -> opticalPattern(definition)
                .where('0', component(WAFER_STAGE.get(), Profile.TILE_0))
                .where('1', component(WAFER_STAGE.get(), Profile.TILE_1))
                .where('2', component(WAFER_STAGE.get(), Profile.TILE_2))
                .where('3', component(WAFER_STAGE.get(), Profile.TILE_3))
                .where('4', component(WAFER_STAGE.get(), Profile.TILE_4))
                .where('5', component(WAFER_STAGE.get(), Profile.TILE_5))
                .where('6', component(WAFER_STAGE.get(), Profile.TILE_6))
                .where('7', component(WAFER_STAGE.get(), Profile.TILE_7))
                .where('8', component(WAFER_STAGE.get(), Profile.TILE_8))
                .where('L', component(COLLIMATING_LENS_BLOCK.get(), Profile.Z))
                .where('R', component(OPTICAL_RAIL_BASE.get(), Profile.Z))
                .where('a', component(OPTICAL_RAIL_BASE.get(), Profile.X))
                .where('b', blocks(OPTICAL_BREADBOARD.get()))
                .where('g', component(OBJECTIVE_BARREL.get(), Profile.Y))
                .where('h', component(PIEZO_FLEXURE_STAGE.get(), Profile.FRONT))
                .where('m', component(HIGH_REFLECTIVITY_MIRROR.get(), Profile.YZ_NEG))
                .where('E', abilities(PartAbility.INPUT_ENERGY))
                .where('I', orientedBlock(INPUT_PORT.getBlock(), BACK))
                .where('M', autoAbilities(true, false, false).or(blocks(OPTICAL_ISOLATION_CASING.get())))
                .where('T', orientedBlock(TRANSFER_HATCH.getBlock(), RIGHT))
                .where('U', orientedBlock(TRANSFER_HATCH.getBlock(), LEFT))
                .where('i', abilities(PartAbility.IMPORT_ITEMS).or(blocks(OPTICAL_ISOLATION_CASING.get())))
                .where('o', abilities(PartAbility.EXPORT_ITEMS).or(blocks(OPTICAL_ISOLATION_CASING.get())))
                .where('u', abilities(PartAbility.IMPORT_FLUIDS).or(blocks(OPTICAL_ISOLATION_CASING.get())))
                .where('v', abilities(PartAbility.EXPORT_FLUIDS).or(blocks(OPTICAL_ISOLATION_CASING.get())))
                .build()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> LASER_ANNEALING_FURNACE = processor(
        LASER_ANNEALING_FURNACE_RECIPES, LASER_CAVITY_CASING
    )
        .partAppearance((controller, part, side) -> {
            // The roof inlet interrupts the white stripe. The two panel rows sit in different casings.
            if (part instanceof OpticalPortMachine) {
                return CLEANROOM_LITHOGRAPHY_CASING.getDefaultState();
            }
            return part.getBlockPos().getY() > controller.getBlockPos().getY() ?
                OPTICAL_ISOLATION_CASING.getDefaultState() : LASER_CAVITY_CASING.getDefaultState();
        })
        .pattern(
            definition -> opticalPattern(definition)
                .where('F', blocks(ANNEALING_HEARTH_BLOCK.get()))
                .where('V', component(BEAM_HOMOGENIZER.get(), Profile.IR))
                .where('g', component(OBJECTIVE_BARREL.get(), Profile.Y))
                .where('x', component(COOLED_BEAM_DUMP.get(), Profile.FRONT))
                .where('E', abilities(PartAbility.INPUT_ENERGY))
                .where('I', orientedBlock(INPUT_PORT.getBlock(), UP))
                .where('M', autoAbilities(true, false, false).or(blocks(LASER_CAVITY_CASING.get())))
                .where('T', orientedBlock(TRANSFER_HATCH.getBlock(), RIGHT))
                .where('i', abilities(PartAbility.IMPORT_ITEMS).or(blocks(LASER_CAVITY_CASING.get())))
                .where('o', abilities(PartAbility.EXPORT_ITEMS).or(blocks(LASER_CAVITY_CASING.get())))
                .where('u', abilities(PartAbility.IMPORT_FLUIDS).or(blocks(LASER_CAVITY_CASING.get())))
                .where('v', abilities(PartAbility.EXPORT_FLUIDS).or(blocks(LASER_CAVITY_CASING.get())))
                .build()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> PHOTOCHEMICAL_FLOW_CELL = processor(
        PHOTOCHEMICAL_FLOW_CELL_RECIPES, CLEANROOM_LITHOGRAPHY_CASING
    )
        .pattern(
            definition -> opticalPattern(definition)
                .where('Q', blocks(OPTICAL_FRAME.get()))
                .where('V', component(BEAM_HOMOGENIZER.get(), Profile.GREEN))
                .where('Y', component(OPTICAL_QUARTZ_GLASS.get(), Profile.FLOW))
                .where('j', component(MOTORIZED_FILTER_WHEEL.get(), Profile.Y))
                .where('k', component(CRYSTAL_OVEN_MOUNT.get(), Profile.FRONT))
                .where('E', abilities(PartAbility.INPUT_ENERGY))
                .where('I', orientedBlock(INPUT_PORT.getBlock(), UP))
                .where('M', autoAbilities(true, false, false).or(blocks(CLEANROOM_LITHOGRAPHY_CASING.get())))
                .where('i', abilities(PartAbility.IMPORT_ITEMS).or(blocks(CLEANROOM_LITHOGRAPHY_CASING.get())))
                .where('o', abilities(PartAbility.EXPORT_ITEMS).or(blocks(CLEANROOM_LITHOGRAPHY_CASING.get())))
                .where('u', abilities(PartAbility.IMPORT_FLUIDS).or(blocks(CLEANROOM_LITHOGRAPHY_CASING.get())))
                .where('v', abilities(PartAbility.EXPORT_FLUIDS).or(blocks(CLEANROOM_LITHOGRAPHY_CASING.get())))
                .build()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> LASER_ZONE_REFINER = machine(
        LASER_ZONE_REFINER_RECIPES, LaserZoneRefinerMachine::new, OPTICAL_ISOLATION_CASING
    )
        .recipeType(FURNACE_RECIPES)
        .tooltips(tips -> tips.description(SMELTING).description(HEATING, OpticalBand.IR.label()))
        .recipeModifiers(true, LaserZoneRefinerMachine::opticalHeating, OpticalRecipeModifiers::parallel)
        .partAppearance(lithographyTrim(OpticalMonitorMachine.class))
        .pattern(
            definition -> opticalPattern(definition)
                .where('0', component(INFRARED_FOCUS_RING.get(), Profile.TILE_0))
                .where('1', component(INFRARED_FOCUS_RING.get(), Profile.TILE_1))
                .where('2', component(INFRARED_FOCUS_RING.get(), Profile.TILE_2))
                .where('3', component(INFRARED_FOCUS_RING.get(), Profile.TILE_3))
                .where('5', component(INFRARED_FOCUS_RING.get(), Profile.TILE_5))
                .where('6', component(INFRARED_FOCUS_RING.get(), Profile.TILE_6))
                .where('7', component(INFRARED_FOCUS_RING.get(), Profile.TILE_7))
                .where('8', component(INFRARED_FOCUS_RING.get(), Profile.TILE_8))
                .where('R', component(OPTICAL_RAIL_BASE.get(), Profile.Y))
                .where('a', component(CRYSTAL_OVEN_MOUNT.get(), Profile.FRONT))
                .where('b', component(CRYSTAL_OVEN_MOUNT.get(), Profile.RIGHT))
                .where('d', component(IRIS_DIAPHRAGM.get(), Profile.Z))
                .where('h', component(PIEZO_FLEXURE_STAGE.get(), Profile.FRONT))
                .where('k', component(CRYSTAL_OVEN_MOUNT.get(), Profile.LEFT))
                .where('I', orientedBlock(INPUT_PORT.getBlock(), BACK))
                .where('M', autoAbilities(true, false, false).or(blocks(OPTICAL_ISOLATION_CASING.get())))
                .where('i', abilities(PartAbility.IMPORT_ITEMS).or(blocks(OPTICAL_ISOLATION_CASING.get())))
                .where('o', abilities(PartAbility.EXPORT_ITEMS).or(blocks(OPTICAL_ISOLATION_CASING.get())))
                .where('u', abilities(PartAbility.IMPORT_FLUIDS).or(blocks(OPTICAL_ISOLATION_CASING.get())))
                .where('v', abilities(PartAbility.EXPORT_FLUIDS).or(blocks(OPTICAL_ISOLATION_CASING.get())))
                .build()
        )
        .register();

    private SFTOpticalMachines() {}

    public static void init() {}

    private static PartAppearanceProvider lithographyTrim(Class<? extends MultiblockPartMachine> type) {
        return (controller, part, side) -> type.isInstance(part) ? CLEANROOM_LITHOGRAPHY_CASING.getDefaultState() :
            controller.getDefinition().getAppearance().get();
    }

    private static MultiblockPatternBuilder opticalPattern(MultiblockMachineDefinition definition) {
        return MultiblockFileReader.start(definition)
            .where('@', controller(definition))
            .where('.', air())
            .where('A', blocks(OPTICAL_ISOLATION_CASING.get()))
            .where('B', blocks(LASER_CAVITY_CASING.get()))
            .where('W', blocks(CLEANROOM_LITHOGRAPHY_CASING.get()))
            .where('G', component(OPTICAL_QUARTZ_GLASS.get(), Profile.PLAIN))
            .where('N', orientedBlock(OPTICAL_MONITOR.getBlock(), FRONT));
    }

    private static MachineEntry<MachineDefinition> port(String id, IO io) {
        return REGISTRATE.machine(id, info -> new OpticalPortMachine(info, io))
            .tier(GTValues.UEV).rotationState(RotationState.ALL)
            .abilities(io == IO.IN ? INPUT_LIGHT : OUTPUT_LIGHT)
            .appearanceBlock(GTBlocks.MACHINE_CASING_UEV)
            .modelProperty(IS_FORMED, false)
            .modelProperty(PORT_MODE, Mode.OPEN)
            .model(OpticalMachineModels.port(SFTCore.id(id)))
            .tooltips(tips -> tips.description(SHUTTER))
            .register();
    }

    private static <M extends MultiblockPartMachine> MachineEntry<MachineDefinition> hatch(
        String id, MachineInstanceFactory<M> factory, PartAbility ability, String hint
    ) {
        return REGISTRATE.machine(id, factory).tier(GTValues.UEV)
            .rotationState(RotationState.ALL).abilities(ability)
            .appearanceBlock(CLEANROOM_LITHOGRAPHY_CASING)
            .modelProperty(IS_FORMED, false)
            .modelProperty(RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
            .model(OpticalMachineModels.hatch())
            .tooltips(tips -> tips.description(hint))
            .register();
    }

    private static SFTMultiblockMachineBuilder<OpticalRouterMachine> router(
        String id, MachineInstanceFactory<OpticalRouterMachine> factory
    ) {
        return router(id, factory, OPTICAL_ISOLATION_CASING)
            .rotationState(RotationState.ALL).allowExtendedFacing(true);
    }

    private static SFTMultiblockMachineBuilder<OpticalRouterMachine> router(
        String id, MachineInstanceFactory<OpticalRouterMachine> factory, BlockEntry<Block> casing
    ) {
        return REGISTRATE.multiblock(id, factory).allowFlip(false)
            .recipeType(DUMMY_RECIPES).noRecipeModifier()
            .appearanceBlock(casing)
            .modelProperty(IS_ACTIVE, false)
            .model(OpticalMachineModels.controller(casing))
            .dynamicModel(model -> model.addDynamicRenderer(OpticalMachineRenderer::new));
    }

    private static <M extends WorkableMultiblockMachine> SFTMultiblockMachineBuilder<M> machine(
        GTRecipeTypeEntry type, MachineInstanceFactory<M> factory, BlockEntry<Block> casing
    ) {
        String id = type.getId().getPath();
        return REGISTRATE.multiblock(id, factory)
            .rotationState(RotationState.NON_Y_AXIS).allowExtendedFacing(false).allowFlip(false)
            .recipeType(type)
            .appearanceBlock(casing)
            .model(OpticalMachineModels.controller(casing))
            .dynamicModel(model -> model.addDynamicRenderer(OpticalMachineRenderer::new));
    }

    private static SFTMultiblockMachineBuilder<OpticalWorkableMachine> processor(
        GTRecipeTypeEntry type, BlockEntry<Block> casing
    ) {
        return machine(type, info -> new OpticalWorkableMachine(info, Role.PROCESSOR), casing)
            .tooltips(tips -> tips.description(PARALLEL))
            .recipeModifiers(true, OpticalRecipeModifiers::parallel, OC_NON_PERFECT);
    }
}
