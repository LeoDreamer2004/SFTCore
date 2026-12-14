package org.leodreamer.sftcore.integration.ftbultimine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import dev.ftb.mods.ftbultimine.client.CachedEdge;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import lombok.experimental.UtilityClass;

import java.util.ArrayList;
import java.util.List;

@UtilityClass
public class VeinOutline {

    private static final float INSET = 0.005F;

    public List<CachedEdge> build(List<BlockPos> blocks, BlockPos origin) {
        var edges = new ArrayList<CachedEdge>();
        var masks = new Long2IntOpenHashMap(blocks.size() * 4);
        collect(blocks, origin, edges, masks, Direction.EAST, Direction.UP, Direction.SOUTH);
        collect(blocks, origin, edges, masks, Direction.UP, Direction.SOUTH, Direction.EAST);
        collect(blocks, origin, edges, masks, Direction.SOUTH, Direction.EAST, Direction.UP);
        return edges;
    }

    private void collect(
        List<BlockPos> blocks, BlockPos origin, List<CachedEdge> edges, Long2IntOpenHashMap masks,
        Direction axis, Direction u, Direction v
    ) {
        // Each unit edge has four adjacent voxels. Record their occupancy in a four-bit mask.
        masks.clear();
        for (var block : blocks) {
            long pos = block.asLong();
            masks.addTo(pos, 1);
            masks.addTo(BlockPos.offset(pos, u), 2);
            masks.addTo(BlockPos.offset(pos, v), 4);
            masks.addTo(BlockPos.offset(BlockPos.offset(pos, u), v), 8);
        }
        var iterator = masks.long2IntEntrySet().fastIterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            int mask = entry.getIntValue();
            long start = entry.getLongKey();
            if (
                mask == 15 || mask == 3 || mask == 5 || mask == 10 || mask == 12 ||
                    masks.get(BlockPos.offset(start, axis.getOpposite())) == mask
            ) {
                continue;
            }
            int length = 1;
            long end = BlockPos.offset(start, axis);
            while (masks.get(end) == mask) {
                length++;
                end = BlockPos.offset(end, axis);
            }

            // Concave corners extend into the missing voxel. Diagonal contact leaves two such corners.
            boolean outer = Integer.bitCount(mask) == 1;
            int corners = outer ? mask : 15 ^ mask;
            while (corners != 0) {
                int bit = Integer.numberOfTrailingZeros(corners);
                float offset = outer ? -INSET : INSET;
                float du = (bit & 1) == 0 ? offset : -offset;
                float dv = (bit & 2) == 0 ? offset : -offset;
                float x = (BlockPos.getX(start) - origin.getX()) + du * u.getStepX() + dv * v.getStepX();
                float y = (BlockPos.getY(start) - origin.getY()) + du * u.getStepY() + dv * v.getStepY();
                float z = (BlockPos.getZ(start) - origin.getZ()) + du * u.getStepZ() + dv * v.getStepZ();
                edges.add(
                    new CachedEdge(
                        x - INSET * axis.getStepX(), y - INSET * axis.getStepY(), z - INSET * axis.getStepZ(),
                        x + (length + INSET) * axis.getStepX(), y + (length + INSET) * axis.getStepY(),
                        z + (length + INSET) * axis.getStepZ()
                    )
                );
                corners &= corners - 1;
            }
        }
    }
}
