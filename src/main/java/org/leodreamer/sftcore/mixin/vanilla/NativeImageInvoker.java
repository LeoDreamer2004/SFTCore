package org.leodreamer.sftcore.mixin.vanilla;

import com.mojang.blaze3d.platform.NativeImage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(NativeImage.class)
public interface NativeImageInvoker {

    @Invoker("<init>")
    static NativeImage sftcore$create(
        NativeImage.Format format, int width, int height, boolean useStbFree, long pixels
    ) {
        throw new AssertionError();
    }
}
