package org.leodreamer.sftcore.util;

import com.gregtechceu.gtceu.GTCEu;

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

public final class SearchUtils {

    private static final String EMPTY_TAG_PREFIX = "Empty Tag: ";

    private SearchUtils() {}

    public static ItemStack getFirstItem(Ingredient ingredient) {
        if (ingredient.isCustom()) {
            for (var item : ingredient.getItems()) {
                var stack = resolveIngredientStack(item);
                if (!stack.isEmpty()) {
                    return stack;
                }
            }
            return ItemStack.EMPTY;
        }
        // Resolve live tags instead of reusing an empty-tag placeholder cached before tag sync.
        for (var value : ingredient.getValues()) {
            var stack = switch (value) {
                case Ingredient.ItemValue(var item) -> resolveIngredientStack(item);
                case Ingredient.TagValue(var tag) -> firstInTag(tag);
                default -> ItemStack.EMPTY;
            };
            if (!stack.isEmpty()) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    // Recipe sync can flatten an unresolved tag into NeoForge's named barrier before tags arrive.
    public static ItemStack resolveIngredientStack(ItemStack stack) {
        if (!stack.is(Items.BARRIER)) {
            return stack;
        }
        var name = stack.get(DataComponents.CUSTOM_NAME);
        if (name == null || !name.getString().startsWith(EMPTY_TAG_PREFIX)) {
            return stack;
        }
        var id = ResourceLocation.tryParse(name.getString().substring(EMPTY_TAG_PREFIX.length()));
        return id == null ? ItemStack.EMPTY : firstInTag(ItemTags.create(id));
    }

    private static ItemStack firstInTag(TagKey<Item> tag) {
        for (var item : BuiltInRegistries.ITEM.getTagOrEmpty(tag)) {
            return new ItemStack(item);
        }
        return ItemStack.EMPTY;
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
