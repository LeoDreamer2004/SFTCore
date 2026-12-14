package org.leodreamer.sftcore.integration.ae2.logic;

import org.leodreamer.sftcore.common.machine.multiblock.part.HugeBusPartMachine;
import org.leodreamer.sftcore.integration.ae2.feature.IPromptProvider;
import org.leodreamer.sftcore.integration.ae2.feature.ISendToGTMachine;
import org.leodreamer.sftcore.mixin.ae2.crafting.PatternProviderLogicInvoker;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;

import appeng.api.networking.IGrid;
import appeng.helpers.patternprovider.PatternContainer;
import appeng.helpers.patternprovider.PatternProviderLogicHost;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class GTTransferLogic {

    private GTTransferLogic() {}

    /** Keep the destination with its row. Different providers can have identical display data. */
    public record Target(PatternContainer container, AvailableGTRow row) {}

    public static List<Target> findTargets(IGrid grid, ISendToGTMachine.RecipeInfo recipe) {
        var targets = new ArrayList<Target>();
        for (var type : grid.getMachineClasses()) {
            if (
                !PatternProviderLogicHost.class.isAssignableFrom(type) &&
                    !MEPatternBufferPartMachine.class.isAssignableFrom(type)
            ) {
                continue;
            }
            for (var node : grid.getMachineNodes(type)) {
                if (!node.isActive() || !(node.getOwner() instanceof PatternContainer container)) {
                    continue;
                }
                var target = resolve(container, recipe.type());
                if (target == null) {
                    continue;
                }
                var group = target.terminalGroup();
                var icon = group.icon();
                if (icon == null) {
                    continue;
                }
                String prompt = container instanceof IPromptProvider provider ? provider.sftcore$getPrompt() : "";
                var tooltips = group.tooltip();
                if (prompt.isBlank()) {
                    prompt = target.machine().getBlockPos().toShortString();
                } else {
                    tooltips = new ArrayList<>(tooltips);
                    tooltips.addFirst(Component.literal(prompt));
                }
                boolean match = target.circuit() > 0 && target.circuit() == recipe.circuit();
                var row = new AvailableGTRow(icon, tooltips, prompt, target.circuit(), match);
                targets.add(new Target(container, row));
            }
        }
        targets.sort(Comparator.comparing((Target target) -> target.row().circuitMatch()).reversed());
        return targets;
    }

    private static @Nullable GTMachineTarget resolve(PatternContainer container, GTRecipeType recipeType) {
        if (container instanceof MEPatternBufferPartMachine buffer) {
            var target = GTMachineTarget.of(buffer);
            return target.supports(recipeType) ? target : null;
        }
        if (!(container instanceof PatternProviderLogicHost provider)) {
            return null;
        }
        var host = provider.getBlockEntity();
        var level = host.getLevel();
        if (level == null) {
            return null;
        }
        var logic = (PatternProviderLogicInvoker) provider.getLogic();
        GTMachineTarget match = null;
        for (var side : logic.sftcore$getActiveSides()) {
            var machine = MetaMachine.getMachine(level, host.getBlockPos().relative(side));
            if (machine == null || !acceptsDelivery(machine)) {
                continue;
            }
            var target = GTMachineTarget.of(machine);
            if (!target.supports(recipeType)) {
                continue;
            }
            // A provider cannot pin a pattern to one of several matching machines.
            if (match != null && !match.equals(target)) {
                return null;
            }
            match = target;
        }
        return match;
    }

    private static boolean acceptsDelivery(MetaMachine machine) {
        return switch (machine) {
            case PatternContainer ignored -> false;
            case ItemBusPartMachine bus -> bus.getInventory().canCapInput();
            case HugeBusPartMachine bus -> bus.getInventory().canCapInput();
            case FluidHatchPartMachine hatch -> hatch.tank.canCapInput();
            default -> true;
        };
    }
}
