package org.leodreamer.sftcore.common.data.recipe.integration;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.common.data.machine.SFTSingleMachines;
import org.leodreamer.sftcore.common.data.recipe.utils.SFTVanillaRecipeHelper;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.machines.GTAEMachines;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.datagen.providers.tags.ConventionTags;
import com.glodblock.github.extendedae.common.EAESingletons;
import dev.ftb.mods.ftbquests.registry.ModItems;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.plate;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.wireGtSingle;
import static com.gregtechceu.gtceu.common.data.GTMachines.HULL;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLY_LINE_RECIPES;
import static com.gregtechceu.gtceu.common.data.machines.GTMachineUtils.DUAL_HATCH_TIERS;
import static org.leodreamer.sftcore.common.data.SFTBlocks.ME_QUEST_DETECTOR;

public final class MEAutomationRecipes {

    private MEAutomationRecipes() {}

    public static void init(RecipeOutput provider) {
        networkDevices(provider);
        chemicalHatches(provider);
        buffers(provider);
        programmableParts(provider);
        wildcardPatterns(provider);
    }

    private static void networkDevices(RecipeOutput provider) {
        SFTVanillaRecipeHelper.addShapedRecipe(ME_QUEST_DETECTOR.getId().getPath())
            .pattern("IFI", "FBF", "IFI")
            .arg('I', Items.IRON_INGOT)
            .arg('F', AEItems.FLUIX_CRYSTAL.asItem())
            .arg('B', ModItems.BOOK.get())
            .output(ME_QUEST_DETECTOR.asStack())
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("wireless_connect")
            .pattern("ABA", "CDC", "ABA")
            .arg('A', AEItems.SKY_DUST)
            .arg('B', AEItems.WIRELESS_RECEIVER)
            .arg('C', ConventionTags.SMART_DENSE_CABLE)
            .arg('D', HULL[MV])
            .output(EAESingletons.WIRELESS_CONNECTOR, 4)
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("wireless_controller_sbr"))
            .outputItems(SFTSingleMachines.WIRELESS_CONTROLLER)
            .inputItems(HULL[IV])
            .inputItems(AEBlocks.INTERFACE.asItem(), 4)
            .inputItems(AEBlocks.PATTERN_PROVIDER.asItem(), 4)
            .inputItems(AEItems.WIRELESS_BOOSTER.asItem(), 64)
            .inputFluids(StyreneButadieneRubber.getFluid(L))
            .duration(1200)
            .EUt(VA[EV])
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("wireless_controller_sr"))
            .outputItems(SFTSingleMachines.WIRELESS_CONTROLLER)
            .inputItems(HULL[IV])
            .inputItems(AEBlocks.INTERFACE.asItem(), 4)
            .inputItems(AEBlocks.PATTERN_PROVIDER.asItem(), 4)
            .inputItems(AEItems.WIRELESS_BOOSTER.asItem(), 64)
            .inputFluids(SiliconeRubber.getFluid(2 * L))
            .duration(1200)
            .EUt(VA[EV])
            .save(provider);
    }

    private static void chemicalHatches(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("me_chemical_input_hatch"))
            .inputItems(SFTPartMachines.CHEMICAL_IMPORT_HATCH[HV])
            .inputItems(AEParts.INTERFACE.stack(1))
            .inputItems(AEItems.SPEED_CARD.stack(2))
            .outputItems(SFTPartMachines.ME_CHEMICAL_INPUT_HATCH)
            .duration(300)
            .EUt(VA[HV])
            .addMaterialInfo(true)
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("me_chemical_output_hatch"))
            .inputItems(SFTPartMachines.CHEMICAL_EXPORT_HATCH[HV])
            .inputItems(AEParts.INTERFACE.stack(1))
            .inputItems(AEItems.SPEED_CARD.stack(2))
            .outputItems(SFTPartMachines.ME_CHEMICAL_OUTPUT_HATCH)
            .duration(300)
            .EUt(VA[HV])
            .addMaterialInfo(true)
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("me_chemical_stocking_input_hatch"))
            .inputItems(SFTPartMachines.CHEMICAL_IMPORT_HATCH[EV])
            .inputItems(AEParts.INTERFACE.stack(1))
            .inputItems(GTItems.ELECTRIC_PUMP_EV)
            .inputItems(GTItems.SENSOR_EV)
            .inputItems(AEItems.SPEED_CARD.stack(4))
            .outputItems(SFTPartMachines.ME_CHEMICAL_STOCKING_INPUT_HATCH)
            .duration(300)
            .EUt(VA[EV])
            .addMaterialInfo(true)
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("me_chemical_input_to_output")
            .pattern("d", "B")
            .arg('B', SFTPartMachines.ME_CHEMICAL_INPUT_HATCH)
            .output(SFTPartMachines.ME_CHEMICAL_OUTPUT_HATCH.asStack())
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("me_chemical_output_to_input")
            .pattern("d", "B")
            .arg('B', SFTPartMachines.ME_CHEMICAL_OUTPUT_HATCH)
            .output(SFTPartMachines.ME_CHEMICAL_INPUT_HATCH.asStack())
            .save(provider);
    }

    private static void buffers(RecipeOutput provider) {
        meBuffer(
            provider, SFTPartMachines.ME_IMPORT_BUFFER, GTAEMachines.ITEM_IMPORT_BUS_ME,
            GTAEMachines.FLUID_IMPORT_HATCH_ME
        );
        meBuffer(
            provider, SFTPartMachines.ME_STOCKING_IMPORT_BUFFER,
            GTAEMachines.STOCKING_IMPORT_BUS_ME, GTAEMachines.STOCKING_IMPORT_HATCH_ME
        );
        meBuffer(
            provider, SFTPartMachines.ME_EXPORT_BUFFER, GTAEMachines.ITEM_EXPORT_BUS_ME,
            GTAEMachines.FLUID_EXPORT_HATCH_ME
        );
    }

    private static void meBuffer(
        RecipeOutput provider, MachineEntry<MachineDefinition> buffer,
        MachineEntry<MachineDefinition> bus, MachineEntry<MachineDefinition> hatch
    ) {
        int tier = buffer.getTier();
        ASSEMBLER_RECIPES.recipeBuilder(buffer.getId())
            .inputItems(HULL[tier])
            .inputItems(bus)
            .inputItems(hatch)
            .inputFluids(SolderingAlloy.getFluid(L))
            .outputItems(buffer)
            .duration(400)
            .EUt(VA[tier])
            .save(provider);
    }

    private static void programmableParts(RecipeOutput provider) {
        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("programmable_cover"))
            .inputItems(GTItems.ROBOT_ARM_LV.asStack(2))
            .inputItems(SFTItems.VIRTUAL_ITEM_PROVIDER.asStack())
            .inputItems(CustomTags.MV_CIRCUITS, 2)
            .inputFluids(GTMaterials.SolderingAlloy.getFluid(144))
            .outputItems(SFTItems.PROGRAMMABLE_COVER)
            .duration(200)
            .EUt(VA[LV])
            .save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("virtual_item_provider"))
            .inputItems(GTItems.PROGRAMMED_CIRCUIT.asStack())
            .inputItems(new ItemStack(AEBlocks.QUARTZ_VIBRANT_GLASS.block().asItem()))
            .inputItems(TagPrefix.foil, GTMaterials.PolyvinylChloride, 8)
            .outputItems(SFTItems.VIRTUAL_ITEM_PROVIDER.asStack())
            .EUt(480)
            .duration(200)
            .save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("virtual_item_provider_cell"))
            .inputItems(new ItemStack(AEItems.ITEM_CELL_256K.asItem()))
            .inputItems(SFTItems.VIRTUAL_ITEM_PROVIDER.asStack())
            .inputItems(GTItems.CONVEYOR_MODULE_HV.asStack(2))
            .inputFluids(GTMaterials.Polyethylene.getFluid(288))
            .outputItems(SFTItems.VIRTUAL_ITEM_PROVIDER_CELL.asStack())
            .EUt(480)
            .duration(800)
            .save(provider);

        for (int tier : DUAL_HATCH_TIERS) {
            GTRecipeTypes.ASSEMBLER_RECIPES
                .recipeBuilder(SFTCore.id("programmable_hatch_" + VNL[tier] + "_4a"))
                .inputItems(GTMachines.DUAL_IMPORT_HATCH[tier].asStack())
                .inputItems(SFTItems.VIRTUAL_ITEM_PROVIDER.asStack())
                .inputItems(CustomTags.CIRCUITS_ARRAY[tier], 4)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(144))
                .outputItems(SFTPartMachines.PROGRAMMABLE_HATCH[tier].asStack())
                .duration(400)
                .EUt(VA[tier])
                .save(provider);

            GTRecipeTypes.ASSEMBLER_RECIPES
                .recipeBuilder(SFTCore.id("programmable_dual_hatch_" + VNL[tier] + "_4a"))
                .inputItems(SFTPartMachines.HUGE_INPUT_DUAL_HATCH[tier].asStack())
                .inputItems(SFTItems.VIRTUAL_ITEM_PROVIDER.asStack())
                .inputItems(CustomTags.CIRCUITS_ARRAY[tier], 4)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(144))
                .outputItems(SFTPartMachines.PROGRAMMABLE_DUAL_HATCH[tier].asStack())
                .duration(400)
                .EUt(VA[tier])
                .save(provider);
        }
    }

    private static void wildcardPatterns(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("wildcard_pattern"))
            .outputItems(SFTItems.WILDCARD_PATTERN)
            .inputItems(AEItems.BLANK_PATTERN.asItem(), 16)
            .inputItems(plate, Polyethylene, 4)
            .duration(200)
            .EUt(VA[MV])
            .save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(SFTCore.id("wildcard_me_pattern_buffer_hatch"))
            .inputItems(GTAEMachines.ME_PATTERN_BUFFER)
            .inputItems(DataComponentIngredient.of(true, SFTItems.WILDCARD_PATTERN.asStack()), 16)
            .inputItems(GTItems.EMITTER_IV)
            .inputItems(CustomTags.IV_CIRCUITS, 4)
            .inputItems(wireGtSingle, SamariumIronArsenicOxide, 32)
            .inputFluids(SolderingAlloy, L * 4)
            .inputFluids(Lubricant, 500)
            .outputItems(SFTPartMachines.WILDCARD_ME_PATTERN_BUFFER_HATCH)
            .scannerResearch(b -> b.researchStack(SFTItems.WILDCARD_PATTERN.asStack()).duration(1200).EUt(VA[IV]))
            .duration(600)
            .EUt(VA[IV])
            .save(provider);
    }
}
