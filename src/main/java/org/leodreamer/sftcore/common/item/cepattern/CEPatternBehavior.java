package org.leodreamer.sftcore.common.item.cepattern;

import com.gregtechceu.gtceu.api.item.component.IAddInformation;
import com.gregtechceu.gtceu.api.mui.IItemUIHolder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CEPatternBehavior implements IItemUIHolder, IAddInformation {

    @Override
    public ModularPanel<?> buildUI(PlayerInventoryGuiData<?> data, PanelSyncManager syncManager, UISettings settings) {
        var player = data.getPlayer();
        var openedStack = data.getUsedItemStack();
        var hand = player.getOffhandItem() == openedStack ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        var provider = new CEPatternUIProvider(
            player.level(),
            openedStack,
            stack -> {
                if (player.getItemInHand(hand) == openedStack) {
                    player.setItemInHand(hand, stack);
                }
            }
        );
        return provider.buildUI(syncManager);
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        List<Component> tooltips,
        TooltipFlag isAdvanced
    ) {
        tooltips.addAll(CEPatternTooltips.getTooltip(stack, context.level()));
    }
}
