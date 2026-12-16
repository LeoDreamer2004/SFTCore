package org.leodreamer.sftcore.mixin.balm;

import net.minecraft.client.resources.model.ModelManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelManager.class)
public abstract class ModelManagerMixin {

    @Inject(method = "apply", at = @At("TAIL"))
    private void sftcore$releaseBakeTextures(CallbackInfo ci) {
        // All BakingCompleted listeners have run. Only the getter retains the temporary atlas preparations.
        var manager = (ModelManager) (Object) this;
        if (NeoForgeBalmModelsAccessor.sftcore$getModelBakery() == manager.getModelBakery()) {
            NeoForgeBalmModelsAccessor.sftcore$setTextureGetter(null);
        }
    }
}
