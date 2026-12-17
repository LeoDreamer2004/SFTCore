package org.leodreamer.sftcore.client.gui;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

/** Shares lookups within one tooltip. Nested tooltips get their own cache and restore the outer one on exit. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class ItemTooltipCache {

    private static final ThreadLocal<ItemTooltipCache> CURRENT = new ThreadLocal<>();

    private final ItemStack stack;
    private final @Nullable Player player;
    private @Nullable ItemAttributeModifiers modifiers;
    private @Nullable List<String> slots;

    private ItemTooltipCache(ItemStack stack, @Nullable Player player) {
        this.stack = stack;
        this.player = player;
    }

    public static List<Component> duringTooltip(
        ItemStack stack, @Nullable Player player, Supplier<List<Component>> build
    ) {
        var previous = CURRENT.get();
        CURRENT.set(new ItemTooltipCache(stack, player));
        try {
            return build.get();
        } finally {
            if (previous == null) {
                CURRENT.remove();
            } else {
                CURRENT.set(previous);
            }
        }
    }

    public static ItemAttributeModifiers modifiers(ItemStack stack, Supplier<ItemAttributeModifiers> lookup) {
        var cache = CURRENT.get();
        if (cache == null || cache.stack != stack) {
            return lookup.get();
        }
        if (cache.modifiers == null) {
            cache.modifiers = lookup.get();
        }
        return cache.modifiers;
    }

    public static List<String> curioSlots(ItemStack stack, @Nullable Player player, Supplier<List<String>> lookup) {
        var cache = CURRENT.get();
        if (cache == null || cache.stack != stack || cache.player != player) {
            return lookup.get();
        }
        if (cache.slots == null) {
            cache.slots = lookup.get();
        }
        return cache.slots;
    }
}
