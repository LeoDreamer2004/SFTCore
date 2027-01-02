package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.Optional;
import java.util.UUID;

/** The client can answer a single outstanding question. It never supplies a team, destination or chunk. */
@DataGenScanned
@EventBusSubscriber(modid = SFTCore.MOD_ID)
record GateConfirmation(UUID id, int startTick, GateTravel trip) {

    @RegisterLanguage("Force-load the gate and uplink?")
    private static final String TITLE = "gui.sftcore.space.gate.chunks.title";
    @RegisterLanguage("Load and travel")
    private static final String CONFIRM = "gui.sftcore.space.gate.chunks.confirm";
    @RegisterLanguage("The trip has changed or expired. Please try again")
    static final String EXPIRED = "gui.sftcore.space.gate.chunks.expired";

    private static final int TIMEOUT = 60 * 20;
    private static final AttachmentType<Optional<GateConfirmation>> PENDING = AttachmentType
        .builder(() -> Optional.<GateConfirmation>empty()).build();

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SFTCore.id("gate_confirmation"), () -> PENDING);
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        event.getEntity().removeData(PENDING);
    }

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
            .playToClient(Question.TYPE, Question.CODEC, (packet, context) -> open(packet))
            .playToServer(Answer.TYPE, Answer.CODEC, (packet, context) -> {
                if (context.player() instanceof ServerPlayer player) {
                    answer(player, packet.id(), packet.accepted());
                }
            });
    }

    static void ask(ServerPlayer player, GateTravel trip) {
        var question = new GateConfirmation(UUID.randomUUID(), player.tickCount, trip);
        player.setData(PENDING, Optional.of(question));
        if (player.containerMenu != player.inventoryMenu) {
            player.closeContainer();
        }
        PacketDistributor.sendToPlayer(player, new Question(question.id, trip.chunks().message()));
    }

    private static void answer(ServerPlayer player, UUID id, boolean accepted) {
        var request = player.getData(PENDING).orElse(null);
        if (request == null || !request.id.equals(id)) {
            return;
        }
        player.removeData(PENDING);
        if (!accepted) {
            return;
        }
        if (player.tickCount - request.startTick > TIMEOUT) {
            player.displayClientMessage(Component.translatable(EXPIRED), true);
            return;
        }
        request.trip.resume(player);
    }

    @OnlyIn(Dist.CLIENT)
    private static void open(Question question) {
        var client = Minecraft.getInstance();
        client.setScreen(new ConfirmScreen(accepted -> {
            client.setScreen(null);
            PacketDistributor.sendToServer(new Answer(question.id, accepted));
        }, Component.translatable(TITLE), question.message, Component.translatable(CONFIRM), CommonComponents.GUI_CANCEL
        ));
    }

    private record Question(UUID id, Component message) implements CustomPacketPayload {

        private static final Type<Question> TYPE = new Type<>(SFTCore.id("gate_chunk_question"));
        private static final StreamCodec<RegistryFriendlyByteBuf, Question> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, Question::id, ComponentSerialization.STREAM_CODEC, Question::message, Question::new
        );

        @Override
        public Type<Question> type() {
            return TYPE;
        }
    }

    private record Answer(UUID id, boolean accepted) implements CustomPacketPayload {

        private static final Type<Answer> TYPE = new Type<>(SFTCore.id("gate_chunk_answer"));
        private static final StreamCodec<FriendlyByteBuf, Answer> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, Answer::id, ByteBufCodecs.BOOL, Answer::accepted, Answer::new
        );

        @Override
        public Type<Answer> type() {
            return TYPE;
        }
    }
}
