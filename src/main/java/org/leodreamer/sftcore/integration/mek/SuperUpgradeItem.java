package org.leodreamer.sftcore.integration.mek;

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

import mekanism.api.Upgrade;
import mekanism.common.tile.interfaces.IUpgradeTile;
import mekanism.common.util.WorldUtils;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class SuperUpgradeItem extends Item {

    @Accent(SAND)
    @RegisterLanguage("Sneak-right-click a compatible machine: Install this upgrade up to its limit")
    private static final String INSTALL = "sftcore.item.super_upgrade.tooltip";

    @Accent(SKY)
    @RegisterLanguage("Upgrade limit: %s")
    private static final String LIMIT = "sftcore.item.super_upgrade.tooltip.limit";

    private final Upgrade upgrade;
    private final SFTTooltipsBuilder tooltips;

    public SuperUpgradeItem(Properties properties, Upgrade upgrade) {
        super(properties.rarity(Rarity.RARE).stacksTo(1));
        this.upgrade = upgrade;
        this.tooltips = SFTTooltipsBuilder.of()
            .description(SFTItemTooltips.REUSABLE_UPGRADE)
            .component(INSTALL)
            .component(LIMIT, upgrade.getMax());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }

        var world = context.getLevel();
        var tile = WorldUtils.getTileEntity(world, context.getClickedPos());
        if (tile instanceof IUpgradeTile upgradeTile && upgradeTile.supportsUpgrades()) {
            var component = upgradeTile.getComponent();
            if (component.supports(this.upgrade)) {
                if (!world.isClientSide) {
                    component.addUpgrades(this.upgrade, Integer.MAX_VALUE);
                }

                return InteractionResult.sidedSuccess(world.isClientSide);
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        List<Component> components,
        TooltipFlag isAdvanced
    ) {
        super.appendHoverText(stack, context, components, isAdvanced);
        tooltips.addTo(components);
    }
}
