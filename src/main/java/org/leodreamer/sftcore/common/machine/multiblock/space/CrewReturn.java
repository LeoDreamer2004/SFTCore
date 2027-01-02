package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.dimension.space.SpaceLanding;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;

/** A crew launch includes one return capsule, even before a ground gateway has been built. */
@EventBusSubscriber(modid = SFTCore.MOD_ID)
final class CrewReturn {

    private static final AttachmentType<GlobalPos> CAPSULE = AttachmentType
        .builder(() -> GlobalPos.of(Level.OVERWORLD, BlockPos.ZERO)).serialize(GlobalPos.CODEC).build();

    private CrewReturn() {}

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SFTCore.id("return_capsule"), () -> CAPSULE);
    }

    static void issue(ServerPlayer player, GlobalPos origin) {
        player.setData(CAPSULE, origin);
        player.sendSystemMessage(Component.translatable(CelestialGateMachine.RETURN_HINT));
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        // Also retire the capsule if the passenger found another way home.
        event.getEntity().removeData(CAPSULE);
    }

    /** Called only from the landing site's server-side return interaction. */
    static boolean tryReturn(ServerPlayer player) {
        var origin = player.getExistingDataOrNull(CAPSULE);
        if (origin == null) {
            return false;
        }
        var level = player.serverLevel().getServer().getLevel(origin.dimension());
        if (
            level == null ||
                !CelestialGateMachine.teleport(player, level, safePosition(level, origin.pos()), player.getYRot(), 0)
        ) {
            player.displayClientMessage(Component.translatable(CelestialGateMachine.NO_LANDING), true);
        }
        return true;
    }

    @Nullable
    private static Vec3 safePosition(ServerLevel level, BlockPos origin) {
        for (var pos : BlockPos.withinManhattan(origin, 4, 3, 4)) {
            var safe = SpaceLanding.safePosition(level, pos);
            if (safe != null) {
                return safe;
            }
        }
        return null;
    }
}
