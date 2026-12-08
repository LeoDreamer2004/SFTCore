package org.leodreamer.sftcore.mixin.extendae;

import org.leodreamer.sftcore.api.feature.IWirelessAEMachine;
import org.leodreamer.sftcore.common.data.lang.MixinTooltips;
import org.leodreamer.sftcore.common.machine.GTWirelessControllerMachine;

import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

import com.glodblock.github.extendedae.common.EAESingletons;
import com.glodblock.github.extendedae.common.items.ItemWirelessConnectTool;
import com.glodblock.github.extendedae.common.tileentities.TileWirelessConnector;
import it.unimi.dsi.fastutil.Pair;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemWirelessConnectTool.class)
public class ItemWirelessConnectorToolMixin extends Item {

    public ItemWirelessConnectorToolMixin(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext context) {
        var player = context.getPlayer();
        if (player == null) {
            return super.useOn(context);
        }
        var stack = context.getItemInHand();

        var pos = context.getClickedPos();
        var be = context.getLevel().getBlockEntity(pos);

        if (be instanceof TileWirelessConnector) {
            return InteractionResult.PASS; // let the original handle it
        }

        var locator = stack.get(EAESingletons.WIRELESS_LOCATOR);

        if (be instanceof GTWirelessControllerMachine) {
            stack.set(EAESingletons.WIRELESS_LOCATOR, Pair.of(0L, GlobalPos.of(context.getLevel().dimension(), pos)));

            if (context.getLevel().isClientSide) {
                player.displayClientMessage(
                    Component.translatable(MixinTooltips.WIRELESS_SELECTED, pos.getX(), pos.getY(), pos.getZ()), true
                );
            }

            return InteractionResult.SUCCESS;
        }

        if (be instanceof IWirelessAEMachine wireless) {
            var node = wireless.getGridNode();
            if (node == null) {
                return InteractionResult.FAIL; // client
            }

            if (
                locator == null || locator.right() == null ||
                    !context.getLevel().dimension().equals(locator.right().dimension())
            ) {
                player.displayClientMessage(Component.translatable(MixinTooltips.WIRELESS_MISSING), true);
                return InteractionResult.FAIL;
            }

            var targetPos = locator.right().pos();
            var another = context.getLevel().getBlockEntity(targetPos);

            if (
                another instanceof GTWirelessControllerMachine controller
            ) {
                controller.join(wireless);
                player.displayClientMessage(Component.translatable(MixinTooltips.WIRELESS_CONNECT), true);
                return InteractionResult.SUCCESS;
            } else {
                player.displayClientMessage(Component.translatable(MixinTooltips.WIRELESS_MISSING), true);
                return InteractionResult.FAIL;
            }
        }

        return super.useOn(context);
    }
}
