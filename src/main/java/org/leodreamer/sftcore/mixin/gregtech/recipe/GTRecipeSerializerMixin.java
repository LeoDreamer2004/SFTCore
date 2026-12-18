package org.leodreamer.sftcore.mixin.gregtech.recipe;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeSerializer;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.RecipeCondition;
import com.gregtechceu.gtceu.api.recipe.chance.logic.ChanceLogic;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.recipe.condition.ResearchCondition;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = GTRecipeSerializer.class, remap = false)
public abstract class GTRecipeSerializerMixin {

    /**
     * @author LeoDreamer
     * @reason Decode capability maps directly, keeping GTM's field order and content serializers.
     */
    @Overwrite
    public static GTRecipe fromNetwork(RegistryFriendlyByteBuf buf) {
        var type = (GTRecipeType) BuiltInRegistries.RECIPE_TYPE.getOrThrow(buf.readResourceKey(Registries.RECIPE_TYPE));
        var id = buf.readResourceLocation();
        var inputs = sftcore$readContents(buf);
        var tickInputs = sftcore$readContents(buf);
        var outputs = sftcore$readContents(buf);
        var tickOutputs = sftcore$readContents(buf);
        var conditions = GTRecipeSerializer.<RecipeCondition<?>>readCollection(buf, RecipeCondition::fromNetwork);
        var inputLogic = sftcore$readChanceLogic(buf);
        var outputLogic = sftcore$readChanceLogic(buf);
        var tickInputLogic = sftcore$readChanceLogic(buf);
        var tickOutputLogic = sftcore$readChanceLogic(buf);
        var actions = GTCEu.Mods.isKubeJSLoaded() ? GTRecipeSerializer.KJSCallWrapper.getIngredientActions(buf) :
            new ArrayList<>();
        var data = buf.readNbt();
        int duration = buf.readVarInt();
        int parallels = buf.readVarInt();
        int subtickParallels = buf.readVarInt();
        int batchParallels = buf.readVarInt();
        int groupColor = buf.readInt();
        var category = GTRegistries.RECIPE_CATEGORIES
            .getOrThrow(buf.readResourceKey(GTRegistries.Keys.RECIPE_CATEGORY));
        return new GTRecipe(
            type, id, inputs, outputs, tickInputs, tickOutputs,
            inputLogic, outputLogic, tickInputLogic, tickOutputLogic,
            conditions, actions, data == null ? new CompoundTag() : data, duration, parallels, subtickParallels,
            batchParallels, category, groupColor, buf.readBoolean()
        );
    }

    @Unique
    private static RecipeCapability<?> sftcore$readCapability(RegistryFriendlyByteBuf buf) {
        var key = buf.readResourceKey(GTRegistries.Keys.RECIPE_CAPABILITY);
        return buf.registryAccess().holderOrThrow(key).value();
    }

    @Unique
    private static Map<RecipeCapability<?>, List<Content>> sftcore$readContents(RegistryFriendlyByteBuf buf) {
        int size = buf.readVarInt();
        var contents = HashMap.<RecipeCapability<?>, List<Content>>newHashMap(size);
        for (int i = 0; i < size; i++) {
            var capability = sftcore$readCapability(buf);
            contents.put(capability, GTRecipeSerializer.readCollection(buf, capability.serializer::fromNetworkContent));
        }
        return contents;
    }

    @Unique
    private static Map<RecipeCapability<?>, ChanceLogic> sftcore$readChanceLogic(RegistryFriendlyByteBuf buf) {
        int size = buf.readVarInt();
        var logic = HashMap.<RecipeCapability<?>, ChanceLogic>newHashMap(size);
        for (int i = 0; i < size; i++) {
            var capability = sftcore$readCapability(buf);
            var key = buf.readResourceKey(GTRegistries.Keys.CHANCE_LOGIC);
            logic.put(capability, buf.registryAccess().holderOrThrow(key).value());
        }
        return logic;
    }

    /**
     * @author LeoDreamer
     * @reason Index the first research condition without constructing a stream for every synchronized recipe.
     */
    @Overwrite
    public static GTRecipe datapackSyncFromNetwork(RegistryFriendlyByteBuf buf) {
        var recipe = GTRecipeSerializer.fromNetwork(buf);
        recipe.recipeType.addToCategoryMap(recipe.recipeCategory, recipe);
        for (var condition : recipe.conditions) {
            if (condition instanceof ResearchCondition research) {
                for (var entry : research.data) {
                    recipe.recipeType.addDataStickEntry(entry.researchId(), recipe);
                }
                break;
            }
        }
        return recipe;
    }
}
