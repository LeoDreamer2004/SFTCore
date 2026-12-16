package org.leodreamer.sftcore.common.item.wildcard;

import org.leodreamer.sftcore.api.recipe.capability.ChemicalRecipeCapability;
import org.leodreamer.sftcore.common.item.VirtualItemProviderBehavior;
import org.leodreamer.sftcore.common.item.wildcard.io.SimpleIOComponent;
import org.leodreamer.sftcore.common.item.wildcard.io.TagIOComponent;
import org.leodreamer.sftcore.common.item.wildcard.io.WildcardIOComponent;
import org.leodreamer.sftcore.integration.ae2.item.GenericGTTag;
import org.leodreamer.sftcore.util.SearchUtils;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.ramidzkh.mekae2.ae2.MekanismKey;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record WildcardPatternData(
    List<WildcardIOComponent> inputs, List<WildcardIOComponent> outputs, Set<Material> blacklist
) {

    public static final WildcardPatternData EMPTY = new WildcardPatternData(List.of(), List.of(), Set.of());

    private static final Codec<Set<Material>> BLACKLIST_CODEC = GTRegistries.MATERIALS.byNameCodec().listOf()
        .xmap(
            Set::copyOf,
            materials -> materials.stream().sorted(Comparator.comparing(Material::getResourceLocation)).toList()
        );

    public static final Codec<WildcardPatternData> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
            WildcardIOComponent.CODEC.listOf().optionalFieldOf("in", List.of())
                .forGetter(WildcardPatternData::inputs),
            WildcardIOComponent.CODEC.listOf().optionalFieldOf("out", List.of())
                .forGetter(WildcardPatternData::outputs),
            BLACKLIST_CODEC.optionalFieldOf("blacklist", Set.of()).forGetter(WildcardPatternData::blacklist)
        ).apply(instance, WildcardPatternData::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, WildcardPatternData> STREAM_CODEC = ByteBufCodecs
        .fromCodecWithRegistries(CODEC);

    public WildcardPatternData {
        inputs = inputs.stream().filter(component -> !component.isEmpty()).toList();
        outputs = outputs.stream().filter(component -> !component.isEmpty()).toList();
        blacklist = Set.copyOf(blacklist);
    }

    public static @Nullable WildcardPatternData fromRecipe(GTRecipe recipe) {
        var inputs = readContents(recipe.inputs, true);
        var outputs = readContents(recipe.outputs, false);
        if (inputs == null || inputs.isEmpty() || outputs == null || outputs.isEmpty()) {
            return null;
        }
        return new WildcardPatternData(inputs, outputs, Set.of());
    }

    private static @Nullable List<WildcardIOComponent> readContents(
        Map<RecipeCapability<?>, List<Content>> contents, boolean input
    ) {
        var components = new ArrayList<WildcardIOComponent>();
        for (var entry : contents.entrySet()) {
            var capability = entry.getKey();
            if (
                capability != ItemRecipeCapability.CAP && capability != FluidRecipeCapability.CAP &&
                    capability != ChemicalRecipeCapability.CAP
            ) {
                continue;
            }
            for (var content : entry.getValue()) {
                if (!input && content.chance() == 0) {
                    continue;
                }
                var component = readComponent(capability, content);
                if (component == null) {
                    return null;
                }
                components.add(component);
            }
        }
        return components;
    }

    private static @Nullable WildcardIOComponent readComponent(RecipeCapability<?> capability, Content content) {
        boolean catalyst = content.chance() == 0;
        if (capability == ItemRecipeCapability.CAP) {
            var ingredient = SearchUtils.getFixedItemIngredient(content);
            if (ingredient == null) {
                return null;
            }
            if (!catalyst) {
                var tag = GenericGTTag.fromIngredient(ingredient.ingredient());
                if (!tag.equals(GenericGTTag.EMPTY)) {
                    return new TagIOComponent(tag, ingredient.count());
                }
            }
            var stack = SearchUtils.getFirstItem(ingredient.ingredient());
            if (stack.isEmpty()) {
                return null;
            }
            var item = catalyst ? VirtualItemProviderBehavior.createVirtualCatalyst(stack) : stack;
            return new SimpleIOComponent(new GenericStack(AEItemKey.of(item), ingredient.count()));
        }
        if (catalyst) {
            return null;
        }
        var stack = readStack(capability, content.content());
        if (stack == null || stack.amount() <= 0) {
            return null;
        }
        var tag = GenericGTTag.fromKey(stack.what());
        return tag.equals(GenericGTTag.EMPTY) ? new SimpleIOComponent(stack) :
            new TagIOComponent(tag, Math.toIntExact(stack.amount()));
    }

    private static @Nullable GenericStack readStack(RecipeCapability<?> capability, Object content) {
        if (capability == FluidRecipeCapability.CAP) {
            var ingredient = FluidRecipeCapability.CAP.of(content);
            var stacks = ingredient.getFluids();
            return stacks.length == 0 || stacks[0].isEmpty() ? null :
                new GenericStack(AEFluidKey.of(stacks[0]), ingredient.amount());
        }
        var stack = ChemicalRecipeCapability.CAP.of(content);
        return stack.isEmpty() ? null : new GenericStack(MekanismKey.of(stack), stack.getAmount());
    }
}
