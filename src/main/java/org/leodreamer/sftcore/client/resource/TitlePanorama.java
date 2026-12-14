package org.leodreamer.sftcore.client.resource;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.stage.ClientStages;
import org.leodreamer.sftcore.common.stage.PlayerStage;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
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

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        var next = forStage(ClientStages.getLastStage());
        if (active == next) {
            return;
        }
        // The title screen reuses the same six vanilla texture IDs across worlds.
        active = next;
        next.faces.keySet().forEach(Minecraft.getInstance().getTextureManager()::release);
    }
}
