package org.leodreamer.sftcore.common.item.cepattern;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.api.item.component.IAddInformation;
import com.gregtechceu.gtceu.api.mui.IItemUIHolder;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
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
public class CEPatternBehavior implements IItemUIHolder, IAddInformation {

    @RegisterLanguage("Right-click to add Create recipes and set their multipliers.")
    private static final String EDIT_TOOLTIP = "item.sftcore.create_encapsulation_pattern.tooltip.edit";

    @RegisterLanguage("Insert the configured pattern into the Mechanical Box's Mechanical Pattern Hatch.")
    private static final String USAGE_TOOLTIP = "item.sftcore.create_encapsulation_pattern.tooltip.usage";

    @RegisterLanguage("Use a Blank Pattern in the editor to generate an ME Processing Pattern.")
    private static final String ENCODE_TOOLTIP = "item.sftcore.create_encapsulation_pattern.tooltip.encode";

    @RegisterLanguage("Blank Pattern")
    private static final String BLANK_TOOLTIP = "item.sftcore.create_encapsulation_pattern.tooltip.blank";

    @RegisterLanguage("Encapsulates %s Create recipe steps")
    private static final String STEPS_TOOLTIP = "item.sftcore.create_encapsulation_pattern.tooltip.steps";

    @Override
    public ModularPanel<?> buildUI(PlayerInventoryGuiData<?> data, PanelSyncManager syncManager, UISettings settings) {
        var player = data.getPlayer();
        var provider = new CEPatternUIProvider(
            player.level(),
            data.getUsedItemStack(),
            data::setUsedItemStack
        );
        return provider.buildUI(syncManager);
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        List<Component> tooltips,
        TooltipFlag isAdvanced
    ) {
        tooltips.add(Component.translatable(EDIT_TOOLTIP).withStyle(ChatFormatting.GRAY));
        tooltips.add(Component.translatable(USAGE_TOOLTIP).withStyle(ChatFormatting.GRAY));
        tooltips.add(Component.translatable(ENCODE_TOOLTIP).withStyle(ChatFormatting.GRAY));

        var data = CEPatternData.read(stack);
        var status = data.isEmpty() ? Component.translatable(BLANK_TOOLTIP) :
            Component.translatable(STEPS_TOOLTIP, data.size());
        tooltips.add(status.withStyle(ChatFormatting.GRAY));
    }
}
