package org.leodreamer.sftcore.integration.ae2.progress;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import appeng.menu.guisync.PacketWritable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record ProcessingStatus(Map<Long, List<Cycle>> entries) implements PacketWritable {

    public static final ProcessingStatus EMPTY = new ProcessingStatus(Map.of());
    private static final StreamCodec<RegistryFriendlyByteBuf, Map<Long, List<Cycle>>> CODEC = ByteBufCodecs
        .map(HashMap::new, ByteBufCodecs.VAR_LONG, Cycle.CODEC.apply(ByteBufCodecs.list()));

    public interface View {

        ProcessingStatus sftcore$processingStatus();
    }

    public ProcessingStatus(RegistryFriendlyByteBuf data) {
        this(CODEC.decode(data));
    }

    @Override
    public void writeToPacket(RegistryFriendlyByteBuf data) {
        CODEC.encode(data, entries);
    }

    public record Cycle(String machine, int progress, int duration, int parallel, Optional<Component> reason) {

        private static final StreamCodec<RegistryFriendlyByteBuf, Cycle> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, Cycle::machine,
            ByteBufCodecs.VAR_INT, Cycle::progress,
            ByteBufCodecs.VAR_INT, Cycle::duration,
            ByteBufCodecs.VAR_INT, Cycle::parallel,
            ByteBufCodecs.optional(ComponentSerialization.STREAM_CODEC), Cycle::reason,
            Cycle::new
        );
    }
}
