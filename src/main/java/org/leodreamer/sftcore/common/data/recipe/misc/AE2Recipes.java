package org.leodreamer.sftcore.common.data.recipe.misc;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.common.data.machine.SFTSingleMachines;
import org.leodreamer.sftcore.common.data.recipe.utils.SFTVanillaRecipeHelper;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.machines.GTAEMachines;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.datagen.providers.tags.ConventionTags;
import com.glodblock.github.extendedae.common.EAESingletons;
import com.simibubi.create.AllBlocks;
import gripe._90.megacells.definition.MEGABlocks;
import gripe._90.megacells.definition.MEGAItems;
import mekanism.common.registries.MekanismItems;
import net.blay09.mods.cookingforblockheads.block.ModBlocks;
import net.pedroksl.advanced_ae.common.definitions.AAEBlocks;
import net.pedroksl.advanced_ae.common.definitions.AAEItems;

import java.util.Locale;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.EMITTER_LuV;
import static com.gregtechceu.gtceu.common.data.GTMachines.DUAL_IMPORT_HATCH;
import static com.gregtechceu.gtceu.common.data.GTMachines.HULL;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.CERTUS_QUARTZ_CHARGE_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.LARGE_INSCRIBER;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class AE2Recipes {

    public static void init(RecipeOutput provider) {
        machineRecipes(provider);

        CERTUS_QUARTZ_CHARGE_RECIPES.recipeBuilder(GTCEu.id("certus_quartz_charge"))
            .inputItems(gem, CertusQuartz, 32)
            .inputFluids(GTMaterials.Water.getFluid(1000))
            .outputItems(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED.asItem(), 32)
            .duration(50)
            .EUt(VA[MV])
            .save(provider);

        MIXER_RECIPES.recipeBuilder(SFTCore.id("fluix_crystal"))
            .outputItems(AEItems.FLUIX_CRYSTAL.asItem(), 2)
            .inputItems(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED.asItem())
            .inputItems(dust, Redstone)
            .inputItems(gem, NetherQuartz)
            .inputFluids(Water, 50)
            .duration(20)
            .EUt(VA[ULV])
            .save(provider);

        MIXER_RECIPES.recipeBuilder(SFTCore.id("sky_steel_ingot"))
            .outputItems(MEGAItems.SKY_STEEL_INGOT.asItem(), 2)
            .inputItems(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED.asItem())
            .inputItems(ingot, Iron)
            .inputItems(AEBlocks.SKY_STONE_BLOCK.asItem())
            .inputFluids(Lava, 50)
            .duration(20)
            .EUt(VA[ULV])
            .save(provider);

        MACERATOR_RECIPES.recipeBuilder(SFTCore.id("fluix_crystal_dust"))
            .outputItems(AEItems.FLUIX_DUST.asItem())
            .inputItems(AEItems.FLUIX_CRYSTAL.asItem())
            .duration(10)
            .EUt(VA[LV])
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("wireless_connect")
            .pattern("ABA", "CDC", "ABA")
            .arg('A', AEItems.SKY_DUST)
            .arg('B', AEItems.WIRELESS_RECEIVER)
            .arg('C', ConventionTags.SMART_DENSE_CABLE)
            .arg('D', HULL[MV])
            .output(EAESingletons.WIRELESS_CONNECTOR, 4)
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("reaction_chamber")
            .pattern("ABA", "ACA", "DED")
            .arg('A', AEItems.FLUIX_DUST)
            .arg('B', AEItems.CELL_COMPONENT_256K)
            .arg('C', AEBlocks.VIBRATION_CHAMBER)
            .arg('D', Items.GLOWSTONE)
            .arg('E', Items.BUCKET)
            .output(AAEBlocks.REACTION_CHAMBER)
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("creative_energy_cell")
            .pattern(" A ", "ABA", " A ")
            .arg('A', MEGABlocks.MEGA_ENERGY_CELL)
            .arg('B', MEGAItems.ACCUMULATION_PROCESSOR)
            .output(AEBlocks.CREATIVE_ENERGY_CELL)
            .save(provider);

        inscribe(
            provider,
            "calculation",
            AEItems.CERTUS_QUARTZ_CRYSTAL.asItem(),
            AEItems.CALCULATION_PROCESSOR.asItem()
        );

        inscribe(
            provider,
            "calculation_gt",
            ChemicalHelper.get(gem, CertusQuartz).getItem(),
            AEItems.CALCULATION_PROCESSOR.asItem()
        );

        inscribe(provider, "logic", Items.GOLD_INGOT, AEItems.LOGIC_PROCESSOR.asItem());

        inscribe(provider, "engineering", Items.DIAMOND, AEItems.ENGINEERING_PROCESSOR.asItem());

        inscribe(
            provider,
            "accumulation",
            MEGAItems.SKY_STEEL_INGOT.asItem(),
            MEGAItems.ACCUMULATION_PROCESSOR.asItem()
        );

        inscribe(
            provider, "quantum", AAEItems.QUANTUM_ALLOY.asItem(), AAEItems.QUANTUM_PROCESSOR.asItem()
        );

        inscribe(provider, "concurrent", EAESingletons.ENTRO_CRYSTAL, EAESingletons.CONCURRENT_PROCESSOR);

        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("water_cell"))
            .outputItems(EAESingletons.INFINITY_WATER_CELL.getDefaultInstance())
            .inputItems(ModBlocks.sink, 4)
            .inputItems(AEItems.CELL_COMPONENT_4K.asItem())
            .inputItems(AEItems.FLUID_CELL_HOUSING.asItem())
            .inputFluids(Glue.getFluid(500))
            .duration(40)
            .EUt(VA[LV])
            .save(provider);

        var cobblestoneCell = EAESingletons.INFINITY_COBBLESTONE_CELL.getDefaultInstance();

        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("cobblestone_cell"))
            .outputItems(cobblestoneCell)
            .inputItems(Items.COBBLESTONE, 4)
            .inputItems(MekanismItems.POLONIUM_PELLET)
            .inputItems(AEItems.CELL_COMPONENT_16K.asItem())
            .inputItems(AEItems.ITEM_CELL_HOUSING.asItem())
            .inputFluids(Glue.getFluid(1000))
            .duration(80)
            .EUt(VA[LV])
            .save(provider);

        var lavaCell = SFTItems.INFINITY_LAVA_CELL.asStack();

        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("lava_cell"))
            .outputItems(lavaCell)
            .inputItems(AllBlocks.FLUID_TANK.asItem(), 36)
            .inputItems(AllBlocks.HOSE_PULLEY.asItem())
            .inputItems(AllBlocks.LARGE_WATER_WHEEL.asItem(), 2)
            .inputItems(AEBlocks.QUANTUM_LINK.asItem(), 2)
            .inputItems(AEBlocks.QUANTUM_RING.asItem(), 16)
            .inputItems(AEItems.QUANTUM_ENTANGLED_SINGULARITY.asItem(), 2)
            .inputItems(AEItems.CELL_COMPONENT_64K.asItem())
            .inputItems(AEItems.FLUID_CELL_HOUSING.asItem())
            .inputFluids(Glue.getFluid(4000))
            .duration(80)
            .EUt(VA[MV])
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("lava_cell_easy"))
            .outputItems(lavaCell)
            .inputItems(CustomTags.EV_CIRCUITS)
            .inputItems(AEItems.CELL_COMPONENT_64K.asItem())
            .inputItems(AEItems.FLUID_CELL_HOUSING.asItem())
            .inputFluids(Lava.getFluid(4000))
            .duration(40)
            .EUt(VA[HV])
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("wildcard_pattern"))
            .outputItems(SFTItems.WILDCARD_PATTERN)
            .inputItems(AEItems.BLANK_PATTERN.asItem(), 16)
            .inputItems(plate, Polyethylene, 4)
            .duration(200)
            .EUt(VA[MV])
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

        ASSEMBLY_LINE_RECIPES.recipeBuilder(SFTCore.id("patter_buffer"))
            .inputItems(DUAL_IMPORT_HATCH[LuV], 1)
            .inputItems(EMITTER_LuV, 1)
            .inputItems(CustomTags.LuV_CIRCUITS, 4)
            .inputItems(EAESingletons.EX_PATTERN_PROVIDER.asItem(), 4)
            .inputItems(EAESingletons.EX_INTERFACE.asItem(), 2)
            .inputItems(AEItems.SPEED_CARD.asItem(), 16)
            .inputItems(AEItems.CAPACITY_CARD.asItem(), 4)
            .inputItems(wireGtSingle, SamariumIronArsenicOxide, 32)
            .inputFluids(SolderingAlloy, L * 4)
            .inputFluids(Lubricant, 500)
            .outputItems(GTAEMachines.ME_PATTERN_BUFFER)
            .scannerResearch(
                b -> b.researchStack(DUAL_IMPORT_HATCH[LuV].asStack())
                    .duration(1200)
                    .EUt(VA[LuV])
            )
            .duration(600).EUt(VA[LuV]).save(provider);
    }

    private static void machineRecipes(RecipeOutput provider) {
        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("programmable_cover"))
            .inputItems(GTItems.ROBOT_ARM_LV.asStack(2))
            .inputItems(SFTItems.VIRTUAL_ITEM_PROVIDER.asStack())
            .inputItems(CustomTags.MV_CIRCUITS, 2)
            .inputFluids(GTMaterials.SolderingAlloy.getFluid(144))
            .outputItems(SFTItems.PROGRAMMABLE_COVER)
            .duration(200)
            .EUt(GTValues.VA[GTValues.LV])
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

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("me_export_buffer"))
            .inputItems(GTAEMachines.ITEM_EXPORT_BUS_ME.asStack())
            .inputItems(GTAEMachines.FLUID_EXPORT_HATCH_ME.asStack())
            .inputFluids(GTMaterials.SolderingAlloy.getFluid(144))
            .outputItems(SFTPartMachines.ME_EXPORT_BUFFER.asStack())
            .duration(400)
            .EUt(GTValues.VA[GTValues.HV])
            .save(provider);

        for (int tier : GTValues.tiersBetween(GTValues.LuV, GTValues.UV)) {
            GTRecipeTypes.ASSEMBLER_RECIPES
                .recipeBuilder(
                    SFTCore.id("programmable_hatch_" + GTValues.VN[tier].toLowerCase(Locale.ROOT) + "_4a")
                )
                .inputItems(GTMachines.DUAL_IMPORT_HATCH[tier].asStack())
                .inputItems(SFTItems.VIRTUAL_ITEM_PROVIDER.asStack())
                .inputItems(CustomTags.CIRCUITS_ARRAY[tier], 4)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(144))
                .outputItems(SFTPartMachines.PROGRAMMABLE_HATCH[tier].asStack())
                .duration(400)
                .EUt(GTValues.VA[tier])
                .save(provider);

            GTRecipeTypes.ASSEMBLER_RECIPES
                .recipeBuilder(
                    SFTCore.id("programmable_dual_hatch_" + GTValues.VN[tier].toLowerCase(Locale.ROOT) + "_4a")
                )
                .inputItems(SFTPartMachines.HUGE_INPUT_DUAL_HATCH[tier].asStack())
                .inputItems(SFTItems.VIRTUAL_ITEM_PROVIDER.asStack())
                .inputItems(CustomTags.CIRCUITS_ARRAY[tier], 4)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(144))
                .outputItems(SFTPartMachines.PROGRAMMABLE_DUAL_HATCH[tier].asStack())
                .duration(400)
                .EUt(GTValues.VA[tier])
                .save(provider);
        }
    }

    private static void inscribe(RecipeOutput provider, String id, Item ingredient, Item processor) {
        LARGE_INSCRIBER.recipeBuilder(SFTCore.id("inscriber/" + id))
            .inputItems(ingredient, 16)
            .inputItems(AEItems.SILICON.asItem(), 12)
            .inputFluids(Redstone.getFluid(16 * L))
            .outputItems(processor, 16)
            .duration(100)
            .EUt(VA[MV])
            .save(provider);
    }
}
