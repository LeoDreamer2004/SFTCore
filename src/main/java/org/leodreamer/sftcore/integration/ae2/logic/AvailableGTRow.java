package org.leodreamer.sftcore.integration.ae2.logic;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

import appeng.api.implementations.blockentities.PatternContainerGroup;
import appeng.api.stacks.AEItemKey;

import java.util.ArrayList;
import java.util.List;

public record AvailableGTRow(
    AEItemKey item, Component title, List<Component> tooltips, String prompt, int weight
) {

    public static AvailableGTRow of(PatternContainerGroup group) {
        return of(group.icon(), group.name(), group.tooltip());
    }

    public static AvailableGTRow of(AEItemKey item, Component title, List<Component> tooltips) {
        return new AvailableGTRow(item, title, tooltips, "", 0);
    }

    public AvailableGTRow withPrompt(String prompt) {
        return new AvailableGTRow(item, title, tooltips, prompt, weight);
    }

    public AvailableGTRow withWeight(int weight) {
        return new AvailableGTRow(item, title, tooltips, prompt, weight);
    }

    public void write(RegistryFriendlyByteBuf stream) {
        item.writeToPacket(stream);
        ComponentSerialization.STREAM_CODEC.encode(stream, title);
        stream.writeVarInt(tooltips.size());
        for (var tooltip : tooltips) {
            ComponentSerialization.STREAM_CODEC.encode(stream, tooltip);
        }
        stream.writeUtf(prompt);
        stream.writeVarInt(weight);
    }

    public static AvailableGTRow read(RegistryFriendlyByteBuf stream) {
        var item = AEItemKey.fromPacket(stream);
        var title = ComponentSerialization.STREAM_CODEC.decode(stream);
        var tooltipCount = stream.readVarInt();
        var tooltips = new ArrayList<Component>(tooltipCount);
        for (int i = 0; i < tooltipCount; i++) {
            tooltips.add(ComponentSerialization.STREAM_CODEC.decode(stream));
        }
        var prompt = stream.readUtf();
        int weight = stream.readVarInt();
        return new AvailableGTRow(item, title, tooltips, prompt, weight);
    }
}
