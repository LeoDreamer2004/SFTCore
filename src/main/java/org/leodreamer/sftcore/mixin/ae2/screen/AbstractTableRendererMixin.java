package org.leodreamer.sftcore.mixin.ae2.screen;

import org.leodreamer.sftcore.integration.ae2.gui.ProcessingOverlay;
import org.leodreamer.sftcore.integration.ae2.progress.ProcessingStatus;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.me.crafting.AbstractTableRenderer;
import appeng.menu.me.crafting.CraftingStatusEntry;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(value = AbstractTableRenderer.class, remap = false)
public abstract class AbstractTableRendererMixin {

    @Shadow
    @Final
    protected AEBaseScreen<?> screen;

    @Unique
    private List<ProcessingStatus.Cycle> sftcore$cycles(Object entry) {
        if (
            entry instanceof CraftingStatusEntry status && status.getActiveAmount() > 0 &&
                screen.getMenu() instanceof ProcessingStatus.View view
        ) {
            return view.sftcore$processingStatus().entries().getOrDefault(status.getSerial(), List.of());
        }
        return List.of();
    }

    // Use AE2's cell bounds and respect its colored crafting status setting.
    @WrapOperation(
        method = "render",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V", ordinal = 0)
    )
    private void sftcore$drawProgress(
        GuiGraphics graphics, int left, int top, int right, int bottom, int color,
        Operation<Void> original, @Local(ordinal = 0) Object entry
    ) {
        original.call(graphics, left, top, right, bottom, color);
        var cycles = sftcore$cycles(entry);
        if (!cycles.isEmpty()) {
            ProcessingOverlay.draw(graphics, left, top, right, bottom, cycles);
        }
    }

    @ModifyExpressionValue(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lappeng/client/gui/me/crafting/AbstractTableRenderer;getEntryTooltip(Ljava/lang/Object;)Ljava/util/List;"
        )
    )
    private List<Component> sftcore$machineDetails(List<Component> lines, @Local(ordinal = 0) Object entry) {
        ProcessingOverlay.appendTooltip(lines, sftcore$cycles(entry));
        return lines;
    }
}
