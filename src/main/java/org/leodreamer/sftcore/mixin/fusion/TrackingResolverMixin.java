package org.leodreamer.sftcore.mixin.fusion;

import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Pseudo
@Mixin(targets = "com.supermartijn642.fusion.model.FusionBlockModelData$1", remap = false)
public abstract class TrackingResolverMixin {

    @Shadow
    @Final
    Map<ResourceLocation, UnbakedModel> resolved;

    @Inject(
        method = "apply(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/resources/model/UnbakedModel;",
        at = @At("RETURN")
    )
    private void sftcore$rememberResolvedModel(ResourceLocation identifier, CallbackInfoReturnable<UnbakedModel> cir) {
        // Populate Fusion's existing per-resolution cache only after successful resolution.
        resolved.putIfAbsent(identifier, cir.getReturnValue());
    }
}
