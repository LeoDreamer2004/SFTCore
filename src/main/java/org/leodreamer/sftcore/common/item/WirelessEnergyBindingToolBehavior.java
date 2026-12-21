package org.leodreamer.sftcore.common.item;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.wireless.WirelessNetworks;
import org.leodreamer.sftcore.api.wireless.energy.WirelessEnergyContainer;

import com.gregtechceu.gtceu.api.item.component.IInteractionItem;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.common.item.behavior.TooltipBehavior;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class WirelessEnergyBindingToolBehavior extends TooltipBehavior implements IInteractionItem {

    @Accent(SAND)
    @RegisterLanguage("Right-click a battery buffer containing batteries or a formed power substation to link it")
    private static final String BIND = "item.sftcore.wireless_energy_binding_tool.tooltip.bind";

    @Accent(TEAL)
    @RegisterLanguage("With wireless limits enabled, the linked storage sets the limit per transfer")
    private static final String LIMIT = "item.sftcore.wireless_energy_binding_tool.tooltip.limit";

    public WirelessEnergyBindingToolBehavior() {
        super(Component.translatable(BIND), Component.translatable(LIMIT));
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        var player = context.getPlayer();
        var level = context.getLevel();
        if (
            !(level instanceof ServerLevel serverLevel) || player == null ||
                !WirelessEnergyContainer.isRateLimitEnabled()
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
