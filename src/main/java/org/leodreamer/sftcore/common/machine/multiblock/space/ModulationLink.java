package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.SFTDataComponents;
import org.leodreamer.sftcore.util.TeamUtils;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.trait.feature.IInteractionTrait;
import com.gregtechceu.gtceu.api.machine.trait.multiblock.MultiblockMachineTrait;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.machine.owner.MachineOwner;
import com.gregtechceu.gtceu.common.mui.GTByteBufAdapters;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.GenericSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** The two controllers keep reciprocal addresses. Unloading a chunk suspends the link without erasing it. */
@DataGenScanned
@EventBusSubscriber(modid = SFTCore.MOD_ID)
final class ModulationLink extends MultiblockMachineTrait implements IInteractionTrait {

    @RegisterLanguage("Recorded %s. Right-click the other controller")
    private static final String RECORDED = "gui.sftcore.space.link.recorded";
    @RegisterLanguage("Select a loaded modulator and uplink in the same dimension")
    private static final String INVALID = "gui.sftcore.space.link.invalid";
    @RegisterLanguage("Both controllers must belong to your team")
    private static final String DENIED = "gui.sftcore.space.link.denied";
    @RegisterLanguage("Modulator and uplink paired")
    private static final String PAIRED = "gui.sftcore.space.link.paired";
    @RegisterLanguage("Pairing removed")
    private static final String UNPAIRED = "gui.sftcore.space.link.unpaired";
    @RegisterLanguage("Not paired. Use a data stick")
    private static final String UNBOUND = "gui.sftcore.space.link.unbound";
    @RegisterLanguage("Uplink: %s")
    private static final String UPLINK = "gui.sftcore.space.link.uplink";
    @RegisterLanguage("Modulator: %s")
    private static final String MODULATOR = "gui.sftcore.space.link.modulator";
    @RegisterLanguage("Offline: %s")
    private static final String OFFLINE = "gui.sftcore.space.link.offline";

    @SaveField
    private @Nullable BlockPos partnerPos;

    static ModulationLink attach(MultiblockControllerMachine controller) {
        var link = new ModulationLink();
        controller.attachPersistentTrait("modulation", link);
        return link;
    }

    private @Nullable ModulationLink find(BlockPos pos) {
        var level = getLevel();
        if (
            !level.isLoaded(pos) || !(level.getBlockEntity(pos) instanceof MultiblockControllerMachine other) ||
                other.isRemoved() || other.getClass() == getMachine().getClass()
        ) {
            return null;
        }
        return other.getTrait(ModulationLink.class);
    }

    private @Nullable ModulationLink reciprocal() {
        var other = partnerPos == null ? null : find(partnerPos);
        return other != null && getBlockPos().equals(other.partnerPos) ? other : null;
    }

    @Nullable
    MultiblockControllerMachine partner() {
        var other = reciprocal();
        return other != null && sameTeam(other.getMachine().getOwnerUUID()) ? other.getMachine() : null;
    }

    private boolean sameTeam(@Nullable UUID peer) {
        var owner = getMachine().getOwnerUUID();
        return owner != null && peer != null &&
            (owner.equals(peer) || TeamUtils.getTeamUUID(owner).equals(TeamUtils.getTeamUUID(peer)));
    }

    private boolean canConfigure(Player player) {
        return sameTeam(player.getUUID()) && MachineOwner.canOpenOwnerMachine(player, getMachine());
    }

    private static boolean isStick(ItemStack stack) {
        return stack.is(GTItems.TOOL_DATA_STICK.asItem()) && !stack.has(GTDataComponents.RESEARCH_ITEM);
    }

    // GTM's data stick has no use behavior in this build. Handle only these two controllers.
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onStickUse(PlayerInteractEvent.RightClickBlock event) {
        var player = event.getEntity();
        var stick = event.getItemStack();
        if (
            !isStick(stick) || player.isSpectator() || event.getUseItem() == TriState.FALSE ||
                event.getUseBlock() == TriState.FALSE ||
                !(event.getLevel().getBlockEntity(event.getPos()) instanceof MultiblockControllerMachine controller)
        ) {
            return;
        }
        var link = controller.getTrait(ModulationLink.class);
        if (link == null || !player.isShiftKeyDown() && !stick.has(SFTDataComponents.UPLINK_PAIR)) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide()));
        if (player instanceof ServerPlayer serverPlayer) {
            player.displayClientMessage(link.use(serverPlayer, stick), true);
        }
    }

    private Component use(ServerPlayer player, ItemStack stick) {
        if (!canConfigure(player)) {
            return Component.translatable(DENIED);
        }
        if (player.isShiftKeyDown()) {
            stick.set(SFTDataComponents.UPLINK_PAIR, GlobalPos.of(getLevel().dimension(), getBlockPos()));
            return Component
                .translatable(RECORDED, Component.translatable(getMachine().getDefinition().getDescriptionId()));
        }
        var target = stick.get(SFTDataComponents.UPLINK_PAIR);
        var other = target != null && target.dimension() == getLevel().dimension() ? find(target.pos()) : null;
        if (other == null) {
            return Component.translatable(INVALID);
        }
        if (!other.canConfigure(player)) {
            return Component.translatable(DENIED);
        }
        if (reciprocal() != other) {
            unlink();
            other.unlink();
            partnerPos = other.getBlockPos();
            other.partnerPos = getBlockPos();
            getMachine().setChanged();
            other.getMachine().setChanged();
            SpaceRoutes.invalidatePower(player.serverLevel());
        }
        stick.remove(SFTDataComponents.UPLINK_PAIR);
        return Component.translatable(PAIRED);
    }

    @Override
    public boolean onLeftClick(Player player, InteractionHand hand, @Nullable Direction face) {
        if (isRemote() || !isStick(player.getItemInHand(hand))) {
            return false;
        }
        if (!canConfigure(player)) {
            player.displayClientMessage(Component.translatable(DENIED), true);
        } else if (partnerPos != null) {
            unlink();
            player.displayClientMessage(Component.translatable(UNPAIRED), true);
        }
        return true;
    }

    void stop() {
        if (getLevel() instanceof ServerLevel level) {
            if (getMachine() instanceof MagnetoOpticModulatorMachine modulator) {
                modulator.release();
            } else if (partner() instanceof MagnetoOpticModulatorMachine modulator) {
                modulator.release();
            }
            SpaceRoutes.invalidatePower(level);
        }
    }

    private void unlink() {
        if (partnerPos == null) {
            return;
        }
        stop();
        var other = reciprocal();
        if (other != null) {
            other.partnerPos = null;
            other.getMachine().setChanged();
        }
        partnerPos = null;
        getMachine().setChanged();
    }

    @Override
    public void onMachineDestroyed() {
        if (!isRemote()) {
            unlink();
        }
    }

    IWidget display(PanelSyncManager syncManager) {
        var status = GenericSyncValue.<FriendlyByteBuf, Component>builder(Component.class)
            .adapter(GTByteBufAdapters.COMPONENT).getter(this::status).copyImmutable().build();
        syncManager.syncValue("modulationLink", status);
        return Text.dynamic(status::getValue).asWidget().widthRel(1);
    }

    private Component status() {
        if (partnerPos != null && !getLevel().isLoaded(partnerPos)) {
            return Component.translatable(OFFLINE, partnerPos.toShortString()).withStyle(ChatFormatting.YELLOW);
        }
        var other = partner();
        if (other == null) {
            return Component.translatable(UNBOUND).withStyle(ChatFormatting.YELLOW);
        }
        String name = other instanceof CoherentUplinkMachine ? UPLINK : MODULATOR;
        return Component.translatable(name, other.getBlockPos().toShortString()).withStyle(ChatFormatting.AQUA);
    }
}
