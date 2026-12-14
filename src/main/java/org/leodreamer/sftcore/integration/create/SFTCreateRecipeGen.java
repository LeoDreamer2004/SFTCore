package org.leodreamer.sftcore.integration.create;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.integration.IntegrateMods;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;

import appeng.core.definitions.AEItems;
import com.blakebr0.extendedcrafting.init.ModItems;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.api.data.recipe.*;
import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.kinetics.crusher.CrushingRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.millstone.MillingRecipe;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.pedroksl.advanced_ae.common.definitions.AAEFluids;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import java.util.function.UnaryOperator;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.simibubi.create.api.data.recipe.BaseRecipeProvider.GeneratedRecipe;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@SuppressWarnings("unused")
public class SFTCreateRecipeGen {

    static class Pressing extends PressingRecipeGen {

        public Pressing(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
            super(output, lookup, SFTCore.MOD_ID);
        }

        List<GeneratedRecipe> GT_PLATES = SFTCreateRecipeGen
            .<PressingRecipe>genGTTransform("plate", TagPrefix.ingot, TagPrefix.plate, this::create);

        GeneratedRecipe BLACK_IRON = create(
            "black_iron",
            b -> b.require(ModItems.BLACK_IRON_INGOT.get()).output(ModItems.BLACK_IRON_SLATE.get())
        );
    }

    static class Deploying extends DeployingRecipeGen {

        public Deploying(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
            super(output, lookup, SFTCore.MOD_ID);
        }

        GeneratedRecipe FLUX_DUST = create(
            "flux_dust",
            b -> b.require(Items.REDSTONE)
                .require(Items.OBSIDIAN)
                .toolNotConsumed()
                .output(
                    ResourceLocation.fromNamespaceAndPath(IntegrateMods.FLUX, "flux_dust")
                )
        );
    }

    static class Milling extends MillingRecipeGen {

        public Milling(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
            super(output, lookup, SFTCore.MOD_ID);
        }

        List<GeneratedRecipe> GT_INGOT_DUSTS = SFTCreateRecipeGen
            .<MillingRecipe>genGTTransform("milling", TagPrefix.ingot, TagPrefix.dust, this::create);

        List<GeneratedRecipe> GT_GEM_DUSTS = SFTCreateRecipeGen
            .<MillingRecipe>genGTTransform("milling", TagPrefix.gem, TagPrefix.dust, this::create);
    }

    static class Crushing extends CrushingRecipeGen {

        public Crushing(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
            super(output, lookup, SFTCore.MOD_ID);
        }

        List<GeneratedRecipe> GT_INGOT_DUSTS = SFTCreateRecipeGen.<CrushingRecipe>genGTTransform(
            "crushing", TagPrefix.ingot, TagPrefix.dust,
            this::create
        );

        List<GeneratedRecipe> GT_GEM_DUSTS = SFTCreateRecipeGen
            .<CrushingRecipe>genGTTransform("crushing", TagPrefix.gem, TagPrefix.dust, this::create);
    }

    static class SequencedAssembly extends SequencedAssemblyRecipeGen {

        public SequencedAssembly(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
            super(output, lookup, SFTCore.MOD_ID);
        }

        GeneratedRecipe MECHANICAL_ENCAPSULATION_PATTERN = create(
            "mechanical_encapsulation_pattern",
            b -> b.require(AEItems.BLANK_PATTERN.asItem())
                .transitionTo(SFTItems.INCOMPLETE_CREATE_ENCAPSULATION_PATTERN)
                .addOutput(SFTItems.CREATE_ENCAPSULATION_PATTERN, 1)
                .loops(3)
                .addStep(CuttingRecipe::new, rb -> rb)
                .addStep(DeployerApplicationRecipe::new, rb -> rb.require(AllItems.PRECISION_MECHANISM.get()))
                .addStep(
                    FillingRecipe::new,
                    rb -> rb.require(SizedFluidIngredient.of(AAEFluids.QUANTUM_INFUSION.stack(100)))
                )
        );

        GeneratedRecipe UU_MATTER = create(
            "uu_matter",
            b -> b.require(Blocks.COBBLESTONE)
                .transitionTo(SFTItems.INCOMPLETE_UU_MATTER)
                .addOutput(SFTItems.UU_MATTER, 1)
                .loops(1)
                .addStep(DeployerApplicationRecipe::new, rb -> rb.require(Blocks.COBBLESTONE))
                .addStep(CuttingRecipe::new, rb -> rb)
                .addStep(PressingRecipe::new, rb -> rb)
                .addStep(FillingRecipe::new, rb -> rb.require(Fluids.LAVA, 100))
        );

        GeneratedRecipe ANOTHER_PRECISION_MECHANISM = create(
            "another_precision_mechanism",
            b -> b.require(Tags.Items.STORAGE_BLOCKS_GOLD)
                .transitionTo(AllItems.INCOMPLETE_PRECISION_MECHANISM.get())
                .addOutput(new ItemStack(AllItems.PRECISION_MECHANISM.get(), 3), 1)
                .loops(5)
                .addStep(
                    DeployerApplicationRecipe::new, rb -> rb.require(AllBlocks.COGWHEEL.get())
                )
                .addStep(
                    DeployerApplicationRecipe::new,
                    rb -> rb.require(AllBlocks.LARGE_COGWHEEL.get())
                )
                .addStep(
                    DeployerApplicationRecipe::new, rb -> rb.require(Tags.Items.INGOTS_IRON)
                )
        );
    }

    private static <T extends StandardProcessingRecipe<?>> List<GeneratedRecipe> genGTTransform(
        String idSuffix,
        Holder<TagPrefix> from,
        Holder<TagPrefix> to,
        BiFunction<String, UnaryOperator<StandardProcessingRecipe.Builder<T>>, GeneratedRecipe> createFactory
    ) {
        return GTRegistries.MATERIALS.stream()
            .filter(
                material -> material.shouldGenerateRecipesFor(to) &&
                    !ChemicalHelper.get(from, material).isEmpty()
            )
            .map(
                material -> createFactory.apply(
                    material.getName() + "_" + idSuffix,
                    b -> b.require(ChemicalHelper.getTag(from, material))
                        .output(ChemicalHelper.get(to, material))
                )
            )
            .toList();
    }
}
