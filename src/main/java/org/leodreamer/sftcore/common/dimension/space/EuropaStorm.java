package org.leodreamer.sftcore.common.dimension.space;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.SFTDimensions;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** World game time is saved and synchronized even with a fixed sun or daylight cycle disabled. */
@DataGenScanned
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class EuropaStorm {

    public static final int PERIOD = 6_000;
    private static final int PEAK_START = 4_800;
    private static final int PEAK_END = 5_800;
    private static final int RAMP = 200;
    private static final float BACKGROUND = 0.25F;

    @RegisterLanguage("Jovian magnetic storm  16–20 T")
    private static final String ALERT = "sftcore.europa.storm.peak";
    @RegisterLanguage("Magnetic field stabilized")
    private static final String CLEAR = "sftcore.europa.storm.clear";

    private EuropaStorm() {}

    public static boolean isPeak(long gameTime) {
        int tick = Math.floorMod(gameTime, PERIOD);
        return tick >= PEAK_START && tick < PEAK_END;
    }

    /** Visual and physical envelope, including a short buildup and decay around the peak. */
    public static float intensity(long gameTime) {
        int tick = Math.floorMod(gameTime, PERIOD);
        float t = Mth.clamp(1.0F + Math.min(tick - PEAK_START, PEAK_END - tick) / (float) RAMP, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    public static float fieldTesla(long gameTime) {
        float peak = 18.0F + 2.0F * Mth.sin(Math.floorMod(gameTime, 400) * Mth.TWO_PI / 400);
        return Mth.lerp(intensity(gameTime), BACKGROUND, peak);
    }

    @SubscribeEvent
    public static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != SFTDimensions.EUROPA) {
            return;
        }
        int tick = Math.floorMod(level.getGameTime(), PERIOD);
        if (tick == PEAK_START || tick == 0) {
            level.players().forEach(player -> notify(player, tick == PEAK_START));
        }
    }

    @SubscribeEvent
    public static void enter(PlayerEvent.PlayerChangedDimensionEvent event) {
        notifyOnArrival(event);
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        notifyOnArrival(event);
    }

    private static void notifyOnArrival(PlayerEvent event) {
        if (
            event.getEntity() instanceof ServerPlayer player && player.level().dimension() == SFTDimensions.EUROPA &&
                isPeak(player.level().getGameTime())
        ) {
            notify(player, true);
        }
    }

    private static void notify(ServerPlayer player, boolean peak) {
        player.displayClientMessage(
            Component.translatable(peak ? ALERT : CLEAR)
                .withStyle(peak ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.AQUA),
            true
        );
    }
}
