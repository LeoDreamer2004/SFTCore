package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.machine.trait.feature.IWirelessCWUContainerHolder;
import org.leodreamer.sftcore.api.wireless.cwu.WirelessCWUContainer;
import org.leodreamer.sftcore.common.machine.trait.WirelessNotifiableCWUContainer;
import org.leodreamer.sftcore.util.TeamUtils;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.utils.ExtendedUseOnContext;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WirelessCWUHatchPartMachine extends MultiblockPartMachine implements IWirelessCWUContainerHolder {

    @Getter
    @Nullable
    private WirelessCWUContainer wirelessCWUContainerCache;

    @Getter
    private final boolean transmitter;

    protected final WirelessNotifiableCWUContainer computationContainer;

    public WirelessCWUHatchPartMachine(BlockEntityCreationInfo holder, boolean transmitter) {
        super(holder);
        this.transmitter = transmitter;
        this.computationContainer = this.attachTrait(new WirelessNotifiableCWUContainer(IO.IN, transmitter));
    }

    @Override
    public boolean canShared(MultiblockControllerMachine controller, String substructureName) {
        return false;
    }

    @Override
    public void setOwnerUUID(@Nullable UUID uuid) {
        super.setOwnerUUID(uuid);
        updateBinding();
    }

    private void updateBinding() {
        setWirelessCWUContainerCache(null);
        var level = getLevel();
        if (level != null && !level.isClientSide()) {
            getWirelessCWUContainer();
        }
    }

    @Override
    public void setWirelessCWUContainerCache(@Nullable WirelessCWUContainer container) {
        if (wirelessCWUContainerCache == container) {
            return;
        }
        if (transmitter && wirelessCWUContainerCache != null) {
            wirelessCWUContainerCache.unregisterTransmitter(computationContainer);
        }
        wirelessCWUContainerCache = container;
        computationContainer.setWirelessCWUContainerCache(container);
        if (transmitter && container != null) {
            container.registerTransmitter(computationContainer, this);
        }
    }

    @Override
    public InteractionResult onUseWithItem(ExtendedUseOnContext context) {
        if (isRemote()) {
            return InteractionResult.PASS;
        }
        var item = context.getItemInHand();
        if (item.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (item.is(GTItems.TOOL_DATA_STICK.asItem())) {
            setOwnerUUID(context.getPlayer().getUUID());
            context.getPlayer().sendSystemMessage(
                Component.translatable(
                    WirelessEnergyHatchPartMachine.TOOLTIP_BIND, TeamUtils.getName(context.getPlayer())
                )
            );
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean onLeftClick(Player player, InteractionHand hand, @Nullable Direction face) {
        if (isRemote()) {
            return false;
        }
        if (player.getItemInHand(hand).is(GTItems.TOOL_DATA_STICK.asItem())) {
            setOwnerUUID(null);
            player.sendSystemMessage(Component.translatable(WirelessEnergyHatchPartMachine.TOOLTIP_UNBIND));
            return true;
        }
        return false;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        updateBinding();
    }

    @Override
    public void onUnload() {
        super.onUnload();
        setWirelessCWUContainerCache(null);
    }

    @Override
    public void onMachineDestroyed() {
        setWirelessCWUContainerCache(null);
        super.onMachineDestroyed();
    }

    @Override
    @Nullable
    public UUID getUUID() {
        return this.getOwnerUUID();
    }
}
