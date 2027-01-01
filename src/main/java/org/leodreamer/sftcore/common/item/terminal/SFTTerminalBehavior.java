package org.leodreamer.sftcore.common.item.terminal;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;
import org.leodreamer.sftcore.common.item.terminal.TerminalSettings.Option;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.util.AutobuildHelper;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.item.behavior.TerminalBehavior;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;

import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

import java.util.List;

@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class SFTTerminalBehavior extends TerminalBehavior {

    @SubscribeEvent
    public static void install(ModifyDefaultComponentsEvent event) {
        // Registrate has attached all item behaviors. Keep GTM's tooltip, binding and other addons intact.
        var item = GTItems.TERMINAL.get();
        var components = item.getComponents().listIterator();
        while (components.hasNext()) {
            if (components.next().getClass() == TerminalBehavior.class) {
                var behavior = new SFTTerminalBehavior();
                components.set(behavior);
                behavior.onAttached(item);
                return;
            }
        }
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        var player = context.getPlayer();
        var level = context.getLevel();
        if (
            player == null ||
                !(MetaMachine.getMachine(level, context.getClickedPos()) instanceof MultiblockControllerMachine machine)
        ) {
            return InteractionResult.PASS;
        }
        var previous = stack.get(GTDataComponents.TERMINAL_CONTROLLER_INFO);
        if (!player.isShiftKeyDown()) {
            var result = super.onItemUseFirst(stack, context);
            if (previous == null || previous.definition() != machine.getDefinition()) {
                TerminalSettings.setDimensions(stack, List.of());
                TerminalSettings.setEnabled(stack, Option.DISMANTLE, false);
            }
            if (level.isClientSide()) {
                var plan = StructurePlan.create(machine.getDefinition());
                if (plan != null) {
                    new TerminalBuilder(machine, plan, context).preview();
                }
            }
            return result;
        }
        if (player instanceof ServerPlayer server) {
            if (previous == null || previous.definition() != machine.getDefinition()) {
                server.displayClientMessage(Component.translatable(TerminalText.SCAN_FIRST), true);
                return InteractionResult.FAIL;
            }
            var plan = StructurePlan.create(machine.getDefinition());
            if (plan == null || !AutobuildHelper.isInAutobuildRange(server, new ControllerInfo(machine))) {
                return InteractionResult.FAIL;
            }
            TerminalBuildQueue.submit(server, machine, plan, context);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        // All controller actions run in onItemUseFirst, including in the off hand.
        return InteractionResult.PASS;
    }

    @Override
    public ModularPanel<?> buildUI(PlayerInventoryGuiData<?> data, PanelSyncManager sync, UISettings settings) {
        return TerminalSession.open(data, sync);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(TerminalText.CONFIGURE).withStyle(ChatFormatting.GRAY));
        boolean dismantle = TerminalSettings.read(stack).enabled(Option.DISMANTLE);
        lines.add(
            Component.translatable(dismantle ? TerminalText.REMOVE : TerminalText.BUILD)
                .withStyle(dismantle ? ChatFormatting.RED : ChatFormatting.GREEN)
        );
        super.appendHoverText(stack, context, lines, flag);
    }
}
