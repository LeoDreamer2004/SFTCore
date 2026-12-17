package org.leodreamer.sftcore.mixin.xaero;

import org.leodreamer.sftcore.integration.xaero.XaeroHudCache;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import xaero.common.events.ModClientEvents;

@Pseudo
@Mixin(value = ModClientEvents.class, remap = false)
public abstract class ModClientEventsMixin {

    @Unique
    private final XaeroHudCache sftcore$cache = new XaeroHudCache();

    @WrapMethod(method = "handleRenderModOverlay")
    private void sftcore$renderOverlay(GuiGraphics guiGraphics, DeltaTracker deltaTracker, Operation<Void> original) {
        sftcore$cache.render(() -> original.call(guiGraphics, deltaTracker));
    }
}
