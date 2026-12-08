package org.leodreamer.sftcore.integration.jade.provider;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.recipe.capability.ChemicalRecipeCapability;
import org.leodreamer.sftcore.integration.jade.element.JadeChemicalStackElement;

import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.integration.jade.provider.MachineTraitProvider;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

import mekanism.api.chemical.ChemicalStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.util.FluidTextHelper;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Chemical fix for Jade in {@link com.gregtechceu.gtceu.integration.jade.provider.RecipeOutputProvider}
 */
@DataGenScanned
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class ChemicalRecipeOutputProvider extends MachineTraitProvider<RecipeLogic, CompoundTag> {

    public static final ChemicalRecipeOutputProvider INSTANCE = new ChemicalRecipeOutputProvider();

    private static final String WORKING = "Working";
    private static final String OUTPUT_CHEMICALS = "OutputChemicals";

    @RegisterLanguage("Recipe Chemical Output")
    static final String JADE_CONFIG = "config.jade.plugin_sftcore.recipe_chemical_output_info";

    private ChemicalRecipeOutputProvider() {
        super(SFTCore.id("recipe_chemical_output_info"), RecipeLogic.class);
    }

    @Override
    protected CompoundTag write(RecipeLogic recipeLogic) {
        var data = new CompoundTag();

        if (!recipeLogic.isWorking()) {
            return data;
        }

        data.putBoolean(WORKING, true);

        var recipe = recipeLogic.getLastRecipe();
        if (recipe == null) {
            return data;
        }

        int runs = recipe.getTotalRuns();

        var chemicalTags = new ListTag();

        for (var chemicalContent : recipe.getOutputContents(ChemicalRecipeCapability.CAP)) {
            ChemicalStack stack;

            try {
                stack = ChemicalRecipeCapability.CAP.of(chemicalContent.content());
            } catch (Exception ignored) {
                continue;
            }

            if (stack.isEmpty()) {
                continue;
            }

            long amount = stack.getAmount();

            // Same with the item/fluid in GTM
            if (chemicalContent.chance() < chemicalContent.maxChance()) {
                double amountD = (double) amount * runs * chemicalContent.chance() / chemicalContent.maxChance();
                amount = Math.max(1L, Math.round(amountD));
            }

            chemicalTags.add(stack.copyWithAmount(amount).save(recipeLogic.getMachine().getLevel().registryAccess()));
        }

        if (!chemicalTags.isEmpty()) {
            data.put(OUTPUT_CHEMICALS, chemicalTags);
        }

        return data;
    }

    @Override
    protected void addTooltip(
        CompoundTag capData,
        ITooltip tooltip,
        Player player,
        BlockAccessor block,
        BlockEntity blockEntity,
        IPluginConfig config
    ) {
        if (!capData.getBoolean(WORKING)) {
            return;
        }

        if (!capData.contains(OUTPUT_CHEMICALS, Tag.TAG_LIST)) {
            return;
        }

        var chemicalTags = capData.getList(OUTPUT_CHEMICALS, Tag.TAG_COMPOUND);
        if (chemicalTags.isEmpty()) {
            return;
        }

        for (var tag : chemicalTags) {
            if (!(tag instanceof CompoundTag chemicalTag)) {
                continue;
            }

            var stack = ChemicalStack.parseOptional(player.registryAccess(), chemicalTag);
            if (stack.isEmpty()) {
                continue;
            }

            addChemicalTooltip(tooltip, stack);
        }
    }

    private static void addChemicalTooltip(ITooltip tooltip, ChemicalStack stack) {
        var text = CommonComponents.space()
            .append(FluidTextHelper.getUnicodeMillibuckets(stack.getAmount(), true))
            .append(CommonComponents.space())
            .append(getChemicalName(stack))
            .withStyle(ChatFormatting.WHITE);

        tooltip.add(JadeChemicalStackElement.smallChemical(stack));
        tooltip.append(text);
    }

    private static Component getChemicalName(ChemicalStack stack) {
        return ComponentUtils.wrapInSquareBrackets(
            stack.getChemical().getTextComponent().copy()
        ).withStyle(ChatFormatting.WHITE);
    }
}
