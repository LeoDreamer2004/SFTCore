package org.leodreamer.sftcore.common.item;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.cover.WirelessTransferCover;
import org.leodreamer.sftcore.common.cover.WirelessTransferTarget;
import org.leodreamer.sftcore.common.data.SFTDataComponents;

import com.gregtechceu.gtceu.api.item.component.IAddInformation;
import com.gregtechceu.gtceu.api.item.component.IInteractionItem;
import com.gregtechceu.gtceu.utils.GTTransferUtils;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import net.neoforged.neoforge.fluids.FluidUtil;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public record WirelessTransferCoverBehavior(int transferType)
    implements IInteractionItem, IAddInformation {

    @Accent(TEAL)
    @RegisterLanguage("Linked target: %1$s (%2$s)")
    private static final String TARGET = "item.sftcore.wireless_transfer.tooltip.1";

    @RegisterLanguage("Success bind to: %1$s (%2$s)")
    public static final String TOOLTIP_BIND_1 = "item.sftcore.wireless_transfer.tooltip.bind.1";

    @RegisterLanguage("Success unbind.")
    public static final String TOOLTIP_BIND_2 = "item.sftcore.wireless_transfer.tooltip.bind.2";

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        var player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        var level = context.getLevel();
        var pos = context.getClickedPos();
        boolean valid = transferType == WirelessTransferCover.TRANSFER_ITEM ?
            GTTransferUtils.getItemHandler(level, pos, context.getClickedFace()).map(handler -> handler.getSlots() > 0)
                .orElse(false) :
            FluidUtil.getFluidHandler(level, pos, context.getClickedFace()).map(handler -> handler.getTanks() > 0)
                .orElse(false);
        if (valid && !level.isClientSide()) {
            String blockName = level.getBlockState(pos).getBlock().getDescriptionId();
            stack.set(
                SFTDataComponents.WIRELESS_TRANSFER_TARGET,
                new WirelessTransferTarget(GlobalPos.of(level.dimension(), pos), context.getClickedFace(), blockName)
            );
            player.sendSystemMessage(
                Component.translatable(TOOLTIP_BIND_1, Component.translatable(blockName), pos.toShortString())
            );
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(ItemStack stack, Level level, Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown()) {
            return IInteractionItem.super.use(stack, level, player, hand);
        }
        if (!level.isClientSide()) {
            stack.remove(SFTDataComponents.WIRELESS_TRANSFER_TARGET);
            player.sendSystemMessage(Component.translatable(TOOLTIP_BIND_2));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        var target = stack.get(SFTDataComponents.WIRELESS_TRANSFER_TARGET);
        if (target != null) {
            lines.add(
                Component.translatable(
                    TARGET, Component.translatable(target.blockName()), target.pos().pos().toShortString()
                )
            );
        }
    }
}
