package org.leodreamer.sftcore.integration.ae2.sync;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;

import java.util.List;

public record VirtualCatalystsPack(List<JsonElement> items) {

    public VirtualCatalystsPack {
        items = List.copyOf(items);
    }

    public static VirtualCatalystsPack pack(List<ItemStack> stacks, HolderLookup.Provider registries) {
        var ops = registries.createSerializationContext(JsonOps.INSTANCE);
        return new VirtualCatalystsPack(
            stacks.stream().filter(stack -> !stack.isEmpty())
                .map(stack -> ItemStack.CODEC.encodeStart(ops, stack.copyWithCount(1)).getOrThrow()).toList()
        );
    }

    public List<ItemStack> unpack(HolderLookup.Provider registries) {
        var ops = registries.createSerializationContext(JsonOps.INSTANCE);
        return items.stream().map(item -> ItemStack.CODEC.parse(ops, item).getOrThrow())
            .filter(stack -> !stack.isEmpty()).map(stack -> stack.copyWithCount(1)).toList();
    }
}
