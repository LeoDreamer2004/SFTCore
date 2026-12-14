package org.leodreamer.sftcore.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.function.Consumer;

public final class TagUtils {

    private TagUtils() {}

    public static CompoundTag getTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static void updateTag(ItemStack stack, Consumer<CompoundTag> update) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, update);
    }

    public static <T extends Enum<T>> T getEnumTag(String key, ItemStack stack, T defaultValue) {
        String name = getTag(stack).getString(key);
        for (var value : defaultValue.getDeclaringClass().getEnumConstants()) {
            if (value.name().equals(name)) {
                return value;
            }
        }
        return defaultValue;
    }

    public static void setEnumTag(String key, Enum<?> value, ItemStack stack) {
        updateTag(stack, tag -> tag.putString(key, value.name()));
    }
}
