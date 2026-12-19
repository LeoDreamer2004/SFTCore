package org.leodreamer.sftcore.common.data.recipe.misc;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.data.SFTTools;
import org.leodreamer.sftcore.common.data.machine.SFTMultiMachines;
import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.common.data.machine.SFTSingleMachines;
import org.leodreamer.sftcore.common.data.recipe.GTMRecipeTitles;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes;
import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;
import org.leodreamer.sftcore.common.data.recipe.utils.SFTVanillaRecipeHelper;
import org.leodreamer.sftcore.common.machine.multiblock.MechanicalMinerMachine;
import org.leodreamer.sftcore.integration.IntegrateMods;
import org.leodreamer.sftcore.util.RLUtils;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.GTCraftingComponents;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;

import appeng.core.definitions.AEItems;
import com.blakebr0.extendedcrafting.init.ModBlocks;
import com.glodblock.github.extendedae.common.EAESingletons;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.fluids.potion.PotionFluidHandler;
import mekanism.common.registries.MekanismFluids;
import mekanism.common.registries.MekanismItems;
import mekanism.generators.common.registries.GeneratorsFluids;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMachines.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.FISHBIG_MAKER_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.HURRY_UP_RECIPES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class CustomGTRecipes {

    public static void init(RecipeOutput provider) {
        CHEMICAL_BATH_RECIPES
            .recipeBuilder(SFTCore.id("uu_matter"))
            .outputItems(SFTItems.UU_MATTER)
            .inputItems(Items.COBBLESTONE, 2)
            .inputFluids(Lava.getFluid(100))
            .duration(40)
            .EUt(VA[ULV])
            .save(provider);

        var torcherino = RLUtils.getItemById(IntegrateMods.TORCHERINO, "torcherino");
        if (torcherino != null) {
            HURRY_UP_RECIPES
                .recipeBuilder(SFTCore.id("hurry_up"))
                .outputItems(torcherino, 2)
                .inputItems(MekanismItems.ANTIMATTER_PELLET)
                .inputItems(Items.TORCH, 64)
                .inputFluids(AquaRegia.getFluid(8000))
                .duration(3000)
                .EUt(VA[HV])
                .save(provider);

            HURRY_UP_RECIPES
                .recipeBuilder(SFTCore.id("time_bottle"))
                .outputItems(SFTItems.TIME_BOTTLE)
                .inputItems(torcherino, 9)
                .inputItems(GTBlocks.INDUSTRIAL_TNT, 64)
                .inputFluids(Polyethylene.getFluid(L * 32))
                .duration(6000)
                .EUt(VA[EV])
                .save(provider);
        }

        SFTRecipeBuilder.of("fishbig", FISHBIG_MAKER_RECIPES)
            .title(GTMRecipeTitles.FISHBIG)
            .outputItems(EAESingletons.FISHBIG)
            .inputItems(MekanismItems.SUPERMASSIVE_QIO_DRIVE)
            .inputItems(Items.LIGHT_BLUE_WOOL, 64)
            .inputItems(AllItems.PRECISION_MECHANISM.get(), 64)
            .inputItems(AllItems.BAR_OF_CHOCOLATE, 64)
            .inputItems(ModBlocks.NETHER_STAR_BLOCK.get().asItem(), 32)
            .inputFluids(GeneratorsFluids.FUSION_FUEL.asStack(8000))
            .inputFluids(MekanismFluids.SULFURIC_ACID.asStack(8000))
            .inputFluids(MekanismFluids.ETHENE.asStack(8000))
            .duration(3000)
            .inputRPM(64)
            .inputStress(204800)
            .save(provider);

        SFTRecipeBuilder.of("ore_generator", FISHBIG_MAKER_RECIPES)
            .outputItems(SFTSingleMachines.ORE_REPLICATOR)
            .notConsumable(EAESingletons.FISHBIG.asItem())
            .inputItems(MekanismItems.ULTIMATE_CONTROL_CIRCUIT, 4)
            .inputItems(Items.SMOOTH_STONE)
            .inputFluids(GeneratorsFluids.FUSION_FUEL.asStack(4000))
            .duration(300)
            .inputRPM(256)
            .inputStress(131072)
            .save(provider);

        SFTRecipeBuilder.of("mechanical_miner", FISHBIG_MAKER_RECIPES)
            .inputItems(SFTSingleMachines.ORE_REPLICATOR, 4)
            .inputItems(MekanismItems.TELEPORTATION_CORE, 2)
            .inputItems(MekanismItems.REFINED_OBSIDIAN_INGOT, 16)
            .input(FluidRecipeCapability.CAP, PotionFluidHandler.potionIngredient(Potions.STRENGTH, 8000))
            .outputItems(SFTMultiMachines.MECHANICAL_MINER)
            .duration(300)
            .inputRPM(128)
            .inputStress(65536)
            .save(provider);

        MechanicalMinerMachine.recipeBuilder().save(provider);

        ASSEMBLER_RECIPES
            .recipeBuilder(SFTCore.id("ore_generator"))
            .outputItems(SFTSingleMachines.ORE_REPLICATOR.asStack())
            .notConsumable(EAESingletons.FISHBIG.asItem())
            .inputItems(MekanismItems.ULTIMATE_CONTROL_CIRCUIT, 4)
            .inputItems(Items.SMOOTH_STONE)
            .inputFluids(GeneratorsFluids.FUSION_FUEL.asStack(4000))
            .duration(150)
            .EUt(VA[LV])
            .save(provider);

        ASSEMBLY_LINE_RECIPES
            .recipeBuilder(SFTCore.id("configurable_auto_maintenance_hatch"))
            .outputItems(SFTPartMachines.CONFIGURABLE_AUTO_MAINTENANCE_HATCH)
            .inputItems(frameGt, HastelloyX)
            .inputItems(AUTO_MAINTENANCE_HATCH)
            .inputItems(CONFIGURABLE_MAINTENANCE_HATCH, 4)
            .inputItems(ROBOT_ARM_IV, 8)
            .inputItems(FIELD_GENERATOR_EV, 4)
            .inputItems(plateDouble, VanadiumGallium, 8)
            .inputItems(bolt, Ruridit, 16)
            .inputItems(plate, TungstenSteel, 16)
            .inputItems(foil, TungstenSteel, 64)
            .inputFluids(Polybenzimidazole.getFluid(L * 8))
            .inputFluids(Lubricant.getFluid(4000))
            .scannerResearch(
                b -> b.researchStack(AUTO_MAINTENANCE_HATCH.asStack()).duration(1500).EUt(VA[IV])
            )
            .duration(800)
            .EUt(VA[LuV])
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("configurable_cleaning_maintenance_hatch")
            .pattern("ABA", "CDC", "ABA")
            .arg('A', CLEANING_MAINTENANCE_HATCH)
            .arg('B', new MaterialEntry(plateDouble, RhodiumPlatedPalladium))
            .arg('C', CustomTags.LuV_CIRCUITS)
            .arg('D', SFTPartMachines.CONFIGURABLE_AUTO_MAINTENANCE_HATCH)
            .output(SFTPartMachines.CONFIGURABLE_CLEANING_MAINTENANCE_HATCH.asStack())
            .save(provider);

        ASSEMBLER_RECIPES
            .recipeBuilder(SFTCore.id("configurable_sterile_maintenance_hatch"))
            .inputItems(SFTPartMachines.CONFIGURABLE_CLEANING_MAINTENANCE_HATCH)
            .inputItems(FIELD_GENERATOR_ZPM, 2)
            .inputItems(STEM_CELLS, 64)
            .inputItems(GTBlocks.FILTER_CASING_STERILE, 2)
            .inputItems(CustomTags.ZPM_CIRCUITS, 4)
            .inputFluids(Polybenzimidazole.getFluid(L * 8))
            .outputItems(SFTPartMachines.CONFIGURABLE_STERILE_MAINTENANCE_HATCH)
            .duration(1200)
            .EUt(VA[ZPM])
            .save(provider);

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

        SFTVanillaRecipeHelper.addShapedRecipe("order")
            .pattern(" A ", " B ", " C ")
            .arg('A', new MaterialEntry(ingot, Aluminium))
            .arg('B', Items.PAPER)
            .arg('C', ItemTags.PLANKS)
            .output(SFTItems.ORDER)
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("vajra")
            .pattern("PEP", "CFC", "RCR")
            .arg('E', EMITTER_HV)
            .arg('F', FIELD_GENERATOR_HV)
            .arg('P', new MaterialEntry(plate, BlackSteel))
            .arg('R', new MaterialEntry(plateDouble, Steel))
            .arg('C', CARBON_FIBER_PLATE)
            .output(SFTTools.getVajra())
            .save(provider);

        SFTRecipeBuilder.of("semiconductor/boule", SFTRecipeTypes.SEMICONDUCTOR_BLAST_RECIPES)
            .title(GTMRecipeTitles.SILICON_BOULE)
            .inputItems(dust, Silicon, 56)
            .inputItems(dustSmall, GalliumArsenide)
            .outputItems(SILICON_BOULE, 2)
            .circuitMeta(2)
            .blastFurnaceTemp(1784)
            .duration(6000)
            .EUt(VA[MV])
            .save(provider);

        SFTRecipeBuilder.of("semiconductor/phosphorus_boule", SFTRecipeTypes.SEMICONDUCTOR_BLAST_RECIPES)
            .title(GTMRecipeTitles.PHOSPHORUS_BOULE)
            .inputItems(block, Silicon, 14)
            .inputItems(dust, Phosphorus, 8)
            .inputItems(dustSmall, GalliumArsenide, 2)
            .inputFluids(Nitrogen.getFluid(8000))
            .outputItems(PHOSPHORUS_BOULE, 2)
            .blastFurnaceTemp(2484)
            .duration(8000)
            .EUt(VA[HV])
            .save(provider);

        SFTRecipeBuilder.of("semiconductor/naquadah_boule", SFTRecipeTypes.SEMICONDUCTOR_BLAST_RECIPES)
            .title(GTMRecipeTitles.NAQUADAH_BOULE)
            .inputItems(block, Silicon, 28)
            .inputItems(ingot, Naquadah)
            .inputItems(dust, GalliumArsenide)
            .inputFluids(Argon.getFluid(8000))
            .outputItems(NAQUADAH_BOULE, 2)
            .blastFurnaceTemp(5400)
            .duration(10000)
            .EUt(VA[EV])
            .save(provider);

        SFTRecipeBuilder.of("semiconductor/neutronium_boule", SFTRecipeTypes.SEMICONDUCTOR_BLAST_RECIPES)
            .title(GTMRecipeTitles.NEUTRONIUM_BOULE)
            .inputItems(block, Silicon, 56)
            .inputItems(ingot, Neutronium, 4)
            .inputItems(dust, GalliumArsenide, 2)
            .inputFluids(Xenon.getFluid(8000))
            .outputItems(NEUTRONIUM_BOULE, 2)
            .blastFurnaceTemp(6484)
            .duration(12000)
            .EUt(VA[IV])
            .save(provider);
    }
}
