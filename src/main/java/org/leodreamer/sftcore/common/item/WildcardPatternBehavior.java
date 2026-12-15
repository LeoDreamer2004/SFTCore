package org.leodreamer.sftcore.common.item;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternLogic;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternUIProvider;

import com.gregtechceu.gtceu.api.item.component.IAddInformation;
import com.gregtechceu.gtceu.api.mui.IItemUIHolder;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class WildcardPatternBehavior implements IItemUIHolder, IAddInformation {

    @RegisterLanguage("Expands GT material tags into a processing pattern for each matching material")
    private static final String DESCRIPTION_TOOLTIP = "item.sftcore.wildcard_pattern.tooltip.description";

    @RegisterLanguage("Right-click to edit inputs, outputs, and the material blacklist")
    private static final String EDIT_TOOLTIP = "item.sftcore.wildcard_pattern.tooltip.edit";

    @RegisterLanguage("Use in an ME Pattern Provider or Wildcard ME Pattern Buffer")
    private static final String USAGE_TOOLTIP = "item.sftcore.wildcard_pattern.tooltip.usage";

    @RegisterLanguage("Input: ")
    private static final String INPUT_TOOLTIP = "item.sftcore.wildcard_pattern.tooltip.input";

    @RegisterLanguage("Output: ")
    private static final String OUTPUT_TOOLTIP = "item.sftcore.wildcard_pattern.tooltip.output";

    @RegisterLanguage("Blacklisted materials: %s")
    private static final String BLACKLIST_TOOLTIP = "item.sftcore.wildcard_pattern.tooltip.blacklist";

    @Override
    public ModularPanel<?> buildUI(PlayerInventoryGuiData<?> data, PanelSyncManager syncManager, UISettings settings) {
        var player = data.getPlayer();
        var openedStack = data.getUsedItemStack();
        var hand = player.getOffhandItem() == openedStack ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        // Edit one copy so opening the UI never splits a stack of blank patterns.
        var provider = new WildcardPatternUIProvider(openedStack.copyWithCount(1), stack -> {
            if (player.getItemInHand(hand) != openedStack) {
                return;
            }
            var blanks = openedStack.split(openedStack.getCount() - 1);
            openedStack.applyComponents(stack.getComponentsPatch());
            openedStack.set(DataComponents.MAX_STACK_SIZE, 1);
            if (!blanks.isEmpty()) {
                player.getInventory().placeItemBackInInventory(blanks);
            }
        });
        return provider.buildUI(data, syncManager, settings);
    }

    @Override
    public void appendHoverText(
        ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag isAdvanced
    ) {
        tooltipComponents.add(Component.translatable(DESCRIPTION_TOOLTIP).withStyle(ChatFormatting.GRAY));
        tooltipComponents.add(
            SFTTooltipsBuilder.bullet(Component.translatable(EDIT_TOOLTIP).withStyle(ChatFormatting.YELLOW))
        );
        tooltipComponents.add(SFTTooltipsBuilder.bullet(Component.translatable(USAGE_TOOLTIP)));

        var data = WildcardPatternLogic.on(stack).getData();
        for (var input : data.inputs()) {
            tooltipComponents.add(
                Component.translatable(INPUT_TOOLTIP).withStyle(ChatFormatting.AQUA).append(input.createTooltip())
            );
        }
        for (var output : data.outputs()) {
            tooltipComponents.add(
                Component.translatable(OUTPUT_TOOLTIP).withStyle(ChatFormatting.GREEN).append(output.createTooltip())
            );
        }
        var blacklisted = Component.literal(Integer.toString(data.blacklist().size())).withStyle(ChatFormatting.GOLD);
        tooltipComponents.add(Component.translatable(BLACKLIST_TOOLTIP, blacklisted).withStyle(ChatFormatting.GRAY));
    }
}
