package org.leodreamer.sftcore.api.wireless;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.util.TeamUtils;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.machine.owner.MachineOwner;
import com.gregtechceu.gtceu.utils.ExtendedUseOnContext;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public interface IBindable {

    @RegisterLanguage("Bind to: %s")
    String TOOLTIP_BIND = "machine.sftcore.wireless_energy_hatch.tooltip.bind";

    @RegisterLanguage("Unbind!")
    String TOOLTIP_UNBIND = "machine.sftcore.wireless_energy_hatch.tooltip.unbind";

    @Nullable
    UUID getOwnerUUID();

    static InteractionResult bind(MetaMachine machine, ExtendedUseOnContext context) {
        var player = context.getPlayer();
        if (machine.isRemote() || player == null || !context.getItemInHand().is(GTItems.TOOL_DATA_STICK.asItem())) {
            return InteractionResult.PASS;
        }
        if (!MachineOwner.canOpenOwnerMachine(player, machine)) {
            return InteractionResult.FAIL;
        }
        machine.setOwnerUUID(player.getUUID());
        machine.setChanged();
        player.sendSystemMessage(Component.translatable(TOOLTIP_BIND, TeamUtils.getName(player)));
        return InteractionResult.SUCCESS;
    }

    static boolean unbind(MetaMachine machine, Player player, InteractionHand hand) {
        if (machine.isRemote() || !player.getItemInHand(hand).is(GTItems.TOOL_DATA_STICK.asItem())) {
            return false;
        }
        if (!MachineOwner.canOpenOwnerMachine(player, machine)) {
            return true;
        }
        machine.setOwnerUUID(null);
        machine.setChanged();
        player.sendSystemMessage(Component.translatable(TOOLTIP_UNBIND));
        return true;
    }
}
