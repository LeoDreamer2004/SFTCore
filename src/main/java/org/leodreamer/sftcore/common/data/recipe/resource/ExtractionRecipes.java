package org.leodreamer.sftcore.common.data.recipe.resource;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.machine.SFTMultiMachines;
import org.leodreamer.sftcore.common.data.machine.SFTSingleMachines;
import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;
import org.leodreamer.sftcore.common.machine.multiblock.MechanicalMinerMachine;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;

import com.blakebr0.extendedcrafting.init.ModBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.fluids.potion.PotionFluidHandler;
import mekanism.common.registries.MekanismFluids;
import mekanism.common.registries.MekanismItems;
import mekanism.generators.common.registries.GeneratorsFluids;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static net.minecraft.world.item.Items.END_STONE;
import static net.minecraft.world.item.Items.GRASS_BLOCK;
import static net.minecraft.world.item.Items.NETHERRACK;
import static org.leodreamer.sftcore.common.data.SFTBlocks.DEEPSEEK_DOLL;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.LARGE_GAS_COLLECTOR_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.OIL_DRILLING_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.WHALE_CULTIVATION_RECIPES;

public final class ExtractionRecipes {

    private ExtractionRecipes() {}

    public static void init(RecipeOutput provider) {
        oilDrilling(provider);
        gasCollection(provider);
        mechanicalMining(provider);
    }

    private static void oilDrilling(RecipeOutput provider) {
        oilDrillingRig(provider, 1, Oil);
        oilDrillingRig(provider, 2, HeavyOil);
        oilDrillingRig(provider, 3, RawOil);
        oilDrillingRig(provider, 4, LightOil);
    }

    private static void oilDrillingRig(RecipeOutput provider, int circuit, MaterialRegistryEntry output) {
        OIL_DRILLING_RECIPES
            .recipeBuilder(SFTCore.id("oil_" + circuit))
            .outputFluids(output.getFluid(2000))
            .chancedOutput(dust, Oilsands, 1, 1000)
            .inputFluids(Lubricant.getFluid(200))
            .circuitMeta(circuit)
            .duration(120)
            .EUt(VA[MV])
            .save(provider);
    }

    private static void gasCollection(RecipeOutput provider) {
        gasCollector(provider, "air", GRASS_BLOCK, Air, LV, false);
        gasCollector(provider, "liquid_air", GRASS_BLOCK, LiquidAir, HV, true);
        gasCollector(provider, "nether_air", NETHERRACK, NetherAir, MV, false);
        gasCollector(provider, "liquid_nether_air", NETHERRACK, LiquidNetherAir, EV, true);
        gasCollector(provider, "ender_air", END_STONE, EnderAir, HV, false);
        gasCollector(provider, "liquid_ender_air", END_STONE, LiquidEnderAir, IV, true);
    }

    private static void gasCollector(
        RecipeOutput provider,
        String id,
        Item input,
        MaterialRegistryEntry output,
        int tier,
        boolean freeze
    ) {
        var builder = LARGE_GAS_COLLECTOR_RECIPES
            .recipeBuilder(SFTCore.id(id))
            .notConsumable(input)
            .outputFluids(output.getFluid(100000))
            .duration(freeze ? 2000 : 1800)
            .EUt(VA[tier]);
        if (freeze) {
            builder.notConsumable(GTMultiMachines.VACUUM_FREEZER.asStack());
        } else {
            builder.circuitMeta(1);
        }
        builder.save(provider);
    }

    private static void mechanicalMining(RecipeOutput provider) {
        SFTRecipeBuilder.of(DEEPSEEK_DOLL.getId(), WHALE_CULTIVATION_RECIPES)
            .outputItems(DEEPSEEK_DOLL.asStack())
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

        SFTRecipeBuilder.of("ore_generator", WHALE_CULTIVATION_RECIPES)
            .outputItems(SFTSingleMachines.ORE_REPLICATOR)
            .notConsumable(DEEPSEEK_DOLL.asStack())
            .inputItems(MekanismItems.ULTIMATE_CONTROL_CIRCUIT, 4)
            .inputItems(Items.SMOOTH_STONE)
            .inputFluids(GeneratorsFluids.FUSION_FUEL.asStack(4000))
            .duration(300)
            .inputRPM(256)
            .inputStress(131072)
            .save(provider);

        SFTRecipeBuilder.of("mechanical_miner", WHALE_CULTIVATION_RECIPES)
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
            .notConsumable(DEEPSEEK_DOLL.asStack())
            .inputItems(MekanismItems.ULTIMATE_CONTROL_CIRCUIT, 4)
            .inputItems(Items.SMOOTH_STONE)
            .inputFluids(GeneratorsFluids.FUSION_FUEL.asStack(4000))
            .duration(150)
            .EUt(VA[LV])
            .save(provider);
    }
}
