package org.leodreamer.sftcore.common.optics;

import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalMonitorMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;

import net.minecraft.core.BlockPos;

import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** One per controller, rebuilt on formation or when GT syncs a new part list to the client. */
public final class OpticalPorts {

    @Getter
    private List<OpticalPortMachine> inputs = List.of();
    @Getter
    private List<OpticalPortMachine> outputs = List.of();
    private List<OpticalMonitorMachine> monitors = List.of();
    private BlockPos @Nullable [] positions;

    public void refresh(MultiblockControllerMachine controller) {
        var current = controller.getPartPositions();
        if (current == positions) {
            return;
        }
        var parts = controller.getParts();
        // A client may receive the controller before all port chunks are loaded.
        if (parts.size() != current.length) {
            clear();
            return;
        }
        var in = new ArrayList<OpticalPortMachine>(2);
        var out = new ArrayList<OpticalPortMachine>(2);
        var panels = new ArrayList<OpticalMonitorMachine>();
        for (var part : parts) {
            if (part instanceof OpticalPortMachine port) {
                (port.isInput() ? in : out).add(port);
            } else if (part instanceof OpticalMonitorMachine monitor && !controller.isRemote()) {
                panels.add(monitor);
            }
        }
        // Keep the input order of multi-beam recipes independent of the controller orientation.
        if (in.size() > 1 || out.size() > 1) {
            var depth = RelativeDirection.FRONT
                .getMultiSorter(controller.getFrontFacing(), controller.getUpwardsFacing(), false);
            var order = Comparator.comparingInt(depth);
            in.sort(order);
            out.sort(order);
        }
        inputs = List.copyOf(in);
        outputs = List.copyOf(out);
        monitors = List.copyOf(panels);
        positions = current;
    }

    public void supplyChanged(RecipeLogic logic) {
        // Recheck the light supply without restarting a batch that already consumed inputs.
        indicate(logic.isWorking());
        logic.markLastRecipeDirty();
        logic.updateTickSubscription();
    }

    public void indicate(boolean active) {
        // A source has no input. Its panels follow the emitted beam instead.
        var ports = inputs.isEmpty() ? outputs : inputs;
        for (var monitor : monitors) {
            monitor.indicate(active ? ports : List.of());
        }
    }

    public boolean canRoute() {
        return !inputs.isEmpty() && !outputs.isEmpty();
    }

    public boolean isEmitting() {
        for (var output : outputs) {
            if (output.getFlux() > 0) {
                return true;
            }
        }
        return false;
    }

    public void stopOutputs() {
        for (var output : outputs) {
            output.emit(null);
        }
    }

    public void clear() {
        stopOutputs();
        indicate(false);
        monitors = List.of();
        positions = null;
        inputs = List.of();
        outputs = List.of();
    }
}
