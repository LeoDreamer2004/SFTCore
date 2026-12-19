package org.leodreamer.sftcore.integration.ae2.item;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.lang.SFTItemTooltips;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;

import appeng.api.parts.IPartHost;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.core.localization.PlayerMessages;
import appeng.items.AEBaseItem;
import appeng.util.InteractionUtil;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class SuperUpgradeCardItem extends AEBaseItem {

    private final Item card;

    public SuperUpgradeCardItem(Item cardType, Properties properties) {
        super(properties.rarity(Rarity.RARE).stacksTo(1));
        this.card = cardType;
    }

    @Accent(SAND)
    @RegisterLanguage("Sneak-right-click a compatible ME device: Fill available slots with acceleration cards")
    private static final String INSTALL = "sftcore.item.super_upgrade_card.tooltip";

    private static final SFTTooltipsBuilder TOOLTIPS = SFTTooltipsBuilder.of()
        .description(SFTItemTooltips.REUSABLE_UPGRADE)
        .component(INSTALL);

    @Override
    public void appendHoverText(
        ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag advancedTooltips
    ) {
        super.appendHoverText(stack, context, lines, advancedTooltips);
        TOOLTIPS.addTo(lines);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        var player = context.getPlayer();
        var hand = context.getHand();
        if (player != null && InteractionUtil.isInAlternateUseMode(player)) {
            final var te = context.getLevel().getBlockEntity(context.getClickedPos());
            IUpgradeInventory upgrades = null;

            if (te instanceof IPartHost part) {
                final var sp = part.selectPartWorld(context.getClickLocation());
                if (sp.part instanceof IUpgradeableObject upgradeable) {
                    upgrades = upgradeable.getUpgrades();
                }
            } else if (te instanceof IUpgradeableObject upgradeable) {
                upgrades = upgradeable.getUpgrades();
            }

            if (upgrades != null && upgrades.size() > 0) {
                var heldStack = player.getItemInHand(hand);

                boolean isFull = true;
                for (int i = 0; i < upgrades.size(); i++) {
                    if (upgrades.getStackInSlot(i).isEmpty()) {
                        isFull = false;
                        break;
                    }
                }
                if (isFull) {
                    player.displayClientMessage(PlayerMessages.MaxUpgradesInstalled.text(), true);
                    return InteractionResult.FAIL;
                }

                var upgrade = ((SuperUpgradeCardItem) heldStack.getItem()).card;

                var maxInstalled = upgrades.getMaxInstalled(upgrade);
                var installed = upgrades.getInstalledUpgrades(upgrade);
                if (maxInstalled <= 0) {
                    player.displayClientMessage(PlayerMessages.UnsupportedUpgrade.text(), true);
                    return InteractionResult.FAIL;
                } else if (installed >= maxInstalled) {
                    player.displayClientMessage(PlayerMessages.MaxUpgradesOfTypeInstalled.text(), true);
                    return InteractionResult.FAIL;
                }
                if (player.getCommandSenderWorld().isClientSide()) {
                    return InteractionResult.PASS;
                }
                upgrades.addItems(new ItemStack(card, Integer.MAX_VALUE));
                return InteractionResult.sidedSuccess(player.getCommandSenderWorld().isClientSide());
            }
        }

        return super.onItemUseFirst(stack, context);
    }
}
