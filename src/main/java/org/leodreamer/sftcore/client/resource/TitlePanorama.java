package org.leodreamer.sftcore.client.resource;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.config.SFTClientConfig;
import org.leodreamer.sftcore.common.stage.ClientStages;
import org.leodreamer.sftcore.common.stage.PlayerStage;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.resources.ResourceLocation;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
public enum TitlePanorama {

    RIVERCAMP("rivercamp/"),
    WORKSHOP(""),
    IRONWORKS("ironworks/"),
    RIVERSTEEL("riversteel/"),
    RIVERWORKS("riverworks/");

    private static final String BACKGROUND = "textures/gui/title/background/";
    private static volatile TitlePanorama active = forStage(ClientStages.getLastStage());
    private static volatile boolean preferResourcePack;

    private final Map<ResourceLocation, ResourceLocation> faces;

    TitlePanorama(String directory) {
        var textures = new HashMap<ResourceLocation, ResourceLocation>();
        for (int i = 0; i < 6; i++) {
            String name = "panorama_" + i;
            var original = ResourceLocation.withDefaultNamespace(BACKGROUND + name + ".png");
            var jpeg = ResourceLocation.fromNamespaceAndPath(SFTCore.MOD_ID, BACKGROUND + directory + name + ".jpg");
            textures.put(original, jpeg);
        }
        faces = Map.copyOf(textures);
    }

    public static TitlePanorama forStage(PlayerStage stage) {
        return switch (stage) {
            case PRIMITIVE -> RIVERCAMP;
            case MECHANICAL, STEEL -> WORKSHOP;
            case STEAM, LV, MV, HV -> IRONWORKS;
            case EV, IV, LuV -> RIVERSTEEL;
            case ZPM, UV, UHV -> RIVERWORKS;
        };
    }

    public static @Nullable ResourceLocation texture(ResourceLocation original) {
        return active.faces.get(original);
    }

    public static boolean useVanillaBase(ResourceLocation location) {
        return !preferResourcePack &&
            (PanoramaRenderer.PANORAMA_OVERLAY.equals(location) || active.faces.containsKey(location));
    }

    @SubscribeEvent
    public static void onConfig(ModConfigEvent event) {
        if (event.getConfig().getSpec() != SFTClientConfig.SPEC) {
            return;
        }
        boolean preferPack = SFTClientConfig.PREFER_RESOURCE_PACK_PANORAMA.getAsBoolean();
        if (preferResourcePack == preferPack) {
            return;
        }
        preferResourcePack = preferPack;
        // The initial config loads before the texture manager exists. File edits can arrive off-thread.
        if (event instanceof ModConfigEvent.Reloading) {
            Minecraft.getInstance().execute(TitlePanorama::releaseTextures);
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        var next = forStage(ClientStages.getLastStage());
        if (active == next) {
            return;
        }
        active = next;
        releaseTextures();
    }

    private static void releaseTextures() {
        var textures = Minecraft.getInstance().getTextureManager();
        active.faces.keySet().forEach(textures::release);
        textures.release(PanoramaRenderer.PANORAMA_OVERLAY);
    }
}
