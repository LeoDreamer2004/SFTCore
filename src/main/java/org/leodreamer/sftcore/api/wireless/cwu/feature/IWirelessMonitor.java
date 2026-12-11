package org.leodreamer.sftcore.api.wireless.cwu.feature;

import org.leodreamer.sftcore.api.gui.monitor.Format;
import org.leodreamer.sftcore.api.gui.monitor.Statistics;
import org.leodreamer.sftcore.api.gui.monitor.Status;
import org.leodreamer.sftcore.api.machine.trait.feature.IWirelessCWUContainerHolder;
import org.leodreamer.sftcore.api.wireless.cwu.WirelessCWUContainer;
import org.leodreamer.sftcore.common.item.WirelessEnergyTerminalBehavior;
import org.leodreamer.sftcore.common.machine.WirelessCWUMonitor;
import org.leodreamer.sftcore.common.machine.WirelessEnergyMonitor;
import org.leodreamer.sftcore.util.NumberFormatting;
import org.leodreamer.sftcore.util.NumberUtils;
import org.leodreamer.sftcore.util.TeamUtils;

import com.gregtechceu.gtceu.api.machine.MetaMachine;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import java.util.*;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IWirelessMonitor extends IWirelessCWUContainerHolder {

    default List<Component> getDisplayText(Statistics statistics, Format format, Status CWUStatus) {
        var textListCache = new ArrayList<Component>();
        var container = getWirelessCWUContainer();
        if (container == null) {
            return List.of();
        }
        var CWUToTal = container.getStorage();
        textListCache.add(
            Component.translatable(
                "sftcore.machine.wireless_monitor.tooltip.0", TeamUtils.getName(getMonitorLevel(), getUUID())
            ).withStyle(ChatFormatting.AQUA)
        );
        textListCache.add(
            NumberFormatting.formatWithConstantWidth(
                WirelessCWUMonitor.TOOLTIP_1,
                Component.literal(NumberUtils.formatBigIntegerNumberOrSic(CWUToTal, format))
                    .withStyle(ChatFormatting.GOLD)
            )
        );
        var stat = container.getCWUStat();
        textListCache.add(Component.translatable(WirelessEnergyMonitor.TOOLTIP_NET_CWU, getCWUStatusText(CWUStatus)));
        var avgMinute = stat.getMinuteAvg(CWUStatus);
        textListCache.add(
            NumberFormatting.formatWithConstantWidth(
                WirelessCWUMonitor.TOOLTIP_LAST_MINUTE,
                Component.literal(NumberUtils.formatBigDecimalNumberOrSic(avgMinute, format))
                    .withStyle(ChatFormatting.DARK_AQUA)
            )
        );
        var avgHour = stat.getHourAvg(CWUStatus);
        textListCache.add(
            NumberFormatting.formatWithConstantWidth(
                WirelessCWUMonitor.TOOLTIP_LAST_HOUR,
                Component.literal(NumberUtils.formatBigDecimalNumberOrSic(avgHour, format))
                    .withStyle(ChatFormatting.YELLOW)
            )
        );
        var avgDay = stat.getDayAvg(CWUStatus);
        textListCache.add(
            NumberFormatting.formatWithConstantWidth(
                WirelessCWUMonitor.TOOLTIP_LAST_DAY,
                Component.literal(NumberUtils.formatBigDecimalNumberOrSic(avgDay, format))
                    .withStyle(ChatFormatting.DARK_GREEN)
            )
        );
        // average useage
        var avgEnergy = stat.getAvg(CWUStatus);
        textListCache.add(
            NumberFormatting.formatWithConstantWidth(
                WirelessCWUMonitor.TOOLTIP_NOW,
                Component.literal(NumberUtils.formatBigDecimalNumberOrSic(avgEnergy, format))
                    .withStyle(ChatFormatting.DARK_PURPLE)
            )
        );
        textListCache
            .add(
                Component.translatable(
                    WirelessEnergyTerminalBehavior.TOOLTIP_STATISTICS_CWU,
                    getStatisticsText(statistics).copy()
                        .withStyle(style -> style.withColor(getStaticsclolor(statistics))),
                    getFormatText(format).copy().withStyle(style -> style.withColor(getFormatclolor(format))),
                    getCWUStatusText(CWUStatus).copy()
                        .withStyle(style -> style.withColor(getCWUStatusclolor(CWUStatus)))
                )
            );
        List<Map.Entry<MetaMachine, ITransferData>> entryList = WirelessCWUContainer.TRANSFER_DATA.entrySet().stream()
            .sorted(Comparator.comparingInt(entry -> entry.getValue().throughput())).toList();
        for (var m : entryList) {
            var uuid = m.getValue().ownerId();
            int through = m.getValue().throughput();
            if (statistics == Statistics.GLOBAL || uuid.equals(TeamUtils.getTeamUUID(this.getUUID()))) {
                if (CWUStatus == Status.ALL) {
                    textListCache.add(m.getValue().getInfo(format));
                } else if (CWUStatus == Status.IN && through > 0) {
                    textListCache.add(m.getValue().getInfo(format));
                } else if (CWUStatus == Status.OUT && through < 0) {
                    textListCache.add(m.getValue().getInfo(format));
                }
            }
        }
        WirelessCWUContainer.observed = true;
        WirelessCWUContainer.TRANSFER_DATA.clear();
        return textListCache;
    }

    @Nullable
    Level getMonitorLevel();

    private static Component getStatisticsText(Statistics statistics) {
        return switch (statistics) {
            case GLOBAL -> Component.translatable("sftcore.machine.wireless_energy_monitor.tooltip.all");
            case TEAM -> Component.translatable("sftcore.machine.wireless_energy_monitor.tooltip.team");
        };
    }

    private static int getStaticsclolor(Statistics statistics) {
        return switch (statistics) {
            case GLOBAL -> ChatFormatting.YELLOW.getColor();
            case TEAM -> ChatFormatting.GOLD.getColor();
        };
    }

    private static Component getFormatText(Format format) {
        return switch (format) {
            case SCIENCE -> Component.translatable("sftcore.machine.wireless_energy_monitor.tooltip.science");
            case UNIT -> Component.translatable("sftcore.machine.wireless_energy_monitor.tooltip.unit");
        };
    }

    private static int getFormatclolor(Format format) {
        return switch (format) {
            case SCIENCE -> ChatFormatting.AQUA.getColor();
            case UNIT -> ChatFormatting.RED.getColor();
        };
    }

    private static Component getCWUStatusText(Status CWUStatus) {
        return switch (CWUStatus) {
            case ALL -> Component.translatable("sftcore.machine.wireless_energy_monitor.tooltip.power_all");
            case IN -> Component.translatable("sftcore.machine.wireless_energy_monitor.tooltip.power_in");
            case OUT -> Component.translatable("sftcore.machine.wireless_energy_monitor.tooltip.power_out");
        };
    }

    private static int getCWUStatusclolor(Status CWUStatus) {
        return switch (CWUStatus) {
            case ALL -> ChatFormatting.GREEN.getColor();
            case IN -> ChatFormatting.BLUE.getColor();
            case OUT -> ChatFormatting.DARK_RED.getColor();
        };
    }
}
