package org.leodreamer.sftcore.common.item;

import org.leodreamer.sftcore.api.gui.monitor.*;
import org.leodreamer.sftcore.util.TagUtils;

import com.gregtechceu.gtceu.api.mui.IItemUIHolder;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.EnumSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.layout.Flow;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WirelessEnergyTerminalBehavior implements IItemUIHolder {

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public ModularPanel<?> buildUI(PlayerInventoryGuiData<?> data, PanelSyncManager syncManager, UISettings settings) {
        var stack = data.getUsedItemStack();
        var player = data.getPlayer();
        var monitor = WirelessMonitorUI.build(
            syncManager, player.level(), player::getUUID, 128,
            option(stack, "statistics", Statistics.TEAM), option(stack, "format", Format.UNIT),
            option(stack, "power_status", Status.ALL), option(stack, "sorting_rules", Sorting.ASCENDING)
        );
        return ModularPanel.defaultPanel("wireless_energy_terminal", WirelessMonitorUI.TEXT_WIDTH + 24, 178)
            .background(GTGuiTextures.BACKGROUND).child(
                Flow.column().margin(7).childPadding(4).widthRel(1).heightRel(1)
                    .child(Text.of(stack.getHoverName()).asWidget().horizontalCenter())
                    .child(monitor)
            );
    }

    private static <T extends Enum<T>> EnumSyncValue<T> option(ItemStack stack, String key, T initial) {
        return new EnumSyncValue<>(
            initial.getDeclaringClass(),
            () -> TagUtils.getEnumTag(key, stack, initial), value -> TagUtils.setEnumTag(key, value, stack)
        );
    }
}
