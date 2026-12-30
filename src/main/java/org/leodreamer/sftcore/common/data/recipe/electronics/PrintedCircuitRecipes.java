package org.leodreamer.sftcore.common.data.recipe.electronics;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.recipe.ResearchRecipeBuilder;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import com.gregtechceu.gtceu.utils.ResearchManager;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.ItemStack;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLY_LINE_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.CIRCUIT_ASSEMBLER_RECIPES;
import static org.leodreamer.sftcore.common.data.SFTItems.*;

public final class PrintedCircuitRecipes {

    private PrintedCircuitRecipes() {}

    // One printed SMD replaces eight advanced SMDs at half the time per operation.
    // Use the smallest whole batch. Multiblock input buses can supply more than one stack per ingredient.
    public static void init(RecipeOutput provider) {
        int processorCount = ConfigHolder.INSTANCE.recipes.harderCircuitRecipes ? 1 : 2;
        nano(provider, processorCount);
        quantum(provider, processorCount);
        crystal(provider, processorCount);
        wetware(provider, processorCount);
    }

    private static GTRecipeBuilder assemblyLine(String id, ItemStack sample, int cwut) {
        var builder = ASSEMBLY_LINE_RECIPES.recipeBuilder(SFTCore.id(id));
        if (!ConfigHolder.INSTANCE.machines.enableResearch) {
            return builder;
        }

        // Share GTM's research unlock without registering a second research station recipe.
        var research = new ResearchRecipeBuilder.StationRecipeBuilder().researchStack(sample).CWUt(cwut).build();
        var data = research.dataStack();
        data.set(
            GTDataComponents.RESEARCH_ITEM, new ResearchManager.ResearchItem(research.researchId(), builder.recipeType)
        );
        return builder.researchWithoutRecipe(research.researchId(), data);
    }

    private static void nano(RecipeOutput provider, int processorCount) {
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("nano_processor_hv_psmd"))
            .inputItems(ADVANCED_CIRCUIT_BOARD, 4)
            .inputItems(NANO_CENTRAL_PROCESSING_UNIT, 4)
            .inputItems(PRINTED_SMD_RESISTOR)
            .inputItems(PRINTED_SMD_CAPACITOR)
            .inputItems(PRINTED_SMD_TRANSISTOR)
            .inputItems(wireFine, Electrum, 32)
            .outputItems(NANO_PROCESSOR_HV, processorCount * 4)
            .solderMultiplier(4)
            .cleanroom(CleanroomType.CLEANROOM)
            .EUt(600)
            .duration(200)
            .save(provider);

        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("nano_processor_assembly_ev_psmd"))
            .inputItems(ADVANCED_CIRCUIT_BOARD, 8)
            .inputItems(NANO_PROCESSOR_HV, 16)
            .inputItems(PRINTED_SMD_INDUCTOR)
            .inputItems(PRINTED_SMD_CAPACITOR, 2)
            .inputItems(RANDOM_ACCESS_MEMORY, 64)
            .inputItems(wireFine, Electrum, 128)
            .outputItems(NANO_PROCESSOR_ASSEMBLY_EV, 16)
            .solderMultiplier(16)
            .cleanroom(CleanroomType.CLEANROOM)
            .EUt(600)
            .duration(800)
            .save(provider);

        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("nano_computer_iv_psmd"))
            .inputItems(ADVANCED_CIRCUIT_BOARD, 4)
            .inputItems(NANO_PROCESSOR_ASSEMBLY_EV, 8)
            .inputItems(PRINTED_SMD_DIODE)
            .inputItems(NOR_MEMORY_CHIP, 16)
            .inputItems(RANDOM_ACCESS_MEMORY, 64)
            .inputItems(wireFine, Electrum, 64)
            .outputItems(NANO_COMPUTER_IV, 4)
            .solderMultiplier(8)
            .cleanroom(CleanroomType.CLEANROOM)
            .EUt(600)
            .duration(400)
            .save(provider);

        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("nano_mainframe_luv_psmd"))
            .inputItems(frameGt, Aluminium, 4)
            .inputItems(NANO_COMPUTER_IV, 4)
            .inputItems(PRINTED_SMD_INDUCTOR)
            .inputItems(PRINTED_SMD_CAPACITOR, 2)
            .inputItems(RANDOM_ACCESS_MEMORY, 32)
            .inputItems(wireGtSingle, AnnealedCopper, 64)
            .outputItems(NANO_MAINFRAME_LuV, 2)
            .solderMultiplier(8)
            .cleanroom(CleanroomType.CLEANROOM)
            .EUt(VA[EV])
            .duration(400)
            .save(provider);
    }

    private static void quantum(RecipeOutput provider, int processorCount) {
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("quantum_processor_ev_psmd"))
            .inputItems(EXTREME_CIRCUIT_BOARD, 8)
            .inputItems(QUBIT_CENTRAL_PROCESSING_UNIT, 8)
            .inputItems(NANO_CENTRAL_PROCESSING_UNIT, 8)
            .inputItems(PRINTED_SMD_CAPACITOR, 3)
            .inputItems(PRINTED_SMD_TRANSISTOR, 3)
            .inputItems(wireFine, Platinum, 96)
            .outputItems(QUANTUM_PROCESSOR_EV, processorCount * 8)
            .solderMultiplier(8)
            .cleanroom(CleanroomType.CLEANROOM)
            .EUt(2400)
            .duration(400)
            .save(provider);

        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("quantum_assembly_iv_psmd"))
            .inputItems(EXTREME_CIRCUIT_BOARD, 4)
            .inputItems(QUANTUM_PROCESSOR_EV, 8)
            .inputItems(PRINTED_SMD_INDUCTOR)
            .inputItems(PRINTED_SMD_CAPACITOR, 2)
            .inputItems(RANDOM_ACCESS_MEMORY, 16)
            .inputItems(wireFine, Platinum, 64)
            .outputItems(QUANTUM_ASSEMBLY_IV, 8)
            .solderMultiplier(8)
            .cleanroom(CleanroomType.CLEANROOM)
            .EUt(2400)
            .duration(400)
            .save(provider);

        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("quantum_computer_luv_psmd"))
            .inputItems(EXTREME_CIRCUIT_BOARD, 4)
            .inputItems(QUANTUM_ASSEMBLY_IV, 8)
            .inputItems(PRINTED_SMD_DIODE)
            .inputItems(NOR_MEMORY_CHIP, 16)
            .inputItems(RANDOM_ACCESS_MEMORY, 64)
            .inputItems(wireFine, Platinum, 128)
            .outputItems(QUANTUM_COMPUTER_LuV, 4)
            .solderMultiplier(8)
            .cleanroom(CleanroomType.CLEANROOM)
            .EUt(2400)
            .duration(400)
            .save(provider);

        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("quantum_mainframe_zpm_psmd"))
            .inputItems(frameGt, HSSG, 8)
            .inputItems(QUANTUM_COMPUTER_LuV, 8)
            .inputItems(PRINTED_SMD_INDUCTOR, 3)
            .inputItems(PRINTED_SMD_CAPACITOR, 6)
            .inputItems(RANDOM_ACCESS_MEMORY, 96)
            .inputItems(wireGtSingle, AnnealedCopper, 192)
            .outputItems(QUANTUM_MAINFRAME_ZPM, 4)
            .solderMultiplier(16)
            .cleanroom(CleanroomType.CLEANROOM)
            .EUt(VA[IV])
            .duration(800)
            .save(provider);
    }

    private static void crystal(RecipeOutput provider, int processorCount) {
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("crystal_processor_iv_psmd"))
            .inputItems(ELITE_CIRCUIT_BOARD, 4)
            .inputItems(CRYSTAL_CENTRAL_PROCESSING_UNIT, 4)
            .inputItems(NANO_CENTRAL_PROCESSING_UNIT, 8)
            .inputItems(PRINTED_SMD_CAPACITOR, 3)
            .inputItems(PRINTED_SMD_TRANSISTOR, 3)
            .inputItems(wireFine, NiobiumTitanium, 32)
            .outputItems(CRYSTAL_PROCESSOR_IV, processorCount * 4)
            .solderMultiplier(4)
            .cleanroom(CleanroomType.CLEANROOM)
            .EUt(9600)
            .duration(400)
            .save(provider);

        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("crystal_assembly_luv_psmd"))
            .inputItems(ELITE_CIRCUIT_BOARD, 2)
            .inputItems(CRYSTAL_PROCESSOR_IV, 4)
            .inputItems(PRINTED_SMD_INDUCTOR)
            .inputItems(PRINTED_SMD_CAPACITOR, 2)
            .inputItems(RANDOM_ACCESS_MEMORY, 48)
            .inputItems(wireFine, NiobiumTitanium, 32)
            .outputItems(CRYSTAL_ASSEMBLY_LuV, 4)
            .solderMultiplier(4)
            .cleanroom(CleanroomType.CLEANROOM)
            .EUt(9600)
            .duration(400)
            .save(provider);

        assemblyLine("crystal_mainframe_uv_psmd", CRYSTAL_COMPUTER_ZPM.asStack(), 16)
            .inputItems(frameGt, HSSE, 2)
            .inputItems(CRYSTAL_COMPUTER_ZPM, 2)
            .inputItems(PRINTED_SMD_INDUCTOR)
            .inputItems(PRINTED_SMD_CAPACITOR, 2)
            .inputItems(PRINTED_SMD_DIODE)
            .inputItems(RANDOM_ACCESS_MEMORY, 32)
            .inputItems(HIGH_POWER_INTEGRATED_CIRCUIT, 2)
            .inputItems(wireGtSingle, NiobiumTitanium, 8)
            .inputFluids(SolderingAlloy, L * 10)
            .outputItems(CRYSTAL_MAINFRAME_UV)
            .EUt(VA[LuV])
            .duration(400)
            .save(provider);
    }

    private static void wetware(RecipeOutput provider, int processorCount) {
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("wetware_processor_luv_psmd"))
            .inputItems(NEURO_PROCESSOR)
            .inputItems(CRYSTAL_CENTRAL_PROCESSING_UNIT)
            .inputItems(NANO_CENTRAL_PROCESSING_UNIT)
            .inputItems(PRINTED_SMD_CAPACITOR)
            .inputItems(PRINTED_SMD_TRANSISTOR)
            .inputItems(wireFine, YttriumBariumCuprate, 8)
            .outputItems(WETWARE_PROCESSOR_LuV, processorCount)
            .cleanroom(CleanroomType.CLEANROOM)
            .EUt(38400)
            .duration(100)
            .save(provider);

        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("wetware_processor_assembly_zpm_psmd"))
            .inputItems(WETWARE_CIRCUIT_BOARD, 4)
            .inputItems(WETWARE_PROCESSOR_LuV, 8)
            .inputItems(PRINTED_SMD_INDUCTOR, 3)
            .inputItems(PRINTED_SMD_CAPACITOR, 6)
            .inputItems(RANDOM_ACCESS_MEMORY, 96)
            .inputItems(wireFine, YttriumBariumCuprate, 64)
            .outputItems(WETWARE_PROCESSOR_ASSEMBLY_ZPM, 8)
            .solderMultiplier(8)
            .cleanroom(CleanroomType.CLEANROOM)
            .EUt(38400)
            .duration(800)
            .save(provider);

        assemblyLine("wetware_super_computer_uv_psmd", WETWARE_PROCESSOR_ASSEMBLY_ZPM.asStack(), 16)
            .inputItems(WETWARE_CIRCUIT_BOARD)
            .inputItems(WETWARE_PROCESSOR_ASSEMBLY_ZPM, 2)
            .inputItems(PRINTED_SMD_DIODE)
            .inputItems(NOR_MEMORY_CHIP, 16)
            .inputItems(RANDOM_ACCESS_MEMORY, 32)
            .inputItems(wireFine, YttriumBariumCuprate, 24)
            .inputItems(foil, Polybenzimidazole, 32)
            .inputItems(plate, Europium, 4)
            .inputFluids(SolderingAlloy, L * 8)
            .outputItems(WETWARE_SUPER_COMPUTER_UV)
            .EUt(38400)
            .duration(200)
            .save(provider);

        assemblyLine("wetware_mainframe_uhv_psmd", WETWARE_SUPER_COMPUTER_UV.asStack(), 96)
            .inputItems(frameGt, Tritanium, 2)
            .inputItems(WETWARE_SUPER_COMPUTER_UV, 2)
            .inputItems(PRINTED_SMD_DIODE, 4)
            .inputItems(PRINTED_SMD_CAPACITOR, 4)
            .inputItems(PRINTED_SMD_TRANSISTOR, 4)
            .inputItems(PRINTED_SMD_RESISTOR, 4)
            .inputItems(PRINTED_SMD_INDUCTOR, 4)
            .inputItems(foil, Polybenzimidazole, 64)
            .inputItems(RANDOM_ACCESS_MEMORY, 32)
            .inputItems(wireGtDouble, EnrichedNaquadahTriniumEuropiumDuranide, 16)
            .inputItems(plate, Europium, 8)
            .inputFluids(SolderingAlloy, L * 20)
            .inputFluids(Polybenzimidazole, L * 8)
            .outputItems(WETWARE_MAINFRAME_UHV)
            .EUt(300000)
            .duration(1000)
            .save(provider);
    }
}
