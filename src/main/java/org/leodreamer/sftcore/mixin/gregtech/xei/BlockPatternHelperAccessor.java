package org.leodreamer.sftcore.mixin.gregtech.xei;

import com.gregtechceu.gtceu.api.multiblock.util.BlockPatternHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = BlockPatternHelper.class, remap = false)
public interface BlockPatternHelperAccessor {

    // populate() already expanded and rotated the pattern. getPredicateFromPos repeats both steps per block.
    @Accessor("flattenedBlockPattern")
    char[][][] sftcore$placedSymbols();
}
