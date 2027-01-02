package org.leodreamer.sftcore.integration.ponder.misc;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTBlocks;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.data.SFTTools;
import org.leodreamer.sftcore.common.data.machine.SFTMultiMachines;
import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.common.data.machine.SFTSingleMachines;
import org.leodreamer.sftcore.common.data.machine.misc.SFTChemicalMachines;
import org.leodreamer.sftcore.common.data.machine.misc.SFTMagneticMachines;
import org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines;
import org.leodreamer.sftcore.common.data.machine.misc.SFTSpaceMachines;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifierList;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterialBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterialItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.data.machines.GTAEMachines;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.common.data.machines.GTResearchMachines;
import com.gregtechceu.gtceu.common.pipelike.laser.LaserPipeType;
import com.gregtechceu.gtceu.common.pipelike.optical.OpticalPipeType;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.level.ItemLike;

import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import com.glodblock.github.extendedae.common.EAESingletons;
import gripe._90.megacells.definition.MEGABlocks;
import mekanism.common.content.blocktype.FactoryType;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismItems;
import mekanism.common.tier.FactoryTier;
import mekanism.generators.common.registries.GeneratorsBlocks;
import mekanism.generators.common.registries.GeneratorsItems;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.pedroksl.advanced_ae.common.definitions.AAEBlocks;
import net.pedroksl.advanced_ae.common.definitions.AAEItems;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.item.tool.GTToolType.*;
import static org.leodreamer.sftcore.integration.ponder.misc.GroupUtilities.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public enum SFTPonderGroup {

    CONTROLLER(AEBlocks.CONTROLLER),

    QUANTUM_COMPUTER(
        AAEBlocks.QUANTUM_ACCELERATOR,
        AAEBlocks.QUANTUM_CORE,
        AAEBlocks.QUANTUM_STRUCTURE,
        AAEBlocks.QUANTUM_MULTI_THREADER,
        AAEBlocks.DATA_ENTANGLER,
        AAEBlocks.QUANTUM_STORAGE_128M,
        AAEBlocks.QUANTUM_STORAGE_256M
    ),

    CPU(
        QUANTUM_COMPUTER.merge(
            AEBlocks.CRAFTING_UNIT,
            AEBlocks.CRAFTING_MONITOR,
            AEBlocks.CRAFTING_ACCELERATOR,
            AEBlocks.CRAFTING_STORAGE_1K,
            AEBlocks.CRAFTING_STORAGE_4K,
            AEBlocks.CRAFTING_STORAGE_16K,
            AEBlocks.CRAFTING_STORAGE_64K,
            AEBlocks.CRAFTING_STORAGE_256K,
            MEGABlocks.MEGA_CRAFTING_UNIT,
            MEGABlocks.CRAFTING_MONITOR,
            MEGABlocks.CRAFTING_ACCELERATOR,
            MEGABlocks.CRAFTING_STORAGE_1M,
            MEGABlocks.CRAFTING_STORAGE_4M,
            MEGABlocks.CRAFTING_STORAGE_16M,
            MEGABlocks.CRAFTING_STORAGE_64M,
            MEGABlocks.CRAFTING_STORAGE_256M
        )
    ),

    PATTERN(
        AEItems.BLANK_PATTERN,
        AEItems.CRAFTING_PATTERN,
        AEItems.PROCESSING_PATTERN,
        AEItems.STONECUTTING_PATTERN,
        AEItems.SMITHING_TABLE_PATTERN,
        AAEItems.ADV_PATTERN_ENCODER
    ),

    PATTERN_PROVIDER(
        AEBlocks.PATTERN_PROVIDER,
        AEParts.PATTERN_PROVIDER,
        EAESingletons.EX_PATTERN_PROVIDER,
        EAESingletons.EX_PATTERN_PROVIDER_PART,
        MEGABlocks.MEGA_PATTERN_PROVIDER,
        AAEBlocks.SMALL_ADV_PATTERN_PROVIDER,
        AAEItems.SMALL_ADV_PATTERN_PROVIDER,
        AAEBlocks.ADV_PATTERN_PROVIDER,
        AAEItems.ADV_PATTERN_PROVIDER
    ),

    ASSEMBLER_MATRIX(
        EAESingletons.ASSEMBLER_MATRIX_WALL,
        EAESingletons.ASSEMBLER_MATRIX_FRAME,
        EAESingletons.ASSEMBLER_MATRIX_GLASS,
        EAESingletons.ASSEMBLER_MATRIX_PATTERN,
        EAESingletons.ASSEMBLER_MATRIX_SPEED,
        EAESingletons.ASSEMBLER_MATRIX_CRAFTER
    ),

    MOLECULAR_ASSEMBLER(
        ASSEMBLER_MATRIX.merge(AEBlocks.MOLECULAR_ASSEMBLER, EAESingletons.EX_ASSEMBLER)
    ),

    INTERFACE(
        AEBlocks.INTERFACE,
        AEParts.INTERFACE,
        EAESingletons.EX_INTERFACE,
        EAESingletons.EX_INTERFACE_PART,
        EAESingletons.OVERSIZE_INTERFACE,
        EAESingletons.OVERSIZE_INTERFACE_PART,
        MEGABlocks.MEGA_INTERFACE
    ),

    AE_STORAGE_PORTS(),
    IMPORT_BUS(AE_STORAGE_PORTS, AEParts.IMPORT_BUS, EAESingletons.EX_IMPORT_BUS),
    EXPORT_BUS(
        AE_STORAGE_PORTS,
        AEParts.EXPORT_BUS,
        EAESingletons.EX_EXPORT_BUS,
        EAESingletons.MOD_EXPORT_BUS,
        EAESingletons.TAG_EXPORT_BUS,
        EAESingletons.PRECISE_EXPORT_BUS,
        EAESingletons.THRESHOLD_EXPORT_BUS
    ),
    STORAGE_BUS(
        AE_STORAGE_PORTS,
        AEParts.STORAGE_BUS,
        EAESingletons.TAG_STORAGE_BUS,
        EAESingletons.MOD_STORAGE_BUS,
        EAESingletons.PRECISE_STORAGE_BUS
    ),
    IO_PORT(AE_STORAGE_PORTS, AEBlocks.IO_PORT, EAESingletons.EX_IO_PORT),

    ANNIHILATION_PLANE(AEParts.ANNIHILATION_PLANE),

    FORMATION_PLANE(AEParts.FORMATION_PLANE, EAESingletons.ACTIVE_FORMATION_PLANE),

    QUANTUM_BRIDGE(AEBlocks.QUANTUM_RING, AEBlocks.QUANTUM_LINK),

    AE_AUTOMATION_EXAMPLES(),
    INFUSING_FACTORY(
        AE_AUTOMATION_EXAMPLES,
        MekanismBlocks.METALLURGIC_INFUSER,
        MekanismBlocks.getFactory(FactoryTier.BASIC, FactoryType.INFUSING),
        MekanismBlocks.getFactory(FactoryTier.ADVANCED, FactoryType.INFUSING),
        MekanismBlocks.getFactory(FactoryTier.ELITE, FactoryType.INFUSING),
        MekanismBlocks.getFactory(FactoryTier.ULTIMATE, FactoryType.INFUSING)
    ),
    ORDER(AE_AUTOMATION_EXAMPLES, SFTItems.ORDER),
    WILDCARD_PATTERN(
        AE_AUTOMATION_EXAMPLES, SFTItems.WILDCARD_PATTERN, SFTPartMachines.WILDCARD_ME_PATTERN_BUFFER_HATCH
    ),
    MECHANICAL_BOX(AE_AUTOMATION_EXAMPLES, SFTMultiMachines.MECHANICAL_BOX, SFTItems.CREATE_ENCAPSULATION_PATTERN),

    MEK_MULTIBLOCKS(),
    DYNAMIC_TANK(
        MEK_MULTIBLOCKS,
        MekanismBlocks.DYNAMIC_TANK,
        MekanismBlocks.DYNAMIC_VALVE,
        MekanismBlocks.STRUCTURAL_GLASS
    ),
    THERMAL_EVAPORATION(
        MEK_MULTIBLOCKS,
        MekanismBlocks.THERMAL_EVAPORATION_CONTROLLER,
        MekanismBlocks.THERMAL_EVAPORATION_BLOCK,
        MekanismBlocks.THERMAL_EVAPORATION_VALVE,
        MekanismBlocks.STRUCTURAL_GLASS,
        MekanismBlocks.RESISTIVE_HEATER,
        GeneratorsBlocks.ADVANCED_SOLAR_GENERATOR
    ),
    INDUCTION_MATRIX(
        MEK_MULTIBLOCKS,
        MekanismBlocks.INDUCTION_CASING,
        MekanismBlocks.INDUCTION_PORT,
        MekanismBlocks.BASIC_INDUCTION_CELL,
        MekanismBlocks.ADVANCED_INDUCTION_CELL,
        MekanismBlocks.ELITE_INDUCTION_CELL,
        MekanismBlocks.ULTIMATE_INDUCTION_CELL,
        MekanismBlocks.BASIC_INDUCTION_PROVIDER,
        MekanismBlocks.ADVANCED_INDUCTION_PROVIDER,
        MekanismBlocks.ELITE_INDUCTION_PROVIDER,
        MekanismBlocks.ULTIMATE_INDUCTION_PROVIDER,
        MekanismBlocks.STRUCTURAL_GLASS
    ),
    THERMOELECTRIC_BOILER(
        MEK_MULTIBLOCKS,
        MekanismBlocks.BOILER_CASING,
        MekanismBlocks.BOILER_VALVE,
        MekanismBlocks.SUPERHEATING_ELEMENT,
        MekanismBlocks.PRESSURE_DISPERSER,
        MekanismBlocks.STRUCTURAL_GLASS
    ),
    TURBINE(
        MEK_MULTIBLOCKS,
        GeneratorsBlocks.TURBINE_CASING,
        GeneratorsBlocks.TURBINE_ROTOR,
        GeneratorsBlocks.TURBINE_VENT,
        GeneratorsBlocks.TURBINE_VALVE,
        MekanismBlocks.PRESSURE_DISPERSER,
        GeneratorsItems.TURBINE_BLADE,
        GeneratorsBlocks.ROTATIONAL_COMPLEX,
        GeneratorsBlocks.ELECTROMAGNETIC_COIL,
        MekanismBlocks.STRUCTURAL_GLASS,
        GeneratorsBlocks.SATURATING_CONDENSER
    ),

    FISSION_REACTOR(
        MEK_MULTIBLOCKS,
        GeneratorsBlocks.FISSION_REACTOR_CASING,
        GeneratorsBlocks.FISSION_REACTOR_PORT,
        GeneratorsBlocks.FISSION_FUEL_ASSEMBLY,
        GeneratorsBlocks.CONTROL_ROD_ASSEMBLY,
        GeneratorsBlocks.FISSION_REACTOR_LOGIC_ADAPTER,
        GeneratorsBlocks.REACTOR_GLASS
    ),

    MEK_FUSION_REACTOR(
        MEK_MULTIBLOCKS,
        GeneratorsBlocks.FUSION_REACTOR_CONTROLLER,
        GeneratorsBlocks.FUSION_REACTOR_FRAME,
        GeneratorsBlocks.FUSION_REACTOR_PORT,
        GeneratorsBlocks.FUSION_REACTOR_LOGIC_ADAPTER,
        GeneratorsBlocks.REACTOR_GLASS,
        GeneratorsBlocks.LASER_FOCUS_MATRIX,
        GeneratorsItems.HOHLRAUM,
        MekanismBlocks.LASER_AMPLIFIER
    ),
    SPS(
        MEK_MULTIBLOCKS,
        MekanismBlocks.SPS_CASING,
        MekanismBlocks.SPS_PORT,
        MekanismBlocks.SUPERCHARGED_COIL,
        MekanismBlocks.STRUCTURAL_GLASS
    ),

    MEK_TELEPORTER(
        MEK_MULTIBLOCKS,
        MekanismBlocks.TELEPORTER,
        MekanismBlocks.TELEPORTER_FRAME,
        MekanismItems.PORTABLE_TELEPORTER
    ),

    /******* GregTech Explosion! ********/

    SMALL_BOILERS(
        GTMachines.STEAM_SOLID_BOILER.left(),
        GTMachines.STEAM_SOLID_BOILER.right(),
        GTMachines.STEAM_LIQUID_BOILER.left(),
        GTMachines.STEAM_LIQUID_BOILER.right(),
        GTMachines.STEAM_SOLAR_BOILER.left(),
        GTMachines.STEAM_SOLAR_BOILER.right()
    ),

    STEAM_MACHINES(
        Stream.of(
            GTMachines.STEAM_EXTRACTOR, GTMachines.STEAM_MACERATOR, GTMachines.STEAM_COMPRESSOR,
            GTMachines.STEAM_HAMMER, GTMachines.STEAM_FURNACE, GTMachines.STEAM_ALLOY_SMELTER,
            GTMachines.STEAM_ROCK_CRUSHER, GTMachines.STEAM_MINER
        ).flatMap(pair -> Stream.of(pair.left(), pair.right())).toArray(ItemLike[]::new)
    ),

    LV_MACHINES(electricMachines(GTValues.LV).toArray(ItemLike[]::new)),
    MV_MACHINES(electricMachines(GTValues.MV).filter(machine -> !isGenerator(machine)).toArray(ItemLike[]::new)),
    MV_GENERATORS(electricMachines(GTValues.MV).filter(GroupUtilities::isGenerator).toArray(ItemLike[]::new)),

    ALL_TRANSFORMERS(),
    TRANSFORMERS(
        ALL_TRANSFORMERS,
        Stream.of(
            GTMachines.TRANSFORMER, GTMachines.HI_AMP_TRANSFORMER_2A, GTMachines.HI_AMP_TRANSFORMER_4A,
            GTMachines.POWER_TRANSFORMER
        ).flatMap(Arrays::stream).toArray(ItemLike[]::new)
    ),
    ACTIVE_TRANSFORMER(ALL_TRANSFORMERS, GTMultiMachines.ACTIVE_TRANSFORMER),

    LASER_POWER(
        Stream.concat(
            Stream.of(
                GTMachines.LASER_OUTPUT_HATCH_256, GTMachines.LASER_INPUT_HATCH_256,
                GTMachines.LASER_OUTPUT_HATCH_1024, GTMachines.LASER_INPUT_HATCH_1024,
                GTMachines.LASER_OUTPUT_HATCH_4096, GTMachines.LASER_INPUT_HATCH_4096
            ).flatMap(Arrays::stream).filter(Objects::nonNull),
            Stream.of(GTBlocks.LASER_PIPES[LaserPipeType.NORMAL.ordinal()])
        ).toArray(ItemLike[]::new)
    ),

    BATTERY_BUFFERS(
        Stream.of(GTMachines.BATTERY_BUFFER_4, GTMachines.BATTERY_BUFFER_8, GTMachines.BATTERY_BUFFER_16)
            .flatMap(Arrays::stream).filter(Objects::nonNull).toArray(ItemLike[]::new)
    ),

    GT_TOOLS(),
    TOOL_WIRE_CUTTER(GT_TOOLS, tools(WIRE_CUTTER, WIRE_CUTTER_LV, WIRE_CUTTER_HV, WIRE_CUTTER_IV)),
    TOOL_WRENCH(GT_TOOLS, tools(WRENCH, WRENCH_LV, WRENCH_HV, WRENCH_IV)),
    TOOL_SCREWDRIVER(GT_TOOLS, tools(SCREWDRIVER, SCREWDRIVER_LV, SCREWDRIVER_HV, SCREWDRIVER_IV)),
    TOOL_SOFT_MALLET(GT_TOOLS, tools(SOFT_MALLET)),
    TOOL_HARD_HAMMER(GT_TOOLS, tools(HARD_HAMMER)),
    TOOL_CROWBAR(GT_TOOLS, tools(CROWBAR)),
    TOOL_PLUNGER(GT_TOOLS, tools(PLUNGER)),
    TOOL_FILE(GT_TOOLS, tools(FILE)),
    TOOL_MORTAR(GT_TOOLS, tools(MORTAR)),
    TOOL_KNIFE(GT_TOOLS, tools(KNIFE)),
    TOOL_SAW(GT_TOOLS, tools(SAW)),
    TOOL_BUZZSAW(GT_TOOLS, tools(BUZZSAW_LV)),
    TOOL_PICKAXE(GT_TOOLS, tools(PICKAXE)),
    TOOL_MINING_HAMMER(GT_TOOLS, tools(MINING_HAMMER)),
    TOOL_DRILL(GT_TOOLS, tools(DRILL_LV, DRILL_MV, DRILL_HV, DRILL_EV, DRILL_IV)),
    TOOL_SHOVEL(GT_TOOLS, tools(SHOVEL)),
    TOOL_SPADE(GT_TOOLS, tools(SPADE)),
    TOOL_AXE(GT_TOOLS, tools(AXE)),
    TOOL_CHAINSAW(GT_TOOLS, tools(CHAINSAW_LV, CHAINSAW_HV, CHAINSAW_IV)),
    TOOL_HOE(GT_TOOLS, tools(HOE)),
    TOOL_SCYTHE(GT_TOOLS, tools(SCYTHE)),
    TOOL_SWORD(GT_TOOLS, tools(SWORD)),
    TOOL_BUTCHERY_KNIFE(GT_TOOLS, tools(BUTCHERY_KNIFE)),
    TOOL_SCANNER(GT_TOOLS, GTItems.PORTABLE_SCANNER, GTItems.PORTABLE_DEBUG_SCANNER),
    TOOL_PROSPECTOR(GT_TOOLS, GTItems.PROSPECTOR_LV, GTItems.PROSPECTOR_HV, GTItems.PROSPECTOR_LuV),
    TOOL_MAGNET(GT_TOOLS, GTItems.ITEM_MAGNET_LV, GTItems.ITEM_MAGNET_HV),
    TOOL_TERMINAL(GT_TOOLS, GTItems.TERMINAL),
    TOOL_VAJRA(GT_TOOLS, tools(SFTTools.VAJRA)),
    TOOL_MEMORY_CARD(GT_TOOLS, GTItems.MACHINE_MEMORY_CARD),
    TOOL_PAINT(
        GT_TOOLS,
        Stream.concat(Stream.of(GTItems.SPRAY_SOLVENT), GTItems.SPRAY_CAN_DYES.values().stream())
            .toArray(ItemLike[]::new)
    ),
    TOOL_LIGHTER(
        GT_TOOLS, GTItems.TOOL_MATCHES, GTItems.TOOL_MATCHBOX, GTItems.TOOL_LIGHTER_INVAR, GTItems.TOOL_LIGHTER_PLATINUM
    ),

    GT_CABLES(GTMaterialBlocks.CABLE_BLOCKS.values().stream().map(DeferredHolder::get).toArray(ItemLike[]::new)),

    GT_PIPES(
        Stream
            .concat(
                GTMaterialBlocks.ITEM_PIPE_BLOCKS.values().stream(),
                GTMaterialBlocks.FLUID_PIPE_BLOCKS.values().stream()
            )
            .map(DeferredHolder::get).toArray(ItemLike[]::new)
    ),

    GT_COVERS(),
    COVER_CONVEYOR(GT_COVERS, GTItems.CONVEYOR_MODULES),
    COVER_ROBOT_ARM(GT_COVERS, GTItems.ROBOT_ARMS),
    COVER_PUMP(GT_COVERS, GTItems.ELECTRIC_PUMPS),
    COVER_REGULATOR(GT_COVERS, GTItems.FLUID_REGULATORS),
    COVER_ITEMS(GT_COVERS, GTItems.ITEM_FILTER),
    COVER_ITEM_TAG(GT_COVERS, GTItems.TAG_FILTER),
    COVER_SMART(GT_COVERS, GTItems.SMART_ITEM_FILTER),
    COVER_COMPOSITE_ITEMS(GT_COVERS, GTItems.COMPOSITE_ITEM_FILTER),
    COVER_FLUIDS(GT_COVERS, GTItems.FLUID_FILTER),
    COVER_FLUID_TAG(GT_COVERS, GTItems.TAG_FLUID_FILTER),
    COVER_COMPOSITE_FLUIDS(GT_COVERS, GTItems.COMPOSITE_FLUID_FILTER),
    COVER_WATER(GT_COVERS, GTItems.COVER_INFINITE_WATER),
    COVER_VOID_ITEMS(GT_COVERS, GTItems.COVER_ITEM_VOIDING),
    COVER_OVERFLOW_ITEMS(GT_COVERS, GTItems.COVER_ITEM_VOIDING_ADVANCED),
    COVER_VOID_FLUIDS(GT_COVERS, GTItems.COVER_FLUID_VOIDING),
    COVER_OVERFLOW_FLUIDS(GT_COVERS, GTItems.COVER_FLUID_VOIDING_ADVANCED),
    COVER_ENDER_ITEMS(GT_COVERS, GTItems.COVER_ENDER_ITEM_LINK),
    COVER_ENDER_FLUIDS(GT_COVERS, GTItems.COVER_ENDER_FLUID_LINK),
    COVER_ENDER_SIGNAL(GT_COVERS, GTItems.COVER_ENDER_REDSTONE_LINK),
    COVER_CONTROLLER(GT_COVERS, GTItems.COVER_MACHINE_CONTROLLER),
    COVER_SHUTTER(GT_COVERS, GTItems.COVER_SHUTTER),
    COVER_ACTIVITY(GT_COVERS, GTItems.COVER_ACTIVITY_DETECTOR),
    COVER_PROGRESS(GT_COVERS, GTItems.COVER_ACTIVITY_DETECTOR_ADVANCED),
    COVER_INVENTORY(GT_COVERS, GTItems.COVER_ITEM_DETECTOR),
    COVER_ITEM_LIMITS(GT_COVERS, GTItems.COVER_ITEM_DETECTOR_ADVANCED),
    COVER_TANK(GT_COVERS, GTItems.COVER_FLUID_DETECTOR),
    COVER_FLUID_LIMITS(GT_COVERS, GTItems.COVER_FLUID_DETECTOR_ADVANCED),
    COVER_ENERGY(GT_COVERS, GTItems.COVER_ENERGY_DETECTOR),
    COVER_ENERGY_LIMITS(GT_COVERS, GTItems.COVER_ENERGY_DETECTOR_ADVANCED),
    COVER_MAINTENANCE(GT_COVERS, GTItems.COVER_MAINTENANCE_DETECTOR),
    COVER_MONITOR(GT_COVERS, GTItems.COVER_SCREEN),
    COVER_TRANSMITTER(GT_COVERS, GTItems.COVER_WIRELESS_TRANSMITTER),
    COVER_STORAGE(GT_COVERS, GTItems.COVER_STORAGE),
    COVER_FACADE(GT_COVERS, GTItems.COVER_FACADE),
    COVER_SOLAR(
        GT_COVERS, GTItems.COVER_SOLAR_PANEL, GTItems.COVER_SOLAR_PANEL_ULV, GTItems.COVER_SOLAR_PANEL_LV,
        GTItems.COVER_SOLAR_PANEL_MV, GTItems.COVER_SOLAR_PANEL_HV, GTItems.COVER_SOLAR_PANEL_EV,
        GTItems.COVER_SOLAR_PANEL_IV, GTItems.COVER_SOLAR_PANEL_LuV, GTItems.COVER_SOLAR_PANEL_ZPM,
        GTItems.COVER_SOLAR_PANEL_UV
    ),
    COVER_WIRELESS_ITEMS(GT_COVERS, SFTItems.WIRELESS_ITEM_TRANSFER_COVER),
    COVER_SORTED_ITEMS(GT_COVERS, SFTItems.ADVANCED_WIRELESS_ITEM_TRANSFER_COVER),
    COVER_WIRELESS_FLUIDS(GT_COVERS, SFTItems.WIRELESS_FLUID_TRANSFER_COVER),
    COVER_SORTED_FLUIDS(GT_COVERS, SFTItems.ADVANCED_WIRELESS_FLUID_TRANSFER_COVER),
    COVER_RECEIVER(GT_COVERS, SFTItems.WIRELESS_ENERGY_RECEIVE_COVERS),
    COVER_RECEIVER_4A(GT_COVERS, SFTItems.WIRELESS_ENERGY_RECEIVE_COVERS_4A),
    COVER_ACCELERATOR(GT_COVERS, SFTItems.COVER_ACCELERATES),
    COVER_PROGRAMMABLE(GT_COVERS, SFTItems.PROGRAMMABLE_COVER),
    COVER_CREATIVE(GT_COVERS, SFTItems.CREATIVE_ENERGY_COVER),

    PLATINUM_GROUP(
        Stream.of(
            GTMaterials.Platinum, GTMaterials.Palladium, GTMaterials.Rhodium, GTMaterials.Ruthenium,
            GTMaterials.Iridium, GTMaterials.Osmium, GTMaterials.PlatinumGroupSludge
        ).map(material -> ChemicalHelper.get(TagPrefix.dust, material).getItem()).toArray(ItemLike[]::new)
    ),

    PATTERN_BUFFERS(GTAEMachines.ME_PATTERN_BUFFER, SFTPartMachines.WILDCARD_ME_PATTERN_BUFFER_HATCH),

    WIRELESS_POWER(
        SFTPartMachines.WIRELESS_ENERGY_INTERFACE, SFTSingleMachines.WIRELESS_ENERGY_MONITOR,
        SFTItems.WIRELESS_ENERGY_BINDING_TOOL, SFTItems.WIRELESS_ENERGY_TERMINAL
    ),
    WIRELESS_POWER_HATCHES(
        WIRELESS_POWER, GTRegistries.MACHINES.stream()
            .filter(machine -> SFTCore.MOD_ID.equals(machine.getId().getNamespace()))
            .filter(machine -> {
                String path = machine.getId().getPath();
                return path.endsWith("_hatch") &&
                    (path.contains("_wireless_energy_") || path.contains("_wireless_laser_"));
            }).toArray(ItemLike[]::new)
    ),
    POWER_SUBSTATION(GTMultiMachines.POWER_SUBSTATION),

    ELECTRIC_BLAST_FURNACE(GTMultiMachines.ELECTRIC_BLAST_FURNACE),
    DISTILLATION_TOWER(GTMultiMachines.DISTILLATION_TOWER),
    LARGE_CHEMICAL_REACTOR(GTMultiMachines.LARGE_CHEMICAL_REACTOR),
    CHEMICAL_PLANT(
        SFTChemicalMachines.CHEMICAL_CONTROL_CORE,
        SFTChemicalMachines.CHEMICAL_JUNCTION_MODULE,
        SFTChemicalMachines.CHEMICAL_RESEARCH_MODULE,
        SFTChemicalMachines.INTEGRATED_CHEMICAL_MODULE,
        SFTChemicalMachines.AUTOMATED_CATALYST_MODULE,
        SFTChemicalMachines.GROUP_SUBSTITUTION_MODULE,
        SFTChemicalMachines.MOLECULAR_COUPLING_MODULE,
        SFTChemicalMachines.MOLECULAR_CLEAVAGE_MODULE,
        SFTChemicalMachines.MOLECULAR_CYCLIZATION_MODULE,
        SFTChemicalMachines.POLYMERIZATION_MODULE,
        SFTOpticalMachines.PHOTOCHEMICAL_REACTION_MODULE
    ),
    CHEMICAL_DOCKING(SFTBlocks.CHEMICAL_DOCKING_PORT, SFTBlocks.CHEMICAL_DOCKING_FRAME, SFTBlocks.CHEMICAL_DISPLAY),

    OPTICAL_NETWORK(),
    OPTICAL_TEST_SOURCE(SFTOpticalMachines.CREATIVE_LIGHT_SOURCE),
    OPTICAL_LASER(OPTICAL_NETWORK, SFTOpticalMachines.MASTER_OSCILLATOR_LASER),
    OPTICAL_OUTPUT(OPTICAL_NETWORK, SFTOpticalMachines.OUTPUT_PORT),
    OPTICAL_FIBER(OPTICAL_NETWORK, SFTBlocks.OPTICAL_FIBER_PIPE),
    OPTICAL_INPUT(OPTICAL_NETWORK, SFTOpticalMachines.INPUT_PORT),
    OPTICAL_PANEL(OPTICAL_NETWORK, SFTOpticalMachines.OPTICAL_MONITOR),
    OPTICAL_MIRROR(OPTICAL_NETWORK, SFTOpticalMachines.TURNING_MIRROR),
    OPTICAL_COLLIMATOR(OPTICAL_NETWORK, SFTOpticalMachines.COLLIMATING_STATION),
    OPTICAL_PASSTHROUGH(OPTICAL_NETWORK, SFTMagneticMachines.OPTICAL_PASSTHROUGH_HATCH),
    OPTICAL_SPLITTER(OPTICAL_NETWORK, SFTOpticalMachines.ACTIVE_BEAM_SPLITTER),
    OPTICAL_TOWER(OPTICAL_NETWORK, SFTOpticalMachines.FREQUENCY_CONVERSION_TOWER),
    OPTICAL_CRYSTALS(
        OPTICAL_NETWORK,
        Stream.concat(Stream.of(SFTBlocks.NONLINEAR_CRYSTAL_BLOCK), SFTBlocks.TUNED_CRYSTALS.values().stream())
            .toArray(ItemLike[]::new)
    ),
    OPTICAL_INTERFERENCE(OPTICAL_NETWORK, SFTOpticalMachines.INTERFERENCE_WRITER),
    OPTICAL_DIRECT(OPTICAL_NETWORK, SFTOpticalMachines.LASER_DIRECT_WRITER),
    OPTICAL_STEPPER(OPTICAL_NETWORK, SFTOpticalMachines.PROJECTION_STEPPER),
    OPTICAL_MASK(OPTICAL_NETWORK, SFTOpticalMachines.MASK_HATCH),
    OPTICAL_ANNEALING(OPTICAL_NETWORK, SFTOpticalMachines.LASER_ANNEALING_FURNACE),
    OPTICAL_REFINER(OPTICAL_NETWORK, SFTOpticalMachines.LASER_ZONE_REFINER),
    OPTICAL_PHOTOCHEMISTRY(OPTICAL_NETWORK, SFTOpticalMachines.PHOTOCHEMICAL_REACTION_MODULE),

    GROUND_FACILITIES(),
    CREW_LAUNCH(
        GROUND_FACILITIES, SFTSpaceMachines.LAUNCH_COMPLEX_CREW, SFTBlocks.CREW_WINDOW, SFTBlocks.PAYLOAD_FAIRING
    ),
    MODULATOR(GROUND_FACILITIES, SFTSpaceMachines.MAGNETO_OPTIC_MODULATOR),
    UPLINK(GROUND_FACILITIES, SFTSpaceMachines.COHERENT_UPLINK),
    CELESTIAL_GATES(GROUND_FACILITIES, SFTSpaceMachines.GATE_MODULES.toArray(ItemLike[]::new)),

    SPACE_STATION(),
    STATION_HUB(
        SPACE_STATION, SFTSpaceMachines.STATION_CORE, SFTSpaceMachines.ORBITAL_CORRIDOR, SFTSpaceMachines.TRUSS_NODE,
        SFTSpaceMachines.TRUSS_CROSSING, SFTBlocks.ORBITAL_DOCKING_PORT, SFTBlocks.ORBITAL_DOCKING_FRAME
    ),
    STATION_COOLING(SPACE_STATION, SFTSpaceMachines.RADIATOR_WING, SFTBlocks.HEAT_RADIATOR),
    STATION_RECEIVER(SPACE_STATION, SFTSpaceMachines.ORBITAL_RECEIVER),
    STATION_CAPTURE(SPACE_STATION, SFTSpaceMachines.ORBITAL_CAPTURE_RING),
    STATION_WORKSHOP(SPACE_STATION, SFTSpaceMachines.INDUSTRIAL_HABITAT),
    STATION_PRODUCTION(SPACE_STATION, SFTSpaceMachines.MICROGRAVITY_LAB, SFTSpaceMachines.SOLAR_WIND_SAIL),

    PLANETARY_OUTPOST(),
    OUTPOST_HUB(
        PLANETARY_OUTPOST, SFTSpaceMachines.OUTPOST_CORE, SFTSpaceMachines.OUTPOST_CORRIDOR,
        SFTSpaceMachines.OUTPOST_JUNCTION, SFTSpaceMachines.OUTPOST_CROSSING,
        SFTBlocks.OUTPOST_DOCKING_PORT, SFTBlocks.OUTPOST_DOCKING_FRAME
    ),
    OUTPOST_WORKSHOP(PLANETARY_OUTPOST, SFTSpaceMachines.SHIELDED_HABITAT),
    OUTPOST_FIELD(PLANETARY_OUTPOST, SFTSpaceMachines.FLUX_RESERVOIR),
    PLUME_COLLECTION(PLANETARY_OUTPOST, SFTSpaceMachines.PLUME_LAUNCHER),
    MERCURY_FREIGHT(PLANETARY_OUTPOST, SFTSpaceMachines.MASS_DRIVER),
    MERCURY_PRODUCTION(
        PLANETARY_OUTPOST, SFTSpaceMachines.SOLAR_FURNACE, SFTSpaceMachines.STELLAR_PUMP,
        SFTSpaceMachines.MANTLE_EXTRACTOR
    ),
    HABITAT_DOORS(SFTBlocks.AIRLOCK_DOOR),

    ASSEMBLY_LINE(GTMultiMachines.ASSEMBLY_LINE),
    FUSION_REACTORS(
        GTMultiMachines.FUSION_REACTOR[GTValues.LuV], GTMultiMachines.FUSION_REACTOR[GTValues.ZPM],
        GTMultiMachines.FUSION_REACTOR[GTValues.UV]
    ),

    GT_RESEARCH(),
    DATA_BANK(
        GT_RESEARCH,
        GTResearchMachines.DATA_BANK, GTResearchMachines.DATA_HATCH_TRANSMITTER, GTResearchMachines.DATA_HATCH_RECEIVER,
        GTResearchMachines.BASIC_DATA_ACCESS_HATCH, GTResearchMachines.DATA_ACCESS_HATCH,
        GTResearchMachines.ADVANCED_DATA_ACCESS_HATCH, GTBlocks.OPTICAL_PIPES[OpticalPipeType.NORMAL.ordinal()]
    ),
    HPCA(
        GT_RESEARCH,
        GTResearchMachines.HIGH_PERFORMANCE_COMPUTING_ARRAY, GTResearchMachines.HPCA_COMPUTATION_COMPONENT,
        GTResearchMachines.HPCA_ADVANCED_COMPUTATION_COMPONENT, GTResearchMachines.HPCA_EMPTY_COMPONENT,
        GTResearchMachines.HPCA_HEAT_SINK_COMPONENT, GTResearchMachines.HPCA_ACTIVE_COOLER_COMPONENT,
        GTResearchMachines.HPCA_BRIDGE_COMPONENT
    ),
    RESEARCH_STATION(
        GT_RESEARCH,
        GTResearchMachines.RESEARCH_STATION, GTResearchMachines.OBJECT_HOLDER,
        GTResearchMachines.COMPUTATION_HATCH_TRANSMITTER, GTResearchMachines.COMPUTATION_HATCH_RECEIVER
    ),
    NETWORK_SWITCH(GT_RESEARCH, GTResearchMachines.NETWORK_SWITCH),

    CLEANROOM(GTMultiMachines.CLEANROOM, GTBlocks.FILTER_CASING, GTBlocks.FILTER_CASING_STERILE),
    COMMON_FACTORY(SFTMultiMachines.COMMON_FACTORY),
    WHALE_CULTIVATION_TANK(SFTMultiMachines.WHALE_CULTIVATION_TANK),

    PARALLEL_HATCHES(PartAbility.PARALLEL_HATCH.getAllBlocks().toArray(ItemLike[]::new)),
    PARALLEL_MACHINES(parallelMachines()),

    ME_PORTS(),
    ME_INPUTS(
        ME_PORTS,
        GTAEMachines.ITEM_IMPORT_BUS_ME, GTAEMachines.FLUID_IMPORT_HATCH_ME,
        SFTPartMachines.ME_CHEMICAL_INPUT_HATCH, SFTPartMachines.ME_IMPORT_BUFFER
    ),
    ME_STOCKING_INPUTS(
        ME_PORTS,
        GTAEMachines.STOCKING_IMPORT_BUS_ME, GTAEMachines.STOCKING_IMPORT_HATCH_ME,
        SFTPartMachines.ME_CHEMICAL_STOCKING_INPUT_HATCH, SFTPartMachines.ME_STOCKING_IMPORT_BUFFER
    ),
    ME_OUTPUTS(
        ME_PORTS,
        GTAEMachines.ITEM_EXPORT_BUS_ME, GTAEMachines.FLUID_EXPORT_HATCH_ME,
        SFTPartMachines.ME_CHEMICAL_OUTPUT_HATCH, SFTPartMachines.ME_EXPORT_BUFFER
    ),
    CHEMICAL_HATCHES(
        ME_PORTS,
        Stream.of(
            SFTPartMachines.CHEMICAL_IMPORT_HATCH, SFTPartMachines.CHEMICAL_EXPORT_HATCH,
            SFTPartMachines.CHEMICAL_IMPORT_HATCH_4X, SFTPartMachines.CHEMICAL_EXPORT_HATCH_4X,
            SFTPartMachines.CHEMICAL_IMPORT_HATCH_9X, SFTPartMachines.CHEMICAL_EXPORT_HATCH_9X,
            new ItemLike[] {
                SFTPartMachines.ME_CHEMICAL_INPUT_HATCH, SFTPartMachines.ME_CHEMICAL_STOCKING_INPUT_HATCH,
                SFTPartMachines.ME_CHEMICAL_OUTPUT_HATCH
            }
        ).flatMap(Arrays::stream).toArray(ItemLike[]::new)
    ),

    MAINTENANCE_HATCHES(),
    MAINTENANCE(MAINTENANCE_HATCHES, GTMachines.MAINTENANCE_HATCH),
    CONFIGURABLE_MAINTENANCE(MAINTENANCE_HATCHES, GTMachines.CONFIGURABLE_MAINTENANCE_HATCH),
    AUTO_MAINTENANCE(MAINTENANCE_HATCHES, GTMachines.AUTO_MAINTENANCE_HATCH),
    CLEANING_MAINTENANCE(MAINTENANCE_HATCHES, GTMachines.CLEANING_MAINTENANCE_HATCH),
    CONFIGURABLE_AUTO_MAINTENANCE(MAINTENANCE_HATCHES, SFTPartMachines.CONFIGURABLE_AUTO_MAINTENANCE_HATCH),
    CONFIGURABLE_CLEANING_MAINTENANCE(MAINTENANCE_HATCHES, SFTPartMachines.CONFIGURABLE_CLEANING_MAINTENANCE_HATCH),
    CONFIGURABLE_STERILE_MAINTENANCE(MAINTENANCE_HATCHES, SFTPartMachines.CONFIGURABLE_STERILE_MAINTENANCE_HATCH),

    ORE_PRODUCTION(
        SFTMultiMachines.MECHANICAL_MINER,
        SFTSingleMachines.ORE_REPLICATOR
    );

    private final ItemLike[] components;
    private final List<SFTPonderGroup> subgroups = new ArrayList<>();

    SFTPonderGroup(ItemLike... components) {
        this.components = components;
    }

    /**
     * A subgroup contributes all enabled items to its parent and its first item to the index.
     */
    SFTPonderGroup(SFTPonderGroup parent, ItemLike... components) {
        this(Arrays.stream(components).filter(Objects::nonNull).toArray(ItemLike[]::new));
        parent.subgroups.add(this);
    }

    public ItemLike[] getComponents() {
        if (subgroups.isEmpty()) {
            return components;
        }
        var nested = subgroups.stream().map(SFTPonderGroup::getComponents).flatMap(Arrays::stream);
        return Stream.concat(Arrays.stream(components), nested)
            .distinct().toArray(ItemLike[]::new);
    }

    public ItemLike representative() {
        return getComponents()[0];
    }

    public Stream<ItemLike> representatives() {
        return subgroups.stream().map(SFTPonderGroup::representative);
    }

    private ItemLike[] merge(ItemLike... others) {
        return concat(getComponents(), others);
    }

    private static <T> T[] concat(T[] first, T[] second) {
        var result = Arrays.copyOf(first, first.length + second.length);
        System.arraycopy(second, 0, result, first.length, second.length);
        return result;
    }
}

final class GroupUtilities {

    static ItemLike[] tools(GTToolType... types) {
        // GTM's ArrayTable includes null cells for unsupported material/tool pairs. Keep manual tools first.
        var table = GTMaterialItems.TOOL_ITEMS;
        return Arrays.stream(types)
            .flatMap(type -> table.rowKeySet().stream().map(material -> table.get(material, type)))
            .filter(Objects::nonNull)
            .map(entry -> entry.get().asItem())
            .toArray(ItemLike[]::new);
    }

    static Stream<MachineDefinition> electricMachines(int tier) {
        var machines = GTRegistries.MACHINES.stream()
            .filter(machine -> machine.getTier() == tier && !(machine instanceof MultiblockMachineDefinition))
            // High-pressure steam machines also use tier 1.
            .filter(machine -> machine.getId().getPath().startsWith(GTValues.VNL[tier] + "_"))
            .filter(machine -> machine.getRecipeTypes().length > 0);
        var utilities = Stream
            .of(GTMachines.PUMP, GTMachines.FISHER, GTMachines.BLOCK_BREAKER, GTMachines.WIRELESS_CHARGER)
            .map(tiers -> tiers[tier]).map(DeferredHolder::value);
        return Stream.concat(machines, utilities).distinct();
    }

    static boolean isGenerator(MachineDefinition machine) {
        return Arrays.stream(machine.getRecipeTypes()).anyMatch(type -> type.getMaxOutputs(EURecipeCapability.CAP) > 0);
    }

    static ItemLike[] parallelMachines() {
        var standard = GTRegistries.MACHINES.stream().filter(
            machine -> machine instanceof MultiblockMachineDefinition && supportsParallel(machine.getRecipeModifier())
        );
        // Machine-specific modifiers are method references, not shared modifier instances.
        var special = Stream.of(
            GTMultiMachines.MULTI_SMELTER,
            SFTMultiMachines.MECHANICAL_BOX, SFTMultiMachines.COMMON_FACTORY,
            SFTMultiMachines.LARGE_GAS_COLLECTOR, SFTMultiMachines.ORE_PROCESSOR,
            SFTMultiMachines.ADVANCED_ASSEMBLY_LINE
        ).map(DeferredHolder::get);
        return Stream.concat(standard, special).distinct().toArray(ItemLike[]::new);
    }

    static boolean supportsParallel(RecipeModifier modifier) {
        if (modifier instanceof RecipeModifierList list) {
            return Arrays.stream(list.getModifiers()).anyMatch(GroupUtilities::supportsParallel);
        }
        return modifier == GTRecipeModifiers.PARALLEL_HATCH;
    }
}
