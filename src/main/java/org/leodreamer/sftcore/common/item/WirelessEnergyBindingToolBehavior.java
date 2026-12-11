package org.leodreamer.sftcore.common.item;

import org.leodreamer.sftcore.api.wireless.energy.WirelessEnergyContainer;
import org.leodreamer.sftcore.common.config.WirelessConfig;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.item.component.IInteractionItem;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.common.machine.electric.BatteryBufferMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.PowerSubstationMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WirelessEnergyBindingToolBehavior implements IInteractionItem {

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        var player = context.getPlayer();
        var level = context.getLevel();
        if (level.isClientSide || player == null || !WirelessConfig.INSTANCE.isWirelessRateEnable) {
            return InteractionResult.PASS;
        }
        var pos = context.getClickedPos();
        var machine = MetaMachine.getMachine(level, pos);
        var rate = getRate(machine);
        if (rate.signum() <= 0) {
            return InteractionResult.PASS;
        }
        var container = WirelessEnergyContainer.getOrCreateContainer(player.getUUID());
        container.setRate(rate);
        container.setBindPos(GlobalPos.of(level.dimension(), pos));
        player.sendSystemMessage(
            Component.translatable(
                WirelessTransferCoverBehavior.TOOLTIP_BIND_1,
                Component.translatable(level.getBlockState(pos).getBlock().getDescriptionId()), pos.toShortString()
            )
        );
        return InteractionResult.CONSUME;
    }

    public static BigInteger getRate(@Nullable MetaMachine machine) {
        if (machine instanceof BatteryBufferMachine battery) {
            var inventory = battery.getBatteryInventory();
            var rate = BigInteger.ZERO;
            for (int slot = 0; slot < inventory.getSlots(); slot++) {
                var electric = GTCapabilityHelper.getElectricItem(inventory.getStackInSlot(slot));
                if (electric != null) {
                    rate = rate.add(BigInteger.valueOf(GTValues.VEX[electric.getTier()]));
                }
            }
            return rate;
        }
        if (machine instanceof PowerSubstationMachine station && station.isFormed()) {
            return station.getEnergyInfo().capacity().divide(BigInteger.valueOf(160));
        }
        return BigInteger.ZERO;
    }
}
