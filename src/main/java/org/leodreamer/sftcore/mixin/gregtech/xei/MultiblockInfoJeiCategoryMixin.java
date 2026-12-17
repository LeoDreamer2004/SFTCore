package org.leodreamer.sftcore.mixin.gregtech.xei;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.mui.MultiblockSchemaInfo;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.ExpandablePattern;
import com.gregtechceu.gtceu.api.multiblock.util.AbstractStructureHelper;
import com.gregtechceu.gtceu.integration.recipeviewer.jei.MultiblockInfoJeiCategory;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine.DEFAULT_STRUCTURE;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = MultiblockInfoJeiCategory.class, remap = false)
public abstract class MultiblockInfoJeiCategoryMixin {

    // GTM has registered the controller. JEI only needs the default structure's materials here.
    @Inject(
        method = "setupRecipeIngredients(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lcom/gregtechceu/gtceu/api/machine/MultiblockMachineDefinition;Lmezz/jei/api/recipe/IFocusGroup;)V",
        at = @At(value = "INVOKE", target = "Ljava/util/function/Function;apply(Ljava/lang/Object;)Ljava/lang/Object;"),
        cancellable = true
    )
    private void sftcore$indexMaterials(
        IRecipeLayoutBuilder builder, MultiblockMachineDefinition definition, IFocusGroup focuses, CallbackInfo ci
    ) {
        if (!GTCEu.isClientThread()) {
            return;
        }

        // Match MultiblockSchemaInfo.refreshSchema without building a preview level or computing lighting.
        var pattern = definition.getStructurePatterns().get(DEFAULT_STRUCTURE).get();
        var info = new MultiblockSchemaInfo(definition);
        AbstractStructureHelper helper;
        if (pattern instanceof BlockPattern blockPattern) {
            var slices = blockPattern.getSlices();
            var repeats = info.getUserSliceRepeats();
            for (int i = 0; i < slices.length; i++) {
                repeats.put(i, slices[i].getMinRepeats());
            }
            helper = AbstractStructureHelper.blockPattern(repeats);
        } else if (pattern instanceof ExpandablePattern expandable) {
            var constraints = expandable.getBoundsConstraints();
            if (constraints == null) {
                // GTM's preview also needs bounds. Keep only the controller if there is no default size.
                ci.cancel();
                return;
            }
            var dimensions = info.getUserDimensions();
            for (var bounds : constraints.apply()) {
                dimensions.add(bounds.leftInt());
            }
            helper = AbstractStructureHelper.expandable(dimensions);
        } else {
            return;
        }

        var rotation = definition.getRotationState();
        var up = rotation == RotationState.Y_AXIS ? Direction.NORTH : Direction.UP;
        var blocks = info.getStructureBlocks();
        helper.populate(
            info, blocks, pattern, info.getUserGlobalBlockPreferences(), rotation.defaultDirection, up, false
        );

        var counts = info.getBlockCounts();
        for (var block : blocks.values()) {
            var state = block.getBlockState();
            if (!state.isAir()) {
                counts.merge(state.getBlock(), 1, Integer::sum);
            }
        }
        counts.forEach(
            (block, count) -> builder.addInvisibleIngredients(RecipeIngredientRole.INPUT)
                .addIngredient(VanillaTypes.ITEM_STACK, new ItemStack(block.asItem(), count))
        );
        ci.cancel();
    }
}
