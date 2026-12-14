package org.leodreamer.sftcore.integration.ae2.logic;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.machine.multiblock.part.HugeBusPartMachine;

import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.common.machine.trait.ProgrammableCircuitSlotTrait;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;

import appeng.api.implementations.blockentities.PatternContainerGroup;
import appeng.api.stacks.AEItemKey;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public record GTMachineTarget(MetaMachine machine, @Nullable MachineDefinition part, int circuit) {

    @RegisterLanguage("Part From: ")
    private static final String PART_FROM = "sftcore.mixin.ae2.pattern.gt_part_from";

    @RegisterLanguage("Machine Position: %1$d %2$d %3$d")
    private static final String MACHINE_POS = "sftcore.mixin.ae2.pattern.machine_pos";

    public static GTMachineTarget of(MetaMachine source) {
        var slot = source.getTrait(ProgrammableCircuitSlotTrait.class);
        int circuit = slot != null && slot.isEnabled() && !slot.storage.getStackInSlot(0).isEmpty() ?
            slot.getCurrentCircuit() : -1;

        // The controller runs the recipe, but the circuit belongs to the port.
        if (
            source instanceof MultiblockPartMachine port && port.isFormed() &&
                (port instanceof ItemBusPartMachine || port instanceof FluidHatchPartMachine ||
                    port instanceof HugeBusPartMachine)
        ) {
            var controllers = port.getControllers();
            if (!controllers.isEmpty()) {
                return new GTMachineTarget(controllers.first(), port.getDefinition(), circuit);
            }
        }
        return new GTMachineTarget(source, null, circuit);
    }

    boolean supports(GTRecipeType recipeType) {
        if (machine instanceof MultiblockPartMachine) {
            return false;
        }
        for (var type : machine.getDefinition().getRecipeTypes()) {
            if (type == recipeType) {
                return !(machine instanceof IRecipeLogicMachine logic) || logic.getRecipeType() == type;
            }
        }
        return false;
    }

    public PatternContainerGroup terminalGroup() {
        var definition = machine.getDefinition();
        var icon = AEItemKey.of(definition.asStack());
        var name = Component.translatable(definition.getDescriptionId());
        if (machine instanceof MultiblockPartMachine) {
            return new PatternContainerGroup(icon, name, List.of());
        }
        if (circuit >= 0) {
            name.append(" - " + circuit);
        }
        var pos = machine.getBlockPos();
        var position = Component.translatable(MACHINE_POS, pos.getX(), pos.getY(), pos.getZ());
        if (part == null) {
            return new PatternContainerGroup(icon, name, List.of(position));
        }
        var origin = Component.translatable(PART_FROM).append(Component.translatable(part.getDescriptionId()));
        return new PatternContainerGroup(icon, name, List.of(position, origin));
    }
}
