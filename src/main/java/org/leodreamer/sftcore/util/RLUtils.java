package org.leodreamer.sftcore.util;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class RLUtils {

    public static final ResourceLocation EMPTY = SFTCore.id("empty");

    private RLUtils() {}

    /** Return null for an unknown ID even if the registry supplies a default value. */
    public static <T> @Nullable T getByRL(Registry<T> registry, ResourceLocation rl) {
        return registry.containsKey(rl) ? registry.get(rl) : null;
    }

    public static ResourceLocation getBlockRL(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block);
    }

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
        return getByRL(BuiltInRegistries.ITEM, rl);
    }

    public static @Nullable Fluid getFluidByName(String name) {
        return getFluidByRL(ResourceLocation.parse(name));
    }

    public static @Nullable Fluid getFluidById(String modId, String path) {
        return getFluidByRL(ResourceLocation.fromNamespaceAndPath(modId, path));
    }

    public static @Nullable Fluid getFluidByRL(ResourceLocation rl) {
        return getByRL(BuiltInRegistries.FLUID, rl);
    }
}
