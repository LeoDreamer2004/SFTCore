package org.leodreamer.sftcore.common.item;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.wireless.WirelessNetworks;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.api.item.component.IAddInformation;
import com.gregtechceu.gtceu.api.item.component.IInteractionItem;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IOverclockMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class TimeBottleBehavior implements IInteractionItem, IAddInformation {

    private static final int SKIP_PERCENT = 95;

    @RegisterLanguage("Uses energy from your wireless grid to speed up non-generating recipes")
    private static final String DESCRIPTION = "item.sftcore.time_bottle.tooltip.description";

    @Accent(SAND)
    @RegisterLanguage("Right-click a running machine: Skip %s%% of the remaining processing time")
    private static final String TOOLTIP = "item.sftcore.time_bottle.tooltip";

    @Accent(SKY)
    @RegisterLanguage("Energy cost: Machine overclock voltage × ticks skipped")
    private static final String COST = "item.sftcore.time_bottle.tooltip.cost";

    private static final SFTTooltipsBuilder TOOLTIPS = SFTTooltipsBuilder.of()
        .description(DESCRIPTION)
        .component(TOOLTIP, SKIP_PERCENT)
        .component(COST)
        .textureComeFrom("Time In a Bottle");

    @RegisterLanguage("Your wireless energy DOES NOT support the machine acceleration.")
    private static final String ENERGY_LACK = "item.sftcore.time_bottle.energy_lack";

    @RegisterLanguage("Using %1$s EU, accelerate the machine with %2$d ticks")
    private static final String ACCELERATE = "item.sftcore.time_bottle.accelerate";

    @Override
    public InteractionResult onItemUseFirst(ItemStack itemStack, UseOnContext context) {
        if (!(context.getPlayer() instanceof ServerPlayer player)) {
            return InteractionResult.PASS;
        }
        var machine = MetaMachine.getMachine(context.getLevel(), context.getClickedPos());
        if (!(machine instanceof IRecipeLogicMachine rlm) || !(machine instanceof IOverclockMachine overclockMachine)) {
            return InteractionResult.PASS;
        }
        var logic = rlm.getRecipeLogic();
        var recipe = logic.getLastOriginRecipe();
        if (!logic.isWorking() || recipe == null || recipe.getOutputEUt().getTotalEU() > 0) {
            return InteractionResult.PASS;
        }
        int leftDuration = (int) ((logic.getDuration() - logic.getProgress()) * (SKIP_PERCENT / 100.0));
        long voltage = overclockMachine.getOverclockVoltage();
        if (leftDuration <= 0 || voltage <= 0) {
            return InteractionResult.PASS;
        }
        if (
            voltage > Long.MAX_VALUE / leftDuration ||
                !WirelessNetworks.get(player.server).energy(player.getUUID()).tryConsume(voltage * leftDuration)
        ) {
            player.displayClientMessage(Component.translatable(ENERGY_LACK), true);
            return InteractionResult.PASS;
        }

        logic.setProgress(logic.getProgress() + leftDuration);
        player.displayClientMessage(
            Component.translatable(ACCELERATE, FormattingUtil.formatNumbers(voltage * leftDuration), leftDuration),
            true
        );
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        List<Component> components,
        TooltipFlag isAdvanced
    ) {
        TOOLTIPS.addTo(components);
    }
}
