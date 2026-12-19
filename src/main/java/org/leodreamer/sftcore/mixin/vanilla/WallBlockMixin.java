package org.leodreamer.sftcore.mixin.vanilla;

import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.google.common.collect.ImmutableMap;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Mixin(WallBlock.class)
public abstract class WallBlockMixin {

    @Unique
    private static final Map<List<Float>, Map<BlockState, VoxelShape>> sftcore$wallShapes = new ConcurrentHashMap<>();

    @WrapMethod(method = "makeShapes")
    private Map<BlockState, VoxelShape> sftcore$reuseWallShapes(
        float width, float depth, float postHeight, float minY, float low, float tall,
        Operation<Map<BlockState, VoxelShape>> original
    ) {
        // Create's palette walls are plain WallBlocks. Subclasses can define different state properties.
        var wall = (WallBlock) (Object) this;
        if (wall.getClass() != WallBlock.class) {
            return original.call(width, depth, postHeight, minY, low, tall);
        }

        var key = List.of(width, depth, postHeight, minY, low, tall);
        var template = sftcore$wallShapes.get(key);
        if (template == null) {
            var shapes = original.call(width, depth, postHeight, minY, low, tall);
            sftcore$wallShapes.putIfAbsent(key, shapes);
            return shapes;
        }

        // BlockState keys belong to the individual wall; only the geometry can be shared.
        var shapes = ImmutableMap.<BlockState, VoxelShape>builderWithExpectedSize(template.size());
        template.forEach((state, shape) -> shapes.put(wall.withPropertiesOf(state), shape));
        return shapes.build();
    }
}
