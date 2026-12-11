package org.leodreamer.sftcore.common.data.recipe.utils;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.data.recipe.CraftingComponent;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class SFTVanillaRecipeHelper {

    public static class ShapedRecipeBuilder {

        private final ResourceLocation id;
        private final ArrayList<Object> recipe = new ArrayList<>();
        private ItemStack output;
        private boolean missingIngredient;

        public ShapedRecipeBuilder(ResourceLocation id) {
            this.id = id;
        }

        public ShapedRecipeBuilder pattern(String... patterns) {
            if (!recipe.isEmpty()) {
                throw new IllegalArgumentException(
                    "Please define the pattern before adding any arguments to the recipe."
                );
            }
            recipe.addAll(Arrays.asList(patterns));
            return this;
        }

        public ShapedRecipeBuilder arg(char sign, ItemLike item) {
            return arg(sign, (Object) item);
        }

        public ShapedRecipeBuilder arg(char sign, MaterialEntry entry) {
            return arg(sign, (Object) entry);
        }

        public ShapedRecipeBuilder arg(char sign, TagKey<Item> tag) {
            return arg(sign, (Object) tag);
        }

        public ShapedRecipeBuilder arg(char sign, MachineDefinition machine) {
            return arg(sign, machine.asStack());
        }

        public ShapedRecipeBuilder arg(char sign, ItemStack stack) {
            return arg(sign, (Object) stack);
        }

        public ShapedRecipeBuilder arg(char sign, CraftingComponent component, int tier) {
            return arg(sign, component.get(tier));
        }

        private ShapedRecipeBuilder arg(char sign, @Nullable Object obj) {
            if (
                obj == null ||
                    obj == Items.AIR ||
                    obj instanceof ItemStack stack && stack.isEmpty() ||
                    obj instanceof ItemLike itemLike && itemLike.asItem() == Items.AIR ||
                    obj instanceof MaterialEntry(TagPrefix tagPrefix, Material material) &&
                        ChemicalHelper.getTag(tagPrefix, material) == null &&
                        ChemicalHelper.get(tagPrefix, material).isEmpty()
            ) {
                SFTCore.LOGGER.warn("Found empty ingredient '{}' in shaped recipe {}", sign, id);
                missingIngredient = true;
                return this;
            }
            recipe.add(sign);
            recipe.add(obj);
            return this;
        }

        public ShapedRecipeBuilder output(ItemStack output) {
            this.output = output;
            return this;
        }

        public ShapedRecipeBuilder output(ItemLike item) {
            return output(new ItemStack(item));
        }

        public ShapedRecipeBuilder output(ItemLike item, int amount) {
            return output(new ItemStack(item, amount));
        }

        public void save(RecipeOutput provider) {
            if (missingIngredient) {
                return;
            }
            if (id == null) {
                SFTCore.LOGGER.warn("Recipe ID is not set for {}", output);
                return;
            }
            if (output == null || output.isEmpty()) {
                SFTCore.LOGGER.warn("Skipping shaped recipe {} with empty output", id);
                return;
            }
            VanillaRecipeHelper.addShapedRecipe(
                provider, true, id, output, recipe.toArray()
            );
        }
    }

    public static ShapedRecipeBuilder addShapedRecipe(String id) {
        return addShapedRecipe(SFTCore.id(id));
    }

    public static ShapedRecipeBuilder addShapedRecipe(ResourceLocation id) {
        return new ShapedRecipeBuilder(id);
    }
}
