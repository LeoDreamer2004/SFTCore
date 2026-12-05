package org.leodreamer.sftcore.integration.ae2.sync;

import org.leodreamer.sftcore.integration.ae2.logic.AvailableGTRow;
import org.leodreamer.sftcore.integration.ae2.sync.SFTPacketHandler.Packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;

public record AvailableGTMachinesPacket(int containerId, List<AvailableGTRow> rows) implements Packet {

    public AvailableGTMachinesPacket(FriendlyByteBuf stream) {
        this(stream.readVarInt(), stream.readList(AvailableGTRow::read));
    }

    public AvailableGTMachinesPacket {
        rows = List.copyOf(rows);
    }

    public static AvailableGTMachinesPacket empty(int containerId) {
        return new AvailableGTMachinesPacket(containerId, List.of());
    }

    @Override
    public void encode(FriendlyByteBuf stream) {
        stream.writeVarInt(containerId);
        stream.writeCollection(rows, (buffer, row) -> row.write(buffer));
    }

    @Override
    public void handle(NetworkEvent.Context context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SFTClientPacketHandler.handle(this));
    }
}
