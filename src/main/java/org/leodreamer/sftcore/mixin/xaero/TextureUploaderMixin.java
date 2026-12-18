package org.leodreamer.sftcore.mixin.xaero;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import xaero.map.graphics.TextureUploadBenchmark;
import xaero.map.graphics.TextureUploader;

@Pseudo
@Mixin(value = TextureUploader.class, remap = false)
public abstract class TextureUploaderMixin {

    // Skip both glFinish barriers around normal uploads. Leave requestUpload's default budget intact.
    @WrapOperation(
        method = "uploadTextures",
        at = @At(
            value = "INVOKE",
            target = "Lxaero/map/graphics/TextureUploadBenchmark;isFinished(I)Z"
        ),
        require = 2
    )
    private boolean sftcore$skipNormalUploadBenchmark(
        TextureUploadBenchmark benchmark, int type, Operation<Boolean> original
    ) {
        return switch (type) {
            case TextureUploader.NORMAL, TextureUploader.SUBSEQUENT_NORMAL -> true;
            default -> original.call(benchmark, type);
        };
    }
}
