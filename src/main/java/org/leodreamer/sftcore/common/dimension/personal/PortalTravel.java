package org.leodreamer.sftcore.common.dimension.personal;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.block.VoidPortalBlock;
import org.leodreamer.sftcore.common.block.VoidPortalBlockEntity;
import org.leodreamer.sftcore.common.data.SFTBlocks;
import org.leodreamer.sftcore.common.data.SFTDimensions;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import brachy.modularui.factory.UIFactories;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class PortalTravel {

    @RegisterLanguage("The owner has not created this dimension yet")
    private static final String NOT_CREATED = "sftcore.void_portal.not_created";

    @RegisterLanguage("Place this portal yourself in the Overworld")
    private static final String WRONG_WORLD = "sftcore.void_portal.wrong_world";

    private PortalTravel() {}

    public static void use(ServerPlayer player, VoidPortalBlockEntity portal) {
        var level = player.serverLevel();
        var data = PersonalDimensions.get(level.getServer());
        var id = player.getUUID();
        var source = portal.getBlockPos();
        if (SFTDimensions.isPersonal(level)) {
            if (player.isShiftKeyDown() && level.dimension() == SFTDimensions.personal(id)) {
                UIFactories.blockEntity().open(player, source);
            } else {
                leave(player, data);
            }
            return;
        }
        var owner = portal.owner();
        if (level.dimension() != Level.OVERWORLD || owner == null) {
            player.displayClientMessage(Component.translatable(WRONG_WORLD), true);
            return;
        }
        var settings = data.settings(owner);
        if (id.equals(owner) && (settings == null || player.isShiftKeyDown())) {
            UIFactories.blockEntity().open(player, source);
        } else if (settings == null) {
            player.displayClientMessage(Component.translatable(NOT_CREATED), true);
        } else {
            enter(player, data, data.getOrLoadLevel(level.getServer(), owner), source);
        }
    }

    static boolean canEdit(ServerPlayer player, VoidPortalBlockEntity portal) {
        var level = player.serverLevel();
        var pos = portal.getBlockPos();
        if (
            !player.isAlive() || player.isSpectator() || !player.canInteractWithBlock(pos, 0) ||
                level != portal.getLevel() || !level.isLoaded(pos) || level.getBlockEntity(pos) != portal
        ) {
            return false;
        }
        var id = player.getUUID();
        return level.dimension() == Level.OVERWORLD ? id.equals(portal.owner()) :
            level.dimension() == SFTDimensions.personal(id);
    }

    static void apply(
        ServerPlayer player, VoidPortalBlockEntity portal, PersonalDimensionSettings settings, boolean creating
    ) {
        if (!canEdit(player, portal)) {
            return;
        }
        var id = player.getUUID();
        var data = PersonalDimensions.get(player.serverLevel().getServer());
        var current = data.settings(id);
        if (creating != (current == null) || current != null && settings.platform() != current.platform()) {
            return;
        }
        var target = data.configure(player, settings);
        if (creating) {
            placePortal(target, arrival(target).below(), false);
            enter(player, data, target, portal.getBlockPos());
        }
    }

    private static BlockPos arrival(ServerLevel level) {
        return level.getWorldBorder().clampToBounds(PersonalDimensions.ARRIVAL);
    }

    private static void enter(ServerPlayer player, PersonalDimensions data, ServerLevel target, BlockPos source) {
        var center = arrival(target);
        var landing = safeLanding(target, center);
        if (landing != null && target.isEmptyBlock(center.below())) {
            // A visitor can still land beside a mined portal. Restore only the missing exit, without drops.
            placePortal(target, center.below(), true);
            landing = safeLanding(target, center);
        }
        if (landing == null) {
            restoreLanding(target, center);
            landing = center.getBottomCenter();
        }
        if (teleport(player, target, landing)) {
            data.rememberEntrance(player.getUUID(), source);
        }
    }

    private static void restoreLanding(ServerLevel level, BlockPos feet) {
        int radius = 2;
        var center = feet.below();
        for (var pos : BlockPos.betweenClosed(center.offset(-radius, 0, -radius), center.offset(radius, 0, radius))) {
            if (!pos.equals(center)) {
                level.setBlockAndUpdate(pos, Blocks.SMOOTH_STONE.defaultBlockState());
            }
        }
        if (!level.getBlockState(center).is(SFTBlocks.VOID_PORTAL.get())) {
            placePortal(level, center, true);
        }
        for (var pos : BlockPos.betweenClosed(feet.offset(-radius, 0, -radius), feet.offset(radius, 2, radius))) {
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
    }

    private static void placePortal(ServerLevel level, BlockPos pos, boolean emergency) {
        level.setBlockAndUpdate(
            pos, SFTBlocks.VOID_PORTAL.getDefaultState().setValue(VoidPortalBlock.EMERGENCY, emergency)
        );
    }

    private static void leave(ServerPlayer player, PersonalDimensions data) {
        var target = player.serverLevel().getServer().overworld();
        var source = data.entrance(player.getUUID());
        var landing = source != null && target.getBlockEntity(source) instanceof VoidPortalBlockEntity ?
            safeLanding(target, source.above()) : null;
        if (landing == null) {
            landing = player.adjustSpawnLocation(target, target.getSharedSpawnPos()).getBottomCenter();
        }
        if (teleport(player, target, landing)) {
            data.forgetEntrance(player.getUUID());
        }
    }

    private static @Nullable Vec3 safeLanding(ServerLevel level, BlockPos center) {
        for (var pos : BlockPos.withinManhattan(center, 4, 2, 4)) {
            if (!level.getFluidState(pos).isEmpty() || !level.getFluidState(pos.above()).isEmpty()) {
                continue;
            }
            var landing = DismountHelper.findSafeDismountLocation(EntityType.PLAYER, level, pos, true);
            if (landing != null) {
                return landing;
            }
        }
        return null;
    }

    private static boolean teleport(ServerPlayer player, ServerLevel target, Vec3 landing) {
        player.teleportTo(target, landing.x, landing.y, landing.z, player.getYRot(), player.getXRot());
        if (player.level() != target) {
            return false;
        }
        player.resetFallDistance();
        player.setDeltaMovement(Vec3.ZERO);
        return true;
    }
}
