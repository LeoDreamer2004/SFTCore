package org.leodreamer.sftcore.client.renderer.structure;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import brachy.modularui.drawable.schema.SchemaLevel;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

import static com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine.DEFAULT_STRUCTURE;

/** The placement and formation phases of GTM's MutableSchema, shared by all slices of a single preview. */
final class PreviewWorld {

    final Long2ReferenceMap<BlockState> layout;
    @Nullable
    private SchemaLevel level;
    @Nullable
    private MultiblockControllerMachine controller;
    private final LongIterator positions;
    private int placed;
    private boolean formed;
    private boolean requested;

    PreviewWorld(Long2ReferenceMap<BlockState> layout) {
        this.layout = layout;
        positions = layout.keySet().iterator();
    }

    boolean prepare(long deadline) {
        if (formed) {
            return true;
        }
        if (level == null) {
            level = new SchemaLevel() {

                @Override
                protected void prepareLighting(BlockPos pos) {
                    // The entire preview, including its block entities, is rendered at full brightness.
                }

                @Override
                public int getBrightness(LightLayer layer, BlockPos pos) {
                    return 15;
                }

                @Override
                public int getRawBrightness(BlockPos pos, int amount) {
                    return 15;
                }
            };
        }
        while (positions.hasNext() && System.nanoTime() < deadline) {
            long packed = positions.nextLong();
            var state = layout.get(packed);
            var pos = BlockPos.of(packed);
            level.setBlockAndUpdate(pos, state);
            if (
                controller == null && state.hasBlockEntity() &&
                    level.getBlockEntity(pos) instanceof MultiblockControllerMachine machine
            ) {
                controller = machine;
            }
            placed++;
        }
        if (positions.hasNext() || System.nanoTime() >= deadline) {
            return false;
        }
        // Never let the pattern matcher inspect a partially placed simulation.
        if (controller != null && controller.checkStructurePattern(DEFAULT_STRUCTURE).getState().isValid()) {
            controller.formStructure(DEFAULT_STRUCTURE);
        }
        formed = true;
        return true;
    }

    SchemaLevel level() {
        return Objects.requireNonNull(level);
    }

    double progress() {
        return formed ? 1 : (double) placed / Math.max(1, layout.size());
    }

    boolean requested() {
        return requested && !formed;
    }

    @Nullable
    BlockEntity entity(BlockPos pos) {
        // Picking a cached static mesh should not synchronously recreate a world for an unusual block shape.
        requested = true;
        return formed && level != null ? level.getBlockEntity(pos) : null;
    }
}
