package org.leodreamer.sftcore.integration.jei;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.integration.jei.multiblock.MultiblockCategory;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;

import appeng.client.gui.me.items.PatternEncodingTermScreen;
import lombok.Getter;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@JeiPlugin
public class SFTJeiPlugin implements IModPlugin {

    @Getter
    private static @Nullable IJeiRuntime runtime;

    @Override
    public ResourceLocation getPluginUid() {
        return SFTCore.id("jei");
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGenericGuiContainerHandler(
            PatternEncodingTermScreen.class, new IGuiContainerHandler<PatternEncodingTermScreen<?>>() {

                @Override
                public List<Rect2i> getGuiExtraAreas(PatternEncodingTermScreen<?> screen) {
                    return screen.getExclusionZones();
                }
            }
        );
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addUniversalRecipeTransferHandler(new ModularTransferHandler(registration.getTransferHelper()));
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
        MultiblockCategory.clearPreviews();
        DeferredTooltipSearch.clear();
        JeiMeCache.clear();
    }
}
