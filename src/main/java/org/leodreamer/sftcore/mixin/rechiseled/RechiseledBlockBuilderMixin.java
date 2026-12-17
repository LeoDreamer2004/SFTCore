package org.leodreamer.sftcore.mixin.rechiseled;

import org.leodreamer.sftcore.common.config.SFTStartupConfig;
import org.leodreamer.sftcore.integration.IntegrateMods;

import com.supermartijn642.rechiseled.api.blocks.RechiseledBlockBuilder;
import com.supermartijn642.rechiseled.registration.RechiseledBlockBuilderImpl;
import com.supermartijn642.rechiseled.registration.RechiseledRegistrationImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(value = RechiseledBlockBuilderImpl.class, remap = false)
public abstract class RechiseledBlockBuilderMixin implements RechiseledBlockBuilder {

    @Unique
    private boolean sftcore$skipShapes;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void sftcore$checkOwner(RechiseledRegistrationImpl registration, String identifier, CallbackInfo ci) {
        // Other mods can use the same builder for their own blocks.
        sftcore$skipShapes = IntegrateMods.RECHISELED.equals(registration.getModid()) &&
            !SFTStartupConfig.ENABLE_RECHISELED_STAIRS_AND_SLABS.getAsBoolean();
    }

    // Cancel both overloads of each method so the consumers never receive a null builder.
    @Inject(method = "/^with(Stairs|Slabs)$/", at = @At("HEAD"), cancellable = true, require = 4)
    private void sftcore$skipShapeBuilder(CallbackInfoReturnable<RechiseledBlockBuilder> cir) {
        if (sftcore$skipShapes) {
            cir.setReturnValue(this);
        }
    }
}
