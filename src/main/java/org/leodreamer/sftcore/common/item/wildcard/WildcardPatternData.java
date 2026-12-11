package org.leodreamer.sftcore.common.item.wildcard;

import org.leodreamer.sftcore.api.recipe.capability.ChemicalRecipeCapability;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.item.VirtualItemProviderBehavior;
import org.leodreamer.sftcore.common.item.wildcard.io.SimpleIOComponent;
import org.leodreamer.sftcore.common.item.wildcard.io.TagIOComponent;
import org.leodreamer.sftcore.common.item.wildcard.io.WildcardIOComponent;
import org.leodreamer.sftcore.integration.ae2.item.GenericGTTag;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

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
                boolean catalyst = input && content.chance() == 0;
                if (!catalyst && capability == ItemRecipeCapability.CAP) {
                    var ingredient = ItemRecipeCapability.CAP.of(content.content());
                    var tag = GenericGTTag.fromIngredient(ingredient.ingredient());
                    if (!tag.equals(GenericGTTag.EMPTY)) {
                        components.add(new TagIOComponent(tag, ingredient.count()));
                        continue;
                    }
                }
                var stack = readStack(capability, content.content());
                if (stack == null || stack.amount() <= 0) {
                    return null;
                }
                if (catalyst) {
                    // for catalyst, use the virtual item provider
                    if (!(stack.what() instanceof AEItemKey item)) {
                        return null;
                    }
                    var virtual = VirtualItemProviderBehavior.setVirtualItem(
                        SFTItems.VIRTUAL_ITEM_PROVIDER.asStack(), item.toStack()
                    );
                    VirtualItemProviderBehavior.markVirtualItem(virtual);
                    components.add(new SimpleIOComponent(new GenericStack(AEItemKey.of(virtual), stack.amount())));
                } else {
                    // try to use tag first
                    var tag = GenericGTTag.fromKey(stack.what());
                    components.add(
                        tag.equals(GenericGTTag.EMPTY) ? new SimpleIOComponent(stack) :
                            new TagIOComponent(tag, Math.toIntExact(stack.amount()))
                    );
                }
            }
        }
        return components;
    }

    private static @Nullable GenericStack readStack(RecipeCapability<?> capability, Object content) {
        if (capability == ItemRecipeCapability.CAP) {
            var ingredient = ItemRecipeCapability.CAP.of(content);
            var stack = readItemStack(ingredient.ingredient());
            return stack == null ? null : new GenericStack(AEItemKey.of(stack), ingredient.count());
        }
        if (capability == FluidRecipeCapability.CAP) {
            var ingredient = FluidRecipeCapability.CAP.of(content);
            var stacks = ingredient.getFluids();
            return stacks.length == 0 || stacks[0].isEmpty() ? null :
                new GenericStack(AEFluidKey.of(stacks[0]), ingredient.amount());
        }
        var stack = ChemicalRecipeCapability.CAP.of(content);
        return stack.isEmpty() ? null : new GenericStack(MekanismKey.of(stack), stack.getAmount());
    }

    private static @Nullable ItemStack readItemStack(Ingredient ingredient) {
        if (!ingredient.isCustom()) {
            for (var value : ingredient.getValues()) {
                if (value instanceof Ingredient.ItemValue(ItemStack item) && !item.isEmpty()) {
                    return item;
                }
                if (value instanceof Ingredient.TagValue(TagKey<Item> tag)) {
                    for (var item : BuiltInRegistries.ITEM.getTagOrEmpty(tag)) {
                        return new ItemStack(item);
                    }
                }
            }
            return null;
        }
        for (var stack : ingredient.getItems()) {
            if (!stack.isEmpty()) {
                return stack;
            }
        }
        return null;
    }
}
