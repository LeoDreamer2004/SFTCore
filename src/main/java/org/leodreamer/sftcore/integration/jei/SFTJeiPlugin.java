package org.leodreamer.sftcore.integration.jei;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.resources.ResourceLocation;

import lombok.Getter;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import org.jetbrains.annotations.Nullable;

@JeiPlugin
public class SFTJeiPlugin implements IModPlugin {

    @Getter
    private static @Nullable IJeiRuntime runtime;

    @Override
    public ResourceLocation getPluginUid() {
        return SFTCore.id("jei");
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration
            .addUniversalRecipeTransferHandler(new PatternItemTransferHandler(registration.getTransferHelper()));
        registration
            .addUniversalRecipeTransferHandler(new PatternEncodingTransferHandler(registration.getTransferHelper()));
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        SFTJeiPlugin.runtime = runtime;
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }
}
