package org.leodreamer.sftcore.common.event;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.wireless.cwu.WirelessCWUContainer;
import org.leodreamer.sftcore.api.wireless.energy.WirelessEnergyContainer;
import org.leodreamer.sftcore.common.item.WirelessEnergyBindingToolBehavior;
import org.leodreamer.sftcore.common.saveddata.WirelessCWUSavedData;
import org.leodreamer.sftcore.common.saveddata.WirelessEnergySavedData;

import com.gregtechceu.gtceu.api.machine.MetaMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public class WirelessNetworkEvents {

    @SubscribeEvent
    public static void onServerTickEvent(ServerTickEvent.Post event) {
        var server = event.getServer();
        var tickCount = server.getTickCount();
        if (tickCount % 20 != 0) {
            return;
        }
        boolean refreshBinding = tickCount % 200 == 0;
        for (var container : WirelessEnergySavedData.INSTANCE.containerMap.values()) {
            if (refreshBinding) {
                var pos = container.getBindPos();
                var level = pos != null ? server.getLevel(pos.dimension()) : null;
                var machine = level != null ? MetaMachine.getMachine(level, pos.pos()) : null;
                var rate = WirelessEnergyBindingToolBehavior.getRate(machine);
                container.setRate(rate);
            }
            container.getEnergyStat().tick(tickCount);
        }
        for (var container : WirelessCWUSavedData.INSTANCE.containerMap.values()) {
            container.getCWUStat().tick(tickCount);
        }
    }

    @SubscribeEvent
    public static void onServerTickPre(ServerTickEvent.Pre event) {
        WirelessEnergyContainer.observed = false;
        WirelessCWUContainer.observed = false;
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        if (WirelessCWUSavedData.INSTANCE != null) {
            WirelessCWUSavedData.INSTANCE.containerMap.values().forEach(WirelessCWUContainer::clearTransmitters);
        }
        WirelessCWUContainer.TRANSFER_DATA.clear();
        WirelessCWUContainer.server = null;
    }

    @SubscribeEvent
    public static void serverSetup(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level) {
            var serverLevel = level.getServer().getLevel(Level.OVERWORLD);
            if (serverLevel == null) {
                return;
            }
            WirelessEnergySavedData.INSTANCE = WirelessEnergySavedData.getOrCreate(serverLevel);
            WirelessEnergyContainer.server = event.getLevel().getServer();
            WirelessCWUSavedData.INSTANCE = WirelessCWUSavedData.getOrCreate(serverLevel);
            WirelessCWUContainer.server = event.getLevel().getServer();
        }
    }
}
