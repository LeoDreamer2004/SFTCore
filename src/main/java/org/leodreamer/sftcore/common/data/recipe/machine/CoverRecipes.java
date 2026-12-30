package org.leodreamer.sftcore.common.data.recipe.machine;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTItems;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.GTCraftingComponents;

import net.minecraft.data.recipes.RecipeOutput;

import appeng.core.definitions.AEItems;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.common.data.GTItems.COVER_ENERGY_DETECTOR;
import static com.gregtechceu.gtceu.common.data.GTItems.COVER_ENERGY_DETECTOR_ADVANCED;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Glue;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Polybenzimidazole;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Polyethylene;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLY_LINE_RECIPES;

public final class CoverRecipes {

    private CoverRecipes() {}

    public static void init(RecipeOutput provider) {
        wirelessTransfer(provider);
        maintenanceDetector(provider);
        accelerators(provider);
    }

    private static void wirelessTransfer(RecipeOutput provider) {
        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("wireless_item_transfer_cover"))
            .inputItems(GTItems.SENSOR_LV.asStack())
            .inputItems(GTItems.EMITTER_LV.asStack())
            .inputItems(GTItems.ROBOT_ARM_LV.asStack())
            .inputItems(CustomTags.LV_CIRCUITS, 2)
            .inputItems(TagPrefix.plate, GTMaterials.EnderPearl, 2)
            .inputItems(TagPrefix.plateDouble, GTMaterials.Steel, 2)
            .inputFluids(GTMaterials.Polyethylene.getFluid(288))
            .outputItems(SFTItems.WIRELESS_ITEM_TRANSFER_COVER.asStack())
            .duration(200)
            .EUt(GTValues.VA[GTValues.LV])
            .save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("wireless_fluid_transfer_cover"))
            .inputItems(GTItems.SENSOR_LV.asStack())
            .inputItems(GTItems.EMITTER_LV.asStack())
            .inputItems(GTItems.FLUID_REGULATOR_LV.asStack())
            .inputItems(CustomTags.LV_CIRCUITS, 2)
            .inputItems(TagPrefix.plate, GTMaterials.EnderPearl, 2)
            .inputItems(TagPrefix.plateDouble, GTMaterials.Steel, 2)
            .inputFluids(GTMaterials.Polyethylene.getFluid(288))
            .outputItems(SFTItems.WIRELESS_FLUID_TRANSFER_COVER.asStack())
            .duration(200)
            .EUt(GTValues.VA[GTValues.LV])
            .save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("advanced_wireless_item_transfer_cover"))
            .inputItems(SFTItems.WIRELESS_ITEM_TRANSFER_COVER.asStack())
            .inputItems(CustomTags.MV_CIRCUITS)
            .outputItems(SFTItems.ADVANCED_WIRELESS_ITEM_TRANSFER_COVER)
            .inputFluids(GTMaterials.SolderingAlloy.getFluid(72))
            .duration(100)
            .EUt(GTValues.VA[GTValues.LV])
            .save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("advanced_wireless_fluid_transfer_cover"))
            .inputItems(SFTItems.WIRELESS_FLUID_TRANSFER_COVER.asStack())
            .inputItems(CustomTags.MV_CIRCUITS)
            .outputItems(SFTItems.ADVANCED_WIRELESS_FLUID_TRANSFER_COVER)
            .inputFluids(GTMaterials.SolderingAlloy.getFluid(72))
            .duration(100)
            .EUt(GTValues.VA[GTValues.LV])
            .save(provider);
    }

    private static void maintenanceDetector(RecipeOutput provider) {
        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("cover_maintenance_detector"))
            .inputItems(GTItems.EMITTER_LV)
            .inputItems(TagPrefix.plate, GTMaterials.Steel)
            .circuitMeta(1)
            .inputFluids(GTMaterials.SolderingAlloy.getFluid(72))
            .outputItems(GTItems.COVER_MAINTENANCE_DETECTOR)
            .EUt(16)
            .duration(100)
            .save(provider);
    }

    private static void accelerators(RecipeOutput provider) {
        for (int tier : tiersBetween(LV, EV)) {
            ASSEMBLER_RECIPES
                .recipeBuilder(SFTCore.id(VN[tier].toLowerCase() + "_accelerator_cover"))
                .outputItems(SFTItems.COVER_ACCELERATES[tier])
                .inputItems(AEItems.SPEED_CARD.asItem(), 1 << tier)
                .inputItems(CustomTags.CIRCUITS_ARRAY[tier], 4)
                .inputItems(SFTItems.SPEED_SUPER_UPGRADE, 2)
                .inputItems(COVER_ENERGY_DETECTOR, tier * 2)
                .inputItems(GTCraftingComponents.CABLE_DOUBLE.get(tier + 1), 2 + tier * 2)
                .inputItems(GTCraftingComponents.ROBOT_ARM.get(tier), 4)
                .inputItems(GTCraftingComponents.FIELD_GENERATOR.get(tier), tier / 2 + 1)
                .inputFluids(
                    tier <= MV ? Glue.getFluid(1500 << tier) : Polyethylene.getFluid(L * 2 << tier)
                )
                .duration(1000)
                .EUt(VA[tier + 1])
                .save(provider);
        }

        for (int tier : tiersBetween(IV, LuV)) {
            ASSEMBLY_LINE_RECIPES
                .recipeBuilder(SFTCore.id(VN[tier].toLowerCase() + "_accelerator_cover"))
                .outputItems(SFTItems.COVER_ACCELERATES[tier])
                .inputItems(AEItems.SPEED_CARD.asItem(), 1 << tier)
                .inputItems(CustomTags.CIRCUITS_ARRAY[tier], 8)
                .inputItems(SFTItems.SPEED_SUPER_UPGRADE, 4)
                .inputItems(COVER_ENERGY_DETECTOR_ADVANCED, (tier - EV) * 4)
                .inputItems(GTCraftingComponents.CABLE_QUAD.get(tier + 1), 16)
                .inputItems(GTCraftingComponents.EMITTER.get(tier), 4)
                .inputItems(GTCraftingComponents.ROBOT_ARM.get(tier), 8)
                .inputItems(GTCraftingComponents.FIELD_GENERATOR.get(tier), 4)
                .inputFluids(Polybenzimidazole.getFluid(L * 2 << tier))
                .scannerResearch(
                    b -> b.researchStack(SFTItems.COVER_ACCELERATES[tier - 1].asStack())
                        .duration(2000)
                        .EUt(VA[tier])
                )
                .duration(1200)
                .EUt(VA[tier + 1])
                .save(provider);
        }
    }
}
