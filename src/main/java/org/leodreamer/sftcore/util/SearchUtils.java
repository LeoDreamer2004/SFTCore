package org.leodreamer.sftcore.util;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.Arrays;
import java.util.stream.Stream;

public final class SearchUtils {

    private static final String EMPTY_TAG_PREFIX = "Empty Tag: ";

    private SearchUtils() {}

    public static ItemStack getFirstItem(Ingredient ingredient) {
        return getIngredientItems(ingredient).findFirst().orElse(ItemStack.EMPTY);
    }

    public static Stream<ItemStack> getIngredientItems(Ingredient ingredient) {
        if (ingredient.isCustom()) {
            return Arrays.stream(ingredient.getItems()).flatMap(SearchUtils::resolveIngredientItems);
        }
        // Resolve live tags instead of reusing an empty-tag placeholder cached before tag sync.
        return Arrays.stream(ingredient.getValues()).flatMap(value -> switch (value) {
            case Ingredient.ItemValue(var item) -> resolveIngredientItems(item);
            case Ingredient.TagValue(var tag) -> itemsInTag(tag);
            default -> Stream.empty();
        });
    }

    public static ItemStack resolveIngredientStack(ItemStack stack) {
        return resolveIngredientItems(stack).findFirst().orElse(ItemStack.EMPTY);
    }

    // Recipe sync can flatten an unresolved tag into NeoForge's named barrier before tags arrive.
    private static Stream<ItemStack> resolveIngredientItems(ItemStack stack) {
        if (!stack.is(Items.BARRIER)) {
            return stack.isEmpty() ? Stream.empty() : Stream.of(stack);
        }
        var name = stack.get(DataComponents.CUSTOM_NAME);
        if (name == null || !name.getString().startsWith(EMPTY_TAG_PREFIX)) {
            return Stream.of(stack);
        }
        var id = ResourceLocation.tryParse(name.getString().substring(EMPTY_TAG_PREFIX.length()));
        return id == null ? Stream.empty() : itemsInTag(ItemTags.create(id));
    }

    private static Stream<ItemStack> itemsInTag(TagKey<Item> tag) {
        return BuiltInRegistries.ITEM.getTag(tag).stream().flatMap(HolderSet.ListBacked::stream).map(ItemStack::new);
    }

    public static ItemStack getItemCuriosEquipped(Player player, Item item) {
        if (!GTCEu.Mods.isCuriosLoaded()) {
            return ItemStack.EMPTY;
        }
        return CuriosApi.getCuriosInventory(player).flatMap(inventory -> inventory.findFirstCurio(item))
            .map(SlotResult::stack).orElse(ItemStack.EMPTY);
    }

    public static ItemStack getItemInventoryEquipped(Player player, Item item) {
        for (var stack : player.getInventory().items) {
            if (stack.is(item)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    public static ItemStack getItemEquipped(Player player, Item item) {
        var stack = getItemCuriosEquipped(player, item);
        return stack.isEmpty() ? getItemInventoryEquipped(player, item) : stack;
    }
}
