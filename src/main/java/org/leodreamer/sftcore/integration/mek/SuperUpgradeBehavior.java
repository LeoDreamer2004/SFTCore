package org.leodreamer.sftcore.integration.mek;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.api.item.component.IInteractionItem;
import com.gregtechceu.gtceu.common.item.behavior.TooltipBehavior;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

import mekanism.api.Upgrade;
import mekanism.common.tile.interfaces.IUpgradeTile;
import mekanism.common.util.WorldUtils;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class SuperUpgradeBehavior extends TooltipBehavior implements IInteractionItem {

    @Accent(SAND)
    @RegisterLanguage("Sneak-right-click a compatible machine: Install this upgrade up to its limit")
    private static final String INSTALL = "item.sftcore.super_upgrade.tooltip";

    @Accent(SKY)
    @RegisterLanguage("Upgrade limit: %s")
    private static final String LIMIT = "item.sftcore.super_upgrade.tooltip.limit";

    private final Upgrade upgrade;

    public SuperUpgradeBehavior(Upgrade upgrade) {
        super(SFTTooltipsBuilder.of().reusableUpgrade().component(INSTALL).component(LIMIT, upgrade.getMax()).array());
        this.upgrade = upgrade;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }

        var world = context.getLevel();
        var tile = WorldUtils.getTileEntity(world, context.getClickedPos());
        if (!(tile instanceof IUpgradeTile upgradeTile) || !upgradeTile.supportsUpgrades()) {
            return InteractionResult.PASS;
        }
        var component = upgradeTile.getComponent();
        if (!component.supports(upgrade)) {
            return InteractionResult.PASS;
        }
        if (!world.isClientSide) {
            component.addUpgrades(upgrade, upgrade.getMax());
        }
        return InteractionResult.sidedSuccess(world.isClientSide);
    }
}
