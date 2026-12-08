package org.leodreamer.sftcore.util;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;

import org.jetbrains.annotations.Nullable;

public class RLUtils {

    public static final ResourceLocation EMPTY = SFTCore.id("empty");

    public static ResourceLocation getItemRL(ItemLike item) {
        return BuiltInRegistries.ITEM.getKey(item.asItem());
    }

    public static @Nullable Item getItemByName(String name) {
        return getItemByRL(ResourceLocation.parse(name));
    }

    public static @Nullable Item getItemById(String modId, String path) {
        return getItemByRL(ResourceLocation.fromNamespaceAndPath(modId, path));
    }

    public static @Nullable Item getItemByRL(ResourceLocation rl) {
        if (!BuiltInRegistries.ITEM.containsKey(rl)) {
            return null;
        }
        return BuiltInRegistries.ITEM.get(rl);
    }

    public static @Nullable Fluid getFluidByName(String name) {
        return getFluidByRL(ResourceLocation.parse(name));
    }

    public static @Nullable Fluid getFluidById(String modId, String path) {
        return getFluidByRL(ResourceLocation.fromNamespaceAndPath(modId, path));
    }

    public static @Nullable Fluid getFluidByRL(ResourceLocation rl) {
        if (!BuiltInRegistries.FLUID.containsKey(rl)) {
            return null;
        }
        return BuiltInRegistries.FLUID.get(rl);
    }
}
