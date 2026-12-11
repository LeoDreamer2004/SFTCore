package org.leodreamer.sftcore.api.gui.chemical;

import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.mojang.blaze3d.systems.RenderSystem;
import me.ramidzkh.mekae2.ae2.MekanismKey;
import mekanism.api.chemical.ChemicalStack;
import mekanism.client.gui.GuiUtils;
import mekanism.client.render.MekanismRenderer;
import mekanism.common.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class ChemicalGuiHelper {

    private ChemicalGuiHelper() {}

    public static void drawChemical(GuiGraphics graphics, @Nullable ChemicalStack chemical, int x, int y) {
        drawChemical(graphics, chemical, x, y, 16, 16);
    }

    public static void drawChemical(
        GuiGraphics graphics, @Nullable ChemicalStack chemical, int x, int y, int width, int height
    ) {
        if (chemical == null || chemical.isEmpty() || width <= 0 || height <= 0) {
            return;
        }

        RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        var sprite = MekanismRenderer.getChemicalTexture(chemical);
        MekanismRenderer.color(graphics, chemical);
        GuiUtils.drawTiledSprite(
            graphics,
            x,
            y + height,
            0,
            width,
            height,
            sprite,
            16,
            16,
            100,
            GuiUtils.TilingDirection.UP_RIGHT,
            true
        );
        MekanismRenderer.resetColor(graphics);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public static void drawAmountOverlay(GuiGraphics graphics, long amount, int x, int y) {
        // format amount
        String text = FormattingUtil.formatBuckets(amount);
        var font = Minecraft.getInstance().font;
        if (font.width(text) > 32) {
            text = FormattingUtil.formatNumberReadable(amount, true, FormattingUtil.DECIMAL_FORMAT_1F, "B");
        }
        if (font.width(text) > 32) {
            text = FormattingUtil.formatNumberReadable(amount, true, FormattingUtil.DECIMAL_FORMAT_0F, "B");
        }

        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 400);
        graphics.pose().scale(0.5F, 0.5F, 1.0F);
        int textX = (x + 16) * 2 - font.width(text);
        int textY = (y + 16) * 2 - font.lineHeight;
        graphics.drawString(font, text, textX, textY, 0xFFFFFF, true);
        graphics.pose().popPose();
    }

    public static ChemicalStack getChemicalStack(@Nullable GenericStack stack) {
        if (!isChemical(stack)) {
            return ChemicalStack.EMPTY;
        }
        var key = (MekanismKey) stack.what();
        return key.withAmount(stack.amount());
    }

    public static boolean isChemical(@Nullable GenericStack stack) {
        return stack != null && isChemical(stack.what());
    }

    public static boolean isChemical(@Nullable AEKey key) {
        return key instanceof MekanismKey;
    }

    @Nullable
    public static MekanismKey getChemicalKey(@Nullable ChemicalStack chemical) {
        if (chemical == null || chemical.isEmpty()) {
            return null;
        }
        return MekanismKey.of(chemical);
    }

    public static ChemicalStack getContainedChemical(ItemStack stack) {
        var handler = stack.getCapability(Capabilities.CHEMICAL.item());
        if (handler != null) {
            for (int i = 0; i < handler.getChemicalTanks(); i++) {
                var chemical = handler.getChemicalInTank(i);
                if (!chemical.isEmpty()) {
                    return chemical.copy();
                }
            }
        }
        return ChemicalStack.EMPTY;
    }

    public static void renderTooltip(GuiGraphics graphics, @Nullable GenericStack stack, int mouseX, int mouseY) {
        var chemical = getChemicalStack(stack);
        if (chemical.isEmpty()) {
            return;
        }
        graphics.renderComponentTooltip(
            Minecraft.getInstance().font,
            List.of(
                chemical.getTextComponent(),
                Component.literal("x" + String.format("%,d", chemical.getAmount())).withStyle(ChatFormatting.GRAY)
            ),
            mouseX,
            mouseY
        );
    }
}
