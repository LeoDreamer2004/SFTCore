package org.leodreamer.sftcore.common.data.recipe.misc;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.common.data.machine.SFTSingleMachines;
import org.leodreamer.sftcore.common.data.recipe.utils.SFTVanillaRecipeHelper;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.machines.GTAEMachines;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.core.definitions.ItemDefinition;
import appeng.datagen.providers.tags.ConventionTags;
import appeng.items.materials.StorageComponentItem;
import com.glodblock.github.extendedae.common.EAESingletons;
import com.simibubi.create.AllBlocks;
import gripe._90.megacells.definition.MEGABlocks;
import gripe._90.megacells.definition.MEGAItems;
import mekanism.common.registries.MekanismItems;
import net.blay09.mods.cookingforblockheads.block.ModBlocks;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.pedroksl.advanced_ae.common.definitions.AAEBlocks;
import net.pedroksl.advanced_ae.common.definitions.AAEFluids;
import net.pedroksl.advanced_ae.common.definitions.AAEItems;

import java.util.List;
import java.util.Locale;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMachines.HULL;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.CRYSTAL_REACTION_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.LARGE_INSCRIBER;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class AE2Recipes {

    public static void init(RecipeOutput provider) {
        machineRecipes(provider);
        mixerRecipes(provider);
        crystalReactions(provider);
        storageComponentRecipes(provider);

        macerateCrystal(provider, "fluix_crystal_dust", AEItems.FLUIX_CRYSTAL.asItem(), AEItems.FLUIX_DUST.asItem());
        macerateCrystal(provider, "entro_crystal_dust", EAESingletons.ENTRO_CRYSTAL, EAESingletons.ENTRO_DUST);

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

    private static void storageComponentRecipes(RecipeOutput provider) {
        // Each assembler step consumes just one component, including the handoff from AE2 to MEGA Cells.
        var previous = AEItems.CELL_COMPONENT_1K;
        var kiloComponents = List.of(
            AEItems.CELL_COMPONENT_4K, AEItems.CELL_COMPONENT_16K,
            AEItems.CELL_COMPONENT_64K, AEItems.CELL_COMPONENT_256K
        );
        for (var next : kiloComponents) {
            storageComponentUpgrade(previous, next, ULV)
                .inputItems(plate, Redstone)
                .EUt(VA[MV])
                .save(provider);
            previous = next;
        }

        var megaComponents = List.of(
            MEGAItems.CELL_COMPONENT_1M, MEGAItems.CELL_COMPONENT_4M, MEGAItems.CELL_COMPONENT_16M,
            MEGAItems.CELL_COMPONENT_64M, MEGAItems.CELL_COMPONENT_256M
        );
        for (int i = 0; i < megaComponents.size(); i++) {
            var next = megaComponents.get(i);
            storageComponentUpgrade(previous, next, LV + i)
                .inputItems(AEItems.ENGINEERING_PROCESSOR)
                .EUt(VA[HV])
                .save(provider);
            previous = next;
        }
    }

    private static GTRecipeBuilder storageComponentUpgrade(
        ItemDefinition<StorageComponentItem> previous, ItemDefinition<StorageComponentItem> next, int circuitTier
    ) {
        return ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id(next.id().getPath()))
            .inputItems(previous)
            .inputItems(CustomTags.CIRCUITS_ARRAY[circuitTier], 2)
            .inputItems(AEItems.LOGIC_PROCESSOR)
            .inputItems(AEItems.CALCULATION_PROCESSOR)
            .inputItems(plate, Quartzite)
            .inputFluids(SolderingAlloy, L / 2)
            .outputItems(next)
            .duration(40);
    }

    private static void mixerRecipes(RecipeOutput provider) {
        MIXER_RECIPES.recipeBuilder(SFTCore.id("fluix_crystal"))
            .inputItems(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED, 4)
            .inputItems(dust, Redstone, 4)
            .inputItems(gem, NetherQuartz, 4)
            .inputFluids(Water, 200)
            .outputItems(AEItems.FLUIX_CRYSTAL, 8)
            .duration(20)
            .EUt(VA[ULV])
            .save(provider);

        mixSkyAlloy(provider, Iron, MEGAItems.SKY_STEEL_INGOT);
        mixSkyAlloy(provider, Copper, MEGAItems.SKY_BRONZE_INGOT);
        mixSkyAlloy(provider, Osmium, MEGAItems.SKY_OSMIUM_INGOT);

        MIXER_RECIPES.recipeBuilder(SFTCore.id("entro_ingot"))
            .inputItems(EAESingletons.ENTRO_DUST, 4)
            .inputItems(ingot, Gold, 4)
            .inputItems(gem, Lapis, 4)
            .inputFluids(Water, 200)
            .outputItems(EAESingletons.ENTRO_INGOT, 4)
            .duration(20)
            .EUt(VA[ULV])
            .save(provider);
    }

    private static void mixSkyAlloy(RecipeOutput provider, MaterialRegistryEntry metal, ItemDefinition<?> alloy) {
        MIXER_RECIPES.recipeBuilder(SFTCore.id(alloy.id().getPath()))
            .inputItems(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED, 4)
            .inputItems(ingot, metal, 4)
            .inputItems(AEBlocks.SKY_STONE_BLOCK, 4)
            .inputFluids(Lava, 200)
            .outputItems(alloy, 8)
            .duration(20)
            .EUt(VA[ULV])
            .save(provider);
    }

    private static void crystalReactions(RecipeOutput provider) {
        CRYSTAL_REACTION_RECIPES.recipeBuilder(SFTCore.id("charged_certus_quartz_crystal"))
            .inputItems(gem, CertusQuartz, 32)
            .inputFluids(Water, 1000)
            .outputItems(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED, 32)
            .duration(50)
            .EUt(VA[MV])
            .save(provider);

        CRYSTAL_REACTION_RECIPES.recipeBuilder(SFTCore.id("entro_crystal"))
            .inputItems(AEItems.FLUIX_CRYSTAL, 32)
            .inputFluids(Water, 500)
            .outputItems(EAESingletons.ENTRO_CRYSTAL, 32)
            .duration(20)
            .EUt(VA[HV])
            .save(provider);

        quantumReaction("shattered_singularity")
            .inputItems(AEItems.SINGULARITY)
            .inputItems(dust, EnderPearl, 2)
            .inputItems(AEItems.SKY_DUST, 2)
            .inputFluids(Lava, 100)
            .outputItems(AAEItems.SHATTERED_SINGULARITY, 4)
            .save(provider);

        quantumReaction("quantum_infusion")
            .inputItems(AAEItems.QUANTUM_INFUSED_DUST)
            .inputFluids(Water, 4000)
            .outputFluids(AAEFluids.QUANTUM_INFUSION.stack(2000))
            .save(provider);

        // GT converts plain fluid stacks to common tags, which AdvancedAE does not provide here.
        var quantumInfusion = SizedFluidIngredient.of(AAEFluids.QUANTUM_INFUSION.stack(1000));
        quantumReaction("quantum_alloy")
            .inputItems(ingot, Copper, 4)
            .inputItems(AAEItems.SHATTERED_SINGULARITY, 4)
            .inputItems(AEItems.SINGULARITY, 4)
            .inputFluids(quantumInfusion)
            .outputItems(AAEItems.QUANTUM_ALLOY, 2)
            .save(provider);

        quantumReaction("quantum_alloy_plate")
            .inputItems(AAEItems.QUANTUM_ALLOY, 8)
            .inputItems(Items.NETHERITE_INGOT, 2)
            .inputItems(Items.NETHER_STAR)
            .inputFluids(quantumInfusion)
            .outputItems(AAEItems.QUANTUM_ALLOY_PLATE, 2)
            .save(provider);
    }

    private static GTRecipeBuilder quantumReaction(String id) {
        return CRYSTAL_REACTION_RECIPES.recipeBuilder(SFTCore.id(id)).duration(100).EUt(VA[HV]);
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

    private static void macerateCrystal(RecipeOutput provider, String id, Item crystal, Item powder) {
        MACERATOR_RECIPES.recipeBuilder(SFTCore.id(id))
            .inputItems(crystal)
            .outputItems(powder)
            .duration(10)
            .EUt(VA[LV])
            .save(provider);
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
