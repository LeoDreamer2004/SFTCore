package org.leodreamer.sftcore.common.data.machine.misc;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.pattern.MultiblockFileReader;
import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.api.registry.SFTMultiblockMachineBuilder;
import org.leodreamer.sftcore.client.model.OpticalMachineModels;
import org.leodreamer.sftcore.client.renderer.OpticalMachineRenderer;
import org.leodreamer.sftcore.common.block.OpticalComponentBlock;
import org.leodreamer.sftcore.common.block.OpticalComponentBlock.Profile;
import org.leodreamer.sftcore.common.block.TunedCrystalBlock;
import org.leodreamer.sftcore.common.data.lang.TooltipEntry.Accent;
import org.leodreamer.sftcore.common.machine.CreativeLightSourceMachine;
import org.leodreamer.sftcore.common.machine.multiblock.chemical.PhotochemicalFlowCellMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.ActiveBeamSplitterMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.FrequencyConversionTowerMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.InterferenceWriterMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.LaserDirectWriterMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.LaserZoneRefinerMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.OpticalRecipeModifiers;
import org.leodreamer.sftcore.common.machine.multiblock.optical.OpticalRouterMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.OpticalWorkableMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.ProjectionStepperMachine;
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
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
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
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.*;
import static org.leodreamer.sftcore.common.machine.multiblock.SFTPartAbility.*;
import static org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine.PORT_MODE;

@DataGenScanned
@SuppressWarnings("unused")
public final class SFTOpticalMachines {

    @Accent(SAND)
    @RegisterLanguage("Right-click with a screwdriver to toggle the shutter")
    private static final String SHUTTER = "sftcore.optics.port.hint";
    @Accent(TEAL)
    @RegisterLanguage("Configure band and flux in UI (set flux to 0 to turn off)")
    private static final String LIGHT_SOURCE = "sftcore.optics.source.hint";
    @Accent(LILAC)
    @RegisterLanguage("Reusable photomasks with automated exchange")
    private static final String MASK = "sftcore.optics.mask.hint";
    @Accent(TEAL)
    @RegisterLanguage("Bends light 90°, mirror or rotate for vertical runs")
    private static final String TURN = "sftcore.optics.mirror.hint";
    @Accent(TEAL)
    @RegisterLanguage("Merges same-band inputs, splits by controller weights")
    private static final String MODE = "sftcore.optics.splitter.mode";
    @Accent(PEACH)
    @RegisterLanguage("Power: 1A EV per 64Φ IR equivalent output")
    private static final String SPLIT_POWER = "sftcore.optics.splitter.power";
    @Accent(SKY)
    @RegisterLanguage("Restores full range for the current band")
    private static final String COLLIMATE = "sftcore.optics.collimator.hint";
    @Accent(LILAC)
    @RegisterLanguage("End crystal columns set input and output bands, center stays untuned")
    private static final String CRYSTALS = "sftcore.optics.tower.crystals";
    @Accent(TEAL)
    @RegisterLanguage("Conversion: Flux ÷4 up or ×4 down per band, full range output")
    private static final String CONVERSION = "sftcore.optics.tower.conversion";
    @Accent(PEACH)
    @RegisterLanguage("Power: 1A ZPM per 64Φ IR equivalent converted")
    private static final String CONVERSION_POWER = "sftcore.optics.tower.power";
    @Accent(ROSE)
    @RegisterLanguage("Parallel limit scales with supplied optical flux")
    private static final String PARALLEL = "sftcore.optics.process.hint";
    @Accent(TEAL)
    @RegisterLanguage("Runs standalone or docks with a Chemical Control Core")
    private static final String FLOW_CELL = "sftcore.optics.flow_cell.hint";
    @Accent(SKY)
    @RegisterLanguage("Both arms must match in band and flux, imbalance pauses")
    private static final String ARMS = "sftcore.optics.writer.hint";
    @Accent(MINT)
    @RegisterLanguage("Continuous operation adds 1% speed per second, up to 2× next batch")
    private static final String EXPOSURE = "sftcore.optics.stepper.hint";
    @Accent(LILAC)
    @RegisterLanguage("Accepts only the exact recipe band")
    private static final String DIRECT = "sftcore.optics.direct.hint";
    @Accent(ROSE)
    @RegisterLanguage("Light-only, %s parallels per recipe flux (1Φ for smelting)")
    private static final String SMELTING = "sftcore.optics.refiner.hint";
    @Accent(CORAL)
    @RegisterLanguage("Above %s, each band halves duration at 4× optical power")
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
        .tooltips(tips -> tips.component(LIGHT_SOURCE).creativeOnly())
        .modelProperty(PORT_MODE, Mode.IR)
        .model(OpticalMachineModels.port(OUTPUT_PORT.getId()))
        .register();

    public static final MachineEntry<MachineDefinition> MASK_HATCH = REGISTRATE
        .machine("optical_mask_hatch", OpticalMaskHatchMachine::new)
        .tier(GTValues.UEV).rotationState(RotationState.ALL)
        .abilities(OPTICAL_MASK)
        .appearanceBlock(CLEANROOM_LITHOGRAPHY_CASING)
        .modelProperty(IS_FORMED, false)
        .modelProperty(RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
        .model(OpticalMachineModels.hatch())
        .tooltips(tips -> tips.component(MASK))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> TURNING_MIRROR = router(
        "turning_mirror", OpticalRouterMachine::new, CLEANROOM_LITHOGRAPHY_CASING
    )
        .allowFlip(true)
        .tooltips(tips -> tips.component(TURN))
        .pattern(
            definition -> opticalPattern(definition)
                .where('Q', blocks(OPTICAL_FRAME.get()))
                .where('m', HIGH_REFLECTIVITY_MIRROR.get().installedAs(Profile.XZ_POS))
                .where('I', orientedBlock(INPUT_PORT.getBlock(), FRONT))
                .where('O', orientedBlock(OUTPUT_PORT.getBlock(), RIGHT))
                .build()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> ACTIVE_BEAM_SPLITTER = router(
        "active_beam_splitter", ActiveBeamSplitterMachine::new, CLEANROOM_LITHOGRAPHY_CASING
    )
        .tooltips(
            tips -> tips.intro("This is an Active Transformer, Part I!")
                .component(MODE).component(SPLIT_POWER)
        )
        .pattern(
            definition -> opticalPattern(definition)
                .where('b', KINEMATIC_MIRROR_MOUNT.get().installedAs(Profile.FRONT))
                .where('s', DICHROIC_SPLITTER_MIRROR.get().installedAs(Profile.XZ_POS))
                .where(
                    'M', blocks(CLEANROOM_LITHOGRAPHY_CASING.get())
                        .and(abilities(PartAbility.INPUT_ENERGY).setExactLimit(1))
                        .and(autoAbilities(true, false, false))
                )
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
        "collimating_station", OpticalRouterMachine::new, OPTICAL_ISOLATION_CASING
    )
        .partAppearance(partCasing(OpticalPortMachine.class, CLEANROOM_LITHOGRAPHY_CASING))
        .tooltips(tips -> tips.component(COLLIMATE))
        .pattern(
            definition -> opticalPattern(definition)
                .where('L', COLLIMATING_LENS_BLOCK.get().installedAs(Profile.Z))
                .where('I', orientedBlock(INPUT_PORT.getBlock(), FRONT))
                .where('O', orientedBlock(OUTPUT_PORT.getBlock(), BACK))
                .build()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> MASTER_OSCILLATOR_LASER = machine(
        MASTER_OSCILLATOR_LASER_RECIPES, OpticalWorkableMachine::new, CLEANROOM_LITHOGRAPHY_CASING
    )
        .noRecipeModifier()
        .partAppearance(partCasing(OpticalPortMachine.class, OPTICAL_ISOLATION_CASING))
        .tooltips(tips -> tips.intro("High-power industrial infrared source"))
        .pattern(definition -> {
            var casing = blocks(CLEANROOM_LITHOGRAPHY_CASING.get())
                .and(abilities(PartAbility.IMPORT_FLUIDS).setExactLimit(1));
            return opticalPattern(definition, LASER_PUMP_RING)
                .where('L', COLLIMATING_LENS_BLOCK.get().installedAs(Profile.X))
                .where('R', OPTICAL_RAIL_BASE.get().installedAs(Profile.X))
                .where('W', casing)
                .where('a', KINEMATIC_MIRROR_MOUNT.get().installedAs(Profile.RIGHT))
                .where('b', KINEMATIC_MIRROR_MOUNT.get().installedAs(Profile.LEFT))
                .where('k', CRYSTAL_OVEN_MOUNT.get().installedAs(Profile.FRONT))
                .where('m', HIGH_REFLECTIVITY_MIRROR.get().installedAs(Profile.X))
                .where('x', COOLED_BEAM_DUMP.get().installedAs(Profile.LEFT))
                .where('z', LASER_GAIN_ROD.get().installedAs(Profile.X))
                .where(
                    'M', casing.and(abilities(PartAbility.INPUT_ENERGY).setExactLimit(1))
                        .and(autoAbilities(true, false, false))
                )
                .where('O', orientedBlock(OUTPUT_PORT.getBlock(), LEFT))
                .build();
        })
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> FREQUENCY_CONVERSION_TOWER = router(
        "frequency_conversion_tower", FrequencyConversionTowerMachine::new, CLEANROOM_LITHOGRAPHY_CASING
    )
        .rotationState(RotationState.NON_Y_AXIS).allowExtendedFacing(false)
        .tooltips(
            tips -> tips.intro("This is an Active Transformer, Part II!")
                .component(CRYSTALS).component(CONVERSION).component(CONVERSION_POWER)
        )
        .pattern(
            definition -> opticalPattern(definition)
                .where('K', TunedCrystalBlock.column(IO.IN))
                .where('R', OPTICAL_RAIL_BASE.get().installedAs(Profile.Y))
                .where('a', blocks(NONLINEAR_CRYSTAL_BLOCK.get()))
                .where('b', TunedCrystalBlock.column(IO.OUT))
                .where('c', blocks(OPTICAL_BREADBOARD.get()))
                .where('d', CRYSTAL_OVEN_MOUNT.get().installedAs(Profile.BACK))
                .where('k', CRYSTAL_OVEN_MOUNT.get().installedAs(Profile.FRONT))
                .where('I', orientedBlock(INPUT_PORT.getBlock(), FRONT))
                .where(
                    'M', blocks(CLEANROOM_LITHOGRAPHY_CASING.get())
                        .and(abilities(PartAbility.INPUT_ENERGY).setExactLimit(1))
                        .and(autoAbilities(true, false, false))
                )
                .where('O', orientedBlock(OUTPUT_PORT.getBlock(), BACK))
                .build()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> INTERFERENCE_WRITER = machine(
        INTERFERENCE_WRITER_RECIPES, InterferenceWriterMachine::new, CLEANROOM_LITHOGRAPHY_CASING
    )
        .tooltips(
            tips -> tips.intro("Dual-beam interferometric grating lithography")
                .component(ARMS).component(PARALLEL)
        )
        .regressWhenWaiting(false)
        .recipeModifiers(true, OpticalRecipeModifiers::parallel, OC_NON_PERFECT)
        .pattern(
            definition -> opticalPattern(definition, WAFER_STAGE)
                .where('L', COLLIMATING_LENS_BLOCK.get().installedAs(Profile.Z))
                .where('R', OPTICAL_RAIL_BASE.get().installedAs(Profile.Y))
                .where('a', COLLIMATING_LENS_BLOCK.get().installedAs(Profile.Y))
                .where('b', OPTICAL_RAIL_BASE.get().installedAs(Profile.X))
                .where('c', blocks(OPTICAL_BREADBOARD.get()))
                .where('d', KINEMATIC_MIRROR_MOUNT.get().installedAs(Profile.FRONT))
                .where('e', HIGH_REFLECTIVITY_MIRROR.get().installedAs(Profile.XY_NEG))
                .where('g', HIGH_REFLECTIVITY_MIRROR.get().installedAs(Profile.XY_POS))
                .where('h', PIEZO_FLEXURE_STAGE.get().installedAs(Profile.FRONT))
                .where('j', HIGH_REFLECTIVITY_MIRROR.get().installedAs(Profile.XZ_NEG))
                .where('m', HIGH_REFLECTIVITY_MIRROR.get().installedAs(Profile.XZ_POS))
                .where('I', orientedBlock(INPUT_PORT.getBlock(), BACK))
                .where(
                    'M', blocks(CLEANROOM_LITHOGRAPHY_CASING.get())
                        .and(abilities(PartAbility.INPUT_ENERGY).setExactLimit(1))
                        .and(autoAbilities(definition.getRecipeTypes(), false, false, true, true, true, true))
                        .and(autoAbilities(true, false, false))
                )
                .build()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> PROJECTION_STEPPER = machine(
        PROJECTION_STEPPER_RECIPES, ProjectionStepperMachine::new, CLEANROOM_LITHOGRAPHY_CASING
    )
        .tooltips(
            tips -> tips.intro("High-speed photomask wafer stepper")
                .component(EXPOSURE).component(PARALLEL)
        )
        .recipeModifiers(
            true, OpticalRecipeModifiers::parallel, OC_NON_PERFECT, ProjectionStepperMachine::continuousSpeed
        )
        .pattern(
            definition -> opticalPattern(definition, WAFER_STAGE)
                .where('L', COLLIMATING_LENS_BLOCK.get().installedAs(Profile.Y))
                .where('R', OPTICAL_RAIL_BASE.get().installedAs(Profile.X))
                .where('a', blocks(OPTICAL_BREADBOARD.get()))
                .where('b', KINEMATIC_MIRROR_MOUNT.get().installedAs(Profile.FRONT))
                .where('d', IRIS_DIAPHRAGM.get().installedAs(Profile.Y))
                .where('g', OBJECTIVE_BARREL.get().installedAs(Profile.Y))
                .where('h', PIEZO_FLEXURE_STAGE.get().installedAs(Profile.FRONT))
                .where('j', MOTORIZED_FILTER_WHEEL.get().installedAs(Profile.Y))
                .where('I', orientedBlock(INPUT_PORT.getBlock(), UP))
                .where(
                    'M', blocks(CLEANROOM_LITHOGRAPHY_CASING.get())
                        .and(abilities(PartAbility.INPUT_ENERGY).setExactLimit(1))
                        .and(abilities(OPTICAL_MASK).setExactLimit(1))
                        .and(autoAbilities(definition.getRecipeTypes(), false, false, true, true, true, true))
                        .and(autoAbilities(true, false, false))
                )
                .build()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> LASER_DIRECT_WRITER = machine(
        LASER_DIRECT_WRITER_RECIPES, LaserDirectWriterMachine::new, OPTICAL_ISOLATION_CASING
    )
        .tooltips(
            tips -> tips.intro("Maskless precision laser direct writing")
                .component(DIRECT).component(PARALLEL)
        )
        .recipeModifiers(true, LaserDirectWriterMachine::exactBand, OpticalRecipeModifiers::parallel, OC_NON_PERFECT)
        .pattern(
            definition -> opticalPattern(definition, WAFER_STAGE)
                .where('L', COLLIMATING_LENS_BLOCK.get().installedAs(Profile.Z))
                .where('R', OPTICAL_RAIL_BASE.get().installedAs(Profile.Z))
                .where('a', OPTICAL_RAIL_BASE.get().installedAs(Profile.X))
                .where('b', blocks(OPTICAL_BREADBOARD.get()))
                .where('g', OBJECTIVE_BARREL.get().installedAs(Profile.Y))
                .where('h', PIEZO_FLEXURE_STAGE.get().installedAs(Profile.FRONT))
                .where('m', HIGH_REFLECTIVITY_MIRROR.get().installedAs(Profile.YZ_NEG))
                .where('I', orientedBlock(INPUT_PORT.getBlock(), BACK))
                .where(
                    'M', blocks(OPTICAL_ISOLATION_CASING.get())
                        .and(abilities(PartAbility.INPUT_ENERGY).setExactLimit(1))
                        .and(autoAbilities(definition.getRecipeTypes(), false, false, true, true, true, true))
                        .and(autoAbilities(true, false, false))
                )
                .build()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> LASER_ANNEALING_FURNACE = machine(
        LASER_ANNEALING_FURNACE_RECIPES, OpticalWorkableMachine::new, LASER_CAVITY_CASING
    )
        .tooltips(tips -> tips.intro("Non-contact laser thermal annealing").component(PARALLEL))
        .recipeModifiers(true, OpticalRecipeModifiers::parallel, OC_NON_PERFECT)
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
                .where('V', BEAM_HOMOGENIZER.get().installedAs(Profile.IR))
                .where('g', OBJECTIVE_BARREL.get().installedAs(Profile.Y))
                .where('x', COOLED_BEAM_DUMP.get().installedAs(Profile.FRONT))
                .where('I', orientedBlock(INPUT_PORT.getBlock(), UP))
                .where(
                    'M', blocks(LASER_CAVITY_CASING.get())
                        .and(abilities(PartAbility.INPUT_ENERGY).setExactLimit(1))
                        .and(autoAbilities(definition.getRecipeTypes(), false, false, true, true, true, true))
                        .and(autoAbilities(true, false, false))
                )
                .build()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> PHOTOCHEMICAL_FLOW_CELL = machine(
        PHOTOCHEMICAL_FLOW_CELL_RECIPES, PhotochemicalFlowCellMachine::new, CLEANROOM_LITHOGRAPHY_CASING
    )
        .tooltips(
            tips -> tips.intro("Photon-driven continuous flow reactor")
                .component(FLOW_CELL).component(PARALLEL)
        )
        .recipeModifiers(true, OpticalRecipeModifiers::parallel, OC_NON_PERFECT)
        .pattern(definition -> {
            var casing = blocks(CLEANROOM_LITHOGRAPHY_CASING.get());
            return SFTChemicalMachines.dockingAssembly(opticalPattern(definition))
                .where('Q', blocks(OPTICAL_FRAME.get()))
                .where('V', BEAM_HOMOGENIZER.get().installedAs(Profile.GREEN))
                .where('Y', OPTICAL_QUARTZ_GLASS.get().installedAs(Profile.FLOW))
                .where('J', MOTORIZED_FILTER_WHEEL.get().installedAs(Profile.Y))
                .where('k', CRYSTAL_OVEN_MOUNT.get().installedAs(Profile.FRONT))
                .where('I', orientedBlock(INPUT_PORT.getBlock(), UP))
                .where('M', casing.and(autoAbilities(true, false, false)))
                .where('E', abilities(PartAbility.INPUT_ENERGY))
                .where('i', casing.and(abilities(PartAbility.IMPORT_ITEMS).setPreviewCount(1)))
                .where('o', casing.and(abilities(PartAbility.EXPORT_ITEMS).setPreviewCount(1)))
                .where('u', casing.and(abilities(PartAbility.IMPORT_FLUIDS).setPreviewCount(1)))
                .where('v', casing.and(abilities(PartAbility.EXPORT_FLUIDS).setPreviewCount(1)))
                .build();
        })
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> LASER_ZONE_REFINER = machine(
        LASER_ZONE_REFINER_RECIPES, LaserZoneRefinerMachine::new, OPTICAL_ISOLATION_CASING
    )
        .recipeType(FURNACE_RECIPES)
        .tooltips(
            tips -> tips.intro("Ultra-efficient focused beam smelting")
                .component(SMELTING, LaserZoneRefinerMachine.PARALLELS_PER_GROUP)
                .component(HEATING, OpticalBand.IR.label())
        )
        .recipeModifier(LaserZoneRefinerMachine::opticalHeating, true)
        .partAppearance(partCasing(OpticalMonitorMachine.class, CLEANROOM_LITHOGRAPHY_CASING))
        .pattern(
            definition -> opticalPattern(definition, INFRARED_FOCUS_RING)
                .where('R', OPTICAL_RAIL_BASE.get().installedAs(Profile.Y))
                .where('a', CRYSTAL_OVEN_MOUNT.get().installedAs(Profile.FRONT))
                .where('b', CRYSTAL_OVEN_MOUNT.get().installedAs(Profile.RIGHT))
                .where('d', IRIS_DIAPHRAGM.get().installedAs(Profile.Z))
                .where('h', PIEZO_FLEXURE_STAGE.get().installedAs(Profile.FRONT))
                .where('k', CRYSTAL_OVEN_MOUNT.get().installedAs(Profile.LEFT))
                .where('I', orientedBlock(INPUT_PORT.getBlock(), BACK))
                .where(
                    'M', blocks(OPTICAL_ISOLATION_CASING.get())
                        .and(autoAbilities(definition.getRecipeTypes(), false, false, true, true, true, true))
                        .and(autoAbilities(true, false, false))
                )
                .build()
        )
        .register();

    private SFTOpticalMachines() {}

    public static void init() {}

    private static PartAppearanceProvider partCasing(
        Class<? extends MultiblockPartMachine> type, BlockEntry<Block> casing
    ) {
        return (controller, part, side) -> type.isInstance(part) ? casing.getDefaultState() :
            controller.getDefinition().getAppearance().get();
    }

    private static MultiblockPatternBuilder opticalPattern(MultiblockMachineDefinition definition) {
        return MultiblockFileReader.start(definition)
            .where('@', controller(definition))
            .where('.', air())
            .where('A', blocks(OPTICAL_ISOLATION_CASING.get()))
            .where('B', blocks(LASER_CAVITY_CASING.get()))
            .where('W', blocks(CLEANROOM_LITHOGRAPHY_CASING.get()))
            .where('G', OPTICAL_QUARTZ_GLASS.get().installedAs(Profile.PLAIN))
            .where('N', orientedBlock(OPTICAL_MONITOR.getBlock(), FRONT));
    }

    private static MultiblockPatternBuilder opticalPattern(
        MultiblockMachineDefinition definition, BlockEntry<OpticalComponentBlock> tiles
    ) {
        var pattern = opticalPattern(definition);
        var block = tiles.get();
        // Digits refer to the original 3x3 positions, including the gap at 4 for rings.
        for (var tile : block.profile().getPossibleValues()) {
            pattern.where(Character.forDigit(Profile.TILES.indexOf(tile), 10), block.installedAs(tile));
        }
        return pattern;
    }

    private static MachineEntry<MachineDefinition> port(String id, IO io) {
        return REGISTRATE.machine(id, info -> new OpticalPortMachine(info, io))
            .tier(GTValues.UEV).rotationState(RotationState.ALL)
            .abilities(io == IO.IN ? INPUT_LIGHT : OUTPUT_LIGHT)
            .appearanceBlock(GTBlocks.MACHINE_CASING_UEV)
            .modelProperty(IS_FORMED, false)
            .modelProperty(PORT_MODE, Mode.OPEN)
            .model(OpticalMachineModels.port(SFTCore.id(id)))
            .tooltips(tips -> tips.component(SHUTTER))
            .register();
    }

    private static <M extends MultiblockControllerMachine> SFTMultiblockMachineBuilder<M> controllerBuilder(
        String id, MachineInstanceFactory<M> factory, BlockEntry<Block> casing
    ) {
        return REGISTRATE.multiblock(id, factory)
            .allowFlip(false)
            .appearanceBlock(casing)
            .model(OpticalMachineModels.controller(casing))
            .dynamicModel(model -> model.addDynamicRenderer(OpticalMachineRenderer::new));
    }

    private static SFTMultiblockMachineBuilder<OpticalRouterMachine> router(
        String id, MachineInstanceFactory<OpticalRouterMachine> factory, BlockEntry<Block> casing
    ) {
        return controllerBuilder(id, factory, casing)
            .rotationState(RotationState.ALL)
            .recipeType(DUMMY_RECIPES).noRecipeModifier()
            .modelProperty(IS_ACTIVE, false);
    }

    private static <M extends WorkableMultiblockMachine> SFTMultiblockMachineBuilder<M> machine(
        GTRecipeTypeEntry type, MachineInstanceFactory<M> factory, BlockEntry<Block> casing
    ) {
        return controllerBuilder(type.getId().getPath(), factory, casing)
            .rotationState(RotationState.NON_Y_AXIS).allowExtendedFacing(false)
            .recipeType(type);
    }
}
