package org.leodreamer.sftcore.integration.ae2.item;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.api.item.component.IInteractionItem;
import com.gregtechceu.gtceu.common.item.behavior.TooltipBehavior;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

import appeng.api.parts.IPartHost;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.core.localization.PlayerMessages;
import appeng.util.InteractionUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static appeng.core.definitions.AEItems.SPEED_CARD;
import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class SuperUpgradeCardBehavior extends TooltipBehavior implements IInteractionItem {

    @Accent(SAND)
    @RegisterLanguage("Sneak-right-click a compatible ME device: Fill available slots with acceleration cards")
    private static final String INSTALL = "item.sftcore.super_upgrade_card.tooltip";

    public SuperUpgradeCardBehavior() {
        super(SFTTooltipsBuilder.of().reusableUpgrade().component(INSTALL).array());
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        var player = context.getPlayer();
        if (player == null || !InteractionUtil.isInAlternateUseMode(player)) {
            return InteractionResult.PASS;
        }
        var blockEntity = context.getLevel().getBlockEntity(context.getClickedPos());
        var target = blockEntity instanceof IPartHost host ?
            host.selectPartWorld(context.getClickLocation()).part : blockEntity;
        if (!(target instanceof IUpgradeableObject upgradeable)) {
            return InteractionResult.PASS;
        }
        var upgrades = upgradeable.getUpgrades();
        if (upgrades.size() == 0) {
            return InteractionResult.PASS;
        }
        for (int slot = 0; slot < upgrades.size(); slot++) {
            if (upgrades.getStackInSlot(slot).isEmpty()) {
                return install(player, upgrades);
            }
        }
        player.displayClientMessage(PlayerMessages.MaxUpgradesInstalled.text(), true);
        return InteractionResult.FAIL;
    }

    private static InteractionResult install(Player player, IUpgradeInventory upgrades) {
        int limit = upgrades.getMaxInstalled(SPEED_CARD);
        if (limit <= 0) {
            player.displayClientMessage(PlayerMessages.UnsupportedUpgrade.text(), true);
            return InteractionResult.FAIL;
        }
        int remaining = limit - upgrades.getInstalledUpgrades(SPEED_CARD);
        if (remaining <= 0) {
            player.displayClientMessage(PlayerMessages.MaxUpgradesOfTypeInstalled.text(), true);
            return InteractionResult.FAIL;
        }
        if (player.level().isClientSide) {
            return InteractionResult.PASS;
        }
        upgrades.addItems(SPEED_CARD.stack(remaining));
        return InteractionResult.CONSUME;
    }
}
