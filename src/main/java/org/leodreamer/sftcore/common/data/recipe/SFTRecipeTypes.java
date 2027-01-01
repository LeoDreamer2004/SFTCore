package org.leodreamer.sftcore.common.data.recipe;

import org.leodreamer.sftcore.api.gui.chemical.ChemicalRecipeUI;
import org.leodreamer.sftcore.api.gui.chemical.ProcessRecipeUI;
import org.leodreamer.sftcore.api.gui.optical.OpticalRecipeUI;
import org.leodreamer.sftcore.api.recipe.capability.ChemicalRecipeCapability;
import org.leodreamer.sftcore.api.recipe.capability.OpticalRecipeCapability;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.common.data.GTSoundEntries;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.GTRecipeTypeUIs;
import com.gregtechceu.gtceu.common.recipe.gui.GTRecipeUIModifiers;

import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.GENERATOR;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.MULTIBLOCK;
import static org.leodreamer.sftcore.SFTCore.REGISTRATE;

public final class SFTRecipeTypes {

    public static final String KINETIC = "kinetic";

    public static void init() {}

    // Create
    public static final GTRecipeTypeEntry MECHANICAL_MINER_RECIPES = REGISTRATE
        .recipeType("mechanical_miner", KINETIC)
        .setMaxIOSize(0, 1, 0, 0)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.MINER)
        .register();

    public static final GTRecipeTypeEntry WHALE_CULTIVATION_RECIPES = REGISTRATE
        .recipeType("fishbig_maker", KINETIC)
        .lang("Whale Cultivation Tank")
        .setMaxIOSize(9, 1, 3, 0)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.CHEMICAL)
        .register();

    public static final GTRecipeTypeEntry MECHANICAL_BOX_RECIPES = REGISTRATE
        .recipeType("mechanical_box", KINETIC)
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
        .setEUIO(IO.IN)
        .setMaxIOSize(4, 2, 4, 3)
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

    // Optics
    public static final GTRecipeTypeEntry MASTER_OSCILLATOR_LASER_RECIPES = REGISTRATE
        .recipeType("master_oscillator_laser", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(0, 0, 1, 0)
        .setMaxSize(IO.IN, OpticalRecipeCapability.CAP, 0)
        .setMaxSize(IO.OUT, OpticalRecipeCapability.CAP, 1)
        .UI(builder -> OpticalRecipeUI.apply(builder).setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.SCIENCE)
        .register();

    public static final GTRecipeTypeEntry INTERFERENCE_WRITER_RECIPES = REGISTRATE
        .recipeType("interference_writer", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(1, 1, 0, 0)
        .setMaxSize(IO.IN, OpticalRecipeCapability.CAP, 1)
        .setMaxSize(IO.OUT, OpticalRecipeCapability.CAP, 0)
        .UI(builder -> OpticalRecipeUI.apply(builder).setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.SCIENCE)
        .register();

    public static final GTRecipeTypeEntry PROJECTION_STEPPER_RECIPES = REGISTRATE
        .recipeType("projection_stepper", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(2, 1, 1, 0)
        .setMaxSize(IO.IN, OpticalRecipeCapability.CAP, 1)
        .setMaxSize(IO.OUT, OpticalRecipeCapability.CAP, 0)
        .UI(builder -> OpticalRecipeUI.apply(builder).setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.SCIENCE)
        .register();

    public static final GTRecipeTypeEntry LASER_DIRECT_WRITER_RECIPES = REGISTRATE
        .recipeType("laser_direct_writer", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(1, 1, 0, 0)
        .setMaxSize(IO.IN, OpticalRecipeCapability.CAP, 1)
        .setMaxSize(IO.OUT, OpticalRecipeCapability.CAP, 0)
        .UI(builder -> OpticalRecipeUI.apply(builder).setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.SCIENCE)
        .register();

    public static final GTRecipeTypeEntry LASER_ANNEALING_FURNACE_RECIPES = REGISTRATE
        .recipeType("laser_annealing_furnace", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(1, 1, 0, 0)
        .setMaxSize(IO.IN, OpticalRecipeCapability.CAP, 1)
        .setMaxSize(IO.OUT, OpticalRecipeCapability.CAP, 0)
        .UI(builder -> OpticalRecipeUI.apply(builder).setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.SCIENCE)
        .register();

    public static final GTRecipeTypeEntry PHOTOCHEMICAL_FLOW_CELL_RECIPES = REGISTRATE
        .recipeType("photochemical_flow_cell", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(0, 0, 1, 1)
        .setMaxSize(IO.IN, OpticalRecipeCapability.CAP, 1)
        .setMaxSize(IO.OUT, OpticalRecipeCapability.CAP, 0)
        .UI(builder -> OpticalRecipeUI.apply(builder).setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.SCIENCE)
        .register();

    public static final GTRecipeTypeEntry LASER_ZONE_REFINER_RECIPES = REGISTRATE
        .recipeType("laser_zone_refiner", MULTIBLOCK)
        .setMaxIOSize(1, 1, 0, 0)
        .setMaxSize(IO.IN, OpticalRecipeCapability.CAP, 1)
        .setMaxSize(IO.OUT, OpticalRecipeCapability.CAP, 0)
        .UI(builder -> OpticalRecipeUI.apply(builder).setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.SCIENCE)
        .register();
}
