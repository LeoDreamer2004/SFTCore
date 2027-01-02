package org.leodreamer.sftcore.integration.jade.provider;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.gui.monitor.WirelessMonitorText;
import org.leodreamer.sftcore.api.machine.wireless.energy.IWirelessEnergyContainerHolder;
import org.leodreamer.sftcore.util.NumberFormatting;
import org.leodreamer.sftcore.util.TeamUtils;

import com.gregtechceu.gtceu.api.machine.MetaMachine;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import java.math.BigDecimal;
import java.math.BigInteger;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class WirelessEnergyProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {

    public static final WirelessEnergyProvider INSTANCE = new WirelessEnergyProvider();

    @RegisterLanguage("[SFTCore] Wireless Energy Monitor")
    static final String JADE_CONFIG = "config.jade.plugin_sftcore.wireless_energy_provider";

    private static final String PRESENT = "wireless_energy_present";

    private static final String OWNER = "wireless_energy_owner";

    private static final String COVER = "wireless_energy_cover";

    private static final String ENERGY = "wireless_energy_stored";

    @RegisterLanguage("Total Energy: %1$s EU (%2$s A %3$s§r)")
    private static final String TOOLTIP_ENERGY = "config.jade.plugin_sftcore.wireless_energy_hatch_provider.tooltip.1";

    @RegisterLanguage("The Wireless Energy Receiver unbind!")
    private static final String COVER_BIND_1 = "machine.sftcore.wireless_energy_cover.tooltip.1";

    @RegisterLanguage("The Wireless Energy Receiver bind to: %s")
    private static final String COVER_BIND_2 = "machine.sftcore.wireless_energy_cover.tooltip.2";

    @RegisterLanguage("The Wireless Energy Receiver bind to unknown user: %s")
    private static final String COVER_BIND_3 = "machine.sftcore.wireless_energy_cover.tooltip.3";

    @RegisterLanguage("No owner")
    private static final String HATCH_1 = "machine.sftcore.wireless_energy_hatch.tooltip.1";

    @RegisterLanguage("Bind to: %s")
    private static final String HATCH_2 = "machine.sftcore.wireless_energy_hatch.tooltip.2";

    @RegisterLanguage("Bind to unknown user: %s")
    private static final String HATCH_3 = "machine.sftcore.wireless_energy_hatch.tooltip.3";

    private WirelessEnergyProvider() {}

    @Override
    public ResourceLocation getUid() {
        return SFTCore.id("wireless_energy_provider");
    }

    @Override
    public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof MetaMachine machine)) {
            return;
        }
        var holder = findContainer(machine);
        if (holder == null) {
            return;
        }
        tag.putBoolean(PRESENT, true);
        tag.putBoolean(COVER, holder != machine);
        var owner = holder.getOwnerUUID();
        var container = holder.getWirelessEnergyContainer(accessor.getLevel());
        if (owner != null) {
            tag.putUUID(OWNER, owner);
        }
        if (container != null) {
            tag.putByteArray(ENERGY, container.getStorage().toByteArray());
        }
    }

    @Nullable
    private static IWirelessEnergyContainerHolder findContainer(MetaMachine machine) {
        if (machine instanceof IWirelessEnergyContainerHolder holder) {
            return holder;
        }
        for (var cover : machine.getCoverContainer().getCovers()) {
            if (cover instanceof IWirelessEnergyContainerHolder holder) {
                return holder;
            }
        }
        return null;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        var tag = accessor.getServerData();
        if (!tag.getBoolean(PRESENT)) {
            return;
        }
        boolean cover = tag.getBoolean(COVER);
        if (!tag.hasUUID(OWNER)) {
            tooltip.add(
                Component.translatable(
                    cover ? COVER_BIND_1 : HATCH_1
                )
            );
            return;
        }
        var owner = tag.getUUID(OWNER);
        if (TeamUtils.hasOwner(accessor.getLevel(), owner)) {
            tooltip.add(
                Component.translatable(
                    cover ? COVER_BIND_2 : HATCH_2,
                    TeamUtils.getName(accessor.getLevel(), owner)
                )
            );
        } else {
            tooltip.add(
                Component.translatable(
                    cover ? COVER_BIND_3 : HATCH_3, owner
                )
            );
        }
        if (!tag.contains(ENERGY)) {
            tooltip.add(Component.translatable(WirelessMonitorText.OFFLINE).withStyle(ChatFormatting.RED));
            return;
        }
        var energy = new BigDecimal(new BigInteger(tag.getByteArray(ENERGY)));
        var amount = Component.literal(NumberFormatting.formatNumberReadable(energy)).withStyle(ChatFormatting.GOLD);
        var amperage = Component
            .literal(NumberFormatting.formatNumberReadable(NumberFormatting.voltageAmperage(energy)));
        tooltip.add(Component.translatable(TOOLTIP_ENERGY, amount, amperage, NumberFormatting.voltageName(energy)));
    }
}
