package org.leodreamer.sftcore.integration.ae2.sync;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record PromptSyncPacket(int containerId, String prompt) implements CustomPacketPayload {

    public static final Type<PromptSyncPacket> TYPE = new Type<>(SFTCore.id("prompt_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PromptSyncPacket> STREAM_CODEC = StreamCodec
        .ofMember(PromptSyncPacket::encode, PromptSyncPacket::new);

    public PromptSyncPacket(RegistryFriendlyByteBuf stream) {
        this(stream.readVarInt(), stream.readUtf(Short.MAX_VALUE));
    }

    public void encode(RegistryFriendlyByteBuf stream) {
        stream.writeVarInt(containerId);
        stream.writeUtf(prompt, Short.MAX_VALUE);
    }

    @Override
    public Type<PromptSyncPacket> type() {
        return TYPE;
    }
}
