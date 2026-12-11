package org.leodreamer.sftcore.api.wireless.energy.feature;

import org.leodreamer.sftcore.api.gui.monitor.*;
import org.leodreamer.sftcore.api.machine.trait.feature.IWirelessEnergyContainerHolder;
import org.leodreamer.sftcore.api.wireless.energy.WirelessEnergyContainer;
import org.leodreamer.sftcore.common.config.WirelessConfig;
import org.leodreamer.sftcore.common.item.WirelessEnergyTerminalBehavior;
import org.leodreamer.sftcore.common.machine.WirelessEnergyMonitor;
import org.leodreamer.sftcore.common.machine.multiblock.part.WirelessEnergyHatchPartMachine;
import org.leodreamer.sftcore.util.BigNumberUtils;
import org.leodreamer.sftcore.util.NumberFormatting;
import org.leodreamer.sftcore.util.NumberUtils;
import org.leodreamer.sftcore.util.TeamUtils;

import com.gregtechceu.gtceu.api.machine.MetaMachine;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Duration;
import java.util.*;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IWirelessMonitor extends IWirelessEnergyContainerHolder {

    default List<Component> getDisplayText(Statistics statistics, Format format, Status powerStatus, Sorting sorting) {
        var textListCache = new ArrayList<Component>();
        var container = getWirelessEnergyContainer();
        if (container == null) {
            return List.of();
        }
        var energyTotal = container.getStorage();
        textListCache.add(
            Component.translatable(
                "sftcore.machine.wireless_monitor.tooltip.0", TeamUtils.getName(getMonitorLevel(), getUUID())
            ).withStyle(ChatFormatting.AQUA)
        );
        textListCache.add(
            NumberFormatting.formatWithConstantWidth(
                WirelessEnergyMonitor.TOOLTIP_1,
                Component.literal(NumberUtils.formatBigIntegerNumberOrSic(energyTotal, format))
                    .withStyle(ChatFormatting.GOLD),
                Component.literal(
                    NumberUtils.formatBigDecimalNumberOrSic(
                        NumberFormatting.voltageAmperage(new BigDecimal(energyTotal)), format
                    )
                ), NumberFormatting.voltageName(new BigDecimal(energyTotal))
            )
        );
        if (WirelessConfig.INSTANCE.isWirelessRateEnable) {
            var rate = container.getRate();
            textListCache.add(
                NumberFormatting.formatWithConstantWidth(
                    WirelessEnergyMonitor.TOOLTIP_2,
                    Component.literal(NumberUtils.formatBigIntegerNumberOrSic(rate, format))
                        .withStyle(ChatFormatting.GRAY),
                    Component.literal(
                        NumberUtils
                            .formatBigDecimalNumberOrSic(NumberFormatting.voltageAmperage(new BigDecimal(rate)), format)
                    ), NumberFormatting.voltageName(new BigDecimal(rate))
                )
            );
        }
        var stat = container.getEnergyStat();
        textListCache
            .add(Component.translatable(WirelessEnergyMonitor.TOOLTIP_NET_POWER, getPowerStatusText(powerStatus)));
        var avgMinute = stat.getMinuteAvg(powerStatus);
        textListCache.add(
            NumberFormatting.formatWithConstantWidth(
                WirelessEnergyMonitor.TOOLTIP_LAST_MINUTE,
                Component.literal(NumberUtils.formatBigDecimalNumberOrSic(avgMinute, format))
                    .withStyle(ChatFormatting.DARK_AQUA),
                Component.literal(
                    NumberUtils.formatBigDecimalNumberOrSic(NumberFormatting.voltageAmperage(avgMinute), format)
                ), NumberFormatting.voltageName(avgMinute)
            )
        );
        var avgHour = stat.getHourAvg(powerStatus);
        textListCache.add(
            NumberFormatting.formatWithConstantWidth(
                WirelessEnergyMonitor.TOOLTIP_LAST_HOUR,
                Component.literal(NumberUtils.formatBigDecimalNumberOrSic(avgHour, format))
                    .withStyle(ChatFormatting.YELLOW),
                Component.literal(
                    NumberUtils.formatBigDecimalNumberOrSic(NumberFormatting.voltageAmperage(avgHour), format)
                ), NumberFormatting.voltageName(avgHour)
            )
        );
        var avgDay = stat.getDayAvg(powerStatus);
        textListCache.add(
            NumberFormatting.formatWithConstantWidth(
                WirelessEnergyMonitor.TOOLTIP_LAST_DAY,
                Component.literal(NumberUtils.formatBigDecimalNumberOrSic(avgDay, format))
                    .withStyle(ChatFormatting.DARK_GREEN),
                Component
                    .literal(NumberUtils.formatBigDecimalNumberOrSic(NumberFormatting.voltageAmperage(avgDay), format)),
                NumberFormatting.voltageName(avgDay)
            )
        );
        // average useage
        var avgEnergy = stat.getAvg(powerStatus);
        textListCache.add(
            NumberFormatting.formatWithConstantWidth(
                WirelessEnergyMonitor.TOOLTIP_NOW,
                Component.literal(NumberUtils.formatBigDecimalNumberOrSic(avgEnergy, format))
                    .withStyle(ChatFormatting.DARK_PURPLE),
                Component.literal(
                    NumberUtils.formatBigDecimalNumberOrSic(NumberFormatting.voltageAmperage(avgEnergy), format)
                ), NumberFormatting.voltageName(avgEnergy)
            )
        );
        var allAvgEnergy = stat.getAvg(Status.ALL);
        int compare = allAvgEnergy.compareTo(BigDecimal.ZERO);
        var multiply = allAvgEnergy.abs().multiply(BigDecimal.valueOf(20)).toBigInteger().max(BigInteger.ONE);
        if (compare > 0) {
            textListCache.add(
                Component.translatable(
                    "gtceu.multiblock.power_substation.time_to_fill",
                    Component.translatable(WirelessEnergyMonitor.TOOLTIP_TIME_TO_FILL)
                ).withStyle(ChatFormatting.GRAY)
            );
        } else if (compare < 0) {
            textListCache.add(
                Component.translatable(
                    "gtceu.multiblock.power_substation.time_to_drain",
                    getTimeToFillDrainText(energyTotal.divide(multiply))
                ).withStyle(ChatFormatting.GRAY)
            );
        } else {
            textListCache.add(
                Component.translatable(
                    "gtceu.multiblock.power_substation.time_to_drain",
                    Component.translatable("gtceu.multiblock.power_substation.time_forever")
                ).withStyle(ChatFormatting.GRAY)
            );
        }
        if (WirelessConfig.INSTANCE.isWirelessRateEnable && container.getBindPos() != null) {
            String pos = container.getBindPos().pos().toShortString();
            textListCache.add(
                Component.translatable(
                    WirelessEnergyHatchPartMachine.TOOLTIP_BIND,
                    Component.translatable(
                        "recipe.condition.dimension.tooltip", container.getBindPos().dimension().location().toString()
                    ).append(" [").append(pos).append("] ")
                ).withStyle(ChatFormatting.GRAY)
            );
        }
        textListCache.add(
            Component.translatable(
                WirelessEnergyTerminalBehavior.TOOLTIP_STATISTICS_ENERGY,
                getStatisticsText(statistics).copy().withStyle(style -> style.withColor(getStaticscolor(statistics))),
                getFormatText(format).copy().withStyle(style -> style.withColor(getFormatcolor(format))),
                getPowerStatusText(powerStatus).copy()
                    .withStyle(style -> style.withColor(getPowerStatuscolor(powerStatus))),
                getSortingRulesText(sorting).copy().withStyle(style -> style.withColor(getSortingRulescolor(sorting)))
            )
        );
        WirelessEnergyContainer.observed = true;
        for (var m : getTransferList(sorting)) {
            var uuid = m.getValue().ownerId();
            var through = m.getValue().throughput();
            if (statistics == Statistics.GLOBAL || uuid.equals(TeamUtils.getTeamUUID(this.getUUID()))) {
                if (powerStatus == Status.ALL) {
                    textListCache.add(m.getValue().getInfo(format));
                } else if (powerStatus == Status.IN && through.compareTo(BigInteger.ZERO) > 0) {
                    textListCache.add(m.getValue().getInfo(format));
                } else if (powerStatus == Status.OUT && through.compareTo(BigInteger.ZERO) < 0) {
                    textListCache.add(m.getValue().getInfo(format));
                }
            }
        }
        WirelessEnergyContainer.TRANSFER_DATA.clear();
        return textListCache;
    }

    @Nullable
    Level getMonitorLevel();

    private static Component getTimeToFillDrainText(BigInteger timeToFillSeconds) {
        if (timeToFillSeconds.compareTo(BigNumberUtils.LONG_MAX) > 0) {
            timeToFillSeconds = BigNumberUtils.LONG_MAX;
        }
        var duration = Duration.ofSeconds(timeToFillSeconds.longValue());
        String key;
        long fillTime;
        if (duration.getSeconds() <= 180) {
            fillTime = duration.getSeconds();
            key = "gtceu.multiblock.power_substation.time_seconds";
        } else if (duration.toMinutes() <= 180) {
            fillTime = duration.toMinutes();
            key = "gtceu.multiblock.power_substation.time_minutes";
        } else if (duration.toHours() <= 72) {
            fillTime = duration.toHours();
            key = "gtceu.multiblock.power_substation.time_hours";
        } else if (duration.toDays() <= 730) {
            // 2 years
            fillTime = duration.toDays();
            key = "gtceu.multiblock.power_substation.time_days";
        } else if (duration.toDays() / 365 < 1_000_000) {
            fillTime = duration.toDays() / 365;
            key = "gtceu.multiblock.power_substation.time_years";
        } else {
            return Component.translatable("gtceu.multiblock.power_substation.time_forever");
        }
        return Component.translatable(key, NumberUtils.formatLong(fillTime));
    }

    private List<Map.Entry<MetaMachine, ITransferData>> getTransferList(Sorting sorting) {
        return WirelessEnergyContainer.TRANSFER_DATA.entrySet().stream().sorted((entry1, entry2) -> {
            var throughput1 = entry1.getValue().throughput();
            var throughput2 = entry2.getValue().throughput();
            if (sorting == Sorting.ASCENDING) {
                return throughput1.compareTo(throughput2);
            } else {
                return throughput2.compareTo(throughput1);
            }
        }).toList();
    }

    private static Component getStatisticsText(Statistics statistics) {
        return switch (statistics) {
            case GLOBAL -> Component.translatable("sftcore.machine.wireless_energy_monitor.tooltip.all");
            case TEAM -> Component.translatable("sftcore.machine.wireless_energy_monitor.tooltip.team");
        };
    }

    private static int getStaticscolor(Statistics statistics) {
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

    private static int getFormatcolor(Format format) {
        return switch (format) {
            case SCIENCE -> ChatFormatting.AQUA.getColor();
            case UNIT -> ChatFormatting.RED.getColor();
        };
    }

    private static Component getPowerStatusText(Status powerStatus) {
        return switch (powerStatus) {
            case ALL -> Component.translatable("sftcore.machine.wireless_energy_monitor.tooltip.power_all");
            case IN -> Component.translatable("sftcore.machine.wireless_energy_monitor.tooltip.power_in");
            case OUT -> Component.translatable("sftcore.machine.wireless_energy_monitor.tooltip.power_out");
        };
    }

    private static int getPowerStatuscolor(Status powerStatus) {
        return switch (powerStatus) {
            case ALL -> ChatFormatting.GREEN.getColor();
            case IN -> ChatFormatting.BLUE.getColor();
            case OUT -> ChatFormatting.DARK_RED.getColor();
        };
    }

    private static Component getSortingRulesText(Sorting sorting) {
        return switch (sorting) {
            case ASCENDING -> Component.translatable("sftcore.machine.wireless_energy_monitor.tooltip.ascending");
            case DESCENDINGORDER -> Component
                .translatable("sftcore.machine.wireless_energy_monitor.tooltip.descendingorder");
        };
    }

    private static int getSortingRulescolor(Sorting sorting) {
        return switch (sorting) {
            case ASCENDING -> ChatFormatting.GREEN.getColor();
            case DESCENDINGORDER -> ChatFormatting.RED.getColor();
        };
    }
}
