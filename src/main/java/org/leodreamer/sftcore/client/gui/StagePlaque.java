package org.leodreamer.sftcore.client.gui;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.client.resource.TitlePanorama;
import org.leodreamer.sftcore.common.stage.PlayerStage;

import com.gregtechceu.gtceu.common.data.GTBlocks;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import com.mojang.blaze3d.systems.RenderSystem;
import com.simibubi.create.AllBlocks;
import mekanism.common.registries.MekanismBlocks;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@DataGenScanned
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class StagePlaque {

    @RegisterLanguage("Stage unlocked: %s!")
    private static final String UNLOCKED = "sftcore.stage.unlocked";
    @RegisterLanguage("New main menu background unlocked!")
    private static final String PANORAMA = "sftcore.stage.panorama";

    @RegisterLanguage("The river runs, the gears turn on.")
    private static final String MECHANICAL = "sftcore.stage.verse.mechanical";
    @RegisterLanguage("A thousand blows have forged this form.")
    private static final String STEEL = "sftcore.stage.verse.steel";
    @RegisterLanguage("Fire meets water. Industry stirs.")
    private static final String STEAM = "sftcore.stage.verse.steam";
    @RegisterLanguage("Thunder finds a home in copper wire.")
    private static final String LV = "sftcore.stage.verse.lv";
    @RegisterLanguage("Before dawn, a thousand windows glow.")
    private static final String MV = "sftcore.stage.verse.mv";
    @RegisterLanguage("Where no dust falls, we carve microns.")
    private static final String HV = "sftcore.stage.verse.hv";
    @RegisterLanguage("Matter parts and binds at our command.")
    private static final String EV = "sftcore.stage.verse.ev";
    @RegisterLanguage("The Second Industrial Revolution erupts.")
    private static final String IV = "sftcore.stage.verse.iv";
    @RegisterLanguage("Tonight, we are about to light a second sun.")
    private static final String LUV = "sftcore.stage.verse.luv";
    @RegisterLanguage("Beneath the black, a world of depths.")
    private static final String ZPM = "sftcore.stage.verse.zpm";
    @RegisterLanguage("A sea of stars lies in the unseen.")
    private static final String UV = "sftcore.stage.verse.uv";
    @RegisterLanguage("I still recall that wheel by the river.")
    private static final String UHV = "sftcore.stage.verse.uhv";

    /**
     * Texture from <a href="https://github.com/AHilyard/AdvancementPlaques">Advancement Plaques</a>
     * (© 2021 AHilyard，<a href="https://creativecommons.org/licenses/by-nc-nd/4.0/">CC BY-NC-ND 4.0</a>)
     */
    private static final ResourceLocation PLAQUES = SFTCore.id("textures/gui/plaques.png");
    private static final Component BACKGROUND_NOTICE = Component.translatable(PANORAMA);
    private static final int WIDTH = 256;
    private static final int HEIGHT = 32;
    private static final int DURATION_TICKS = 120;
    private static final int DURATION_WITH_BACKGROUND_TICKS = 180;

    @Nullable
    private static StagePlaque current;

    private final PlayerStage from;
    private final Component title;
    private final Component verse;
    private final ItemStack icon;
    private final boolean newBackground;
    private float ticks;

    private StagePlaque(PlayerStage from, PlayerStage to) {
        this.from = from;
        title = Component.translatable(UNLOCKED, to.getLabel().copy().withColor(ink(to)));
        var badge = badgeFor(to);
        verse = Component.translatable(badge.verse());
        icon = new ItemStack(badge.icon());
        newBackground = TitlePanorama.forStage(from) != TitlePanorama.forStage(to);
    }

    private static int ink(PlayerStage stage) {
        // Preserve the tier hue while keeping pale voltage colors readable on parchment.
        return FastColor.ARGB32.lerp(0.55F, stage.getColor(), 0x24170D);
    }

    public static void onStageChanged(PlayerStage from, PlayerStage to) {
        Minecraft.getInstance().getSoundManager().play(
            SimpleSoundInstance.forUI(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F)
        );
        if (current != null && current.ticks == 0) {
            from = current.from;
        }
        current = to.compareTo(from) > 0 ? new StagePlaque(from, to) : null;
    }

    public static void clear() {
        current = null;
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        if (current == null) {
            return;
        }
        var client = Minecraft.getInstance();
        if (client.screen != null || client.options.hideGui || !client.isWindowActive() || client.isPaused()) {
            return;
        }
        current.ticks += Math.min(2, delta.getRealtimeDeltaTicks());
        float remaining = (current.newBackground ? DURATION_WITH_BACKGROUND_TICKS : DURATION_TICKS) - current.ticks;
        if (remaining <= 0) {
            clear();
            return;
        }
        current.draw(graphics, remaining);
    }

    private void draw(GuiGraphics graphics, float remaining) {
        var pose = graphics.pose();
        pose.pushPose();
        float slide = 1 - Mth.clamp(Math.min(ticks, remaining) / 8, 0, 1);
        pose.translate((float) (graphics.guiWidth() - WIDTH) / 2, Math.round(10 - 44 * slide * slide), 0);
        RenderSystem.enableBlend();
        graphics.blit(PLAQUES, 0, 0, 0, newBackground ? 2 * HEIGHT : HEIGHT, WIDTH, HEIGHT);
        RenderSystem.disableBlend();

        pose.pushPose();
        pose.translate(4, 4, 0);
        pose.scale(1.5F, 1.5F, 1);
        graphics.renderItem(icon, 0, 0);
        pose.popPose();

        drawLine(graphics, title, 5, 1.5F, 0xFF2E2016);
        float fade = newBackground ? Mth.clamp((ticks - DURATION_WITH_BACKGROUND_TICKS / 2F) / 6, -1, 1) : -1;
        int alpha = Math.round(Math.abs(fade) * 255);
        if (alpha > 3) {
            boolean showBackground = fade > 0;
            drawLine(
                graphics, showBackground ? BACKGROUND_NOTICE : verse, 19, 1,
                (alpha << 24) | (showBackground ? 0x713A0A : 0x483423)
            );
        }
        pose.popPose();
    }

    private static void drawLine(GuiGraphics graphics, Component line, int y, float scale, int color) {
        var font = Minecraft.getInstance().font;
        int width = font.width(line);
        scale = Math.min(scale, 210F / Math.max(1, width));
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(144, y, 0);
        pose.scale(scale, scale, 1);
        graphics.drawString(font, line, -width / 2, 0, color, false);
        pose.popPose();
    }

    private record Badge(ItemLike icon, String verse) {}

    private static Badge badgeFor(PlayerStage stage) {
        return switch (stage) {
            case PRIMITIVE -> throw new IllegalArgumentException("The initial stage has no unlock plaque");
            case MECHANICAL -> new Badge(AllBlocks.ANDESITE_CASING.get(), MECHANICAL);
            case STEEL -> new Badge(MekanismBlocks.STEEL_CASING.get(), STEEL);
            case STEAM -> new Badge(GTBlocks.CASING_BRONZE_BRICKS.get(), STEAM);
            case LV -> new Badge(GTBlocks.MACHINE_CASING_LV.get(), LV);
            case MV -> new Badge(GTBlocks.MACHINE_CASING_MV.get(), MV);
            case HV -> new Badge(GTBlocks.MACHINE_CASING_HV.get(), HV);
            case EV -> new Badge(GTBlocks.MACHINE_CASING_EV.get(), EV);
            case IV -> new Badge(GTBlocks.MACHINE_CASING_IV.get(), IV);
            case LuV -> new Badge(GTBlocks.MACHINE_CASING_LuV.get(), LUV);
            case ZPM -> new Badge(GTBlocks.MACHINE_CASING_ZPM.get(), ZPM);
            case UV -> new Badge(GTBlocks.MACHINE_CASING_UV.get(), UV);
            case UHV -> new Badge(GTBlocks.MACHINE_CASING_UHV.get(), UHV);
        };
    }
}
