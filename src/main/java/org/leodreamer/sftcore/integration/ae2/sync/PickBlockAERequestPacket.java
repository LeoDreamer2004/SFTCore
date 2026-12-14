package org.leodreamer.sftcore.integration.ae2.sync;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.integration.ae2.utils.PickBlockAEHelper;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.network.handling.IPayloadContext;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record PickBlockAERequestPacket(ItemStack picked) implements CustomPacketPayload {

    public static final Type<PickBlockAERequestPacket> TYPE = new Type<>(SFTCore.id("pick_block_ae_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PickBlockAERequestPacket> STREAM_CODEC = StreamCodec
        .ofMember(PickBlockAERequestPacket::encode, PickBlockAERequestPacket::new);

    public PickBlockAERequestPacket(RegistryFriendlyByteBuf stream) {
        this(ItemStack.OPTIONAL_STREAM_CODEC.decode(stream));
    }

    public PickBlockAERequestPacket {
        picked = picked.copy();
    }

    public void encode(RegistryFriendlyByteBuf stream) {
        ItemStack.OPTIONAL_STREAM_CODEC.encode(stream, picked);
    }

    @Override
    public Type<PickBlockAERequestPacket> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            PickBlockAEHelper.handle(player, picked);
        }
    }
}
