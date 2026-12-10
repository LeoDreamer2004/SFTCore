package org.leodreamer.sftcore.util;

import org.leodreamer.sftcore.api.gui.monitor.DefaultValueProvider;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.Consumer;

public final class TagUtils {

    private TagUtils() {}

    public static CompoundTag getTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static void updateTag(ItemStack stack, Consumer<CompoundTag> update) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, update);
    }

    public static <
        T extends Enum<T>> T getEnumTag(String key, ItemStack stack, Class<T> type, DefaultValueProvider<T> defaults) {
        String name = getTag(stack).getString(key);
        for (var value : type.getEnumConstants()) {
            if (value.name().equals(name)) {
                return value;
            }
        }
        return defaults.getDefaultValue();
    }

    public static void setEnumTag(String key, Enum<?> value, ItemStack stack) {
        setStringTag(key, value.name(), stack);
    }

    public static void setStringTag(String key, String value, ItemStack stack) {
        updateTag(stack, tag -> tag.putString(key, value));
    }

    public static boolean hasTagKey(String key, ItemStack stack) {
        return getTag(stack).contains(key);
    }

    public static void setUUID(UUID uuid, ItemStack stack) {
        updateTag(stack, tag -> tag.putUUID("UUID", uuid));
    }

    @Nullable
    public static UUID getUUID(ItemStack stack) {
        var tag = getTag(stack);
        return tag.hasUUID("UUID") ? tag.getUUID("UUID") : null;
    }
}
