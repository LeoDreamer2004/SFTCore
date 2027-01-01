package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.common.config.SFTStartupConfig;
import org.leodreamer.sftcore.common.data.recipe.resource.CryogenicRecoveryRecipes;
import org.leodreamer.sftcore.common.data.recipe.resource.ElectricImplosionRecipes;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialStack;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.recipe.condition.ResearchCondition;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;

@Mixin(value = GTRecipeBuilder.class, remap = false)
public abstract class GTRecipeBuilderMixin {

    @Shadow
    private boolean itemMaterialInfo;
    @Shadow
    private boolean fluidMaterialInfo;
    @Shadow
    private boolean removePreviousMatInfo;
    @Shadow
    private @Nullable List<ItemStack> tempItemStacks;
    @Shadow
    private @Nullable List<MaterialStack> tempItemMaterialStacks;
    @Shadow
    private @Nullable List<MaterialStack> tempFluidStacks;

    @Shadow
    protected abstract void removeExistingMaterialInfo();

    @Shadow
    protected abstract void addOutputMaterialInfo();

    // Eight maps per builder, typically holding at most item and fluid capabilities.
    @Redirect(method = "<init>*", at = @At(value = "NEW", target = "java/util/IdentityHashMap"))
    private IdentityHashMap<?, ?> sftcore$smallCapabilityMap() {
        return new IdentityHashMap<>(2);
    }

    /**
     * @author LeoDreamer
     * @reason Scan research conditions without a stream and reuse the prefixed ID produced by build().
     */
    @Overwrite
    public void save(RecipeOutput output) {
        var builder = (GTRecipeBuilder) (Object) this;
        if (builder.onSave != null) {
            builder.onSave.accept(builder, output);
        }
        Objects.requireNonNull(builder.id, "Recipe cannot have null id.");
        Objects.requireNonNull(builder.recipeType, "Recipe cannot have null recipe type");

        // GTM can turn a casting into a freezer recipe in its onSave callback.
        if (builder.recipeType == GTRecipeTypes.VACUUM_RECIPES.get()) {
            CryogenicRecoveryRecipes.copyFrom(builder, output);
        } else if (builder.recipeType == GTRecipeTypes.IMPLOSION_RECIPES.get()) {
            ElectricImplosionRecipes.copyFrom(builder, output);
        }
        for (var condition : builder.conditions) {
            if (condition instanceof ResearchCondition research) {
                for (var entry : research.data) {
                    builder.recipeType.addDataStickEntry(entry.researchId(), builder.build());
                }
                break;
            }
        }
        if (builder.recipeCategory != null && builder.recipeCategory.getRecipeType() != builder.recipeType) {
            GTCEu.LOGGER.error("Cannot apply Category with incompatible RecipeType", new IllegalArgumentException());
        }
        if (removePreviousMatInfo) {
            removeExistingMaterialInfo();
        }
        // This is where GTM records both resolved materials and pending inputs for nested recipes.
        if ((itemMaterialInfo || fluidMaterialInfo) && !SFTStartupConfig.DISABLE_INFERRED_RECYCLING.getAsBoolean()) {
            addOutputMaterialInfo();
        }
        tempItemStacks = null;
        tempItemMaterialStacks = null;
        tempFluidStacks = null;

        var recipe = builder.build();
        output.accept(recipe.id, recipe, null);
    }
}
