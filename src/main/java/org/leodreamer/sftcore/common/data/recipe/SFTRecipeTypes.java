package org.leodreamer.sftcore.common.data.recipe;

import org.leodreamer.sftcore.api.gui.CircuitFabricationUI;
import org.leodreamer.sftcore.api.gui.chemical.ChemicalRecipeUI;
import org.leodreamer.sftcore.api.gui.chemical.ProcessRecipeUI;
import org.leodreamer.sftcore.api.gui.magnetic.MagneticRecipeUI;
import org.leodreamer.sftcore.api.gui.optical.OpticalRecipeUI;
import org.leodreamer.sftcore.api.recipe.capability.ChemicalRecipeCapability;
import org.leodreamer.sftcore.api.recipe.capability.OpticalRecipeCapability;
import org.leodreamer.sftcore.common.machine.multiblock.chemical.AutomatedCatalysis;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.recipe.gui.ProgressBarTextureSet;
import com.gregtechceu.gtceu.api.registry.registrate.builder.GTRecipeTypeBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.common.data.GTSoundEntries;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.GTRecipeTypeUIs;
import com.gregtechceu.gtceu.common.recipe.gui.GTRecipeUIModifiers;

import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.GENERATOR;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.MULTIBLOCK;
import static org.leodreamer.sftcore.SFTCore.REGISTRATE;

public final class SFTRecipeTypes {

    public static void init() {}

    // Create
    public static final GTRecipeTypeEntry MECHANICAL_MINER_RECIPES = REGISTRATE
        .recipeType("mechanical_miner", MULTIBLOCK)
        .setMaxIOSize(0, 1, 0, 0)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.MINER)
        .register();

    public static final GTRecipeTypeEntry WHALE_CULTIVATION_RECIPES = REGISTRATE
        .recipeType("fishbig_maker", MULTIBLOCK)
        .lang("Whale Cultivation Tank")
        .setMaxIOSize(9, 1, 3, 0)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.CHEMICAL)
        .register();

    public static final GTRecipeTypeEntry MECHANICAL_BOX_RECIPES = REGISTRATE
        .recipeType("mechanical_box", MULTIBLOCK)
        .setMaxIOSize(18, 18, 9, 9)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.ASSEMBLER)
        .register();

    // AE2
    public static final GTRecipeTypeEntry CRYSTAL_REACTION_RECIPES = REGISTRATE
        .recipeType("crystal_reaction", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(3, 1, 1, 1)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.ELECTROLYZER)
        .register();

    public static final GTRecipeTypeEntry LARGE_INSCRIBER = REGISTRATE
        .recipeType("large_inscriber", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(3, 1, 1, 0)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.ASSEMBLER)
        .register();

    // Mekanism
    public static final GTRecipeTypeEntry MEKANISM_NUCLEAR_REACTION_RECIPES = REGISTRATE
        .recipeType("mekanism_nuclear_reaction", GENERATOR)
        .setEUIO(IO.OUT)
        .setMaxIOSize(1, 0, 1, 1)
        .setMaxSize(IO.IN, ChemicalRecipeCapability.CAP, 1)
        .setMaxSize(IO.OUT, ChemicalRecipeCapability.CAP, 1)
        .UI(builder -> ChemicalRecipeUI.apply(builder).setProgressBar(GTGuiTextures.PROGRESS_FUSION))
        .setSound(GTSoundEntries.TURBINE)
        .register();

    public static final GTRecipeTypeEntry MEKANISM_PROCESSING_RECIPES = REGISTRATE
        .recipeType("common_mekanism_processing", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(3, 3, 3, 3)
        .setMaxSize(IO.IN, ChemicalRecipeCapability.CAP, 3)
        .setMaxSize(IO.OUT, ChemicalRecipeCapability.CAP, 3)
        .UI(builder -> ChemicalRecipeUI.apply(builder).setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.MIXER)
        .register();

    // GregTech
    public static final GTRecipeTypeEntry GREENHOUSE_RECIPES = REGISTRATE
        .recipeType("greenhouse", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(3, 4, 1, 0)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.SCIENCE)
        .register();

    public static final GTRecipeTypeEntry OIL_DRILLING_RECIPES = REGISTRATE
        .recipeType("oil_drilling_rig", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(1, 1, 1, 1)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.DRILL_TOOL)
        .register();

    public static final GTRecipeTypeEntry DESULFURIZE_RECIPES = REGISTRATE
        .recipeType("desulfurize", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(1, 2, 1, 2)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW_MULTIPLE))
        .setSound(GTSoundEntries.CHEMICAL)
        .register();

    public static final GTRecipeTypeEntry HURRY_UP_RECIPES = REGISTRATE
        .recipeType("hurry_up", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(2, 1, 2, 0)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.ASSEMBLER)
        .register();

    public static final GTRecipeTypeEntry LARGE_GAS_COLLECTOR_RECIPES = REGISTRATE
        .recipeType("large_gas_collector", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(2, 0, 0, 1)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_GAS_COLLECTOR))
        .setSound(GTSoundEntries.COOLING)
        .register();

    public static final GTRecipeTypeEntry SEMICONDUCTOR_BLAST_RECIPES = REGISTRATE
        .recipeType("semiconductor_blast_furnace", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(3, 1, 1, 0)
        .UI(
            builder -> builder
                .setProgressBar(GTGuiTextures.PROGRESS_ARROW)
                .addRecipeUIModifier(GTRecipeUIModifiers.TEMP_COIL_INFO)
        )
        .setSound(GTSoundEntries.FURNACE)
        .register();

    public static final GTRecipeTypeEntry ORE_PROCESSING = REGISTRATE
        .recipeType("ore_processing", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(2, 12, 1, 0)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.MACERATOR)
        .register();

    // Modular chemistry
    public static final GTRecipeTypeEntry POLYMERIZATION_RECIPES = REGISTRATE
        .recipeType("polymerization", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(2, 1, 3, 2)
        .UI(builder -> builder.customRecipeTypeUI(ProcessRecipeUI.POLYMERIZATION))
        .setSound(GTSoundEntries.CHEMICAL)
        .register();

    public static final GTRecipeTypeEntry SUBSTITUTION_RECIPES = REGISTRATE
        .recipeType("substitution", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(2, 1, 3, 2)
        .UI(builder -> builder.customRecipeTypeUI(ProcessRecipeUI.SUBSTITUTION))
        .setSound(GTSoundEntries.CHEMICAL)
        .register();

    public static final GTRecipeTypeEntry COUPLING_RECIPES = REGISTRATE
        .recipeType("coupling", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(2, 1, 3, 2)
        .UI(builder -> builder.customRecipeTypeUI(ProcessRecipeUI.COUPLING))
        .setSound(GTSoundEntries.CHEMICAL)
        .register();

    public static final GTRecipeTypeEntry CLEAVAGE_RECIPES = REGISTRATE
        .recipeType("cleavage", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(2, 1, 3, 2)
        .UI(builder -> builder.customRecipeTypeUI(ProcessRecipeUI.CLEAVAGE))
        .setSound(GTSoundEntries.CHEMICAL)
        .register();

    public static final GTRecipeTypeEntry CYCLIZATION_RECIPES = REGISTRATE
        .recipeType("cyclization", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(2, 1, 3, 2)
        .UI(builder -> builder.customRecipeTypeUI(ProcessRecipeUI.CYCLIZATION))
        .setSound(GTSoundEntries.CHEMICAL)
        .register();

    public static final GTRecipeTypeEntry CHEMICAL_PLANT_RECIPES = REGISTRATE
        .recipeType("chemical_plant", MULTIBLOCK)
        .lang("Integrated Chemical Processing")
        .setEUIO(IO.IN)
        .setMaxIOSize(4, 2, 4, 3)
        .addCustomRecipeLogic(AutomatedCatalysis.INSTANCE)
        .UI(builder -> builder.customRecipeTypeUI(ProcessRecipeUI.CHEMICAL_PLANT))
        .setSound(GTSoundEntries.CHEMICAL)
        .register();

    // Advanced manufacturing
    public static final GTRecipeTypeEntry ROLL_TO_ROLL_RECIPES = REGISTRATE
        .recipeType("roll_to_roll", MULTIBLOCK)
        .lang("Roll-to-Roll Printing")
        .setEUIO(IO.IN)
        .setMaxIOSize(4, 2, 4, 1)
        .UI(builder -> builder.customRecipeTypeUI(ProcessRecipeUI.ROLL_TO_ROLL))
        .setSound(GTSoundEntries.ASSEMBLER)
        .register();

    public static final GTRecipeTypeEntry WAFER_FABRICATION_RECIPES = REGISTRATE
        .recipeType("wafer_fabrication", MULTIBLOCK)
        .lang("Wafer Fabrication")
        .setEUIO(IO.IN)
        .setMaxIOSize(2, 2, 2, 0)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.ELECTROLYZER)
        .register();

    public static final GTRecipeTypeEntry PRECISION_CIRCUIT_FABRICATION_RECIPES = REGISTRATE
        .recipeType("precision_circuit_fabrication", MULTIBLOCK)
        .lang("Precision Circuit Fabrication")
        .setEUIO(IO.IN)
        .setMaxIOSize(17, 1, 4, 0)
        .UI(builder -> builder.customRecipeTypeUI(CircuitFabricationUI::buildMainRow))
        .setSound(GTSoundEntries.ASSEMBLER)
        .register();

    public static final GTRecipeTypeEntry COMPONENT_WORKSHOP_RECIPES = REGISTRATE
        .recipeType("component_workshop", MULTIBLOCK)
        .lang("Flexible Component Assembly")
        .setEUIO(IO.IN)
        .setMaxIOSize(16, 1, 4, 0)
        .UI(builder -> builder.customRecipeTypeUI(GTRecipeTypeUIs.ASSLINE))
        .setSound(GTSoundEntries.ASSEMBLER)
        .register();

    public static final GTRecipeTypeEntry ELECTRIC_IMPLOSION_RECIPES = REGISTRATE
        .recipeType("electric_implosion", MULTIBLOCK)
        .lang("Electric Implosion")
        .setEUIO(IO.IN)
        .setMaxIOSize(2, 2, 0, 0)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.COMPRESSOR)
        .register();

    public static final GTRecipeTypeEntry CRYOGENIC_RECOVERY_RECIPES = REGISTRATE
        .recipeType("cryogenic_recovery", MULTIBLOCK)
        .lang("Cryogenic Processing")
        .setEUIO(IO.IN)
        .setMaxIOSize(1, 1, 2, 1)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.COOLING)
        .register();

    public static final GTRecipeTypeEntry FUSION_GENERATION_RECIPES = REGISTRATE
        .recipeType("fusion_generation", GENERATOR)
        .setEUIO(IO.OUT)
        .setMaxIOSize(0, 0, 0, 0)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_FUSION))
        .setSound(GTSoundEntries.TURBINE)
        .register();

    // Magnetics
    public static final GTRecipeTypeEntry ADIABATIC_DEMAGNETIZATION_RECIPES = REGISTRATE
        .recipeType("adiabatic_demagnetization_refrigerator", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(0, 0, 1, 1)
        .UI(builder -> builder.setProgressBarSupplier(MagneticRecipeUI.POLES))
        .setSound(GTSoundEntries.COOLING)
        .register();

    public static final GTRecipeTypeEntry LEVITATION_SMELTING_RECIPES = optical(
        "containerless_levitation_smelter", IO.IN, MagneticRecipeUI.LEVITATION
    )
        .setEUIO(IO.IN).setMaxIOSize(1, 1, 0, 0).register();

    public static final GTRecipeTypeEntry PULSED_PHASE_TRANSITION_RECIPES = optical(
        "pulsed_high_pressure_phase_transition_chamber", IO.IN
    )
        .setEUIO(IO.IN).setMaxIOSize(4, 1, 1, 1).register();

    // Space
    public static final GTRecipeTypeEntry MICROGRAVITY_LAB_RECIPES = REGISTRATE
        .recipeType("microgravity_lab", MULTIBLOCK)
        .setEUIO(IO.IN).setMaxIOSize(6, 3, 3, 2)
        .setSound(GTSoundEntries.SCIENCE)
        .register();

    public static final GTRecipeTypeEntry SOLAR_FURNACE_RECIPES = REGISTRATE
        .recipeType("solar_furnace", MULTIBLOCK)
        .setEUIO(IO.IN).setMaxIOSize(6, 3, 3, 2)
        .UI(
            builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW)
                .addRecipeUIModifier(GTRecipeUIModifiers.TEMP_COIL_INFO)
        )
        .setSound(GTSoundEntries.FURNACE)
        .register();

    public static final GTRecipeTypeEntry MANTLE_EXTRACTOR_RECIPES = REGISTRATE
        .recipeType("mantle_extractor", MULTIBLOCK)
        .setEUIO(IO.IN).setMaxIOSize(0, 1, 0, 1)
        .setSound(GTSoundEntries.MINER)
        .register();

    public static final GTRecipeTypeEntry STELLAR_PUMP_RECIPES = optical("stellar_pump", IO.OUT)
        .setEUIO(IO.IN).setMaxIOSize(0, 0, 0, 0).register();

    // Optics
    public static final GTRecipeTypeEntry MASTER_OSCILLATOR_LASER_RECIPES = optical("master_oscillator_laser", IO.OUT)
        .setEUIO(IO.IN).setMaxIOSize(0, 0, 1, 0).register();

    public static final GTRecipeTypeEntry INTERFERENCE_WRITER_RECIPES = optical("interference_writer", IO.IN)
        .setEUIO(IO.IN).setMaxIOSize(1, 1, 0, 0).register();

    public static final GTRecipeTypeEntry PROJECTION_STEPPER_RECIPES = optical("projection_stepper", IO.IN)
        .setEUIO(IO.IN).setMaxIOSize(2, 1, 1, 0).register();

    public static final GTRecipeTypeEntry LASER_DIRECT_WRITER_RECIPES = optical("laser_direct_writer", IO.IN)
        .setEUIO(IO.IN).setMaxIOSize(1, 1, 0, 0).register();

    public static final GTRecipeTypeEntry LASER_ANNEALING_FURNACE_RECIPES = optical("laser_annealing_furnace", IO.IN)
        .setEUIO(IO.IN).setMaxIOSize(1, 1, 0, 0).register();

    public static final GTRecipeTypeEntry PHOTOCHEMICAL_REACTION_MODULE_RECIPES = optical(
        "photochemical_reaction_module", IO.IN
    )
        .setEUIO(IO.IN).setMaxIOSize(0, 0, 1, 1).register();

    public static final GTRecipeTypeEntry LASER_ZONE_REFINER_RECIPES = optical(
        "laser_zone_refiner", IO.IN, MagneticRecipeUI.ZONE_REFINING
    )
        .setMaxIOSize(1, 1, 0, 0).register();

    private static GTRecipeTypeBuilder optical(String name, IO light) {
        return optical(name, light, GTGuiTextures.PROGRESS_ARROW);
    }

    private static GTRecipeTypeBuilder optical(String name, IO light, ProgressBarTextureSet progress) {
        return REGISTRATE.recipeType(name, MULTIBLOCK)
            .setMaxSize(light, OpticalRecipeCapability.CAP, 1)
            .UI(builder -> OpticalRecipeUI.apply(builder).setProgressBar(progress))
            .setSound(GTSoundEntries.SCIENCE);
    }
}
