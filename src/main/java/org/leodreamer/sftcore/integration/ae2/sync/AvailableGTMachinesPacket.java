package org.leodreamer.sftcore.integration.ae2.sync;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.integration.ae2.logic.AvailableGTRow;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record AvailableGTMachinesPacket(int containerId, List<AvailableGTRow> rows) implements CustomPacketPayload {

    public static final Type<AvailableGTMachinesPacket> TYPE = new Type<>(SFTCore.id("available_gt_machines"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AvailableGTMachinesPacket> STREAM_CODEC = StreamCodec
        .ofMember(AvailableGTMachinesPacket::encode, AvailableGTMachinesPacket::new);

    public AvailableGTMachinesPacket(RegistryFriendlyByteBuf stream) {
        this(stream.readVarInt(), readRows(stream));
    }

    public AvailableGTMachinesPacket {
        rows = List.copyOf(rows);
    }

    public static AvailableGTMachinesPacket empty(int containerId) {
        return new AvailableGTMachinesPacket(containerId, List.of());
    }

    public void encode(RegistryFriendlyByteBuf stream) {
        stream.writeVarInt(containerId);
        stream.writeVarInt(rows.size());
        for (var row : rows) {
            row.write(stream);
        }
    }

    @Override
    public Type<AvailableGTMachinesPacket> type() {
        return TYPE;
    }

    private static List<AvailableGTRow> readRows(RegistryFriendlyByteBuf stream) {
        int size = stream.readVarInt();
        if (size < 0 || size > 65_536) {
            throw new IllegalArgumentException("Invalid GT machine row count: " + size);
        }
        var rows = new ArrayList<AvailableGTRow>(size);
        for (int i = 0; i < size; i++) {
            rows.add(AvailableGTRow.read(stream));
        }
        return rows;
    }
}
