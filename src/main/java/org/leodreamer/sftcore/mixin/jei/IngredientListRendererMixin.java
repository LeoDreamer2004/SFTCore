package org.leodreamer.sftcore.mixin.jei;

import org.leodreamer.sftcore.integration.jei.JeiCraftingMarks;

import net.minecraft.client.gui.GuiGraphics;

import mezz.jei.gui.overlay.ingredients.IngredientListRenderer;
import mezz.jei.gui.overlay.ingredients.IngredientListSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = IngredientListRenderer.class, remap = false)
public abstract class IngredientListRendererMixin {

    @Unique
    private final JeiCraftingMarks sftcore$marks = new JeiCraftingMarks();

    @Shadow
    public abstract List<IngredientListSlot> getAllSlots();

    @Inject(method = { "clear", "add", "set" }, at = @At("HEAD"))
    private void sftcore$invalidateMarks(CallbackInfo ci) {
        sftcore$marks.invalidate();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void sftcore$drawMarks(GuiGraphics guiGraphics, CallbackInfo ci) {
        sftcore$marks.draw(guiGraphics, getAllSlots());
    }
}
