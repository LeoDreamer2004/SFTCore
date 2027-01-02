package org.leodreamer.sftcore.common.data.machine;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.machine.expandable.ExpandablePattern;
import org.leodreamer.sftcore.api.machine.kinetics.WorkableKineticMultiblockMachine;
import org.leodreamer.sftcore.api.machine.pattern.MultiblockFileReader;
import org.leodreamer.sftcore.api.machine.pattern.RelativeBlockInfo;
import org.leodreamer.sftcore.client.renderer.CrystalReactorRenderer;
import org.leodreamer.sftcore.client.renderer.LargeFusionReactorRenderer;
import org.leodreamer.sftcore.client.renderer.LargeImplosionCompressorRenderer;
import org.leodreamer.sftcore.client.renderer.OpticalMachineRenderer;
import org.leodreamer.sftcore.client.renderer.PulsedPhaseTransitionRenderer;
import org.leodreamer.sftcore.common.block.OpticalComponentBlock.Profile;
import org.leodreamer.sftcore.common.data.lang.TooltipEntry;
import org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines;
import org.leodreamer.sftcore.common.data.machine.ui.SFTMachineDisplays;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeModifiers;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes;
import org.leodreamer.sftcore.common.item.cepattern.CECompiledRecipe;
import org.leodreamer.sftcore.common.machine.multiblock.AdvancedAssemblyLineMachine;
import org.leodreamer.sftcore.common.machine.multiblock.CommonFactoryMachine;
import org.leodreamer.sftcore.common.machine.multiblock.FusionGeneratorMachine;
import org.leodreamer.sftcore.common.machine.multiblock.LargeFusionReactorMachine;
import org.leodreamer.sftcore.common.machine.multiblock.LargeImplosionCompressorMachine;
import org.leodreamer.sftcore.common.machine.multiblock.MechanicalBoxMachine;
import org.leodreamer.sftcore.common.machine.multiblock.MechanicalMinerMachine;
import org.leodreamer.sftcore.common.machine.multiblock.PrecisionCircuitFabricationLineMachine;
import org.leodreamer.sftcore.common.machine.multiblock.PulsedPhaseTransitionMachine;
import org.leodreamer.sftcore.common.machine.multiblock.RollToRollPrinterMachine;
import org.leodreamer.sftcore.common.machine.multiblock.SFTPartAbility;
import org.leodreamer.sftcore.common.machine.multiblock.optical.OpticalWorkableMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine;
import org.leodreamer.sftcore.integration.Integrations;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.CoilWorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.Predicates;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.*;
import com.gregtechceu.gtceu.common.data.models.GTMachineModels;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.FusionReactorMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;

import appeng.core.definitions.AEBlocks;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.palettes.AllPaletteBlocks;
import mekanism.common.registries.MekanismBlocks;
import mekanism.generators.common.registries.GeneratorsBlocks;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.multiblock.Predicates.*;
import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;
import static com.gregtechceu.gtceu.common.data.GCYMBlocks.*;
import static com.gregtechceu.gtceu.common.data.GTBlocks.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.*;
import static org.leodreamer.sftcore.api.machine.pattern.RelativeBlockInfo.orientedBlock;
import static org.leodreamer.sftcore.api.registry.SFTMultiblockMachineBuilder.*;
import static org.leodreamer.sftcore.api.registry.SFTRegistrate.REGISTRATE;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeModifiers.*;
import static org.leodreamer.sftcore.common.machine.multiblock.RollToRollPrinterMachine.MAX_STATIONS;
import static org.leodreamer.sftcore.common.machine.multiblock.RollToRollPrinterMachine.PRINT_HEAD;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class SFTMultiMachines {

    public static void init() {}

    public static final MachineEntry<MultiblockMachineDefinition> MECHANICAL_MINER = REGISTRATE
        .multiblock("mechanical_miner", MechanicalMinerMachine::new)
        .lang("Mechanical Miner")
        .rotationState(RotationState.ALL)
        .tooltips(
            tips -> tips
                .minimumSpeed(MechanicalMinerMachine.REQUIRED_RPM)
                .requiredStress(MechanicalMinerMachine.REQUIRED_STRESS)
                .entry(
                    TooltipEntry.MINT, "Mines %1$s blocks of a random ore every %2$s s",
                    MechanicalMinerMachine.ORES_PER_CYCLE, MechanicalMinerMachine.CYCLE_SECONDS
                )
        )
        .recipeType(SFTRecipeTypes.MECHANICAL_MINER_RECIPES)
        .alwaysTryModifyRecipe(true)
        .appearanceBlock(AllBlocks.BRASS_CASING)
        .pattern(
            definition -> MultiblockFileReader.start(definition, BACK, UP, RIGHT)
                .where('B', controller(definition))
                .where(
                    'A', blocks(AllBlocks.BRASS_CASING.get())
                        .and(abilities(SFTPartAbility.INPUT_KINETIC).setMinGlobalLimited(1))
                        .and(abilities(PartAbility.EXPORT_ITEMS).setMinGlobalLimited(1))
                )
                .where('C', blocks(AllPaletteBlocks.FRAMED_GLASS.get()))
                .where('D', blocks(DEEPSEEK_DOLL.get()))
                .where('E', blocks(MekanismBlocks.STEEL_CASING.get()))
                .where('F', orientedBlock(AllBlocks.GEARBOX.get(), RIGHT))
                .where('I', blocks(AllBlocks.RAILWAY_CASING.get()))
                .where('J', orientedBlock(AllBlocks.SHAFT.get(), UP))
                .where('K', orientedBlock(AllBlocks.LARGE_COGWHEEL.get(), FRONT))
                .where('L', orientedBlock(AllBlocks.MECHANICAL_DRILL.get(), DOWN))
                .where('O', blocks(AllBlocks.BRASS_CASING.get()))
                .where('Q', orientedBlock(AllBlocks.COGWHEEL.get(), FRONT))
                .where('T', orientedBlock(AllBlocks.SHAFT.get(), FRONT))
                .build()
        )
        .workableCasingModel(SFTCore.id("block/casings/create_brass_casing"), MINER_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> WHALE_CULTIVATION_TANK = REGISTRATE
        .multiblock("fishbig_maker", WorkableKineticMultiblockMachine::new)
        .lang("Whale Cultivation Tank")
        .rotationState(RotationState.ALL)
        .tooltips(
            tips -> tips
                .entry(TooltipEntry.TEAL, "Use 1 or 2 kinetic input boxes to supply the required speed and stress")
        )
        .recipeType(SFTRecipeTypes.WHALE_CULTIVATION_RECIPES)
        .recipeModifiers(true, BATCH_MODE)
        .appearanceBlock(GeneratorsBlocks.FISSION_REACTOR_CASING)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('R', controller(definition))
                .where(
                    'A',
                    blocks(GeneratorsBlocks.FISSION_REACTOR_CASING.get())
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(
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
        .workableCasingModel(SFTCore.id("block/casings/mek_fission_reactor_casing"), GCYM_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> MECHANICAL_BOX = REGISTRATE
        .multiblock("mechanical_box", MechanicalBoxMachine::new)
        .rotationState(RotationState.ALL)
        .tooltips(
            tips -> tips
                .tip("Runs several Create processing steps in a single operation")
                .entry(
                    TooltipEntry.LILAC, "Insert a Create Encapsulation Pattern into the Mechanical Pattern Hatch"
                )
                .minimumSpeed(CECompiledRecipe.REQUIRED_RPM)
                .requiredStress(MechanicalBoxMachine.REQUIRED_STRESS)
                .stressParallel()
        )
        .recipeType(SFTRecipeTypes.MECHANICAL_BOX_RECIPES)
        .recipeModifiers(true, SFTRecipeModifiers::stressParallel, BATCH_MODE)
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
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(abilities(SFTPartAbility.MECHANICAL_PATTERN_HATCH).setExactLimit(1))
                        .and(
                            abilities(SFTPartAbility.INPUT_KINETIC)
                                .setMaxGlobalLimited(2)
                                .setMinGlobalLimited(1)
                        )
                )
                .build()
        )
        .workableCasingModel(SFTCore.id("block/casings/create_brass_casing"), GCYM_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> CRYSTAL_REACTOR = REGISTRATE
        .multiblock("crystal_reactor", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.NON_Y_AXIS)
        .tooltips(
            tips -> tips
                .tip("Better than the Reaction Chamber")
                .parallelizable()
        )
        .appearanceBlock(CASING_STEEL_SOLID)
        .recipeType(SFTRecipeTypes.CRYSTAL_REACTION_RECIPES)
        .recipeModifiers(PARALLEL_HATCH, OC_NON_PERFECT, BATCH_MODE)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('K', controller(definition))
                .where('S', blocks(AEBlocks.CHARGER.block()))
                .where('R', blocks(CASING_STEEL_SOLID.get()))
                .where(
                    'C',
                    blocks(CASING_STEEL_SOLID.get())
                        .setMinGlobalLimited(10)
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(autoAbilities(true, false, true))
                )
                .where('O', abilities(PartAbility.MUFFLER))
                .where('A', blocks(AEBlocks.QUARTZ_VIBRANT_GLASS.block()))
                .where('B', blocks(AEBlocks.QUARTZ_CLUSTER.block()))
                .where('H', blocks(CASING_ALUMINIUM_FROSTPROOF.get()))
                .build()
        )
        .workableCasingModel(GCYM_FACING)
        .dynamicModel(model -> model.addDynamicRenderer(CrystalReactorRenderer::new))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> LARGE_INSCRIBER = REGISTRATE
        .multiblock("large_inscriber", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.NON_Y_AXIS)
        .tooltips(
            tips -> tips
                .tip("A large inscriber for advanced circuits")
                .parallelizable()
        )
        .recipeType(SFTRecipeTypes.LARGE_INSCRIBER)
        .recipeModifiers(PARALLEL_HATCH, OC_NON_PERFECT, BATCH_MODE)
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
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(autoAbilities(true, false, true))
                )
                .where('O', abilities(PartAbility.MUFFLER))
                .build()
        )
        .workableCasingModel(GCYM_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> LARGE_MEKANISM_NUCLEAR_REACTOR = REGISTRATE
        .multiblock("large_mekanism_nuclear_reactor", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.NON_Y_AXIS)
        .generator(true)
        .recipeType(SFTRecipeTypes.MEKANISM_NUCLEAR_REACTION_RECIPES)
        .recipeModifiers(OC_PERFECT_SUBTICK, BATCH_MODE)
        .tooltips(
            tips -> tips
                .tip("Extract energy from fuel thoroughly")
                .perfectOverlock()
                .allowLaser()
        )
        .appearanceBlock(GeneratorsBlocks.FUSION_REACTOR_FRAME)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('L', controller(definition))
                .where(
                    'A',
                    blocks(GeneratorsBlocks.FUSION_REACTOR_FRAME.get())
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(abilities(PartAbility.OUTPUT_LASER).setMaxGlobalLimited(1))
                        .and(abilities(SFTPartAbility.IMPORT_CHEMICALS))
                        .and(abilities(SFTPartAbility.EXPORT_CHEMICALS))
                )
                .where('B', blocks(GeneratorsBlocks.REACTOR_GLASS.get()))
                .where('D', blocks(GeneratorsBlocks.FISSION_REACTOR_CASING.get()))
                .where('E', blocks(GeneratorsBlocks.FISSION_FUEL_ASSEMBLY.get()))
                .where('F', blocks(GeneratorsBlocks.FUSION_REACTOR_FRAME.get()))
                .where('G', blocks(COIL_CUPRONICKEL.get()))
                .where('H', blocks(LAMPS.get(DyeColor.GREEN).get()))
                .where('R', blocks(GeneratorsBlocks.CONTROL_ROD_ASSEMBLY.get()))
                .build()
        )
        .workableCasingModel(SFTCore.id("block/casings/mek_fusion_reactor_frame"), PLASMA_TURBINE_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> COMMON_MEKANISM_PROCESS_FACTORY = REGISTRATE
        .multiblock("common_mekanism_process_factory", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.ALL)
        .tooltips(
            tips -> tips
                .tip("Combines several Mekanism processes in one multiblock")
                .parallelizable()
                .halfPerfectOverlock()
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
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(autoAbilities(true, false, true))
                        .and(abilities(SFTPartAbility.IMPORT_CHEMICALS))
                        .and(abilities(SFTPartAbility.EXPORT_CHEMICALS))
                )
                .where('B', blocks(MekanismBlocks.SPS_CASING.get()))
                .where('C', blocks(MekanismBlocks.SUPERHEATING_ELEMENT.get()))
                .where('E', blocks(GeneratorsBlocks.REACTOR_GLASS.get()))
                .where('D', blocks(GeneratorsBlocks.ELECTROMAGNETIC_COIL.get()))
                .build()
        )
        .workableCasingModel(SFTCore.id("block/casings/mek_sps_casing"), FUSION_REACTOR_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> COMMON_FACTORY = REGISTRATE
        .multiblock("common_factory", CommonFactoryMachine::new)
        .rotationState(RotationState.ALL)
        .recipeTypes(CommonFactoryMachine.AVAILABLE_RECIPES)
        .tooltips(
            tips -> tips
                .entry(TooltipEntry.LILAC, "The machine in the controller slot sets the recipe type and voltage tier")
                .entry(TooltipEntry.SKY, "Use 1 or 2 energy hatches of the same tier as the machine")
                .entry(TooltipEntry.ROSE, "Parallel limit: 4 with Cupronickel, plus 4 per higher coil tier")
                .energyMultiplier(0.9)
                .timeMultiplier(0.8)
                .structureComeFrom(Integrations.GTL_NAME)
        )
        .recipeModifiers(
            SFTRecipeModifiers::commonFactoryParallel,
            new SimpleMultiplierModifier(0.9, 0.8),
            OC_NON_PERFECT,
            BATCH_MODE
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
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(autoAbilities(true, false, false))
                )
                .build()
        )
        .workableCasingModel(GCYM_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> DESULFURIZER = REGISTRATE
        .multiblock("desulfurizer", WorkableElectricMultiblockMachine::new)
        .tooltips(
            tips -> tips
                .tip("Desulfurize oil efficiently")
                .parallelizable()
                .halfPerfectOverlock()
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
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(autoAbilities(true, false, true))
                )
                .where('B', frames(GTMaterials.StainlessSteel))
                .where('C', blocks(CASING_INVAR_HEATPROOF.get()))
                .where('D', blocks(COIL_CUPRONICKEL.get()))
                .where('E', blocks(CASING_STAINLESS_TURBINE.get()))
                .where('F', blocks(CASING_STAINLESS_CLEAN.get()))
                .where('G', blocks(CASING_TITANIUM_PIPE.get()))
                .build()
        )
        .workableCasingModel(CHEMICAL_REACTOR_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> HURRY_UP = REGISTRATE
        .multiblock("hurry_up", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.ALL)
        .recipeType(SFTRecipeTypes.HURRY_UP_RECIPES)
        .recipeModifiers(OC_NON_PERFECT, BATCH_MODE)
        .appearanceBlock(TREATED_WOOD_PLANK)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('B', controller(definition))
                .where(
                    'A',
                    blocks(TREATED_WOOD_PLANK.get())
                        .setMinGlobalLimited(20)
                        .and(autoAbilities(definition.getRecipeTypes()))
                )
                .where('C', blocks(PLASTCRETE.get()))
                .where('D', blocks(CASING_ALUMINIUM_FROSTPROOF.get()))
                .build()
        )
        .workableCasingModel(GCYM_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> GREENHOUSE = REGISTRATE
        .multiblock("greenhouse", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.NON_Y_AXIS)
        .tooltips(tips -> tips.tip("Hope our plants can grow well"))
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
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(autoAbilities(true, false, false))
                )
                .where('B', blocks(CASING_TEMPERED_GLASS.get()))
                .where('C', blocks(CASING_STEEL_SOLID.get()))
                .where('D', blocks(Blocks.MUD))
                .where('E', blocks(CASING_GRATE.get()))
                .where('F', fluids(Fluids.WATER))
                .where('G', blocks(LAMPS.get(DyeColor.WHITE).get()))
                .build()
        )
        .workableCasingModel(GCYM_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> LARGE_GREENHOUSE = REGISTRATE
        .multiblock("large_greenhouse", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.NON_Y_AXIS)
        .recipeType(SFTRecipeTypes.GREENHOUSE_RECIPES)
        .recipeModifiers(PARALLEL_HATCH, GCYM_MACHINE_REDUCE, OC_HALF_PERFECT, BATCH_MODE)
        .tooltips(
            tips -> tips
                .parallelizable()
                .availableTypes(SFTRecipeTypes.GREENHOUSE_RECIPES)
                .gcymReduce()
                .halfPerfectOverlock()
        )
        .appearanceBlock(CASING_STAINLESS_CLEAN)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('I', controller(definition))
                .where(
                    'A',
                    blocks(CASING_STAINLESS_CLEAN.get())
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(autoAbilities(true, false, true))
                )
                .where('B', blocks(PLASTCRETE.get()))
                .where('C', blocks(CLEANROOM_GLASS.get()))
                .where('D', blocks(CASING_STAINLESS_CLEAN.get()))
                .where('E', blocks(Blocks.MOSS_BLOCK))
                .where('F', blocks(FILTER_CASING.get()))
                .where('G', blocks(LAMPS.get(DyeColor.WHITE).get()))
                .where('W', fluids(Fluids.WATER))
                .build()
        )
        .workableCasingModel(GCYM_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> OIL_DRILLING_RIG = REGISTRATE
        .multiblock("oil_drilling_rig", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.NON_Y_AXIS)
        .tooltips(
            tips -> tips
                .tip("Well, this isn't exactly eco-friendly...")
                .parallelizable()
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
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(autoAbilities(true, false, true))
                )
                .where('B', frames(GTMaterials.Steel))
                .build()
        )
        .workableCasingModel(GCYM_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> LARGE_GAS_COLLECTOR = REGISTRATE
        .multiblock("large_gas_collector", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.NON_Y_AXIS)
        .recipeType(SFTRecipeTypes.LARGE_GAS_COLLECTOR_RECIPES)
        .recipeModifiers(SFTRecipeModifiers::infiniteParallel, OC_NON_PERFECT, BATCH_MODE)
        .appearanceBlock(CASING_STRESS_PROOF)
        .tooltips(
            tips -> tips
                .tip("Collect gases anywhere")
                .infiniteParallel()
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
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(autoAbilities(true, false, false))
                )
                .where('K', blocks(CASING_ALUMINIUM_FROSTPROOF.get()))
                .where('L', blocks(CASING_STAINLESS_CLEAN.get()))
                .where('M', blocks(CASING_LAMINATED_GLASS.get()))
                .build()
        )
        .workableCasingModel(GCYM_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> SEMICONDUCTOR_BLAST_FURNACE = REGISTRATE
        .multiblock("semiconductor_blast_furnace", CoilWorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.ALL)
        .recipeType(SFTRecipeTypes.SEMICONDUCTOR_BLAST_RECIPES)
        .recipeModifiers(PARALLEL_HATCH, GTRecipeModifiers::ebfOverclock, BATCH_MODE)
        .appearanceBlock(CASING_HIGH_TEMPERATURE_SMELTING)
        .tooltips(
            tips -> tips
                .tip("A specialist in semiconductor production")
                .parallelizable()
                .ebf()
        )
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('G', controller(definition))
                .where(
                    'A',
                    blocks(CASING_HIGH_TEMPERATURE_SMELTING.get())
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(autoAbilities(true, false, true))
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
        .recoverAsh()
        .workableCasingModel(GCYM_FACING)
        .additionalDisplay(SFTMachineDisplays.ebfCoilDisplay)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> LARGE_CRACKER = REGISTRATE
        .multiblock("large_cracker", CoilWorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.ALL)
        .recipeType(GTRecipeTypes.CRACKING_RECIPES)
        .recipeModifiers(
            PARALLEL_HATCH,
            SFTRecipeModifiers::largeCrackerOverclock,
            OC_HALF_PERFECT,
            GCYM_MACHINE_REDUCE,
            BATCH_MODE
        )
        .tooltips(
            tips -> tips
                .parallelizable()
                .availableTypes(GTRecipeTypes.CRACKING_RECIPES)
                .entry(
                    TooltipEntry.CORAL,
                    "Coil discount: Each tier above Cupronickel cuts base power and duration by 10%%"
                )
                .gcymReduce()
                .halfPerfectOverlock()
        )
        .appearanceBlock(CASING_STAINLESS_CLEAN)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('H', controller(definition))
                .where(
                    'A',
                    blocks(CASING_STAINLESS_CLEAN.get())
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(autoAbilities(true, false, true))
                )
                .where('B', blocks(CASING_STAINLESS_TURBINE.get()))
                .where('C', frames(GTMaterials.StainlessSteel))
                .where('D', blocks(CASING_STAINLESS_CLEAN.get()))
                .where('E', heatingCoils())
                .where('F', abilities(PartAbility.MUFFLER))
                .where('G', blocks(CASING_TEMPERED_GLASS.get()))
                .build()
        )
        .recoverAsh()
        .workableCasingModel(CRACKING_UNIT_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> CHEMICAL_FACTORY = REGISTRATE
        .multiblock("chemical_factory", CoilWorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.ALL)
        .recipeType(GTRecipeTypes.LARGE_CHEMICAL_RECIPES)
        .recipeModifiers(
            PARALLEL_HATCH,
            OC_PERFECT_SUBTICK,
            DEFAULT_ENVIRONMENT_REQUIREMENT,
            MEGA_COIL_MACHINE_REDUCE,
            BATCH_MODE
        )
        .tooltips(
            tips -> tips
                .parallelizable()
                .availableTypes(GTRecipeTypes.LARGE_CHEMICAL_RECIPES)
                .megaReduceWithCoil()
                .perfectOverlock()
                .allowLaser()
        )
        .appearanceBlock(CASING_PTFE_INERT)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('N', controller(definition))
                .where(
                    'A',
                    blocks(CASING_PTFE_INERT.get())
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(autoAbilities(true, false, true))
                        .and(optionalLaserInput())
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
        .workableCasingModel(CHEMICAL_REACTOR_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> MEGA_ALLOY_BLAST_SMELTER = REGISTRATE
        .multiblock("mega_alloy_blast_smelter", CoilWorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.ALL)
        .recipeModifiers(
            PARALLEL_HATCH,
            GTRecipeModifiers::ebfOverclock,
            GCYM_MACHINE_REDUCE,
            MEGA_COIL_MACHINE_REDUCE,
            BATCH_MODE
        )
        .recipeType(GCYMRecipeTypes.ALLOY_BLAST_RECIPES)
        .tooltips(
            tips -> tips
                .parallelizable()
                .availableTypes(GCYMRecipeTypes.ALLOY_BLAST_RECIPES)
                .ebf()
                .gcymReduce()
                .megaReduceWithCoil()
        )
        .appearanceBlock(GCYMBlocks.CASING_HIGH_TEMPERATURE_SMELTING)
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('O', controller(definition))
                .where('A', serviceRing(definition, blocks(CASING_HIGH_TEMPERATURE_SMELTING.get())))
                .where('B', blocks(CASING_HIGH_TEMPERATURE_SMELTING.get()))
                .where('C', blocks(HEAT_VENT.get()))
                .where('D', blocks(FIREBOX_TUNGSTENSTEEL.get()))
                .where('E', blocks(CASING_TUNGSTENSTEEL_PIPE.get()))
                .where('H', blocks(CASING_EXTREME_ENGINE_INTAKE.get()))
                .where('I', blocks(FUSION_GLASS.get()))
                .where('J', heatingCoils())
                .where('K', air())
                .where('L', blocks(FUSION_CASING.get()))
                .where('N', blocks(SUPERCONDUCTING_COIL.get()))
                .where('P', abilities(PartAbility.MUFFLER))
                .where('T', blocks(CASING_TUNGSTENSTEEL_ROBUST.get()))
                .build()
        )
        .recoverAsh()
        .additionalDisplay(SFTMachineDisplays.ebfCoilDisplay)
        .workableCasingModel(BLAST_ALLOY_SMELTER_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> ORE_PROCESSOR = REGISTRATE
        .multiblock("ore_processor", WorkableElectricMultiblockMachine::new)
        .rotationState(RotationState.NON_Y_AXIS)
        .recipeType(SFTRecipeTypes.ORE_PROCESSING)
        .recipeModifiers(SFTRecipeModifiers::infiniteParallel, OC_NON_PERFECT, BATCH_MODE)
        .appearanceBlock(CASING_STAINLESS_TURBINE)
        .tooltips(
            tips -> tips
                .tip("Break Everything. Reconstruct Everything.")
                .infiniteParallel()
                .allowLaser()
        )
        .pattern(
            definition -> MultiblockFileReader.start(definition)
                .where('P', controller(definition))
                .where('A', blocks(CASING_LAMINATED_GLASS.get()))
                .where(
                    'B', blocks(CASING_STAINLESS_TURBINE.get())
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(autoAbilities(true, false, false))
                        .and(optionalLaserInput())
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
        .workableCasingModel(GCYM_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> ADVANCED_ASSEMBLY_LINE = REGISTRATE
        .multiblock("advanced_assembly_line", AdvancedAssemblyLineMachine::new)
        .lang("Advanced Assembly Line")
        .rotationState(RotationState.NON_Y_AXIS)
        .allowExtendedFacing(false)
        .recipeType(GTRecipeTypes.ASSEMBLY_LINE_RECIPES)
        .alwaysTryModifyRecipe(true)
        .recipeModifiers(
            DEFAULT_ENVIRONMENT_REQUIREMENT, AdvancedAssemblyLineMachine::assemble,
            AdvancedAssemblyLineMachine::overclock,
            new SimpleMultiplierModifier(AdvancedAssemblyLineMachine.POWER, AdvancedAssemblyLineMachine.DURATION),
            BATCH_MODE
        )
        .tooltips(
            tips -> tips
                .intro("Still not a multiblock assembler!")
                .parallelizable()
                .availableTypes(GTRecipeTypes.ASSEMBLY_LINE_RECIPES)
                .energyMultiplier(AdvancedAssemblyLineMachine.POWER)
                .timeMultiplier(AdvancedAssemblyLineMachine.DURATION)
                .entry(TooltipEntry.SKY, "Load one item type per bus in recipe order from the controller")
                .entry(
                    TooltipEntry.TEAL, "Base parallel: %s (overridden by a parallel hatch at Module II)",
                    AdvancedAssemblyLineMachine.BASE_PARALLELS
                )
                .entry(TooltipEntry.LILAC, "Module II: Low-loss overclocking for recipes up to UV")
                .entry(TooltipEntry.PEACH, "Module III: Supports a laser hatch")
        )
        .appearanceBlock(CASING_STEEL_SOLID)
        .pattern(
            definition -> ExpandablePattern.fromFiles(
                definition, 3, pattern -> pattern
                    .where('S', controller(definition))
                    .where('d', blocks(CASING_STEEL_SOLID.get()))
                    .where('W', blocks(CASING_ASSEMBLY_CONTROL.get()))
                    .where('u', blocks(INDEXED_ASSEMBLY_UNIT.get()))
                    .where('D', blocks(INDEXED_CARRIER_TRACK.get()))
                    .where('G', blocks(LAMINAR_FLOW_GLASS.get()))
                    .where('g', blocks(DRIVE_GRILLE.get()))
                    .where('v', blocks(BUS_COVER.get()))
                    .where('h', blocks(LIGHT_GUIDE_RAIL.get()))
                    .where('t', blocks(LINE_SHROUD.get()))
                    .where('A', blocks(LOAD_BEAM.get()))
                    .where('E', blocks(LINEAR_MOTOR_STATOR.get()))
                    .where('b', blocks(FLIP_CHIP_BONDER.get()))
                    .where('L', blocks(OPTICAL_TRUNK.get()))
                    .where('C', blocks(PRECISION_SERVO_CASING.get()))
                    .where('N', blocks(FIELD_WINDING.get()))
                    .where('I', orientedBlock(SFTPartMachines.HUGE_ITEM_IMPORT_BUS[GTValues.ULV].getBlock(), UP))
                    .where('i', abilities(PartAbility.IMPORT_FLUIDS))
                    .where('O', abilities(PartAbility.EXPORT_ITEMS))
                    .where('Y', blocks(DRIVE_GRILLE.get()).and(dataHatchPredicate()))
                    .where('e', abilities(PartAbility.INPUT_ENERGY))
                    .where('P', blocks(DRIVE_GRILLE.get()).and(autoAbilities(false, false, true)))
                    .where('z', blocks(DRIVE_GRILLE.get()).and(optionalLaserInput().setPreviewCount(1)))
            )
        )
        .workableCasingModel(
            SFTCore.id("block/casings/advanced_line_controller_north"),
            SFTCore.id("block/machines/advanced_assembly_line")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> LARGE_FUSION_REACTOR = REGISTRATE
        .multiblock("large_fusion_reactor", LargeFusionReactorMachine::new)
        .lang("Large Fusion Reactor")
        .rotationState(RotationState.NON_Y_AXIS)
        .allowExtendedFacing(false)
        .recipeType(GTRecipeTypes.FUSION_RECIPES)
        .recipeModifiers(
            DEFAULT_ENVIRONMENT_REQUIREMENT, LargeFusionReactorMachine::checkFusion,
            PARALLEL_HATCH, ELECTRIC_OVERCLOCK.apply(FusionReactorMachine.FUSION_OC), BATCH_MODE
        )
        .tooltips(
            tips -> tips
                .lore(
                    "And God said, let there be light—so today we forged a sun in fusion. Close your eyes and listen to the pulse breathe..."
                )
                .parallelizable()
                .availableTypes(GTRecipeTypes.FUSION_RECIPES)
                .entry(TooltipEntry.TEAL, "Modules I / II / III: MK-I / II / III (160 / 320 / 640 MEU)")
                .component("machine.gtceu.fusion_reactor.overclocking")
        )
        .appearanceBlock(FUSION_CASING)
        .pattern(
            definition -> ExpandablePattern.fromFiles(
                definition, 3, pattern -> pattern
                    .where('S', controller(definition))
                    .where('#', air())
                    .where('G', blocks(FUSION_GLASS.get()))
                    .where('V', blocks(CRYOGENIC_RADIATOR_CASING.get()))
                    .where('r', blocks(PRECISION_PROCESSING_CASING.get()))
                    .where('l', blocks(ALUMINUM_2090_CASING.get()))
                    .where('h', blocks(HEAT_SINK_CASING.get()))
                    .where('R', blocks(PRECISION_SERVO_CASING.get()))
                    .where('L', blocks(CRYOGENIC_INSULATION_CASING.get()))
                    .where('H', blocks(COUNTERFLOW_HEAT_EXCHANGER.get()))
                    .where('D', blocks(FUSION_MAGNET_CASING.get()))
                    .where('T', blocks(MACHINE_CASING_LuV.get()))
                    .where('W', blocks(IRIDIUM_CASING.get()))
                    .where('B', blocks(HERMETIC_CASING_LuV.get()))
                    .where('P', blocks(SUPERCONDUCTING_BUSBAR.get()))
                    .where('C', blocks(COIL_NAQUADAH.get()))
                    .where('M', blocks(FUSION_MONITOR_PANEL.get()))
                    .where('F', blocks(FUSION_CASING.get()))
                    .where(
                        'E', blocks(FUSION_CASING.get())
                            .and(
                                abilities(PartAbility.INPUT_ENERGY).and(optionalLaserInput())
                                    .setGlobalMinMax(1, 2).setPreviewCount(1).setPriority(1)
                            )
                            .and(abilities(PartAbility.IMPORT_FLUIDS).setPreviewCount(2))
                            .and(abilities(PartAbility.EXPORT_FLUIDS).setPreviewCount(1))
                            .and(autoAbilities(true, false, true))
                    )
                    .where('K', blocks(SUPERCONDUCTING_COIL.get()))
                    .where('d', blocks(FUSION_MAGNET_CASING_MK2.get()))
                    .where('t', blocks(MACHINE_CASING_ZPM.get()))
                    .where('w', blocks(NAQUADAH_ALLOY_CASING.get()))
                    .where('b', blocks(HERMETIC_CASING_ZPM.get()))
                    .where('p', blocks(SUPERCONDUCTING_BUSBAR_MK2.get()))
                    .where('c', blocks(COIL_TRINIUM.get()))
                    .where('f', blocks(FUSION_CASING_MK2.get()))
                    .where('k', blocks(FUSION_COIL.get()))
                    .where('A', blocks(FUSION_MAGNET_CASING_MK3.get()))
                    .where('U', blocks(MACHINE_CASING_UV.get()))
                    .where('N', blocks(EXTREME_STRENGTH_TRITANIUM_CASING.get()))
                    .where('Q', blocks(HERMETIC_CASING_UV.get()))
                    .where('X', blocks(SUPERCONDUCTING_BUSBAR_MK3.get()))
                    .where('Y', blocks(COIL_TRITANIUM.get()))
                    .where('J', blocks(FUSION_CASING_MK3.get()))
            )
        )
        .workableCasingModel(FUSION_REACTOR_FACING)
        .dynamicModel(model -> model.addDynamicRenderer(LargeFusionReactorRenderer::new))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> FUSION_GENERATOR = REGISTRATE
        .multiblock("fusion_generator", FusionGeneratorMachine::new)
        .lang("Fusion Generator Module")
        .rotationState(RotationState.NON_Y_AXIS)
        .allowExtendedFacing(false)
        .allowFlip(false)
        .generator(true)
        .recipeType(SFTRecipeTypes.FUSION_GENERATION_RECIPES)
        .tooltips(
            tips -> tips
                .lore(
                    "Taming a star is only the prologue, bending it to a mortal grid is engineering. Searing plasma sweeps through superconducting coils, becoming the steady pulse that lights a world."
                )
                .entry(
                    TooltipEntry.TEAL,
                    "Install %s blocks in front of the reactor controller, one block lower, facing the same way",
                    FusionGeneratorMachine.SPACING
                )
                .entry(TooltipEntry.SAND, "Requires a formed Large Fusion Reactor of equal or higher tier")
                .entry(TooltipEntry.CORAL, "All heating coils must match across the generator")
        )
        .appearanceBlock(FUSION_CASING)
        .pattern(
            definition -> ExpandablePattern.fromFiles(
                definition, 3, pattern -> pattern
                    .where('S', controller(definition))
                    .where('M', blocks(FUSION_MONITOR_PANEL.get()))
                    .where(
                        'E', blocks(FUSION_CASING.get())
                            .and(
                                abilities(PartAbility.OUTPUT_ENERGY).setMaxGlobalLimited(1, 1)
                                    .and(abilities(PartAbility.OUTPUT_LASER).setMaxGlobalLimited(1, 1))
                                    .setGlobalMinMax(1, 2)
                            )
                            .and(autoAbilities(definition.getRecipeTypes(), false, false, true, true, true, true))
                    )
                    .where('D', blocks(FUSION_MAGNET_CASING.get()))
                    .where('T', blocks(MACHINE_CASING_LuV.get()))
                    .where('P', blocks(SUPERCONDUCTING_BUSBAR.get()))
                    .where('a', blocks(POWER_TRANSMISSION_CASING.get()))
                    .where('R', blocks(PRECISION_SERVO_CASING.get()))
                    .where('F', blocks(FUSION_CASING.get()))
                    .where('W', blocks(IRIDIUM_CASING.get()))
                    .where('L', blocks(CRYOGENIC_INSULATION_CASING.get()))
                    .where('x', blocks(TUNGSTEN_ALLOY_RADIATION_SHIELDING_CASING.get()))
                    .where('u', heatingCoils())
                    .where('K', blocks(SUPERCONDUCTING_COIL.get()))
                    .where('y', blocks(CASING_EXTREME_ENGINE_INTAKE.get()))
                    .where('r', blocks(SUPERCRITICAL_TURBINE_CASING.get()))
                    .where('q', blocks(SUPERCONDUCTING_MAGNET.get()))
                    .where('h', blocks(HEAT_SINK_CASING.get()))
                    .where('V', blocks(CRYOGENIC_RADIATOR_CASING.get()))
                    .where('H', blocks(COUNTERFLOW_HEAT_EXCHANGER.get()))
                    .where('d', blocks(FUSION_MAGNET_CASING_MK2.get()))
                    .where('w', blocks(NAQUADAH_ALLOY_CASING.get()))
                    .where('f', blocks(FUSION_CASING_MK2.get()))
                    .where('p', blocks(SUPERCONDUCTING_BUSBAR_MK2.get()))
                    .where('A', blocks(FUSION_MAGNET_CASING_MK3.get()))
                    .where('X', blocks(SUPERCONDUCTING_BUSBAR_MK3.get()))
                    .where('N', blocks(EXTREME_STRENGTH_TRITANIUM_CASING.get()))
                    .where('J', blocks(FUSION_CASING_MK3.get()))
            )
        )
        .workableCasingModel(FUSION_GENERATOR_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> LARGE_IMPLOSION_COMPRESSOR = REGISTRATE
        .multiblock("large_implosion_compressor", LargeImplosionCompressorMachine::new)
        .lang("Large Implosion Compressor")
        .rotationState(RotationState.NON_Y_AXIS)
        .allowExtendedFacing(false)
        .recipeTypes(GTRecipeTypes.IMPLOSION_RECIPES, SFTRecipeTypes.ELECTRIC_IMPLOSION_RECIPES)
        .recipeModifiers(
            LargeImplosionCompressorMachine::parallel, LargeImplosionCompressorMachine::overclock, BATCH_MODE
        )
        .tooltips(
            tips -> tips
                .lore(
                    "From the roar of old powder to silent magnetic collapse and focused light. Beneath the anvil, a millisecond of thunder finishes what took eons to forge."
                )
                .entry(TooltipEntry.SAND, "Module I: Standard implosion recipes with explosives")
                .entry(
                    TooltipEntry.LILAC, "Module II: Electric implosion without explosives, supports a parallel hatch"
                )
                .entry(TooltipEntry.SKY, "Module III: Supports a laser hatch for perfect overclocking")
        )
        .appearanceBlock(CASING_TUNGSTENSTEEL_ROBUST)
        .partAppearance((controller, part, side) -> {
            var machine = (LargeImplosionCompressorMachine) controller;
            return switch (machine.getDefaultStructurePattern().symbolAt(machine, part.getBlockPos())) {
                case 'f' -> NAQUADAH_ALLOY_CASING.getDefaultState();
                case 'U', 'L' -> EXTREME_STRENGTH_TRITANIUM_CASING.getDefaultState();
                default -> CASING_TUNGSTENSTEEL_ROBUST.getDefaultState();
            };
        })
        .pattern(definition -> {
            // All three module casings share the same power and muffler limits.
            var powerAndMuffler = autoAbilities(definition.getRecipeTypes(), true, false, false, false, false, false)
                .and(autoAbilities(false, true, false));
            return ExpandablePattern.fromFiles(
                definition, 3, pattern -> pattern
                    .where('S', controller(definition))
                    .where('#', air())
                    .where(
                        'F', blocks(CASING_TUNGSTENSTEEL_ROBUST.get())
                            .and(powerAndMuffler)
                            .and(autoAbilities(definition.getRecipeTypes(), false, false, true, true, true, true))
                            .and(autoAbilities(true, false, false))
                    )
                    .where('Y', blocks(TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING.get()))
                    .where('A', blocks(TUNGSTENSTEEL_IMPACT_ANVIL.get()))
                    .where('G', blocks(TUNGSTENSTEEL_SHOCKPROOF_GLASS.get()))
                    .where('P', blocks(CASING_TUNGSTENSTEEL_PIPE.get()))
                    .where(
                        'f', blocks(NAQUADAH_ALLOY_CASING.get())
                            .and(powerAndMuffler)
                            .and(autoAbilities(false, false, true))
                    )
                    .where('J', blocks(DUAL_PULSE_DISTRIBUTOR.get()))
                    .where('y', blocks(FUSION_MAGNET_CASING_MK2.get()))
                    .where('D', blocks(CRYOGENIC_RADIATOR_CASING.get()))
                    .where('B', blocks(SUPERCONDUCTING_BUSBAR_MK2.get()))
                    .where('H', blocks(COUNTERFLOW_HEAT_EXCHANGER.get()))
                    .where('C', blocks(COIL_TRINIUM.get()))
                    .where('U', blocks(EXTREME_STRENGTH_TRITANIUM_CASING.get()).and(powerAndMuffler))
                    .where('X', blocks(FUSION_MAGNET_CASING_MK3.get()))
                    .where('d', blocks(TUNGSTEN_ALLOY_RADIATION_SHIELDING_CASING.get()))
                    .where('b', blocks(SUPERCONDUCTING_BUSBAR_MK3.get()))
                    .where('c', blocks(COIL_TRITANIUM.get()))
                    .where('K', blocks(FOCUSING_CRYSTAL_CONDUIT.get()))
                    .where(
                        'L', blocks(EXTREME_STRENGTH_TRITANIUM_CASING.get())
                            .and(abilities(PartAbility.INPUT_LASER).setExactLimit(1))
                    )
            );
        })
        .modelProperty(LargeImplosionCompressorMachine.FRONT, 1)
        .model((ctx, provider, builder) -> {
            var casing = GTCEu.id("block/casings/solid/machine_casing_robust_tungstensteel");
            var parent = provider.models().getExistingFile(GTMachineModels.CUBE_ALL_SIDED_OVERLAY_MODEL);
            builder.addTextureOverride("all", casing);
            for (int tier : LargeImplosionCompressorMachine.FRONT.getPossibleValues()) {
                var front = tier == 1 ? GTCEu.id("block/multiblock/implosion_compressor/overlay_front") :
                    SFTCore.id("block/machines/large_implosion_compressor/overlay_front_" + tier);
                var model = provider.models().nested().parent(parent).texture("all", casing)
                    .texture("overlay_front", front)
                    .texture("overlay_front_emissive", front.withSuffix("_emissive"));
                builder.partialState().with(LargeImplosionCompressorMachine.FRONT, tier).setModel(model);
            }
        })
        .dynamicModel(model -> model.addDynamicRenderer(LargeImplosionCompressorRenderer::new))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> PULSED_PHASE_TRANSITION_CHAMBER = REGISTRATE
        .multiblock("pulsed_high_pressure_phase_transition_chamber", PulsedPhaseTransitionMachine::new)
        .lang("Pulsed High-Pressure Phase Transition Chamber")
        .rotationState(RotationState.NON_Y_AXIS).allowExtendedFacing(false).allowFlip(false)
        .recipeType(SFTRecipeTypes.PULSED_PHASE_TRANSITION_RECIPES)
        .recipeModifiers(OC_NON_PERFECT, BATCH_MODE)
        .tooltips(
            tips -> tips
                .intro("Opposed-anvil pulsed high-pressure phase synthesis")
                .component(PulsedPhaseTransitionMachine.PAIR)
        )
        .appearanceBlock(TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING)
        .partAppearance(
            (controller, part, side) -> part instanceof OpticalPortMachine ?
                PRESSURE_CONTAINMENT_CASING.getDefaultState() : TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING.getDefaultState()
        )
        .pattern(
            definition -> MultiblockFileReader.start(definition, LEFT, FRONT, UP)
                .where('@', controller(definition))
                .where(
                    'X', blocks(TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING.get())
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(autoAbilities(true, false, false))
                )
                .where(
                    'O', orientedBlock(SFTOpticalMachines.INPUT_PORT.getBlock(), LEFT).setPreviewCount(1)
                        .and(blocks(PRESSURE_CONTAINMENT_CASING.get()))
                )
                .where('L', PulsedPhaseTransitionMachine.anvil(UP))
                .where('U', PulsedPhaseTransitionMachine.anvil(DOWN))
                .where('T', blocks(TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING.get()))
                .where('K', blocks(NAQUADAH_ALLOY_CASING.get()))
                .where('I', blocks(IRIDIUM_CASING.get()))
                .where('B', blocks(SUPERCONDUCTING_BUSBAR_MK3.get()))
                .where('D', blocks(DUAL_PULSE_DISTRIBUTOR.get()))
                .where('F', blocks(CRYOGENIC_RADIATOR_CASING.get()))
                .where('P', blocks(PRESSURE_CONTAINMENT_CASING.get()))
                .where('R', blocks(HIGH_STRENGTH_SUPPORT_CASING.get()))
                .where('G', blocks(TUNGSTENSTEEL_SHOCKPROOF_GLASS.get()))
                .where('A', blocks(TUNGSTENSTEEL_IMPACT_ANVIL.get()))
                .where('H', blocks(TIE_LOCK.get()))
                .where('Y', blocks(TIE_ROD.get()))
                .where('#', air())
                .build()
        )
        .workableCasingModel(SFTCore.id("block/machines/pulsed_high_pressure_phase_transition_chamber"))
        .dynamicModel(model -> model.addDynamicRenderer(PulsedPhaseTransitionRenderer::new))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> ROLL_TO_ROLL_PRINTER = REGISTRATE
        .multiblock("roll_to_roll_printer", RollToRollPrinterMachine::new)
        .lang("Roll-to-Roll Electronics Printer")
        .rotationState(RotationState.NON_Y_AXIS)
        .recipeType(SFTRecipeTypes.ROLL_TO_ROLL_RECIPES)
        .recipeModifiers(OC_NON_PERFECT, RollToRollPrinterMachine::stationSpeed, BATCH_MODE)
        .tooltips(
            tips -> tips
                .intro("Continuous roll-fed circuit printing")
                .entry(TooltipEntry.MINT, "Speed scales with station count, up to %s×", MAX_STATIONS)
        )
        .appearanceBlock(CASING_LARGE_SCALE_ASSEMBLING)
        .pattern(
            definition -> MultiblockFileReader.start(definition, BACK, UP, RIGHT, MAX_STATIONS)
                .where('K', controller(definition))
                .where(
                    'B',
                    blocks(CASING_LARGE_SCALE_ASSEMBLING.get())
                        .setMinGlobalLimited(24)
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(autoAbilities(true, false, false))
                )
                .where('W', blocks(CASING_STAINLESS_CLEAN.get()))
                .where('T', blocks(ALUMINUM_2090_CASING.get()))
                .where('G', blocks(CASING_TITANIUM_GEARBOX.get()))
                .where('P', blocks(CASING_TITANIUM_PIPE.get()))
                .where('L', blocks(CASING_LAMINATED_GLASS.get()))
                .where('I', blocks(CASING_ASSEMBLY_CONTROL.get()))
                .where('R', blocks(CASING_GRATE.get()))
                .where(PRINT_HEAD, blocks(CASING_ASSEMBLY_LINE.get()))
                .where('U', blocks(MACHINE_CASING_UV.get()))
                .where('#', air())
                .build()
        )
        .workableCasingModel(GCYM_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> WAFER_FABRICATION_CENTER = REGISTRATE
        .multiblock("wafer_fabrication_center", OpticalWorkableMachine::new)
        .lang("Wafer Fabrication Center")
        .rotationState(RotationState.NON_Y_AXIS).allowExtendedFacing(false).allowFlip(false)
        .recipeType(SFTRecipeTypes.WAFER_FABRICATION_RECIPES)
        .recipeModifiers(PARALLEL_HATCH, OC_NON_PERFECT, BATCH_MODE)
        .tooltips(
            tips -> tips
                .intro("Integrated wafer lithography and dicing")
                .parallelizable()
        )
        .appearanceBlock(PRECISION_SERVO_CASING)
        .partAppearance((controller, part, side) -> PRECISION_PROCESSING_CASING.getDefaultState())
        .pattern(
            definition -> WAFER_STAGE.get().addTiles(MultiblockFileReader.start(definition, RIGHT, UP, BACK))
                .where('K', controller(definition))
                // Start the preview hatches on the exposed edge, before the pattern reaches the inner supports.
                .where(
                    'B', serviceRing(definition, blocks(PRECISION_PROCESSING_CASING.get()).setMinGlobalLimited(20, 1))
                )
                .where('L', blocks(CASING_LASER_SAFE_ENGRAVING.get()))
                .where('G', blocks(LAMINAR_FLOW_GLASS.get()))
                .where('S', blocks(PRECISION_SERVO_CASING.get()))
                .where('A', blocks(CASING_ASSEMBLY_CONTROL.get()))
                .where('O', blocks(FUSION_GLASS.get()))
                .where('F', blocks(FILTER_CASING.get()))
                .where('H', blocks(HIGH_POWER_CASING.get()))
                .where('W', blocks(CLEANROOM_LITHOGRAPHY_CASING.get()))
                .where('C', WAFER_DICING_HEAD.get().installedAs(Profile.FRONT))
                .where('D', IRIS_DIAPHRAGM.get().installedAs(Profile.Y))
                .where('J', OBJECTIVE_BARREL.get().installedAs(Profile.Y))
                .where('#', air())
                .build()
        )
        .workableCasingModel(SFTCore.id("block/machines/wafer_fabrication_center"))
        .dynamicModel(model -> model.addDynamicRenderer(OpticalMachineRenderer::new))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> PRECISION_CIRCUIT_FABRICATION_LINE = REGISTRATE
        .multiblock("precision_circuit_fabrication_line", PrecisionCircuitFabricationLineMachine::new)
        .lang("Precision Circuit Fabrication Line")
        .rotationState(RotationState.NON_Y_AXIS)
        .allowExtendedFacing(false)
        .allowFlip(false)
        .recipeType(SFTRecipeTypes.PRECISION_CIRCUIT_FABRICATION_RECIPES)
        .alwaysTryModifyRecipe(true)
        .recipeModifiers(
            DEFAULT_ENVIRONMENT_REQUIREMENT, PrecisionCircuitFabricationLineMachine::parallel,
            PrecisionCircuitFabricationLineMachine::overclock
        )
        .tooltips(
            tips -> tips
                .entry(TooltipEntry.SKY, "Unordered ULV Huge Input Buses only, no ME Pattern Buffers")
                .entry(TooltipEntry.SKY, "The matching master stays in the process master hatch and is not consumed")
                .entry(TooltipEntry.MINT, "Matching heads I / II / III: 8 / 16 / 32 base parallels")
                .entry(TooltipEntry.MINT, "Each tier above the recipe requirement halves processing time")
                .entry(
                    TooltipEntry.LILAC, "Optional light: +1 parallel per Φ at IR, doubles per band, up to +%s",
                    PrecisionCircuitFabricationLineMachine.MAX_LIGHT_BONUS
                )
                .entry(
                    TooltipEntry.LILAC, "Standard overclocking becomes perfect with higher-tier heads or light ≥ DUV"
                )
        )
        .appearanceBlock(CLEANROOM_LITHOGRAPHY_CASING)
        .pattern(
            definition -> MultiblockFileReader.start(definition, LEFT, UP, FRONT)
                .where('S', controller(definition))
                .where('W', blocks(CLEANROOM_LITHOGRAPHY_CASING.get()))
                .where('T', blocks(OPTICAL_ISOLATION_CASING.get()))
                .where('V', blocks(CRYOGENIC_RADIATOR_CASING.get()))
                .where('P', blocks(PRECISION_SERVO_CASING.get()))
                .where('G', blocks(LAMINAR_FLOW_GLASS.get()))
                .where('C', blocks(INDEXED_CARRIER_TRACK.get()))
                .where('L', blocks(OPTICAL_TRUNK.get()))
                .where('H', blocks(BONDING_HEADS.get(0).get(), BONDING_HEADS.get(1).get(), BONDING_HEADS.get(2).get()))
                .where('M', abilities(SFTPartAbility.PROCESS_MASTER))
                .where('I', orientedBlock(SFTPartMachines.HUGE_ITEM_IMPORT_BUS[GTValues.ULV].getBlock(), RIGHT))
                .where('J', orientedBlock(SFTPartMachines.HUGE_ITEM_IMPORT_BUS[GTValues.ULV].getBlock(), LEFT))
                .where('F', fluidOnlyHatches(RIGHT))
                .where('R', fluidOnlyHatches(LEFT))
                .where('O', abilities(PartAbility.EXPORT_ITEMS))
                .where('E', abilities(PartAbility.INPUT_ENERGY, PartAbility.INPUT_LASER))
                .where(
                    'Z',
                    blocks(CLEANROOM_LITHOGRAPHY_CASING.get())
                        .and(abilities(PartAbility.INPUT_ENERGY, PartAbility.INPUT_LASER))
                )
                .where('K', blocks(CLEANROOM_LITHOGRAPHY_CASING.get()).and(autoAbilities(true, false, false)))
                .where(
                    'Q',
                    blocks(CLEANROOM_LITHOGRAPHY_CASING.get())
                        .and(orientedBlock(SFTOpticalMachines.INPUT_PORT.getBlock(), UP).setPreviewCount(1))
                )
                .where('#', air())
                .build()
        )
        .workableCasingModel(
            SFTCore.id("block/optical/cleanroom_lithography_casing"),
            SFTCore.id("block/machines/precision_circuit_fabrication_line")
        )
        .register();

    private static MultiPredicate fluidOnlyHatches(RelativeDirection facing) {
        // Pattern buffers and dual hatches also advertise IMPORT_FLUIDS.
        var hatches = PartAbility.IMPORT_FLUIDS.getAllBlocks().stream()
            .filter(block -> !PartAbility.IMPORT_ITEMS.isApplicable(block)).toList();
        return Predicates.builder("FluidOnlyHatch")
            .predicate(context -> hatches.contains(context.state().getBlock()))
            .candidates(hatches.stream().map(block -> new RelativeBlockInfo(block, facing)))
            .toMultiPredicate();
    }

    public static final MachineEntry<MultiblockMachineDefinition> COMPONENT_WORKSHOP = REGISTRATE
        .multiblock("component_workshop", WorkableElectricMultiblockMachine::new)
        .lang("Flexible Component Workshop")
        .rotationState(RotationState.NON_Y_AXIS)
        .recipeType(SFTRecipeTypes.COMPONENT_WORKSHOP_RECIPES)
        .recipeModifiers(PARALLEL_HATCH, OC_NON_PERFECT, BATCH_MODE)
        .tooltips(
            tips -> tips
                .intro("High-yield batch component assembly")
                .parallelizable()
                .allowLaser()
        )
        .appearanceBlock(CASING_LARGE_SCALE_ASSEMBLING)
        .pattern(
            definition -> MultiblockFileReader.start(definition, RIGHT, UP, BACK)
                .where('K', controller(definition))
                .where(
                    'B', serviceRing(definition, blocks(CASING_LARGE_SCALE_ASSEMBLING.get()).setMinGlobalLimited(8))
                        .and(optionalLaserInput())
                )
                .where('P', blocks(PRECISION_SERVO_CASING.get()))
                .where('G', blocks(LAMINAR_FLOW_GLASS.get()))
                .where('T', blocks(POWER_TRANSMISSION_CASING.get()))
                .where('C', blocks(CASING_ASSEMBLY_CONTROL.get()))
                .where('R', blocks(CASING_GRATE.get()))
                .where('D', blocks(CASING_TUNGSTENSTEEL_GEARBOX.get()))
                .where('A', blocks(CASING_ASSEMBLY_LINE.get()))
                .where('#', air())
                .build()
        )
        .workableCasingModel(GCYM_FACING)
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> CRYOGENIC_RECOVERY = REGISTRATE
        .multiblock("cryogenic_recovery", WorkableElectricMultiblockMachine::new)
        .lang("Cryogenic Recovery Station")
        .rotationState(RotationState.NON_Y_AXIS)
        .recipeType(SFTRecipeTypes.CRYOGENIC_RECOVERY_RECIPES)
        .recipeModifiers(PARALLEL_HATCH, OC_NON_PERFECT, BATCH_MODE)
        .tooltips(
            tips -> tips
                .intro("Built-in coolant recovery unit")
                .parallelizable()
        )
        .appearanceBlock(CASING_ALUMINIUM_FROSTPROOF)
        .pattern(
            definition -> MultiblockFileReader.start(definition, RIGHT, UP, BACK)
                .where('K', controller(definition))
                .where('B', serviceRing(definition, blocks(CASING_ALUMINIUM_FROSTPROOF.get()).setMinGlobalLimited(6)))
                .where('F', blocks(CRYOGENIC_INSULATION_CASING.get()))
                .where('H', blocks(COUNTERFLOW_HEAT_EXCHANGER.get()))
                .where('P', blocks(PRESSURE_CONTAINMENT_CASING.get()))
                .where('C', blocks(COOLANT_PIPE_CASING.get()))
                .where('R', blocks(HEAT_SINK_CASING.get()))
                .where('G', blocks(CASING_LAMINATED_GLASS.get()))
                .build()
        )
        .workableCasingModel(GCYM_FACING)
        .register();

    private static MultiPredicate optionalLaserInput() {
        return abilities(PartAbility.INPUT_LASER).setMaxGlobalLimited(1);
    }

    private static MultiPredicate serviceRing(MultiblockMachineDefinition definition, MultiPredicate casing) {
        return casing
            .and(autoAbilities(definition.getRecipeTypes()))
            .and(autoAbilities(true, false, true));
    }
}
