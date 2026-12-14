package org.leodreamer.sftcore.common.stage;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.client.gui.StagePlaque;

import net.minecraft.network.chat.Component;

import lombok.Getter;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
public final class ClientStages {

    private static final Path CACHE = FMLPaths.CONFIGDIR.get().resolve("sftcore-stage.txt");
    private static Map<String, PlayerStage> online = Map.of();
    @Getter
    private static PlayerStage lastStage = load();

    private ClientStages() {}

    public static PlayerStage get(String name) {
        return online.getOrDefault(name, PlayerStage.PRIMITIVE);
    }

    public static Component decorateScore(String owner, Component name) {
        var stage = online.get(owner);
        return stage == null ? name : stage.decorate(name);
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        online = Map.of();
        StagePlaque.clear();
    }

    static void update(Map<String, PlayerStage> stages, String self) {
        var previous = online.get(self);
        online = stages;
        var stage = stages.get(self);
        if (previous != null && stage != null && previous != stage) {
            StagePlaque.onStageChanged(previous, stage);
        }
        if (stage == null || stage == lastStage) {
            return;
        }
        lastStage = stage;
        try {
            Files.writeString(CACHE, stage.name());
        } catch (IOException e) {
            SFTCore.LOGGER.warn("Failed to save player stage", e);
        }
    }

    private static PlayerStage load() {
        if (Files.exists(CACHE)) {
            try {
                return PlayerStage.valueOf(Files.readString(CACHE).trim());
            } catch (IOException | IllegalArgumentException e) {
                SFTCore.LOGGER.warn("Failed to load player stage", e);
            }
        }
        return PlayerStage.PRIMITIVE;
    }
}
