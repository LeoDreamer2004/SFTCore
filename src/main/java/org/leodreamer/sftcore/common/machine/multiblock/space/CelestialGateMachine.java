package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.modular.ModularCoreMachine;
import org.leodreamer.sftcore.api.machine.modular.ModularUnitMachine;
import org.leodreamer.sftcore.common.data.SFTDimensions;
import org.leodreamer.sftcore.common.dimension.space.SpaceDestination;
import org.leodreamer.sftcore.common.dimension.space.SpaceLanding;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.ButtonWidget;
import com.mojang.blaze3d.platform.InputConstants;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@DataGenScanned
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class CelestialGateMachine extends ModularUnitMachine implements SpaceRoutes.Endpoint {

    @RegisterLanguage("Travel to %s")
    private static final String TRAVEL = "gui.sftcore.space.gate.travel";
    @RegisterLanguage("Return to ground")
    private static final String RETURN = "gui.sftcore.space.gate.return";
    @RegisterLanguage("Sneak and right-click the ground empty-handed at the landing site to return")
    static final String RETURN_HINT = "gui.sftcore.space.gate.return_hint";
    @RegisterLanguage("No active team gate for this destination")
    private static final String NO_GATE = "gui.sftcore.space.gate.missing";
    @RegisterLanguage("A 6 T magneto-optic link is required")
    private static final String NO_FIELD = "gui.sftcore.space.gate.field";
    @RegisterLanguage("No safe landing site")
    static final String NO_LANDING = "gui.sftcore.space.gate.landing";

    private final SpaceDestination destination;

    public CelestialGateMachine(BlockEntityCreationInfo info, SpaceDestination destination) {
        super(info, SpaceNetwork.GROUND.link());
        this.destination = destination;
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = new ArrayList<>(super.getWidgetsForDisplay(syncManager));
        var name = Component.translatable(destination.dimension().location().toLanguageKey("dimension"));
        widgets.add(button(this, syncManager, TRAVEL, Component.translatable(TRAVEL, name), this::depart));
        return widgets;
    }

    static IWidget returnButton(ModularCoreMachine core, PanelSyncManager syncManager) {
        return button(core, syncManager, RETURN, Component.translatable(RETURN), player -> returnPlayer(player, core));
    }

    static ButtonWidget<?> button(
        MultiblockControllerMachine machine, PanelSyncManager syncManager, String key, Component label,
        Consumer<ServerPlayer> action
    ) {
        syncManager.registerServerSyncedAction(key, packet -> {
            if (syncManager.getPlayer() instanceof ServerPlayer player) {
                action.accept(player);
            }
        });
        return new ButtonWidget<>().widthRel(1).height(18).background(GuiTextures.MC_BUTTON)
            .overlay(Text.of(label)).setEnabledIf(widget -> machine.isFormed())
            .onMousePressed((context, button) -> {
                if (button != InputConstants.MOUSE_BUTTON_LEFT) {
                    return false;
                }
                syncManager.callSyncedAction(key);
                return true;
            });
    }

    boolean targets(ResourceKey<Level> dimension) {
        return destination.dimension() == dimension;
    }

    private boolean online() {
        // Local UI actions and remote route lookup both verify ownership of this gate and its core.
        return getModularNetwork().core() instanceof CoherentUplinkMachine uplink &&
            uplink.supports(MagnetoOpticModulatorMachine.TRAVEL);
    }

    private void depart(ServerPlayer player) {
        if (!SpaceRoutes.canUse(this, player)) {
            player.displayClientMessage(Component.translatable(NO_GATE), true);
            return;
        }
        if (!online()) {
            player.displayClientMessage(Component.translatable(NO_FIELD), true);
            return;
        }
        var target = player.serverLevel().getServer().getLevel(destination.dimension());
        if (
            target != null &&
                teleport(player, target, SpaceLanding.find(target), destination.yaw(), destination.pitch())
        ) {
            player.sendSystemMessage(Component.translatable(RETURN_HINT));
        } else {
            player.displayClientMessage(Component.translatable(NO_LANDING), true);
        }
    }

    private static void returnPlayer(ServerPlayer player, ModularCoreMachine core) {
        if (!SpaceRoutes.canUse(core, player) || !SFTDimensions.isVacuum(player.level())) {
            player.displayClientMessage(Component.translatable(NO_GATE), true);
            return;
        }
        returnThroughGate(player);
    }

    // A first expedition has no local core yet. Only the empty-handed gesture at the landing pad is reserved.
    @SubscribeEvent
    public static void onLandingPadUse(PlayerInteractEvent.RightClickBlock event) {
        var player = event.getEntity();
        var pos = event.getPos();
        var level = event.getLevel();
        if (
            event.getHand() != InteractionHand.MAIN_HAND || !player.isShiftKeyDown() ||
                !player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty() ||
                !player.isAlive() || player.isSpectator() || player.isPassenger() || player.isVehicle() ||
                event.getFace() != Direction.UP || !SFTDimensions.isVacuum(level) ||
                Math.abs(pos.getX() - SpaceLanding.ANCHOR.getX()) > 4 ||
                Math.abs(pos.getZ() - SpaceLanding.ANCHOR.getZ()) > 4 ||
                !player.canInteractWithBlock(pos, 0) || level.getBlockEntity(pos) != null ||
                Math.abs(pos.getY() - SpaceLanding.ANCHOR.getY()) > 3 &&
                    !level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos).equals(pos.above())
        ) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
        if (player instanceof ServerPlayer serverPlayer && !CrewReturn.tryReturn(serverPlayer)) {
            returnThroughGate(serverPlayer);
        }
    }

    private static void returnThroughGate(ServerPlayer player) {
        var gates = SpaceRoutes.all(player, CelestialGateMachine.class)
            .filter(gate -> gate.targets(player.level().dimension())).toList();
        String failure = NO_GATE;
        for (var gate : gates) {
            if (!gate.online()) {
                if (NO_GATE.equals(failure)) {
                    failure = NO_FIELD;
                }
                continue;
            }
            if (gate.arrive(player)) {
                return;
            }
            failure = NO_LANDING;
        }
        player.displayClientMessage(Component.translatable(failure), true);
    }

    private boolean arrive(ServerPlayer player) {
        if (!(getLevel() instanceof ServerLevel serverLevel)) {
            return false;
        }
        // Use only the mandated air cells, independent of gate variant, rotation and mirroring.
        var air = getDefaultPatternState().getCache().long2ObjectEntrySet().stream()
            .filter(entry -> entry.getValue().getBlockState().isAir())
            .map(entry -> BlockPos.of(entry.getLongKey())).toList();
        var aperture = BoundingBox.encapsulatingPositions(air).orElse(null);
        if (aperture == null) {
            return false;
        }
        var center = aperture.getCenter();
        var feet = new BlockPos(center.getX(), aperture.minY(), center.getZ());
        return serverLevel.isLoaded(feet) &&
            teleport(player, serverLevel, SpaceLanding.safePosition(serverLevel, feet), getFrontFacing().toYRot(), 0);
    }

    static boolean teleport(
        ServerPlayer player, ServerLevel target, @Nullable Vec3 landing, float yaw, float pitch
    ) {
        if (landing == null) {
            return false;
        }
        player.closeContainer();
        player.teleportTo(target, landing.x, landing.y, landing.z, yaw, pitch);
        if (player.level() != target) {
            return false;
        }
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
        return true;
    }
}
