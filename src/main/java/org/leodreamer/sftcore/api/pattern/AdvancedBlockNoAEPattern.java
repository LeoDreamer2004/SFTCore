package org.leodreamer.sftcore.api.pattern;

import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.IBlockPattern;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class AdvancedBlockNoAEPattern extends AdvancedBlockPattern {

    protected AdvancedBlockNoAEPattern(BlockPattern pattern) {
        super(pattern);
    }

    @Nullable
    public static AdvancedBlockNoAEPattern getAdvancedBlockPattern(IBlockPattern blockPattern) {
        if (blockPattern instanceof BlockPattern pattern) {
            return new AdvancedBlockNoAEPattern(pattern);
        }
        return null;
    }
}
