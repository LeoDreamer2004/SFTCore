package org.leodreamer.sftcore.integration.ponder.scene.gregtech.ev;

import org.leodreamer.sftcore.common.machine.multiblock.CommonFactoryMachine;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.integration.ae2.machine.MEInputBusPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.MEInputHatchPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.feature.IGridConnectedMachine;
import com.gregtechceu.gtceu.integration.ae2.slot.IConfigurableSlotList;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import net.createmod.ponder.api.level.PonderLevel;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.EV;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
record PlatinumStation(BlockPos controller, PonderGTRecipePanel recipe, boolean recovery) {

    PlatinumStation(int x, int z, GTRecipeTypeEntry type, String id) {
        this(
            new BlockPos(x, type == DISTILLATION_RECIPES ? 1 : 2, z), new PonderGTRecipePanel(type, GTCEu.id(id)), false
        );
    }

    static PlatinumStation recovery(int x, GTRecipeTypeEntry type, MaterialRegistryEntry material) {
        // GTM's centrifuge prefix already ends in an underscore before the material suffix is appended.
        String prefix = type == ELECTROLYZER_RECIPES ? "decomposition_electrolyzing_" : "decomposition_centrifuging__";
        var recipe = new PonderGTRecipePanel(type, GTCEu.id(prefix + material.getName()));
        return new PlatinumStation(new BlockPos(x, 2, PlatinumScenes.PINK), recipe, true);
    }

    boolean tower() {
        return recipe.type() == DISTILLATION_RECIPES;
    }

    boolean reactor() {
        return recipe.type() == LARGE_CHEMICAL_RECIPES;
    }

    AABB bounds() {
        return new AABB(controller.getX() - 1, 1, controller.getZ(), controller.getX() + 2, 4, controller.getZ() + 3);
    }

    ItemStack mode() {
        var type = recipe.type();
        if (reactor()) {
            return GTMultiMachines.LARGE_CHEMICAL_REACTOR.asStack();
        }
        if (tower()) {
            return GTMultiMachines.DISTILLATION_TOWER.asStack();
        }
        // The factory checks the combined input voltage, not an individual hatch's tier.
        if (type == MIXER_RECIPES) {
            return GTMachines.MIXER[EV].asStack();
        }
        if (type == CENTRIFUGE_RECIPES) {
            return GTMachines.CENTRIFUGE[EV].asStack();
        }
        if (type == ELECTROLYZER_RECIPES) {
            return GTMachines.ELECTROLYZER[EV].asStack();
        }
        throw new IllegalArgumentException("Unsupported platinum line mode: " + type.getId());
    }

    BlockPos itemPort() {
        return tower() ? controller.south(2) : controller.above();
    }

    BlockPos fluidPort() {
        return tower() ? itemPort().west() : itemPort().south(2);
    }

    void start(SFTSceneBuilder scene) {
        if (!tower() && !reactor()) {
            scene.world().modifyBlockEntity(
                controller, CommonFactoryMachine.class,
                factory -> factory.getMachineInventory().setStackInSlot(0, mode())
            );
        }
        scene.world().setMachineWorking(controller, true);
    }

    void configure(PonderLevel level, List<GenericStack> inputs) {
        var last = tower() ? itemPort().above(2) : itemPort();
        for (var pos : BlockPos.betweenClosed(fluidPort(), last)) {
            var part = MetaMachine.getMachine(level, pos);
            if (part instanceof IGridConnectedMachine port) {
                port.setOnline(true);
            }
            if (
                part instanceof MEInputBusPartMachine bus && bus.getInventory() instanceof IConfigurableSlotList slots
            ) {
                configure(slots, inputs, true);
            } else if (
                part instanceof MEInputHatchPartMachine hatch && hatch.tank instanceof IConfigurableSlotList slots
            ) {
                configure(slots, inputs, false);
            }
        }
    }

    private static void configure(IConfigurableSlotList slots, List<GenericStack> inputs, boolean items) {
        int index = 0;
        for (var input : inputs) {
            if ((input.what() instanceof AEItemKey) == items) {
                slots.getConfigurableSlot(index++).setConfig(input);
            }
        }
    }
}
