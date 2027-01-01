package org.leodreamer.sftcore.common.machine.multiblock.magnetic;

import org.leodreamer.sftcore.common.recipe.condition.MagneticFieldCondition;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;

/** Compatible loads share a setpoint. An already running batch keeps its window until completion. */
final class FieldRequests {

    private final LinkedHashMap<RecipeLogic, Request> queue = new LinkedHashMap<>();

    // GT checks conditions before matching ingredients, and again on each working tick.
    boolean request(
        RecipeLogic logic, GTRecipe recipe, MagneticFieldCondition condition, MagneticField field,
        long now, boolean mk2, boolean manual
    ) {
        var machine = logic.getMachine();
        boolean running = logic.getLastRecipe() == recipe && !logic.isIdle() &&
            logic.getProgress() < logic.getDuration();
        var current = queue.get(logic);
        boolean reuse = current != null && current.matches(recipe.id, condition, machine, field, mk2);
        // Cache only a positive demand check. GT still verifies the ingredients before starting a batch.
        var versions = running || manual ? null : logic.getRLMachine().getRecipeVersions();
        boolean verify = versions != null && (!reuse || now >= current.checkAt ||
            current.inputVersion != versions.inputVersion || current.outputVersion != versions.outputVersion ||
            current.topologyVersion != versions.topologyVersion);
        if (verify && !RecipeHelper.matchContents(logic.getRLMachine(), recipe).isSuccess()) {
            if (current != null && current.id.equals(recipe.id)) {
                queue.remove(logic);
            }
            return false;
        }
        if (!reuse) {
            var focus = condition.getProfile().focus(machine.getBlockPos(), machine.getFrontFacing());
            if (!field.contains(focus)) {
                queue.remove(logic);
                return false;
            }
            current = new Request(recipe.id, condition, machine, field, focus, mk2);
            queue.put(logic, current);
        } else if (current.running && !running) {
            // A continuous feed goes to the back when its batch ends, so another window can run.
            queue.putLast(logic, current);
            current.selected = false;
        }
        if (versions == null) {
            current.checkAt = 0;
        } else if (verify) {
            current.checkAt = now + MagneticHallMachine.FIELD_INTERVAL;
            current.inputVersion = versions.inputVersion;
            current.outputVersion = versions.outputVersion;
            current.topologyVersion = versions.topologyVersion;
        }
        current.refreshed = now;
        current.running = running;
        return field.bypass() || (manual || running || current.selected) && current.accepts(field.excitation());
    }

    void expire(long now) {
        if (queue.isEmpty()) {
            return;
        }
        // GT can retry an idle recipe only once every five ticks, on a different offset from the hall.
        var iterator = queue.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            var logic = entry.getKey();
            if (
                now - entry.getValue().refreshed > MagneticHallMachine.FIELD_INTERVAL ||
                    logic.getMachine().isRemoved() || logic.isSuspend()
            ) {
                iterator.remove();
            }
        }
    }

    int target(int idle, int available, boolean mk2) {
        if (queue.isEmpty()) {
            return idle;
        }
        int low = 0;
        int high = MagneticField.FULL;
        int pending = 0;
        for (var request : queue.values()) {
            request.selected = request.running;
            if (request.running) {
                low = Math.max(low, request.min);
                high = Math.min(high, request.max);
            }
        }
        boolean locked = false;
        for (var request : queue.values()) {
            if (request.running || request.min == 0) {
                continue;
            }
            if (request.min > available) {
                if (pending == 0) {
                    pending = request.min;
                }
                continue;
            }
            if (request.min > high || request.max < low) {
                // Do not let later arrivals prolong an incompatible window.
                locked = true;
            } else if (!locked) {
                request.selected = true;
                low = Math.max(low, request.min);
                high = Math.min(high, request.max);
            }
        }
        if (mk2 && available == MagneticField.FULL && (low > high || locked || low == MagneticField.FULL)) {
            return MagneticField.FULL;
        }
        return low == 0 ? Math.max(pending, idle) : Math.clamp(idle, low, Math.max(low, high));
    }

    boolean isEmpty() {
        return queue.isEmpty();
    }

    void clear() {
        queue.clear();
    }

    private static final class Request {

        final ResourceLocation id;
        final MagneticFieldCondition condition;
        final BlockPos controller;
        final Direction front;
        final BlockPos center;
        final boolean shim;
        final boolean mk2;
        final int min;
        final int max;
        long refreshed;
        long checkAt;
        int inputVersion;
        int outputVersion;
        int topologyVersion;
        boolean running;
        boolean selected;

        Request(
            ResourceLocation id,
            MagneticFieldCondition condition,
            MetaMachine machine,
            MagneticField field,
            BlockPos focus,
            boolean mk2
        ) {
            this.id = id;
            this.condition = condition;
            controller = machine.getBlockPos();
            front = machine.getFrontFacing();
            this.mk2 = mk2;
            center = field.center();
            shim = field.shim();
            int lower = field.minimumExcitation(
                focus, condition.getProfile(), condition.getMinExcitation(), condition.getMaxExcitation()
            );
            min = lower == 0 && mk2 ? MagneticField.FULL : lower;
            max = lower == 0 ? MagneticField.FULL : condition.getMaxExcitation();
        }

        boolean matches(
            ResourceLocation id, MagneticFieldCondition condition, MetaMachine machine, MagneticField field, boolean mk2
        ) {
            return front == machine.getFrontFacing() && controller.equals(machine.getBlockPos()) &&
                this.mk2 == mk2 && shim == field.shim() && center.equals(field.center()) &&
                this.id.equals(id) && this.condition.getProfile() == condition.getProfile() &&
                this.condition.getMinExcitation() == condition.getMinExcitation() &&
                this.condition.getMaxExcitation() == condition.getMaxExcitation();
        }

        boolean accepts(int excitation) {
            return min != 0 && excitation >= min && excitation <= max;
        }
    }
}
