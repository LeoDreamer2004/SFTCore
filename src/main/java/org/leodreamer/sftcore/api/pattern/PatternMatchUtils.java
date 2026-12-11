package org.leodreamer.sftcore.api.pattern;

import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PatternMatchUtils {

    private PatternMatchUtils() {}

    public static boolean matchesDemolitionPredicate(Block currentBlock, MultiPredicate predicate) {
        for (var subPredicate : predicate.expand()) {
            if (
                matchesDemolitionCandidates(
                    currentBlock,
                    subPredicate.getCandidates().stream().map(info -> info.getBlockState().getBlock())
                        .toArray(Block[]::new)
                )
            ) {
                return true;
            }
        }
        return false;
    }

    public static boolean matchesDemolitionCandidates(Block currentBlock, @Nullable Block[] candidates) {
        if (candidates == null || candidates.length == 0) {
            return false;
        }
        String currentCategory = TerminalBlockCategories.getCategory(currentBlock);
        for (var candidate : candidates) {
            if (candidate == currentBlock) {
                return true;
            }
            if (currentCategory != null && currentCategory.equals(TerminalBlockCategories.getCategory(candidate))) {
                return true;
            }
        }
        return false;
    }

    public static void forceRemoveBlock(Level level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos)) {
            return;
        }
        var chunk = level.getChunkAt(pos);
        int y = pos.getY();
        int sectionIndex = chunk.getSectionIndex(y);
        var section = chunk.getSections()[sectionIndex];
        if (section.hasOnlyAir()) {
            return;
        }
        int localX = pos.getX() & 15;
        int localY = y & 15;
        int localZ = pos.getZ() & 15;
        var oldState = section.getBlockState(localX, localY, localZ);
        if (oldState.isAir()) {
            return;
        }
        section.setBlockState(localX, localY, localZ, Blocks.AIR.defaultBlockState());
        oldState.onRemove(level, pos, Blocks.AIR.defaultBlockState(), false);
        if (oldState.hasBlockEntity()) {
            level.removeBlockEntity(pos);
        }
        chunk.setUnsaved(true);
    }
}
