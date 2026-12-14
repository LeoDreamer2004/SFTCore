package org.leodreamer.sftcore.mixin.gregtech.machine;

import org.leodreamer.sftcore.api.feature.IMultiblockUpdateCache;

import com.gregtechceu.gtceu.api.multiblock.MultiblockWorldSavedData;
import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = MultiblockWorldSavedData.class, remap = false)
public abstract class MultiblockWorldSavedDataMixin implements IMultiblockUpdateCache {

    @Shadow
    @Final
    public Map<BlockPos, Set<PatternState>> mapping;
    @Shadow
    @Final
    public Map<ChunkPos, Set<PatternState>> chunkPosMapping;

    @Unique
    private final Map<PatternState, ChunkIndex> sftcore$chunks = new IdentityHashMap<>();
    @Unique
    private final Object2LongOpenHashMap<BlockPos> sftcore$checkedControllers = new Object2LongOpenHashMap<>();

    /**
     * @author LeoDreamer
     * @reason Index each structure once per occupied chunk, rather than once per block.
     */
    @Overwrite
    public void addMapping(PatternState pattern) {
        var chunks = new LongOpenHashSet();
        for (long pos : pattern.getCache().keySet()) {
            chunks.add(ChunkPos.asLong(BlockPos.getX(pos) >> 4, BlockPos.getZ(pos) >> 4));
        }
        var controller = pattern.getControllerPos();
        var previous = sftcore$chunks.get(pattern);
        boolean changed = previous == null || !Objects.equals(previous.controller(), controller) ||
            !previous.chunks().equals(chunks);
        if (previous != null && changed) {
            sftcore$removeIndex(pattern, previous);
        }
        mapping.computeIfAbsent(controller, ignored -> new HashSet<>()).add(pattern);
        if (changed) {
            for (long chunk : chunks) {
                chunkPosMapping.computeIfAbsent(new ChunkPos(chunk), ignored -> new HashSet<>()).add(pattern);
            }
            sftcore$chunks.put(pattern, new ChunkIndex(controller, chunks));
        }
    }

    /**
     * @author LeoDreamer
     * @reason Remove only this structure's controller and occupied chunks, not every loaded structure.
     */
    @Overwrite
    public void removeMapping(PatternState pattern) {
        var previous = sftcore$chunks.remove(pattern);
        if (previous != null) {
            sftcore$removeIndex(pattern, previous);
            return;
        }
        // Public upstream maps can also be populated without addMapping; keep that uncommon path correct.
        sftcore$removeController(pattern, pattern.getControllerPos());
        chunkPosMapping.values().removeIf(patterns -> {
            patterns.remove(pattern);
            return patterns.isEmpty();
        });
    }

    @Unique
    private void sftcore$removeIndex(PatternState pattern, ChunkIndex index) {
        sftcore$removeController(pattern, index.controller());
        for (long chunk : index.chunks()) {
            var pos = new ChunkPos(chunk);
            var patterns = chunkPosMapping.get(pos);
            if (patterns != null && patterns.remove(pattern) && patterns.isEmpty()) {
                chunkPosMapping.remove(pos);
            }
        }
    }

    @Unique
    private void sftcore$removeController(PatternState pattern, @Nullable BlockPos controller) {
        var patterns = mapping.get(controller);
        if (patterns != null && patterns.remove(pattern) && patterns.isEmpty()) {
            mapping.remove(controller);
        }
        if (controller != null && !mapping.containsKey(controller)) {
            sftcore$checkedControllers.removeLong(controller);
        }
    }

    @Override
    public boolean sftcore$beginStructureCheck(BlockPos controller, long version) {
        if (
            sftcore$checkedControllers.containsKey(controller) &&
                sftcore$checkedControllers.getLong(controller) == version
        ) {
            return false;
        }
        sftcore$checkedControllers.put(controller, version);
        return true;
    }

    @Unique
    private record ChunkIndex(@Nullable BlockPos controller, LongSet chunks) {}
}
