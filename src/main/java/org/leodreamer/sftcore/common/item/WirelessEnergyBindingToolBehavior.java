package org.leodreamer.sftcore.common.item;

import org.leodreamer.sftcore.api.wireless.WirelessNetworks;
import org.leodreamer.sftcore.api.wireless.energy.WirelessEnergyContainer;
import org.leodreamer.sftcore.common.config.WirelessConfig;

import com.gregtechceu.gtceu.api.item.component.IInteractionItem;
import com.gregtechceu.gtceu.api.machine.MetaMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WirelessEnergyBindingToolBehavior implements IInteractionItem {

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        var player = context.getPlayer();
        var level = context.getLevel();
        if (
            !(level instanceof ServerLevel serverLevel) || player == null ||
                !WirelessConfig.INSTANCE.isWirelessRateEnable
        ) {
            return InteractionResult.PASS;
        }
        var pos = context.getClickedPos();
        var machine = MetaMachine.getMachine(level, pos);
        var rate = WirelessEnergyContainer.rateOf(machine);
        if (rate.signum() <= 0) {
            return InteractionResult.PASS;
        }
        WirelessNetworks.get(serverLevel.getServer()).energy(player.getUUID())
            .bind(GlobalPos.of(level.dimension(), pos), rate);
        player.sendSystemMessage(
            Component.translatable(
                WirelessTransferCoverBehavior.TOOLTIP_BIND_1,
                Component.translatable(level.getBlockState(pos).getBlock().getDescriptionId()), pos.toShortString()
            )
        );
        return InteractionResult.CONSUME;
    }
}
