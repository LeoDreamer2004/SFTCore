package org.leodreamer.sftcore.mixin.gregtech.machine;

import com.gregtechceu.gtceu.common.mui.GTMultiblockTextUtil;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = GTMultiblockTextUtil.class, remap = false)
public class GTMultiblockTextUtilMixin {

    @Redirect(
        // The formatter runs in the tooltip builder's lambda; do not depend on its generated index.
        method = "/^lambda\\$buildEutHoverTooltip\\$/",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/utils/FormattingUtil;formatNumbers(J)Ljava/lang/String;"
        ), remap = false
    )
    private static String sftcore$formatEnergy(long number) {
        return FormattingUtil.formatNumberReadable(number);
    }
}
