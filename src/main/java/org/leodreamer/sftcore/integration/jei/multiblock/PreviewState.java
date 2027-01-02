package org.leodreamer.sftcore.integration.jei.multiblock;

import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;
import org.leodreamer.sftcore.client.renderer.structure.PolePlatePreview;
import org.leodreamer.sftcore.client.renderer.structure.PreviewScene;
import org.leodreamer.sftcore.common.data.machine.misc.SFTMagneticMachines;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/** Each JEI layout owns its stage, dimensions, selection and slice. */
final class PreviewState implements PreviewScene.Source {

    @Override
    public Long2ReferenceMap<BlockState> states() {
        return structure.states;
    }

    @Override
    public StructureIndex.View view() {
        return view;
    }

    @Override
    public boolean whole() {
        return layer == 0;
    }

    @Override
    @Nullable
    public PreviewScene.Animation createAnimation() {
        return plan.definition == SFTMagneticMachines.ADIABATIC_DEMAGNETIZATION_REFRIGERATOR.get() ?
            new PolePlatePreview(structure.bounds, plan.front) : null;
    }

    final StructurePlan plan;
    final StructureStages stages;
    @Nullable
    private CompletableFuture<StructureIndex> pending;
    private boolean resizing;
    int stage;
    StructureIndex structure;
    StructureIndex.View view;
    @Nullable
    StructureIndex.Cell selected;
    @Nullable
    Block pinned;
    int layer;
    int group;
    int dimension;

    PreviewState(StructurePlan plan) {
        this.plan = plan;
        stages = new StructureStages(plan);
        stage = stages.initial();
        // Give opposing walls some room around the controller, even when a one-block interior is legal.
        if (plan.parameters.size() == 1) {
            plan.adjust(plan.parameters.getFirst(), 2);
        } else {
            for (var parameter : plan.parameters) {
                int extent = parameter.axis().isVertical() ? 1 : 2;
                if (parameter.min() < extent && !spansAxis(parameter)) {
                    plan.adjust(parameter, extent - parameter.min());
                }
            }
        }
        load(false);
    }

    @Override
    @Nullable
    public CompletableFuture<?> pending() {
        return pending;
    }

    private void load(boolean resize) {
        resizing = resize;
        pending = stages.build(stage);
        poll();
    }

    boolean poll() {
        if (pending == null || !pending.isDone() || pending.isCompletedExceptionally()) {
            return false;
        }
        var result = pending.resultNow();
        pending = null;
        if (resizing) {
            resizeTo(result);
        } else {
            structure = result;
            view = structure.view(0);
            select(stage == 0 ? structure.initialSelection(plan.front) : null, false);
        }
        return true;
    }

    boolean switchStage(int next) {
        if (next < 0 || next >= stages.size() || stage == next) {
            return false;
        }
        stage = next;
        layer = 0;
        select(null, false);
        load(false);
        return true;
    }

    boolean spansAxis(StructurePlan.Parameter parameter) {
        for (var other : plan.parameters) {
            if (other != parameter && other.axis() == parameter.axis()) {
                return false;
            }
        }
        return true;
    }

    int span(Direction.Axis axis) {
        var bounds = structure.bounds;
        return axis.choose(bounds.getXSpan(), bounds.getYSpan(), bounds.getZSpan());
    }

    @Nullable
    StructureIndex.Group currentGroup() {
        return selected == null || selected.groups().isEmpty() ? null : selected.groups().get(group);
    }

    void pin(Block block) {
        boolean clear = pinned == block;
        select(null, false);
        pinned = clear ? null : block;
    }

    void choose(@Nullable BlockPos pos) {
        var cell = structure.at(pos);
        select(cell == selected ? null : cell, false);
    }

    private void select(@Nullable StructureIndex.Cell cell, boolean preserve) {
        var previous = preserve ? currentGroup() : null;
        selected = cell;
        group = 0;
        pinned = null;
        if (cell == null) {
            return;
        }
        int fallback = 0;
        for (int i = 0; i < cell.groups().size(); i++) {
            var option = cell.groups().get(i);
            if (previous != null && previous.family().equals(option.family())) {
                group = i;
                return;
            }
            if (option.indexOf(cell.part().block()) >= 0) {
                fallback = i;
            }
        }
        group = fallback;
    }

    boolean slice(int next) {
        next = Mth.clamp(next, 0, structure.bounds.getYSpan());
        if (next == layer) {
            return false;
        }
        layer = next;
        var target = selected == null ? null : selected.pos();
        updateView(target);
        return true;
    }

    boolean resize(int delta) {
        if (plan.parameters.isEmpty() || !plan.adjust(plan.parameters.get(dimension), delta)) {
            return false;
        }
        load(true);
        return true;
    }

    private void resizeTo(StructureIndex result) {
        var old = structure;
        structure = result;
        if (layer > 0) {
            layer = layer == old.bounds.getYSpan() ? structure.bounds.getYSpan() :
                Math.min(layer, structure.bounds.getYSpan());
        }
        var target = selected == null ? null : relocate(selected.pos(), old);
        updateView(target);
    }

    private void updateView(@Nullable BlockPos target) {
        view = structure.view(layer);
        if (target != null) {
            var pos = layer == 0 ? target : target.atY(structure.bounds.minY() + layer - 1);
            select(structure.at(pos), true);
        }
        if (pinned != null && view.materials().stream().noneMatch(m -> m.part().block() == pinned)) {
            pinned = null;
        }
    }

    // Keep the moving outer wall selected. Interior cells follow the controller, including negative coordinates.
    private BlockPos relocate(BlockPos pos, StructureIndex old) {
        var origin = old.origin;
        var offset = structure.origin.subtract(origin);
        var next = pos.offset(offset);
        for (var axis : Direction.Axis.values()) {
            int value = pos.get(axis);
            if (value == origin.get(axis)) {
                continue;
            }
            if (value == edge(old.bounds, axis, false)) {
                next = next.relative(axis, edge(structure.bounds, axis, false) - next.get(axis));
            } else if (value == edge(old.bounds, axis, true)) {
                next = next.relative(axis, edge(structure.bounds, axis, true) - next.get(axis));
            }
        }
        return next;
    }

    private static int edge(BoundingBox box, Direction.Axis axis, boolean max) {
        return max ? axis.choose(box.maxX(), box.maxY(), box.maxZ()) :
            axis.choose(box.minX(), box.minY(), box.minZ());
    }
}
