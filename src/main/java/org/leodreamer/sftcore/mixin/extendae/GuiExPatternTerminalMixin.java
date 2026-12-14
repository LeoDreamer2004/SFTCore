package org.leodreamer.sftcore.mixin.extendae;

import org.leodreamer.sftcore.client.gui.RainbowBorder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;

import com.glodblock.github.extendedae.client.gui.GuiExPatternTerminal;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = GuiExPatternTerminal.class, remap = false)
public abstract class GuiExPatternTerminalMixin {

    @Shadow
    @Final
    private static Rect2i HIGHLIGHT_BBOX;

    @WrapWithCondition(
        method = "drawFG",
        at = @At(
            value = "INVOKE",
            target = "Lcom/glodblock/github/extendedae/client/gui/GuiExPatternTerminal;blit(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/client/renderer/Rect2i;)V"
        )
    )
    private boolean sftcore$highlightMatchingPattern(
        GuiExPatternTerminal<?> screen, GuiGraphics guiGraphics, int offsetX, int offsetY, Rect2i srcRect
    ) {
        if (srcRect != HIGHLIGHT_BBOX) {
            return true;
        }
        RainbowBorder.draw(guiGraphics, offsetX, offsetY, srcRect.getWidth(), srcRect.getHeight());
        return false;
    }
}
