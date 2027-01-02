package org.leodreamer.sftcore.common.item;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.wireless.WirelessNetworks;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;
import org.leodreamer.sftcore.integration.Integrations;

import com.gregtechceu.gtceu.api.item.component.IAddInformation;
import com.gregtechceu.gtceu.api.item.component.IInteractionItem;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IOverclockMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;

import java.util.List;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@DataGenScanned
public class TimeBottleBehavior implements IInteractionItem, IAddInformation {

    private static final int SKIP_PERCENT = 95;
    private static final long ENERGY_MULTIPLIER = 4;

    @RegisterLanguage("Uses energy from your wireless grid to speed up non-generating recipes")
    private static final String DESCRIPTION = "item.sftcore.time_bottle.tooltip.description";

    @Accent(SAND)
    @RegisterLanguage("Right-click a running machine: Skip %s%% of the remaining processing time")
    private static final String TOOLTIP = "item.sftcore.time_bottle.tooltip";

    @Accent(SKY)
    @RegisterLanguage("Energy cost: Machine overclock voltage × ticks skipped × %s")
    private static final String COST = "item.sftcore.time_bottle.tooltip.cost";

    private static final SFTTooltipsBuilder TOOLTIPS = SFTTooltipsBuilder.of()
        .description(DESCRIPTION)
        .component(TOOLTIP, SKIP_PERCENT)
        .component(COST, ENERGY_MULTIPLIER)
        .textureComeFrom(Integrations.TIME_IN_A_BOTTLE_NAME);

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
        int progress = logic.getProgress();
        int requestedTicks = (int) ((logic.getDuration() - progress) * (SKIP_PERCENT / 100.0));
        long voltage = overclockMachine.getOverclockVoltage();
        if (requestedTicks <= 0 || voltage <= 0) {
            return InteractionResult.PASS;
        }

        // A machine can stop the skip at a physical checkpoint. GT commits outputs only on its next tick.
        logic.setProgress(progress + requestedTicks);
        int skippedTicks = logic.getProgress() - progress;
        if (skippedTicks <= 0) {
            return InteractionResult.PASS;
        }

        // Charge 4× the overclock voltage per skipped tick. Only the energy cost scales, not the progress.
        long billedTicks = skippedTicks * ENERGY_MULTIPLIER;
        long cost = voltage <= Long.MAX_VALUE / billedTicks ? voltage * billedTicks : 0;
        var grid = WirelessNetworks.get(player.server).energyAt(player.serverLevel(), player.getUUID());
        if (cost == 0 || grid == null || !grid.tryConsume(cost)) {
            logic.setProgress(progress);
            player.displayClientMessage(Component.translatable(ENERGY_LACK), true);
            return InteractionResult.PASS;
        }

        player.displayClientMessage(
            Component.translatable(ACCELERATE, FormattingUtil.formatNumbers(cost), skippedTicks),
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
