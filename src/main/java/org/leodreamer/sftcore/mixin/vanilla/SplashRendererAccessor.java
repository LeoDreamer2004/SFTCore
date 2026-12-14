package org.leodreamer.sftcore.mixin.vanilla;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.components.SplashRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(SplashRenderer.class)
public interface SplashRendererAccessor {

    @Accessor("splash")
    String sftcore$getSplash();
}
