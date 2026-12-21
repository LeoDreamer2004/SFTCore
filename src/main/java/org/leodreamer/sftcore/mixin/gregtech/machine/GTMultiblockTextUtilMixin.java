package org.leodreamer.sftcore.mixin.gregtech.machine;

import com.gregtechceu.gtceu.common.mui.GTMultiblockTextUtil;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.MutableComponent;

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
            target = "Lcom/gregtechceu/gtceu/utils/lang/GTCommonComponents;euPerTick(J)Lnet/minecraft/network/chat/MutableComponent;"
        ), remap = false
    )
    private static MutableComponent sftcore$formatEnergy(long number) {
        return FormattingUtil.prepend("common.gtceu.eu_per_tick", FormattingUtil.formatNumberReadable(number));
    }
}
