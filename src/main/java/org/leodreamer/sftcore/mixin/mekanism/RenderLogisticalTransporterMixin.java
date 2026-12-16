package org.leodreamer.sftcore.mixin.mekanism;

import mekanism.client.render.transmitter.RenderLogisticalTransporter;
import mekanism.common.content.network.transmitter.LogisticalTransporterBase;
import mekanism.common.content.transporter.TransporterStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collection;
import java.util.List;

@Mixin(value = RenderLogisticalTransporter.class, remap = false)
public abstract class RenderLogisticalTransporterMixin {

    // Leave the diversion transporter's redstone overlays intact.
    @Redirect(
        method = "render(Lmekanism/common/tile/transmitter/TileEntityLogisticalTransporterBase;" +
            "FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;" +
            "IILnet/minecraft/util/profiling/ProfilerFiller;)V",
        at = @At(
            value = "INVOKE",
            target = "Lmekanism/common/content/network/transmitter/LogisticalTransporterBase;getTransit()Ljava/util/Collection;"
        )
    )
    private Collection<TransporterStack> sftcore$hideItemsInTransit(LogisticalTransporterBase transporter) {
        return List.of();
    }
}
