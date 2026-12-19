package org.leodreamer.sftcore.common.item.cepattern;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.api.item.component.IAddInformation;
import com.gregtechceu.gtceu.api.mui.IItemUIHolder;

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

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class CEPatternBehavior implements IItemUIHolder, IAddInformation {

    @Accent(SAND)
    @RegisterLanguage("Right-click: Import Create recipes from JEI and set each multiplier")
    private static final String EDIT_TOOLTIP = "item.sftcore.create_encapsulation_pattern.tooltip.edit";

    @Accent(LILAC)
    @RegisterLanguage("Insert the pattern into the Mechanical Pattern Hatch on a Mechanical Box")
    private static final String USAGE_TOOLTIP = "item.sftcore.create_encapsulation_pattern.tooltip.usage";

    @Accent(TEAL)
    @RegisterLanguage("Use a blank or encoded pattern to make an ME Processing Pattern")
    private static final String ENCODE_TOOLTIP = "item.sftcore.create_encapsulation_pattern.tooltip.encode";

    @Accent(SKY)
    @RegisterLanguage("Blank pattern")
    private static final String BLANK_TOOLTIP = "item.sftcore.create_encapsulation_pattern.tooltip.blank";

    @Accent(MINT)
    @RegisterLanguage("Total steps: %s including multipliers")
    private static final String STEPS_TOOLTIP = "item.sftcore.create_encapsulation_pattern.tooltip.steps";

    @RegisterLanguage("Combines several Create recipes into a single processing chain")
    private static final String DESCRIPTION = "item.sftcore.create_encapsulation_pattern.tooltip.description";

    private static final SFTTooltipsBuilder INSTRUCTIONS = SFTTooltipsBuilder.of()
        .description(DESCRIPTION)
        .component(EDIT_TOOLTIP)
        .component(USAGE_TOOLTIP)
        .component(ENCODE_TOOLTIP);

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
        INSTRUCTIONS.addTo(tooltips);
        var data = CEPatternData.read(stack);
        if (data.isEmpty()) {
            tooltips.add(Component.translatable(BLANK_TOOLTIP));
            return;
        }

        int totalSteps = data.multipliers().stream().mapToInt(Integer::intValue).sum();
        tooltips.add(Component.translatable(STEPS_TOOLTIP, totalSteps));
    }
}
