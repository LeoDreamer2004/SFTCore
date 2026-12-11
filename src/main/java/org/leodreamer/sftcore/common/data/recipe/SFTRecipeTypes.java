package org.leodreamer.sftcore.common.data.recipe;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.gui.chemical.ChemicalRecipeUI;
import org.leodreamer.sftcore.api.recipe.capability.ChemicalRecipeCapability;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.recipe.gui.RecipeUIModifier;
import com.gregtechceu.gtceu.api.registry.registrate.builder.GTRecipeTypeBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.common.data.GTSoundEntries;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.recipe.gui.GTRecipeUIModifiers;

import net.minecraft.world.item.crafting.RecipeType;

import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.GENERATOR;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.MULTIBLOCK;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeUIModifiers.*;

public final class SFTRecipeTypes {

    public static final String KINETIC = "kinetic";

    public static void init() {}

    // create integration
    public static final GTRecipeTypeEntry MECHANICAL_MINER_RECIPES = register("mechanical_miner", KINETIC)
        .setMaxIOSize(0, 1, 0, 0)
        .UI(
            builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW)
                .addRecipeUIModifier(RecipeUIModifier.all(SHAFT_INFO, STRESS_INFO))
        )
        .setSound(GTSoundEntries.MINER)
        .register();

    public static final GTRecipeTypeEntry FISHBIG_MAKER_RECIPES = register("fishbig_maker", KINETIC)
        .setMaxIOSize(9, 1, 3, 0)
        .UI(
            builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW)
                .addRecipeUIModifier(RecipeUIModifier.all(SHAFT_INFO, STRESS_INFO))
        )
        .setSound(GTSoundEntries.CHEMICAL)
        .register();

    public static final GTRecipeTypeEntry MECHANICAL_BOX_RECIPES = register("mechanical_box", KINETIC)
        .setMaxIOSize(18, 18, 9, 9)
        .UI(
            builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW)
                .addRecipeUIModifier(RecipeUIModifier.all(SHAFT_INFO, STRESS_INFO))
        )
        .setSound(GTSoundEntries.ASSEMBLER)
        .register();

    // ae2 integration
    public static final GTRecipeTypeEntry CERTUS_QUARTZ_CHARGE_RECIPES = register("certus_quartz_charge", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(2, 1, 1, 0)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.ELECTROLYZER).register();

    public static final GTRecipeTypeEntry LARGE_INSCRIBER = register("large_inscriber", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(3, 1, 1, 0)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.ASSEMBLER).register();

    // mekanism integration
    public static final GTRecipeTypeEntry MEKANISM_NUCLEAR_REACTION_RECIPES = register(
        "mekanism_nuclear_reaction",
        GENERATOR
    ).setMaxIOSize(1, 0, 1, 1)
        .setMaxSize(IO.IN, ChemicalRecipeCapability.CAP, 1)
        .setMaxSize(IO.OUT, ChemicalRecipeCapability.CAP, 1)
        .UI(builder -> ChemicalRecipeUI.apply(builder).setProgressBar(GTGuiTextures.PROGRESS_FUSION))
        .setEUIO(IO.OUT)
        .setSound(GTSoundEntries.TURBINE).register();

    public static final GTRecipeTypeEntry MEKANISM_PROCESSING_RECIPES = register(
        "common_mekanism_processing", MULTIBLOCK
    )
        .setMaxIOSize(3, 3, 3, 3)
        .setMaxSize(IO.IN, ChemicalRecipeCapability.CAP, 3)
        .setMaxSize(IO.OUT, ChemicalRecipeCapability.CAP, 3)
        .UI(builder -> ChemicalRecipeUI.apply(builder).setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setEUIO(IO.IN)
        .setSound(GTSoundEntries.MIXER).register();

    // GT recipe
    public static final GTRecipeTypeEntry GREENHOUSE_RECIPES = register("greenhouse", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(3, 4, 1, 0)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.SCIENCE).register();

    public static final GTRecipeTypeEntry OIL_DRILLING_RECIPES = register("oil_drilling_rig", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(1, 1, 1, 1)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.DRILL_TOOL).register();

    public static final GTRecipeTypeEntry DESULFURIZE_RECIPES = register("desulfurize", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(1, 2, 1, 2)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW_MULTIPLE))
        .setSound(GTSoundEntries.CHEMICAL).register();

    public static final GTRecipeTypeEntry HURRY_UP_RECIPES = register("hurry_up", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(2, 1, 2, 0)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.ASSEMBLER).register();

    public static final GTRecipeTypeEntry LARGE_GAS_COLLECTOR_RECIPES = register("large_gas_collector", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(2, 0, 0, 1)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_GAS_COLLECTOR))
        .setSound(GTSoundEntries.COOLING).register();

    public static final GTRecipeTypeEntry SEMICONDUCTOR_BLAST_RECIPES = register(
        "semiconductor_blast_furnace", MULTIBLOCK
    )
        .setEUIO(IO.IN)
        .setMaxIOSize(3, 1, 1, 0)
        .UI(
            builder -> builder
                .setProgressBar(GTGuiTextures.PROGRESS_ARROW)
                .addRecipeUIModifier(GTRecipeUIModifiers.TEMP_COIL_INFO)
        )
        .setSound(GTSoundEntries.FURNACE).register();

    public static final GTRecipeTypeEntry ORE_PROCESSING = register("ore_processing", MULTIBLOCK)
        .setEUIO(IO.IN)
        .setMaxIOSize(2, 12, 1, 0)
        .UI(builder -> builder.setProgressBar(GTGuiTextures.PROGRESS_ARROW))
        .setSound(GTSoundEntries.MACERATOR).register();

    public static GTRecipeTypeBuilder register(String name, String group, RecipeType<?>... proxyRecipes) {
        return SFTCore.REGISTRATE.recipeType(name, group, proxyRecipes);
    }
}
