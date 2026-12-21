package org.leodreamer.sftcore.common.data.machine;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.kinetics.KineticRecipeHelper;
import org.leodreamer.sftcore.api.kinetics.WorkableKineticMultiblockMachine;
import org.leodreamer.sftcore.api.pattern.MultiblockFileReader;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;
import org.leodreamer.sftcore.common.data.lang.TooltipEntry;
import org.leodreamer.sftcore.common.data.machine.ui.SFTMachineDisplays;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeModifiers;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes;
import org.leodreamer.sftcore.common.item.cepattern.CECompiledRecipe;
import org.leodreamer.sftcore.common.machine.multiblock.CommonFactoryMachine;
import org.leodreamer.sftcore.common.machine.multiblock.MechanicalBoxMachine;
import org.leodreamer.sftcore.common.machine.multiblock.MechanicalMinerMachine;
import org.leodreamer.sftcore.common.machine.multiblock.SFTPartAbility;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.CoilWorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.*;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;

import appeng.core.definitions.AEBlocks;
import com.glodblock.github.extendedae.common.EAESingletons;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.palettes.AllPaletteBlocks;
import mekanism.common.registries.MekanismBlocks;
import mekanism.generators.common.registries.GeneratorsBlocks;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.multiblock.Predicates.*;
import static com.gregtechceu.gtceu.common.data.GCYMBlocks.*;
import static com.gregtechceu.gtceu.common.data.GTBlocks.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.*;
import static org.leodreamer.sftcore.SFTCore.REGISTRATE;
import static org.leodreamer.sftcore.api.pattern.RelativeBlockInfo.orientedBlock;
import static org.leodreamer.sftcore.common.data.SFTBlocks.MULTI_FUNCTIONAL_CASING;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeModifiers.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class SFTMultiMachines {

    public static void init() {}

    public static final MachineEntry<MultiblockMachineDefinition> MECHANICAL_MINER = REGISTRATE
        .multiblock("mechanical_miner", MechanicalMinerMachine::new)
        .langValue("Mechanical Miner")
        .rotationState(RotationState.ALL)
        .transform(
            SFTMachineBuilders.tooltips(
                tips -> tips
                    .minimumSpeed(MechanicalMinerMachine.REQUIRED_RPM)
                    .entry(
                        TooltipEntry.PEACH, "Required stress: %s SU",
                        KineticRecipeHelper.format(MechanicalMinerMachine.REQUIRED_STRESS)
                    )
                    .entry(
                        TooltipEntry.MINT, "Mines %1$s blocks of a random ore every %2$s s",
                        MechanicalMinerMachine.ORES_PER_CYCLE, MechanicalMinerMachine.CYCLE_SECONDS
                    )
                    .idleStress()
            )
        )
        .recipeType(SFTRecipeTypes.MECHANICAL_MINER_RECIPES)
        .alwaysTryModifyRecipe(true)
        .appearanceBlock(AllBlocks.BRASS_CASING)
        .pattern(
            definition -> MultiblockFileReader.start(
                definition, RelativeDirection.BACK, RelativeDirection.UP, RelativeDirection.RIGHT
            )
                .where('B', controller(definition))
                .where(
                    'A', blocks(AllBlocks.BRASS_CASING.get())
                        .or(abilities(SFTPartAbility.INPUT_KINETIC).setMinGlobalLimited(1))
                        .or(abilities(PartAbility.EXPORT_ITEMS).setMinGlobalLimited(1))
                )
                .where('C', blocks(AllPaletteBlocks.FRAMED_GLASS.get()))
                .where('D', blocks(EAESingletons.FISHBIG))
                .where('E', blocks(MekanismBlocks.STEEL_CASING.get()))
                .where('F', orientedBlock(AllBlocks.GEARBOX.get(), RelativeDirection.RIGHT))
                .where('I', blocks(AllBlocks.RAILWAY_CASING.get()))
                .where('J', orientedBlock(AllBlocks.SHAFT.get(), RelativeDirection.UP))
                .where('K', orientedBlock(AllBlocks.LARGE_COGWHEEL.get(), RelativeDirection.FRONT))
                .where('L', orientedBlock(AllBlocks.MECHANICAL_DRILL.get(), RelativeDirection.DOWN))
                .where('O', blocks(AllBlocks.BRASS_CASING.get()))
                .where('Q', orientedBlock(AllBlocks.COGWHEEL.get(), RelativeDirection.FRONT))
                .where('T', orientedBlock(AllBlocks.SHAFT.get(), RelativeDirection.FRONT))
                .build()
        )
        .workableCasingModel(
            SFTCore.id("block/casings/solid/create_brass_casing"),
            SFTCore.id("block/machines/miner")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> FISHBIG_MAKER = REGISTRATE
        .multiblock("fishbig_maker", WorkableKineticMultiblockMachine::new)
        .rotationState(RotationState.ALL)
        .transform(
            SFTMachineBuilders.tooltips(
                tips -> tips
                    .entry(TooltipEntry.TEAL, "Use 1 or 2 kinetic input boxes to supply the required speed and stress")
                    .idleStress()
            )
        )
        .recipeType(SFTRecipeTypes.FISHBIG_MAKER_RECIPES)
        .appearanceBlock(GeneratorsBlocks.FISSION_REACTOR_CASING)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('R', controller(definition))
                .where(
                    'A',
                    blocks(GeneratorsBlocks.FISSION_REACTOR_CASING.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(
                            abilities(SFTPartAbility.INPUT_KINETIC)
                                .setMaxGlobalLimited(2)
                                .setMinGlobalLimited(1)
                        )
                )
                .where('B', blocks(GeneratorsBlocks.ROTATIONAL_COMPLEX.get()))
                .where('C', blocks(GeneratorsBlocks.TURBINE_CASING.get()))
                .where('D', blocks(GeneratorsBlocks.TURBINE_VENT.get()))
                .where('E', blocks(AllBlocks.RAILWAY_CASING.get()))
                .where('F', blocks(MekanismBlocks.STEEL_CASING.get()))
                .where('G', blocks(MekanismBlocks.SPS_CASING.get()))
                .where('H', blocks(GeneratorsBlocks.ELECTROMAGNETIC_COIL.get()))
                .where('I', blocks(MekanismBlocks.THERMAL_EVAPORATION_BLOCK.get()))
                .where('J', blocks(MekanismBlocks.ULTIMATE_INDUCTION_CELL.get()))
                .where('K', blocks(MekanismBlocks.TELEPORTER_FRAME.get()))
                .where('L', blocks(MekanismBlocks.DYNAMIC_TANK.get()))
                .where('M', blocks(GeneratorsBlocks.REACTOR_GLASS.get()))
                .where('O', blocks(MekanismBlocks.ULTIMATE_INDUCTION_PROVIDER.get()))
                .where('P', blocks(GeneratorsBlocks.FUSION_REACTOR_FRAME.get()))
                .where('S', blocks(GeneratorsBlocks.FISSION_FUEL_ASSEMBLY.get()))
                .where('T', blocks(GeneratorsBlocks.FUSION_REACTOR_PORT.get()))
                .build()
        )
        .workableCasingModel(
            SFTCore.id("block/casings/solid/mek_fission_reactor_casing"),
            GTCEu.id("block/multiblock/gcym/large_mixer")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> MECHANICAL_BOX = REGISTRATE
        .multiblock("mechanical_box", MechanicalBoxMachine::new)
        .rotationState(RotationState.ALL)
        .transform(
            SFTMachineBuilders.tooltips(
                tips -> tips
                    .tip("Runs several Create processing steps in a single operation")
                    .entry(
                        TooltipEntry.LILAC, "Insert a Create Encapsulation Pattern into the Mechanical Pattern Hatch"
                    )
                    .minimumSpeed(CECompiledRecipe.REQUIRED_RPM)
                    .entry(
                        TooltipEntry.PEACH, "Required stress: %s SU × sum of step multipliers",
                        KineticRecipeHelper.format(CECompiledRecipe.STRESS_PER_STEP)
                    )
                    .stressParallel()
            )
        )
        .recipeType(SFTRecipeTypes.MECHANICAL_BOX_RECIPES)
        .alwaysTryModifyRecipe(true)
        .appearanceBlock(AllBlocks.BRASS_CASING)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('Q', controller(definition))
                .where('A', blocks(AllBlocks.BRASS_CASING.get()))
                .where('B', blocks(AllPaletteBlocks.FRAMED_GLASS.get()))
                .where('C', blocks(AllBlocks.RAILWAY_CASING.get()))
                .where('D', blocks(AllBlocks.BRASS_BLOCK.get()))
                .where('E', blocks(AllBlocks.DEPOT.get()))
                .where('F', blocks(AllBlocks.BASIN.get()))
                .where('G', blocks(AllBlocks.MECHANICAL_PRESS.get()))
                .where('H', blocks(AllBlocks.MECHANICAL_MIXER.get()))
                .where('I', blocks(AllBlocks.MECHANICAL_ARM.get()))
                .where('J', blocks(AllBlocks.CRUSHING_WHEEL.get()))
                .where('K', blocks(AllBlocks.ENCASED_FLUID_PIPE.get()))
                .where('L', blocks(AllBlocks.BRASS_SCAFFOLD.get()))
                .where('M', blocks(AllBlocks.FLUID_PIPE.get()))
                .where('N', blocks(AllBlocks.BLAZE_BURNER.get()))
                .where('O', blocks(AllBlocks.FLUID_TANK.get()))
                .where(
                    'P',
                    blocks(AllBlocks.BRASS_CASING.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(abilities(SFTPartAbility.MECHANICAL_PATTERN_HATCH).setExactLimit(1))
                        .or(
                            abilities(SFTPartAbility.INPUT_KINETIC)
                                .setMaxGlobalLimited(2)
                                .setMinGlobalLimited(1)
                        )
                )
                .build()
        )
        .workableCasingModel(
            SFTCore.id("block/casings/solid/create_brass_casing"),
            GTCEu.id("block/multiblock/gcym/large_mixer")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> CRYSTAL_REACTOR = REGISTRATE
        .multiblock("crystal_reactor", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.NON_Y_AXIS)
        .transform(
            SFTMachineBuilders.tooltips(
                builder -> builder
                    .tip("Better than the Reaction Chamber")
                    .parallelizable()
            )
        )
        .appearanceBlock(CASING_STEEL_SOLID)
        .recipeType(SFTRecipeTypes.CRYSTAL_REACTION_RECIPES)
        .recipeModifiers(PARALLEL_HATCH, OC_NON_PERFECT)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('K', controller(definition))
                .where('S', blocks(AEBlocks.CHARGER.block()))
                .where('R', blocks(CASING_STEEL_SOLID.get()))
                .where(
                    'C',
                    blocks(CASING_STEEL_SOLID.get())
                        .setMinGlobalLimited(10)
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(autoAbilities(true, false, true))
                )
                .where('O', abilities(PartAbility.MUFFLER))
                .where('A', blocks(AEBlocks.QUARTZ_VIBRANT_GLASS.block()))
                .where('B', blocks(AEBlocks.QUARTZ_CLUSTER.block()))
                .where('H', blocks(CASING_ALUMINIUM_FROSTPROOF.get()))
                .build()
        )
        .workableCasingModel(
            GTCEu.id("block/casings/solid/machine_casing_solid_steel"),
            GTCEu.id("block/multiblock/gcym/large_mixer")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> LARGE_INSCRIBER = REGISTRATE
        .multiblock("large_inscriber", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.NON_Y_AXIS)
        .transform(
            SFTMachineBuilders.tooltips(
                builder -> builder
                    .tip("A large inscriber for advanced circuits")
                    .parallelizable()
            )
        )
        .recipeType(SFTRecipeTypes.LARGE_INSCRIBER)
        .recipeModifiers(PARALLEL_HATCH, OC_NON_PERFECT)
        .appearanceBlock(CASING_STEEL_SOLID)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('K', controller(definition))
                .where('X', blocks(AEBlocks.QUARTZ_VIBRANT_GLASS.block()))
                .where('S', blocks(AEBlocks.INSCRIBER.block()))
                .where('Z', blocks(MACHINE_CASING_MV.get()))
                .where(
                    'C',
                    blocks(CASING_STEEL_SOLID.get())
                        .setMinGlobalLimited(10)
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(autoAbilities(true, false, true))
                )
                .where('O', abilities(PartAbility.MUFFLER))
                .build()
        )
        .workableCasingModel(
            GTCEu.id("block/casings/solid/machine_casing_solid_steel"),
            GTCEu.id("block/multiblock/gcym/large_mixer")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> LARGE_MEKANISM_NUCLEAR_REACTOR = REGISTRATE
        .multiblock("large_mekanism_nuclear_reactor", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.NON_Y_AXIS)
        .generator(true)
        .recipeType(SFTRecipeTypes.MEKANISM_NUCLEAR_REACTION_RECIPES)
        .recipeModifiers(OC_PERFECT_SUBTICK, BATCH_MODE)
        .transform(
            SFTMachineBuilders.tooltips(
                builder -> builder
                    .tip("Extract energy from fuel thoroughly")
                    .perfectOverlock()
                    .allowLaser()
            )
        )
        .appearanceBlock(GeneratorsBlocks.FUSION_REACTOR_FRAME)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('L', controller(definition))
                .where(
                    'A',
                    blocks(GeneratorsBlocks.FUSION_REACTOR_FRAME.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(abilities(PartAbility.OUTPUT_LASER).setMaxGlobalLimited(1))
                        .or(abilities(SFTPartAbility.IMPORT_CHEMICALS))
                        .or(abilities(SFTPartAbility.EXPORT_CHEMICALS))
                )
                .where('C', blocks(FIREBOX_STEEL.get()))
                .where('B', blocks(GeneratorsBlocks.REACTOR_GLASS.get()))
                .where('E', blocks(GeneratorsBlocks.FISSION_FUEL_ASSEMBLY.get()))
                .where('F', frames(GTMaterials.BlackSteel))
                .where('G', blocks(COIL_CUPRONICKEL.get()))
                .where('H', blocks(LAMPS.get(DyeColor.GREEN).get()))
                .where('D', blocks(CASING_INVAR_HEATPROOF.get()))
                .build()
        )
        .workableCasingModel(
            SFTCore.id("block/casings/solid/mek_fusion_reactor_frame"),
            GTCEu.id("block/multiblock/generator/large_plasma_turbine")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> COMMON_MEKANISM_PROCESS_FACTORY = REGISTRATE
        .multiblock("common_mekanism_process_factory", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.ALL)
        .transform(
            SFTMachineBuilders.tooltips(
                tips -> tips
                    .tip("Combines several Mekanism processes in one multiblock")
                    .entry(TooltipEntry.LILAC, "Set the circuit number shown in JEI")
                    .parallelizable()
                    .halfPerfectOverlock()
            )
        )
        .recipeType(SFTRecipeTypes.MEKANISM_PROCESSING_RECIPES)
        .recipeModifiers(PARALLEL_HATCH, OC_HALF_PERFECT, BATCH_MODE)
        .appearanceBlock(MekanismBlocks.SPS_CASING)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('L', controller(definition))
                .where(
                    'A',
                    blocks(MekanismBlocks.SPS_CASING.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(autoAbilities(true, false, true))
                        .or(abilities(SFTPartAbility.IMPORT_CHEMICALS))
                        .or(abilities(SFTPartAbility.EXPORT_CHEMICALS))
                )
                .where('B', blocks(MekanismBlocks.SPS_CASING.get()))
                .where('C', blocks(MekanismBlocks.SUPERHEATING_ELEMENT.get()))
                .where('E', blocks(GeneratorsBlocks.REACTOR_GLASS.get()))
                .where('D', blocks(GeneratorsBlocks.ELECTROMAGNETIC_COIL.get()))
                .build()
        )
        .workableCasingModel(
            SFTCore.id("block/casings/solid/mek_sps_casing"),
            GTCEu.id("block/multiblock/fusion_reactor")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> COMMON_FACTORY = REGISTRATE
        .multiblock("common_factory", CommonFactoryMachine::new)
        .rotationState(RotationState.ALL)
        .recipeTypes(CommonFactoryMachine.AVAILABLE_RECIPES)
        .transform(
            SFTMachineBuilders.tooltips(
                builder -> builder
                    .entry(
                        TooltipEntry.LILAC, "The machine in the controller slot sets the recipe type and voltage tier"
                    )
                    .entry(TooltipEntry.SKY, "Use 1 or 2 energy hatches of the same tier as the machine")
                    .entry(TooltipEntry.ROSE, "Parallel limit: 4 with Cupronickel, plus 4 per higher coil tier")
                    .energyMultiplier(0.9)
                    .timeMultiplier(0.8)
                    .structureComeFrom("GregTech Leisure")
            )
        )
        .recipeModifiers(
            SFTRecipeModifiers::commonFactoryParallel,
            new SimpleMultiplierModifier(0.9, 0.8),
            BATCH_MODE,
            OC_NON_PERFECT
        )
        .appearanceBlock(MULTI_FUNCTIONAL_CASING)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('S', controller(definition))
                .where('C', heatingCoils())
                .where(
                    'A',
                    blocks(MULTI_FUNCTIONAL_CASING.get())
                        .setMinGlobalLimited(12)
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(abilities(PartAbility.MAINTENANCE).setExactLimit(1))
                )
                .build()
        )
        .workableCasingModel(
            SFTCore.id("block/casings/solid/multi_functional_casing"),
            GTCEu.id("block/multiblock/gcym/large_mixer")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> DESULFURIZER = REGISTRATE
        .multiblock("desulfurizer", WorkableElectricMultiblockMachine::new)
        .transform(
            SFTMachineBuilders.tooltips(
                builder -> builder
                    .tip("Desulfurize oil efficiently")
                    .parallelizable()
                    .halfPerfectOverlock()
            )
        )
        .rotationState(RotationState.ALL)
        .recipeType(SFTRecipeTypes.DESULFURIZE_RECIPES)
        .recipeModifiers(PARALLEL_HATCH, OC_HALF_PERFECT, BATCH_MODE)
        .appearanceBlock(CASING_STAINLESS_TURBINE)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('I', controller(definition))
                .where(
                    'A',
                    blocks(CASING_STAINLESS_TURBINE.get())
                        .setMinGlobalLimited(10)
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(autoAbilities(true, false, true))
                )
                .where('B', frames(GTMaterials.StainlessSteel))
                .where('C', blocks(CASING_INVAR_HEATPROOF.get()))
                .where('D', blocks(COIL_CUPRONICKEL.get()))
                .where('E', blocks(CASING_STAINLESS_TURBINE.get()))
                .where('F', blocks(CASING_STAINLESS_CLEAN.get()))
                .where('G', blocks(CASING_TITANIUM_PIPE.get()))
                .build()
        )
        .workableCasingModel(
            GTCEu.id("block/casings/mechanic/machine_casing_turbine_stainless_steel"),
            GTCEu.id("block/multiblock/large_chemical_reactor")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> HURRY_UP = REGISTRATE
        .multiblock("hurry_up", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.ALL)
        .transform(SFTMachineBuilders.tooltips(tips -> tips.tip("Craft Time Bottles and other acceleration items")))
        .recipeType(SFTRecipeTypes.HURRY_UP_RECIPES)
        .recipeModifiers(OC_NON_PERFECT)
        .appearanceBlock(TREATED_WOOD_PLANK)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('B', controller(definition))
                .where(
                    'A',
                    blocks(TREATED_WOOD_PLANK.get())
                        .setMinGlobalLimited(20)
                        .or(autoAbilities(definition.getRecipeTypes()))
                )
                .where('C', blocks(PLASTCRETE.get()))
                .where('D', blocks(CASING_ALUMINIUM_FROSTPROOF.get()))
                .build()
        )
        .workableCasingModel(
            GTCEu.id("block/treated_wood_planks"), GTCEu.id("block/multiblock/gcym/large_mixer")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> GREENHOUSE = REGISTRATE
        .multiblock("greenhouse", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.NON_Y_AXIS)
        .transform(
            SFTMachineBuilders.tooltips(
                builder -> builder
                    .tip("Hope our plants can grow well")
            )
        )
        .recipeType(SFTRecipeTypes.GREENHOUSE_RECIPES)
        .recipeModifiers(OC_NON_PERFECT, BATCH_MODE)
        .appearanceBlock(CASING_STEEL_SOLID)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('H', controller(definition))
                .where(
                    'A',
                    blocks(CASING_STEEL_SOLID.get())
                        .setMinGlobalLimited(25)
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(autoAbilities(true, false, false))
                )
                .where('B', blocks(CASING_TEMPERED_GLASS.get()))
                .where('C', blocks(CASING_STEEL_SOLID.get()))
                .where('D', blocks(Blocks.MUD))
                .where('E', blocks(CASING_GRATE.get()))
                .where('F', fluids(Fluids.WATER))
                .where('G', blocks(LAMPS.get(DyeColor.WHITE).get()))
                .build()
        )
        .workableCasingModel(
            GTCEu.id("block/casings/solid/machine_casing_solid_steel"),
            GTCEu.id("block/multiblock/gcym/large_mixer")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> LARGE_GREENHOUSE = REGISTRATE
        .multiblock("large_greenhouse", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.NON_Y_AXIS)
        .recipeType(SFTRecipeTypes.GREENHOUSE_RECIPES)
        .recipeModifiers(PARALLEL_HATCH, GCYM_MACHINE_REDUCE, OC_HALF_PERFECT, BATCH_MODE)
        .tooltips(
            SFTTooltipsBuilder.of()
                .parallelizable()
                .availableTypes(SFTRecipeTypes.GREENHOUSE_RECIPES)
                .gcymReduce()
                .halfPerfectOverlock()
                .list()
        )
        .appearanceBlock(CASING_STAINLESS_CLEAN)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('I', controller(definition))
                .where(
                    'A',
                    blocks(CASING_STAINLESS_CLEAN.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(autoAbilities(true, false, true))
                )
                .where('B', blocks(PLASTCRETE.get()))
                .where('C', blocks(CLEANROOM_GLASS.get()))
                .where('D', blocks(CASING_STAINLESS_CLEAN.get()))
                .where('E', blocks(Blocks.MOSS_BLOCK))
                .where('F', blocks(FILTER_CASING.get()))
                .where('G', blocks(LAMPS.get(DyeColor.WHITE).get()))
                .where('H', frames(GTMaterials.StainlessSteel))
                .build()
        )
        .workableCasingModel(
            GTCEu.id("block/casings/solid/machine_casing_clean_stainless_steel"),
            GTCEu.id("block/multiblock/gcym/large_mixer")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> OIL_DRILLING_RIG = REGISTRATE
        .multiblock("oil_drilling_rig", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.NON_Y_AXIS)
        .transform(
            SFTMachineBuilders.tooltips(
                builder -> builder
                    .tip("Well, this isn't exactly eco-friendly...")
                    .parallelizable()
            )
        )
        .recipeType(SFTRecipeTypes.OIL_DRILLING_RECIPES)
        .recipeModifiers(PARALLEL_HATCH, OC_NON_PERFECT, BATCH_MODE)
        .appearanceBlock(CASING_STEEL_SOLID)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('C', controller(definition))
                .where(
                    'A',
                    blocks(CASING_STEEL_SOLID.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(autoAbilities(true, false, true))
                )
                .where('B', frames(GTMaterials.Steel))
                .build()
        )
        .workableCasingModel(
            GTCEu.id("block/casings/solid/machine_casing_solid_steel"),
            GTCEu.id("block/multiblock/gcym/large_mixer")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> LARGE_GAS_COLLECTOR = REGISTRATE
        .multiblock("large_gas_collector", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.NON_Y_AXIS)
        .recipeType(SFTRecipeTypes.LARGE_GAS_COLLECTOR_RECIPES)
        .recipeModifiers(SFTRecipeModifiers::infiniteParallel, OC_NON_PERFECT, BATCH_MODE)
        .appearanceBlock(CASING_STRESS_PROOF)
        .transform(
            SFTMachineBuilders.tooltips(
                builder -> builder
                    .tip("Collect gases anywhere")
                    .infiniteParallel()
            )
        )
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('H', controller(definition))
                .where('A', blocks(CASING_STRESS_PROOF.get()))
                .where('E', blocks(CASING_STEEL_PIPE.get()))
                .where('I', blocks(CASING_EXTREME_ENGINE_INTAKE.get()))
                .where('J', blocks(FILTER_CASING.get()))
                .where(
                    'G',
                    blocks(CASING_STRESS_PROOF.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(abilities(PartAbility.MAINTENANCE).setExactLimit(1))
                )
                .where('K', blocks(CASING_ALUMINIUM_FROSTPROOF.get()))
                .where('L', blocks(CASING_STAINLESS_CLEAN.get()))
                .where('M', blocks(CASING_LAMINATED_GLASS.get()))
                .build()
        )
        .workableCasingModel(
            GTCEu.id("block/casings/gcym/stress_proof_casing"),
            GTCEu.id("block/multiblock/gcym/large_mixer")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> SEMICONDUCTOR_BLAST_FURNACE = REGISTRATE
        .multiblock("semiconductor_blast_furnace", CoilWorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.ALL)
        .recipeType(SFTRecipeTypes.SEMICONDUCTOR_BLAST_RECIPES)
        .recipeModifiers(PARALLEL_HATCH, GTRecipeModifiers::ebfOverclock, BATCH_MODE)
        .appearanceBlock(CASING_HIGH_TEMPERATURE_SMELTING)
        .transform(
            SFTMachineBuilders.tooltips(
                builder -> builder
                    .tip("A specialist in semiconductor production")
                    .parallelizable()
                    .ebf()
            )
        )
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('G', controller(definition))
                .where(
                    'A',
                    blocks(CASING_HIGH_TEMPERATURE_SMELTING.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(autoAbilities(true, false, true))
                )
                .where('B', blocks(CASING_HIGH_TEMPERATURE_SMELTING.get()))
                .where('D', heatingCoils())
                .where('F', abilities(PartAbility.MUFFLER))
                .where('J', blocks(CASING_LASER_SAFE_ENGRAVING.get()))
                .where('K', blocks(CLEANROOM_GLASS.get()))
                .where('L', blocks(FILTER_CASING.get()))
                .where('N', blocks(COMPUTER_HEAT_VENT.get()))
                .build()
        )
        .transform(SFTMachineBuilders.recoverAsh())
        .workableCasingModel(
            GTCEu.id("block/casings/gcym/high_temperature_smelting_casing"),
            GTCEu.id("block/multiblock/gcym/large_mixer")
        )
        .additionalDisplay(SFTMachineDisplays.ebfCoilDisplay)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> LARGE_CRACKER = REGISTRATE
        .multiblock("large_cracker", CoilWorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.ALL)
        .recipeType(GTRecipeTypes.CRACKING_RECIPES)
        .recipeModifiers(
            PARALLEL_HATCH,
            BATCH_MODE,
            SFTRecipeModifiers::largeCrackerOverclock,
            OC_HALF_PERFECT,
            GCYM_MACHINE_REDUCE
        )
        .transform(
            SFTMachineBuilders.tooltips(
                builder -> builder
                    .parallelizable()
                    .availableTypes(GTRecipeTypes.CRACKING_RECIPES)
                    .entry(
                        TooltipEntry.CORAL,
                        "Coil discount: Each tier above Cupronickel cuts base power and duration by 10%%"
                    )
                    .gcymReduce()
                    .halfPerfectOverlock()
            )
        )
        .appearanceBlock(CASING_STAINLESS_CLEAN)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('H', controller(definition))
                .where(
                    'A',
                    blocks(CASING_STAINLESS_CLEAN.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(autoAbilities(true, false, true))
                )
                .where('B', blocks(CASING_STAINLESS_TURBINE.get()))
                .where('C', frames(GTMaterials.StainlessSteel))
                .where('D', blocks(CASING_STAINLESS_CLEAN.get()))
                .where('E', heatingCoils())
                .where('F', abilities(PartAbility.MUFFLER))
                .where('G', blocks(CASING_TEMPERED_GLASS.get()))
                .build()
        )
        .transform(SFTMachineBuilders.recoverAsh())
        .workableCasingModel(
            GTCEu.id("block/casings/solid/machine_casing_clean_stainless_steel"),
            GTCEu.id("block/multiblock/cracking_unit")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> CHEMICAL_FACTORY = REGISTRATE
        .multiblock("chemical_factory", CoilWorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.ALL)
        .recipeType(GTRecipeTypes.LARGE_CHEMICAL_RECIPES)
        .recipeModifiers(
            PARALLEL_HATCH,
            OC_PERFECT_SUBTICK,
            DEFAULT_ENVIRONMENT_REQUIREMENT,
            BATCH_MODE,
            MEGA_COIL_MACHINE_REDUCE
        )
        .tooltips(
            SFTTooltipsBuilder.of()
                .parallelizable()
                .availableTypes(GTRecipeTypes.LARGE_CHEMICAL_RECIPES)
                .megaReduceWithCoil()
                .perfectOverlock()
                .allowLaser()
                .list()
        )
        .appearanceBlock(CASING_PTFE_INERT)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('N', controller(definition))
                .where(
                    'A',
                    blocks(CASING_PTFE_INERT.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(autoAbilities(true, false, true))
                        .or(abilities(PartAbility.INPUT_LASER).setMaxGlobalLimited(1))
                )
                .where('B', blocks(CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                .where('C', blocks(CASING_LAMINATED_GLASS.get()))
                .where('D', heatingCoils())
                .where('F', blocks(CASING_REACTION_SAFE.get()))
                .where('G', blocks(CASING_STAINLESS_CLEAN.get()))
                .where('H', blocks(CASING_PTFE_INERT.get()))
                .build()
        )
        .additionalDisplay(SFTMachineDisplays.simpleCoilDisplay)
        .workableCasingModel(
            GTCEu.id("block/casings/solid/machine_casing_inert_ptfe"),
            GTCEu.id("block/multiblock/large_chemical_reactor")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> MEGA_ALLOY_BLAST_SMELTER = REGISTRATE
        .multiblock("mega_alloy_blast_smelter", CoilWorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.ALL)
        .recipeModifiers(
            PARALLEL_HATCH,
            BATCH_MODE,
            GTRecipeModifiers::ebfOverclock,
            GCYM_MACHINE_REDUCE,
            MEGA_COIL_MACHINE_REDUCE
        )
        .recipeType(GCYMRecipeTypes.ALLOY_BLAST_RECIPES)
        .tooltips(
            SFTTooltipsBuilder.of()
                .parallelizable()
                .availableTypes(GCYMRecipeTypes.ALLOY_BLAST_RECIPES)
                .ebf()
                .gcymReduce()
                .megaReduceWithCoil()
                .allowLaser()
                .list()
        )
        .appearanceBlock(GCYMBlocks.CASING_HIGH_TEMPERATURE_SMELTING)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('O', controller(definition))
                .where(
                    'A',
                    blocks(CASING_HIGH_TEMPERATURE_SMELTING.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(autoAbilities(true, false, true))
                        .or(abilities(PartAbility.INPUT_LASER).setMaxGlobalLimited(1))
                )
                .where('B', blocks(CASING_HIGH_TEMPERATURE_SMELTING.get()))
                .where('C', blocks(HEAT_VENT.get()))
                .where('D', blocks(FIREBOX_TUNGSTENSTEEL.get()))
                .where('E', blocks(CASING_TUNGSTENSTEEL_PIPE.get()))
                .where('F', blocks(CASING_TITANIUM_PIPE.get()))
                .where('G', blocks(FIREBOX_STEEL.get()))
                .where('H', blocks(CASING_EXTREME_ENGINE_INTAKE.get()))
                .where('I', blocks(FUSION_GLASS.get()))
                .where('J', heatingCoils())
                .where('K', air())
                .where('L', blocks(FUSION_CASING.get()))
                .where('M', frames(GTMaterials.NaquadahAlloy))
                .where('N', blocks(SUPERCONDUCTING_COIL.get()))
                .where('P', abilities(PartAbility.MUFFLER))
                .build()
        )
        .transform(SFTMachineBuilders.recoverAsh())
        .additionalDisplay(SFTMachineDisplays.ebfCoilDisplay)
        .workableCasingModel(
            GTCEu.id("block/casings/gcym/high_temperature_smelting_casing"),
            GTCEu.id("block/multiblock/gcym/blast_alloy_smelter")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> ORE_PROCESSOR = REGISTRATE
        .multiblock("ore_processor", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.NON_Y_AXIS)
        .recipeType(SFTRecipeTypes.ORE_PROCESSING)
        .recipeModifiers(SFTRecipeModifiers::infiniteParallel, OC_NON_PERFECT, BATCH_MODE)
        .appearanceBlock(CASING_STAINLESS_TURBINE)
        .transform(
            SFTMachineBuilders.tooltips(
                builder -> builder
                    .tip("Break Everything. Reconstruct Everything.")
                    .infiniteParallel()
                    .allowLaser()
            )
        )
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('P', controller(definition))
                .where('A', blocks(CASING_LAMINATED_GLASS.get()))
                .where(
                    'B', blocks(CASING_STAINLESS_TURBINE.get())
                        .or(autoAbilities(definition.getRecipeTypes()))
                        .or(autoAbilities(true, false, false))
                        .or(abilities(PartAbility.INPUT_LASER).setMaxGlobalLimited(1))
                )
                .where('C', blocks(CASING_NONCONDUCTING.get()))
                .where('D', blocks(CASING_SECURE_MACERATION.get()))
                .where('E', blocks(CASING_TUNGSTENSTEEL_GEARBOX.get()))
                .where('H', blocks(CRUSHING_WHEELS.get()))
                .where('J', blocks(CASING_VIBRATION_SAFE.get()))
                .where('L', blocks(CASING_STAINLESS_TURBINE.get()))
                .where('M', abilities(PartAbility.MUFFLER))
                .where('O', blocks(CASING_WATERTIGHT.get()))
                .where('Q', blocks(CASING_SHOCK_PROOF.get()))
                .where('T', blocks(CASING_STEEL_PIPE.get()))
                .where('U', blocks(COMPUTER_HEAT_VENT.get()))
                .where('W', fluids(Fluids.WATER))
                .build()
        )
        .workableCasingModel(
            GTCEu.id("block/casings/mechanic/machine_casing_turbine_stainless_steel"),
            GTCEu.id("block/multiblock/gcym/large_mixer")
        )
        .register();
}
