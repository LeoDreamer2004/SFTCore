package org.leodreamer.sftcore.common.event;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;

import com.mojang.serialization.Codec;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class ArmorVisibility {

    private static final AttachmentType<Byte> HIDDEN = AttachmentType.builder(() -> (byte) 0)
        .serialize(Codec.BYTE)
        .copyOnDeath()
        .sync(ByteBufCodecs.BYTE)
        .build();

    private ArmorVisibility() {}

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SFTCore.id("hidden_armor"), () -> HIDDEN);
    }

    public static boolean isHidden(Player player, EquipmentSlot slot) {
        var mask = player.getExistingDataOrNull(HIDDEN);
        return mask != null && (mask & (1 << slot.getIndex())) != 0;
    }

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(
            Toggle.TYPE, ByteBufCodecs.BYTE.map(Toggle::new, Toggle::index),
            (packet, context) -> {
                int index = packet.index();
                if (index >= 0 && index < InventoryMenu.ARMOR_SLOT_COUNT) {
                    var player = context.player();
                    player.setData(HIDDEN, (byte) (player.getData(HIDDEN) ^ (1 << index)));
                }
            }
        );
    }

    public record Toggle(byte index) implements CustomPacketPayload {

        private static final Type<Toggle> TYPE = new Type<>(SFTCore.id("toggle_armor"));

        @Override
        public Type<Toggle> type() {
            return TYPE;
        }
    }
}
