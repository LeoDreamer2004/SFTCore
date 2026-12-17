package org.leodreamer.sftcore.mixin.rechiseled;

import org.leodreamer.sftcore.common.config.SFTStartupConfig;
import org.leodreamer.sftcore.integration.IntegrateMods;
import org.leodreamer.sftcore.integration.rechiseled.RechiseledPackResources;

import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PathPackResources;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.file.Path;

@Pseudo
@Mixin(PathPackResources.PathResourcesSupplier.class)
public abstract class PathResourcesSupplierMixin {

    @Shadow
    @Final
    private Path content;

    @Inject(method = "openPrimary", at = @At("HEAD"), cancellable = true)
    private void sftcore$filterShapes(PackLocationInfo location, CallbackInfoReturnable<PackResources> cir) {
        if (
            ("mod/" + IntegrateMods.RECHISELED).equals(location.id()) &&
                !SFTStartupConfig.ENABLE_RECHISELED_STAIRS_AND_SLABS.getAsBoolean()
        ) {
            cir.setReturnValue(new RechiseledPackResources(location, content));
        }
    }
}
