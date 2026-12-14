package org.leodreamer.sftcore.integration.ae2.logic;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

import appeng.api.stacks.AEItemKey;

import java.util.ArrayList;
import java.util.List;

public record AvailableGTRow(
    AEItemKey item, List<Component> tooltips, String subtitle, int circuit, boolean circuitMatch
) {

    public void write(RegistryFriendlyByteBuf stream) {
        item.writeToPacket(stream);
        stream.writeVarInt(tooltips.size());
        for (var tooltip : tooltips) {
            ComponentSerialization.STREAM_CODEC.encode(stream, tooltip);
        }
        stream.writeUtf(subtitle);
        stream.writeByte(circuit);
        stream.writeBoolean(circuitMatch);
    }

    public static AvailableGTRow read(RegistryFriendlyByteBuf stream) {
        var item = AEItemKey.fromPacket(stream);
        var tooltipCount = stream.readVarInt();
        var tooltips = new ArrayList<Component>(tooltipCount);
        for (int i = 0; i < tooltipCount; i++) {
            tooltips.add(ComponentSerialization.STREAM_CODEC.decode(stream));
        }
        return new AvailableGTRow(item, tooltips, stream.readUtf(), stream.readByte(), stream.readBoolean());
    }
}
