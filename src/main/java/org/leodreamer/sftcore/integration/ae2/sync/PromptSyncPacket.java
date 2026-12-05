package org.leodreamer.sftcore.integration.ae2.sync;

import org.leodreamer.sftcore.integration.ae2.sync.SFTPacketHandler.Packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record PromptSyncPacket(int containerId, String prompt) implements Packet {

    public PromptSyncPacket(FriendlyByteBuf stream) {
        this(stream.readVarInt(), stream.readUtf(Short.MAX_VALUE));
    }

    @Override
    public void encode(FriendlyByteBuf stream) {
        stream.writeVarInt(containerId);
        stream.writeUtf(prompt, Short.MAX_VALUE);
    }

    @Override
    public void handle(NetworkEvent.Context context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SFTClientPacketHandler.handle(this));
    }
}
