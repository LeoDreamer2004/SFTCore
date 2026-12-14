package org.leodreamer.sftcore.common.item.mekterminal.builder;

import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.api.*;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Basic interface for builder of mek multiblocks
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IMekMultiblockBuilder {

    ResourceLocation id();

    Block clickAt();

    BuildDimensions dimensions(MekTerminalData data);

    /**
     * The world pos of the origin block,
     * which means the coordinate with smallest X, Y, Z
     */
    BlockPos origin(BuildContext ctx, MekTerminalData data, BuildDimensions dimensions);

    /**
     * Relative positions to the origin
     * Default: origin ~ origin + (X,Y,Z)
     */
    default Iterable<RelativeBuildPos> positions(
        MekTerminalData data,
        BuildDimensions dimensions
    ) {
        var positions = new ArrayList<RelativeBuildPos>(dimensions.volume());

        for (int x = 0; x < dimensions.width(); x++) {
            for (int y = 0; y < dimensions.height(); y++) {
                for (int z = 0; z < dimensions.depth(); z++) {
                    positions.add(new RelativeBuildPos(x, y, z));
                }
            }
        }

        return positions;
    }

    /**
     * Get a concrete block candidate.
     * Return {@link PlacementCandidate#air()} if this position should be left empty.
     * The {@link InventorySnapshot} is virtual. Builders may consume it to avoid selecting
     * more variable candidates than the player actually has.
     */
    PlacementCandidate candidateFor(
        MekTerminalData data,
        BuildDimensions dimensions,
        RelativeBuildPos pos,
        InventorySnapshot inventory
    );

    default BuildPlan createPlan(BuildContext ctx, MekTerminalData data) {
        var dimensions = dimensions(data);
        var inventory = InventorySnapshot.of(ctx.player());
        var plan = new BuildPlan();

        var origin = origin(ctx, data, dimensions);
        for (var pos : positions(data, dimensions)) {
            var worldPos = pos.addTo(origin);
            if (!ctx.level().getBlockState(worldPos).isAir()) {
                continue; // only place blocks on air
            }

            var candidate = candidateFor(data, dimensions, pos, inventory);
            if (candidate.isAir()) {
                continue;
            }
            plan.add(candidate.toPlacement(worldPos));
        }

        return plan;
    }

    /**
     * Candidate used by the GUI preview.
     * Default behavior is identical to actual construction, except that the
     * inventory is treated as creative. Individual builders may override this
     * method if they need a more representative preview arrangement.
     */
    default PlacementCandidate previewCandidateFor(
        MekTerminalData data,
        BuildDimensions dimensions,
        RelativeBuildPos pos,
        InventorySnapshot creativeInventory
    ) {
        return candidateFor(
            data,
            dimensions,
            pos,
            creativeInventory
        );
    }

    /**
     * Generate a canonical preview using relative coordinates.
     */
    default Map<BlockPos, BlockState> previewStates(MekTerminalData data) {
        var dimensions = dimensions(data);
        var inventory = InventorySnapshot.creative();
        var states = new LinkedHashMap<BlockPos, BlockState>();

        for (var pos : positions(data, dimensions)) {
            var candidate = previewCandidateFor(
                data,
                dimensions,
                pos,
                inventory
            );

            if (candidate.isAir()) {
                continue;
            }

            states.put(
                new BlockPos(pos.x(), pos.y(), pos.z()),
                candidate.state()
            );
        }

        return states;
    }
}
