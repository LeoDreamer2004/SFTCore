package org.leodreamer.sftcore.mixin.mui;

import brachy.modularui.utils.math.SIPrefix;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = SIPrefix.class, remap = false)
public class SIPrefixMixin {

    @ModifyConstant(method = "<clinit>", constant = @Constant(doubleValue = Double.MIN_VALUE), require = 1)
    private static double sftcore$useFiniteInfinitesimalFactor(double value) {
        return Double.MIN_NORMAL;
    }
}
