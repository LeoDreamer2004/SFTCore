package org.leodreamer.sftcore.integration.ae2.gui;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.lang.MixinTooltips;
import org.leodreamer.sftcore.integration.ae2.feature.ISendToAssemblyMatrix;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import appeng.client.gui.widgets.ITooltip;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class AutoUploadButton extends Button implements ITooltip {

    private static final ResourceLocation ENABLED = SFTCore.id("auto_upload_enabled");
    private static final ResourceLocation DISABLED = SFTCore.id("auto_upload_disabled");
    private static final List<Component> TOOLTIP_ON = List.of(
        Component.translatable(MixinTooltips.SEND_TO_ASSEMBLY_MATRIX_ON),
        Component.translatable(MixinTooltips.SEND_TO_ASSEMBLY_MATRIX_DESC_ENABLED)
    );
    private static final List<Component> TOOLTIP_OFF = List.of(
        Component.translatable(MixinTooltips.SEND_TO_ASSEMBLY_MATRIX_OFF),
        Component.translatable(MixinTooltips.SEND_TO_ASSEMBLY_MATRIX_DESC_DISABLED)
    );

    private final ISendToAssemblyMatrix menu;

    public AutoUploadButton(ISendToAssemblyMatrix menu) {
        super(
            0, 0, 8, 8, Component.empty(),
            button -> menu.sftcore$setTransferToMatrix(!menu.sftcore$getTransferToMatrix()), DEFAULT_NARRATION
        );
        this.menu = menu;
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        var sprite = menu.sftcore$getTransferToMatrix() ? ENABLED : DISABLED;
        guiGraphics.blitSprite(sprite, getX(), getY(), 20, width, height);
    }

    @Override
    public List<Component> getTooltipMessage() {
        return menu.sftcore$getTransferToMatrix() ? TOOLTIP_ON : TOOLTIP_OFF;
    }

    @Override
    public Rect2i getTooltipArea() {
        return new Rect2i(getX(), getY(), width, height);
    }

    @Override
    public boolean isTooltipAreaVisible() {
        return visible;
    }
}
