package org.leodreamer.sftcore.integration.ponder.api.gregtech;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;

import com.gregtechceu.gtceu.api.block.property.GTBlockStateProperties;
import com.gregtechceu.gtceu.api.blockentity.PipeBlockEntity;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.annotation.ParametersAreNonnullByDefault;

/** Builds the visible pipe connections and the corresponding animation paths from the same waypoints. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PonderPipeNetwork {

    private final Block pipe;
    private final Map<BlockPos, Integer> ports = new HashMap<>();
    private final Set<BlockPos> placed = new HashSet<>();

    public PonderPipeNetwork(Block pipe) {
        this.pipe = pipe;
    }

    /** The endpoints are inventories or tanks. Only the intervening blocks become pipes. */
    public PonderPipeFlow route(BlockPos source, BlockPos... stops) {
        var path = new ArrayList<BlockPos>();
        path.add(source);
        var pos = source;
        for (var stop : stops) {
            var delta = stop.subtract(pos);
            var direction = Direction.getNearest(delta.getX(), delta.getY(), delta.getZ());
            int distance = pos.distManhattan(stop);
            if (!pos.relative(direction, distance).equals(stop)) {
                throw new IllegalArgumentException("Pipe segments must follow a single axis");
            }
            for (int i = 0; i < distance; i++) {
                pos = pos.relative(direction);
                path.add(pos);
            }
        }
        if (path.size() < 3) {
            throw new IllegalArgumentException("A route needs at least one pipe between its endpoints");
        }
        for (int i = 1; i < path.size() - 1; i++) {
            var center = path.get(i);
            int mask = port(center, path.get(i - 1)) | port(center, path.get(i + 1));
            ports.merge(center, mask, (existing, added) -> existing | added);
        }
        return new PonderPipeFlow(path.stream().map(Vec3::atCenterOf).toList());
    }

    private static int port(BlockPos pos, BlockPos neighbor) {
        var step = neighbor.subtract(pos);
        return 1 << Direction.getNearest(step.getX(), step.getY(), step.getZ()).ordinal();
    }

    public void show(SFTSceneBuilder scene, SceneBuildingUtil util) {
        var added = ports.keySet().stream().filter(placed::add).map(util.select()::position)
            .reduce(Selection::add);
        added.ifPresent(selection -> scene.world().setBlocks(selection, pipe.defaultBlockState()));
        updateConnections(scene);
        added.ifPresent(selection -> scene.world().showSection(selection, Direction.DOWN));
    }

    public void setActive(SFTSceneBuilder scene, boolean active) {
        for (var pos : placed) {
            scene.world().modifyBlock(pos, state -> state.setValue(GTBlockStateProperties.ACTIVE, active));
        }
    }

    public void setConnected(SFTSceneBuilder scene, BlockPos pos, Direction side, boolean connected) {
        setPort(pos, side, connected);
        setPort(pos.relative(side), side.getOpposite(), connected);
        updateConnections(scene);
    }

    private void setPort(BlockPos pos, Direction side, boolean connected) {
        int bit = 1 << side.ordinal();
        ports.computeIfPresent(pos, (key, mask) -> connected ? mask | bit : mask & ~bit);
    }

    private void updateConnections(SFTSceneBuilder scene) {
        // Later edits to this network must not change a previous keyframe when the scene replays.
        ports.forEach(
            (pos, mask) -> scene.world().modifyBlockEntity(
                pos, PipeBlockEntity.class,
                entity -> entity.setConnections(mask)
            )
        );
        scene.addInstruction(ponder -> ponder.forEach(WorldSectionElement.class, WorldSectionElement::queueRedraw));
    }

    public void blockInput(SFTSceneBuilder scene, BlockPos pos, Direction side, boolean blocked) {
        int bit = 1 << side.ordinal();
        scene.world().modifyBlockEntity(pos, PipeBlockEntity.class, entity -> {
            int mask = entity.getBlockedConnections();
            entity.setBlockedConnections(blocked ? mask | bit : mask & ~bit);
        });
        scene.addInstruction(ponder -> ponder.forEach(WorldSectionElement.class, WorldSectionElement::queueRedraw));
    }
}
