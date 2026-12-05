package org.leodreamer.sftcore.integration.ae2.sync;

import org.leodreamer.sftcore.integration.ae2.sync.SFTPacketHandler.Packet;
import org.leodreamer.sftcore.integration.ae2.utils.PickBlockAEHelper;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

public record PickBlockAERequestPacket(ItemStack picked) implements Packet {

    public PickBlockAERequestPacket(FriendlyByteBuf stream) {
        this(stream.readItem());
    }

    public PickBlockAERequestPacket {
        picked = picked.copy();
    }

    @Override
    public void encode(FriendlyByteBuf stream) {
        stream.writeItem(picked);
    }

    @Override
    public void handle(NetworkEvent.Context context) {
        var player = context.getSender();
        if (player != null) {
            PickBlockAEHelper.handle(player, picked);
        }
    }
}
