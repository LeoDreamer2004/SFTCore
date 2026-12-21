package org.leodreamer.sftcore.common.item;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.command.DumpCommand;

import com.gregtechceu.gtceu.api.item.component.IInteractionItem;
import com.gregtechceu.gtceu.common.item.behavior.TooltipBehavior;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class SelectStickBehavior extends TooltipBehavior implements IInteractionItem {

    @Accent(SKY)
    @RegisterLanguage("Right-click a block: Set the first corner of the selection")
    private static final String FIRST_CORNER = "item.sftcore.select_stick.tooltip.first";

    @Accent(MINT)
    @RegisterLanguage("Sneak-right-click a block: Set the opposite corner")
    private static final String SECOND_CORNER = "item.sftcore.select_stick.tooltip.second";

    @RegisterLanguage("Select the first point at %s")
    private static final String SELECT_FIRST = "item.sftcore.dump.select_stick.first";

    @RegisterLanguage("Select the second point at %s")
    private static final String SELECT_SECOND = "item.sftcore.dump.select_stick.second";

    public SelectStickBehavior() {
        super(Component.translatable(FIRST_CORNER), Component.translatable(SECOND_CORNER));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        var pos = context.getClickedPos();
        String posStr = pos.getX() + " " + pos.getY() + " " + pos.getZ();
        if (!player.isSecondaryUseActive()) {
            DumpCommand.SelectedData.setSelectedPos1(player, pos);
            if (context.getLevel().isClientSide) {
                player.sendSystemMessage(Component.translatable(SELECT_FIRST, posStr));
            }
        } else {
            DumpCommand.SelectedData.setSelectedPos2(player, pos);
            if (context.getLevel().isClientSide) {
                player.sendSystemMessage(Component.translatable(SELECT_SECOND, posStr));
            }
        }
        return InteractionResult.PASS;
    }
}
