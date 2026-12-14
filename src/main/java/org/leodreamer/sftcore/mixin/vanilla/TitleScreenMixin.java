package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import com.mojang.blaze3d.systems.RenderSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {

    @Unique
    private static final ResourceLocation SFTCORE_LOGO = ResourceLocation.fromNamespaceAndPath(
        SFTCore.MOD_ID, "textures/gui/title/logo.png"
    );

    @Unique
    private static int sftcore$splashY(GuiGraphics graphics) {
        // TitleScreen places the first menu button at height / 4 + 32.
        return graphics.guiHeight() / 4 + 32 - 16;
    }

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/LogoRenderer;renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IF)V"
        )
    )
    private void sftcore$renderLogo(LogoRenderer renderer, GuiGraphics graphics, int screenWidth, float alpha) {
        int splashY = sftcore$splashY(graphics);
        // The 3:1 texture can extend past the top edge by 6 px within its transparent padding.
        int height = Math.min(128, Math.min((screenWidth - 24) / 3, splashY + 8));
        int width = height * 3;
        int x = (screenWidth - width) / 2;
        int y = (splashY - height) / 2 - 2;

        graphics.setColor(1, 1, 1, alpha);
        RenderSystem.enableBlend();
        graphics.blit(SFTCORE_LOGO, x, y, 0f, 0f, width, height, width, height);
        graphics.setColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
    }

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/SplashRenderer;render(Lnet/minecraft/client/gui/GuiGraphics;ILnet/minecraft/client/gui/Font;I)V"
        )
    )
    private void sftcore$renderSplash(
        SplashRenderer renderer, GuiGraphics graphics, int screenWidth, Font font, int alpha
    ) {
        String splash = ((SplashRendererAccessor) renderer).sftcore$getSplash();
        float pulse = 1 - 0.05f * Math.abs(Mth.sin(Util.getMillis() % 1000L * Mth.TWO_PI / 1000));
        float scale = Math.min(1.25f, 240f / Math.max(1, font.width(splash))) * pulse;
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(screenWidth / 2f, sftcore$splashY(graphics), 0);
        pose.scale(scale, scale, 1);
        graphics.drawCenteredString(font, splash, 0, 0, 0xFFFF00 | alpha);
        pose.popPose();
    }
}
