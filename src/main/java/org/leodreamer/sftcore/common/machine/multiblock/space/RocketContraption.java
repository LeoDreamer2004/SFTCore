package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;
import org.leodreamer.sftcore.common.data.machine.misc.SpaceLayout;

import com.gregtechceu.gtceu.api.multiblock.util.PatternOrientation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.AABB;

import com.simibubi.create.api.contraption.ContraptionType;
import com.simibubi.create.content.contraptions.Contraption;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.HashSet;

/** Capture only the matched flight hardware. A glue search could take the tower or a neighbouring base. */
final class RocketContraption extends Contraption {

    private static final int ENGINE_HEIGHT = 6;
    private static final String AIRFRAME = "NVKUCFtGeQ";

    @Override
    public ContraptionType getType() {
        return CrewRocketEntity.CONTRAPTION.get();
    }

    @Override
    public boolean canBeStabilized(Direction face, BlockPos pos) {
        return false;
    }

    @Override
    public boolean assemble(Level level, BlockPos controller) {
        if (!(level.getBlockEntity(controller) instanceof LaunchComplexMachine pad) || !pad.isFormed()) {
            return false;
        }
        anchor = SpaceLayout.baseCenter(pad).above(ENGINE_HEIGHT);
        bounds = new AABB(BlockPos.ZERO);
        var layout = pad.getDefaultStructurePattern().getLevels().get(pad.getExpansionTier() - 1);
        var matched = pad.getDefaultPatternState().getCache();
        var parts = new ArrayList<BlockPos>();
        StructurePlan
            .forEachCell(layout, controller, PatternOrientation.of(pad), ignored -> 1, (pos, symbol, layer) -> {
                if (pos.getY() >= anchor.getY() && AIRFRAME.indexOf(symbol) >= 0) {
                    parts.add(pos.immutable());
                    if (symbol == 'Q') {
                        seats.add(pos.subtract(anchor));
                    }
                }
            });
        for (var pos : parts) {
            var info = matched.get(pos.asLong());
            var state = level.getBlockState(pos);
            if (info == null || !info.getBlockState().is(state.getBlock()) || state.hasBlockEntity() || state.isAir()) {
                return false;
            }
            addBlock(level, pos, Pair.of(new StructureBlockInfo(pos, state, null), null));
        }
        return seats.size() == 1 && blocks.containsKey(BlockPos.ZERO);
    }

    boolean canLaunch(ServerPlayer pilot) {
        var level = pilot.serverLevel();
        var columns = new HashSet<BlockPos>();
        for (var part : blocks.values()) {
            var local = part.pos();
            var pos = anchor.offset(local);
            if (
                !level.mayInteract(pilot, pos) ||
                    NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, part.state(), pilot)).isCanceled()
            ) {
                return false;
            }
            columns.add(local.atY(0));
        }
        // Check each swept column once, including the hollow tanks and passenger cabin.
        var cursor = new BlockPos.MutableBlockPos();
        for (var base : columns) {
            for (int y = 0; y < level.getMaxBuildHeight() - anchor.getY(); y++) {
                cursor.set(base.getX(), y, base.getZ());
                if (!blocks.containsKey(cursor) && !level.isEmptyBlock(cursor.move(anchor))) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Removing the first block invalidates the GTM pattern. Only use our detached snapshot from here on. */
    boolean release(Level level) {
        var removed = new ArrayList<StructureBlockInfo>();
        for (var part : blocks.values()) {
            var pos = anchor.offset(part.pos());
            if (
                level.getBlockState(pos) != part.state() ||
                    !level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS)
            ) {
                for (var old : removed) {
                    var previous = anchor.offset(old.pos());
                    if (level.isEmptyBlock(previous)) {
                        level.setBlockAndUpdate(previous, old.state());
                    }
                }
                return false;
            }
            removed.add(part);
        }
        return true;
    }
}
