package org.leodreamer.sftcore.integration.create;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.integration.IntegrateMods;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;

import appeng.core.definitions.AEItems;
import com.blakebr0.extendedcrafting.init.ModItems;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.kinetics.crusher.CrushingRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe;
import com.simibubi.create.content.kinetics.millstone.MillingRecipe;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipeBuilder;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.pedroksl.advanced_ae.common.definitions.AAEFluids;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class SFTCreateRecipeGen {

    public static void init(RecipeOutput output) {
        materialRecipes(output);

        new StandardProcessingRecipe.Builder<>(PressingRecipe::new, SFTCore.id("black_iron"))
            .require(ModItems.BLACK_IRON_INGOT.get())
            .output(ModItems.BLACK_IRON_SLATE.get())
            .build(output);

        new ItemApplicationRecipe.Builder<>(DeployerApplicationRecipe::new, SFTCore.id("flux_dust"))
            .require(Items.REDSTONE)
            .require(Items.OBSIDIAN)
            .toolNotConsumed()
            .output(ResourceLocation.fromNamespaceAndPath(IntegrateMods.FLUX, "flux_dust"))
            .build(output);

        sequencedAssembly(output);
    }

    private static void materialRecipes(RecipeOutput output) {
        var dustInputs = List.of(ingot, gem);
        for (var material : GTRegistries.MATERIALS) {
            String name = material.getName();
            if (material.shouldGenerateRecipesFor(plate) && !ChemicalHelper.get(ingot, material).isEmpty()) {
                new StandardProcessingRecipe.Builder<>(PressingRecipe::new, SFTCore.id(name + "_plate"))
                    .require(ChemicalHelper.getTag(ingot, material))
                    .output(ChemicalHelper.get(plate, material))
                    .build(output);
            }

            if (!material.shouldGenerateRecipesFor(dust)) {
                continue;
            }
            for (var source : dustInputs) {
                if (ChemicalHelper.get(source, material).isEmpty()) {
                    continue;
                }
                var input = ChemicalHelper.getTag(source, material);
                var result = ChemicalHelper.get(dust, material);
                new StandardProcessingRecipe.Builder<>(MillingRecipe::new, SFTCore.id(name + "_milling"))
                    .require(input)
                    .output(result)
                    .build(output);
                new StandardProcessingRecipe.Builder<>(CrushingRecipe::new, SFTCore.id(name + "_crushing"))
                    .require(input)
                    .output(result)
                    .build(output);
            }
        }
    }

    private static void sequencedAssembly(RecipeOutput output) {
        new SequencedAssemblyRecipeBuilder(SFTCore.id("mechanical_encapsulation_pattern"))
            .require(AEItems.BLANK_PATTERN.asItem())
            .transitionTo(SFTItems.INCOMPLETE_CREATE_ENCAPSULATION_PATTERN)
            .addOutput(SFTItems.CREATE_ENCAPSULATION_PATTERN, 1)
            .loops(3)
            .addStep(CuttingRecipe::new, b -> b)
            .addStep(DeployerApplicationRecipe::new, b -> b.require(AllItems.PRECISION_MECHANISM.get()))
            .addStep(FillingRecipe::new, b -> b.require(SizedFluidIngredient.of(AAEFluids.QUANTUM_INFUSION.stack(100))))
            .build(output);

        new SequencedAssemblyRecipeBuilder(SFTCore.id("uu_matter"))
            .require(Blocks.COBBLESTONE)
            .transitionTo(SFTItems.INCOMPLETE_UU_MATTER)
            .addOutput(SFTItems.UU_MATTER, 1)
            .loops(1)
            .addStep(DeployerApplicationRecipe::new, b -> b.require(Blocks.COBBLESTONE))
            .addStep(CuttingRecipe::new, b -> b)
            .addStep(PressingRecipe::new, b -> b)
            .addStep(FillingRecipe::new, b -> b.require(Fluids.LAVA, 100))
            .build(output);

        new SequencedAssemblyRecipeBuilder(SFTCore.id("another_precision_mechanism"))
            .require(Tags.Items.STORAGE_BLOCKS_GOLD)
            .transitionTo(AllItems.INCOMPLETE_PRECISION_MECHANISM.get())
            .addOutput(new ItemStack(AllItems.PRECISION_MECHANISM.get(), 3), 1)
            .loops(5)
            .addStep(DeployerApplicationRecipe::new, b -> b.require(AllBlocks.COGWHEEL.get()))
            .addStep(DeployerApplicationRecipe::new, b -> b.require(AllBlocks.LARGE_COGWHEEL.get()))
            .addStep(DeployerApplicationRecipe::new, b -> b.require(Tags.Items.INGOTS_IRON))
            .build(output);
    }
}
