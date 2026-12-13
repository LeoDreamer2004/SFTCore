package org.leodreamer.sftcore.mixin.gregtech.client;

import com.gregtechceu.gtceu.client.bloom.BloomRenderer;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.util.profiling.ProfilerFiller;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = BloomRenderer.class, remap = false)
public interface BloomRendererInvoker {

    @Invoker("setupBloomShaderUniforms")
    static void sftcore$setupBloomShaderUniforms() {
        throw new AssertionError();
    }

    @Invoker("processPostEffect")
    static void sftcore$processPostEffect(float partialTicks, ProfilerFiller profiler) {
        throw new AssertionError();
    }
}
