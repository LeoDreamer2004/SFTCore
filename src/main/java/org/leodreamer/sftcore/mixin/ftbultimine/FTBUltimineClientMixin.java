package org.leodreamer.sftcore.mixin.ftbultimine;

import org.leodreamer.sftcore.integration.ftbultimine.VeinOutline;

import net.minecraft.core.BlockPos;

import dev.ftb.mods.ftbultimine.client.CachedEdge;
import dev.ftb.mods.ftbultimine.client.FTBUltimineClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = FTBUltimineClient.class, remap = false)
public abstract class FTBUltimineClientMixin {

    @Shadow
    private List<BlockPos> shapeBlocks;
    @Shadow
    private BlockPos cachedPos;
    @Shadow
    private List<CachedEdge> cachedEdges;

    @Inject(method = "updateEdges", at = @At("HEAD"), cancellable = true)
    private void sftcore$buildOutline(CallbackInfo ci) {
        if (cachedEdges == null && !shapeBlocks.isEmpty()) {
            cachedPos = shapeBlocks.getFirst();
            cachedEdges = VeinOutline.build(shapeBlocks, cachedPos);
            ci.cancel();
        }
    }
}
