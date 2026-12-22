package org.leodreamer.sftcore.common.item;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.client.renderer.TerminalPreview;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;
import org.leodreamer.sftcore.common.item.mekterminal.MekBuilderRegistry;
import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildContext;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildExecutor;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildPlan;
import org.leodreamer.sftcore.common.item.mekterminal.gui.MekTerminalUI;

import com.gregtechceu.gtceu.api.item.component.IInteractionItem;
import com.gregtechceu.gtceu.api.mui.IItemUIHolder;
import com.gregtechceu.gtceu.common.item.behavior.TooltipBehavior;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class MekTerminalBehavior extends TooltipBehavior implements IInteractionItem, IItemUIHolder {

    @RegisterLanguage("Previews and builds Mekanism multiblocks")
    private static final String DESCRIPTION = "item.sftcore.mek_terminal.tooltip.description";

    @Accent(SKY)
    @RegisterLanguage("Right-click in the air: Choose a structure and configure its dimensions")
    private static final String SELECT = "item.sftcore.mek_terminal.tooltip.select";

    @Accent(SAND)
    @RegisterLanguage("Right-click the starting block: Preview the structure, then cycle through layers")
    private static final String PREVIEW = "item.sftcore.mek_terminal.tooltip.preview";

    @Accent(MINT)
    @RegisterLanguage("Sneak-right-click the required starting block: Build the structure")
    private static final String ASSEMBLE = "item.sftcore.mek_terminal.tooltip.assemble";

    @RegisterLanguage("Right-click the %s with Shift to start building")
    public static final String INVALID_START = "item.sftcore.mek_terminal.invalid_start";

    @RegisterLanguage("Successfully place %s blocks")
    public static final String REPORT = "item.sftcore.mek_terminal.report";

    public MekTerminalBehavior() {
        super(
            SFTTooltipsBuilder.of()
                .description(DESCRIPTION)
                .component(SELECT)
                .component(PREVIEW)
                .component(ASSEMBLE)
                .array()
        );
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        var player = context.getPlayer();
        if (player == null || player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }

        // Preview before the controller can open its own menu.
        var level = context.getLevel();
        var clicked = context.getClickedPos();
        var start = level.getBlockState(clicked);
        var builder = MekBuilderRegistry.selected(stack).builder();
        if (!start.is(builder.clickAt())) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            var anchor = builder.anchor(start);
            var plan = BuildPlan.preview();
            builder.plan(plan, MekTerminalData.read(stack));
            plan.blocks().put(anchor.asLong(), start);
            TerminalPreview.show(clicked.subtract(anchor), plan.blocks());
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (!(context.getLevel() instanceof ServerLevel level)) {
            return InteractionResult.SUCCESS;
        }

        var stack = context.getItemInHand();
        var builder = MekBuilderRegistry.selected(stack).builder();
        var clicked = context.getClickedPos();
        var start = level.getBlockState(clicked);
        var expectedBlock = builder.clickAt();
        if (!start.is(expectedBlock)) {
            var error = Component.translatable(INVALID_START, expectedBlock.getName()).withStyle(ChatFormatting.RED);
            player.displayClientMessage(error, true);
            return InteractionResult.FAIL;
        }

        var buildContext = new BuildContext(level, player, clicked.subtract(builder.anchor(start)));
        var plan = BuildPlan.forPlayer(buildContext);
        builder.plan(plan, MekTerminalData.read(stack));
        int success = BuildExecutor.execute(buildContext, plan);
        var message = Component.translatable(REPORT, success).withStyle(ChatFormatting.GREEN);
        player.displayClientMessage(message, true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
        ItemStack stack,
        Level level,
        Player player,
        InteractionHand usedHand
    ) {
        var held = player.getItemInHand(usedHand);

        if (player.isShiftKeyDown()) {
            return InteractionResultHolder.pass(held);
        }

        return IItemUIHolder.super.use(stack, level, player, usedHand);
    }

    @Override
    public ModularPanel<?> buildUI(PlayerInventoryGuiData<?> data, PanelSyncManager syncManager, UISettings settings) {
        return new MekTerminalUI(data.getUsedItemStack(), syncManager).buildUI();
    }
}
