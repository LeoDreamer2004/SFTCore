package org.leodreamer.sftcore.api.gui.monitor;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.wireless.IBindable;
import org.leodreamer.sftcore.api.machine.wireless.WirelessNetworks;
import org.leodreamer.sftcore.api.machine.wireless.WirelessStats;
import org.leodreamer.sftcore.api.machine.wireless.energy.WirelessEnergyContainer;
import org.leodreamer.sftcore.util.NumberFormatting;
import org.leodreamer.sftcore.util.TeamUtils;

import com.gregtechceu.gtceu.utils.GTUtil;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.api.gui.monitor.WirelessMonitorUI.label;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public record WirelessMonitorText(Statistics scope, Format format, Status status, Sorting sorting) {

    @RegisterLanguage("Owner: %s")
    private static final String OWNER = "machine.sftcore.wireless_monitor.tooltip.0";

    @RegisterLanguage("Total Energy: %1$s EU (%2$s A %3$s§r)")
    public static final String ENERGY_TOTAL = "machine.sftcore.wireless_energy_monitor.tooltip.1";

    @RegisterLanguage("Dimension not connected to the wireless grid")
    public static final String OFFLINE = "machine.sftcore.wireless_energy_monitor.offline";

    @RegisterLanguage("Single Transfer Limit: %1$s EU/t (%2$s A %3$s§r)")
    public static final String ENERGY_LIMIT = "machine.sftcore.wireless_energy_monitor.tooltip.2";

    @RegisterLanguage("Last minute: §a%1$s EU/t (%2$s A %3$s§r)")
    public static final String ENERGY_LAST_MINUTE = "machine.sftcore.wireless_energy_monitor.tooltip.last_minute";

    @RegisterLanguage("Last hour: §a%1$s EU/t (%2$s A %3$s§r)")
    public static final String ENERGY_LAST_HOUR = "machine.sftcore.wireless_energy_monitor.tooltip.last_hour";

    @RegisterLanguage("Last day: §a%1$s EU/t (%2$s A %3$s§r)")
    public static final String ENERGY_LAST_DAY = "machine.sftcore.wireless_energy_monitor.tooltip.last_day";

    @RegisterLanguage("Now: §a%1$s EU/t (%2$sA %3$s§r)")
    public static final String ENERGY_NOW = "machine.sftcore.wireless_energy_monitor.tooltip.now";

    @RegisterLanguage("You will never be satisfied with this for the rest of your life")
    public static final String ENERGY_TIME_TO_FILL = "machine.sftcore.wireless_energy_monitor.tooltip.time_to_fill";

    @RegisterLanguage("Average Net Power: %s")
    public static final String NET_POWER = "machine.sftcore.wireless_monitor.tooltip.net_power";

    @RegisterLanguage("Average throughput: %s")
    public static final String CWU_THROUGHPUT = "machine.sftcore.wireless_monitor.tooltip.cwu_throughput";

    @RegisterLanguage("Available: %s CWU/t")
    public static final String CWU_TOTAL = "machine.sftcore.wireless_cwu_monitor.tooltip.1";

    @RegisterLanguage("Last minute: %s CWU/t")
    public static final String CWU_LAST_MINUTE = "machine.sftcore.wireless_cwu_monitor.tooltip.last_minute";

    @RegisterLanguage("Last hour: %s CWU/t")
    public static final String CWU_LAST_HOUR = "machine.sftcore.wireless_cwu_monitor.tooltip.last_hour";

    @RegisterLanguage("Last day: %s CWU/t")
    public static final String CWU_LAST_DAY = "machine.sftcore.wireless_cwu_monitor.tooltip.last_day";

    @RegisterLanguage("Now: %s CWU/t")
    public static final String CWU_NOW = "machine.sftcore.wireless_cwu_monitor.tooltip.now";

    @RegisterLanguage(
        "Electricity Statistics: %1$s     Display Format: %2$s    Power status: %3$s\nSorting rules: %4$s"
    )
    public static final String STATISTICS_ENERGY = "machine.sftcore.wireless_monitor.tooltip.statistics.energy";

    @RegisterLanguage("CWU Statistics: %1$s     Display Format: %2$s    CWU status: %3$s")
    public static final String STATISTICS_CWU = "machine.sftcore.wireless_monitor.tooltip.statistics.cwu";

    @RegisterLanguage("Net power: %1$s EU/t (%2$s A %3$s§r)")
    public static final String HUD_1 = "item.sftcore.wireless_energy_terminal.hud.1";

    @RegisterLanguage("Input: %1$s EU/t (%2$s A %3$s§r)")
    public static final String HUD_2 = "item.sftcore.wireless_energy_terminal.hud.2";

    @RegisterLanguage("Output: %1$s EU/t (%2$s A %3$s§r)")
    public static final String HUD_3 = "item.sftcore.wireless_energy_terminal.hud.3";

    @RegisterLanguage("Total Energy: %1$s EU (%2$s A %3$s§r)")
    public static final String HUD_4 = "item.sftcore.wireless_energy_terminal.hud.4";

    public Component render(ServerLevel level, UUID owner, boolean computation) {
        var networks = WirelessNetworks.get(level.getServer());
        var result = Component.translatable(OWNER, TeamUtils.getName(level, owner)).withStyle(ChatFormatting.AQUA);
        var text = Component.empty().append(result);
        WirelessStats stats;
        Stream<WirelessStats> sources;
        if (computation) {
            var network = networks.computation(owner);
            stats = network.getStats();
            sources = scope == Statistics.GLOBAL ? networks.computationStats() : Stream.of(stats);
            text.append("\n")
                .append(readout(CWU_TOTAL, BigDecimal.valueOf(network.getAvailableCWUt()), ChatFormatting.GOLD, true));
        } else {
            var network = networks.energyAt(level, owner);
            if (network == null) {
                return text.append("\n").append(Component.translatable(OFFLINE).withStyle(ChatFormatting.RED));
            }
            stats = network.getStats();
            sources = scope == Statistics.GLOBAL ? networks.energyStats() : Stream.of(stats);
            text.append("\n")
                .append(readout(ENERGY_TOTAL, new BigDecimal(network.getStorage()), ChatFormatting.GOLD, false));
            if (WirelessEnergyContainer.isRateLimitEnabled()) {
                text.append("\n")
                    .append(readout(ENERGY_LIMIT, new BigDecimal(network.getRate()), ChatFormatting.GRAY, false));
            }
        }
        // A CWU request enters and leaves the network in the same tick, so its net balance is always zero.
        var rate = computation && status == Status.ALL ? Status.OUT : status;
        text.append("\n").append(Component.translatable(computation ? CWU_THROUGHPUT : NET_POWER, label(status)))
            .append("\n")
            .append(
                readout(
                    computation ? CWU_LAST_MINUTE : ENERGY_LAST_MINUTE, rate.average(stats.minute()),
                    ChatFormatting.DARK_AQUA, computation
                )
            )
            .append("\n")
            .append(
                readout(
                    computation ? CWU_LAST_HOUR : ENERGY_LAST_HOUR, rate.average(stats.hour()), ChatFormatting.YELLOW,
                    computation
                )
            )
            .append("\n")
            .append(
                readout(
                    computation ? CWU_LAST_DAY : ENERGY_LAST_DAY, rate.average(stats.day()),
                    ChatFormatting.DARK_GREEN, computation
                )
            )
            .append("\n")
            .append(
                readout(
                    computation ? CWU_NOW : ENERGY_NOW, rate.average(stats.getSecond()), ChatFormatting.DARK_PURPLE,
                    computation
                )
            );
        if (computation) {
            text.append("\n")
                .append(Component.translatable(STATISTICS_CWU, label(scope), label(format), label(status)));
        } else {
            appendEnergyInfo(text, networks.energy(owner));
            text.append("\n").append(
                Component.translatable(STATISTICS_ENERGY, label(scope), label(format), label(status), label(sorting))
            );
        }
        var order = Comparator.comparing(WirelessStats.Transfer::amount);
        sources.flatMap(WirelessStats::observe)
            .filter(entry -> status.matches(entry.amount()))
            .sorted(sorting == Sorting.ASCENDING ? order : order.reversed())
            .forEachOrdered(entry -> text.append("\n").append(transfer(level, entry, computation)));
        return text;
    }

    public static List<Component> hud(WirelessEnergyContainer network) {
        var second = network.getStats().getSecond();
        return List.of(
            energy(HUD_1, Status.ALL.average(second), ChatFormatting.LIGHT_PURPLE, Format.UNIT),
            energy(HUD_2, Status.IN.average(second), ChatFormatting.AQUA, Format.UNIT),
            energy(HUD_3, Status.OUT.average(second), ChatFormatting.RED, Format.UNIT),
            energy(HUD_4, new BigDecimal(network.getStorage()), ChatFormatting.GOLD, Format.UNIT)
        );
    }

    private Component readout(String key, BigDecimal value, ChatFormatting color, boolean computation) {
        return computation ? Component.translatable(key, Component.literal(format.format(value)).withStyle(color)) :
            energy(key, value, color, format);
    }

    private static Component energy(String key, BigDecimal value, ChatFormatting color, Format format) {
        return Component.translatable(
            key, Component.literal(format.format(value)).withStyle(color),
            format.format(NumberFormatting.voltageAmperage(value)), NumberFormatting.voltageName(value)
        );
    }

    private Component transfer(ServerLevel level, WirelessStats.Transfer entry, boolean computation) {
        var hover = position(entry.pos()).append(" ")
            .append(Component.translatable(OWNER, TeamUtils.getName(level, entry.owner())));
        var rate = new BigDecimal(entry.amount()).divide(BigDecimal.valueOf(20), 2, RoundingMode.UNNECESSARY);
        var line = entry.machine().copy()
            .withStyle(style -> style.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hover)))
            .append(rate.signum() > 0 ? " +" : " ").append(format.format(rate));
        return computation ? line.append(" CWU/t") :
            line.append(" EU/t (").append(format.format(NumberFormatting.voltageAmperage(rate)) + " A ")
                .append(NumberFormatting.voltageName(rate)).append(")");
    }

    private static MutableComponent position(GlobalPos pos) {
        return Component.translatable("recipe_condition.gtceu.dimension", GTUtil.getDimensionName(pos.dimension()))
            .append(" [").append(pos.pos().toShortString()).append("]");
    }

    private static void appendEnergyInfo(MutableComponent text, WirelessEnergyContainer network) {
        var net = network.getStats().getSecond().net();
        var duration = switch (net.signum()) {
            case 1 -> Component.translatable(
                "gui.gtceu.machine.power_substation.time_to_fill",
                Component.translatable(ENERGY_TIME_TO_FILL)
            );
            case -1 -> Component.translatable(
                "gui.gtceu.machine.power_substation.time_to_drain",
                getTimeToFillDrainText(network.getStorage().divide(net.negate()))
            );
            default -> Component.translatable(
                "gui.gtceu.machine.power_substation.time_to_drain",
                Component.translatable("gui.gtceu.machine.power_substation.time_forever")
            );
        };
        text.append("\n").append(duration.withStyle(ChatFormatting.GRAY));
        var binding = network.getBindPos();
        if (WirelessEnergyContainer.isRateLimitEnabled() && binding != null) {
            text.append("\n").append(
                Component.translatable(IBindable.TOOLTIP_BIND, position(binding)).withStyle(ChatFormatting.GRAY)
            );
        }
    }

    private static Component getTimeToFillDrainText(BigInteger timeToFillSeconds) {
        var duration = Duration.ofSeconds(timeToFillSeconds.min(BigInteger.valueOf(Long.MAX_VALUE)).longValue());
        String key;
        long fillTime;
        if (duration.getSeconds() <= 180) {
            fillTime = duration.getSeconds();
            key = "common.gtceu.seconds";
        } else if (duration.toMinutes() <= 180) {
            fillTime = duration.toMinutes();
            key = "gui.minutes";
        } else if (duration.toHours() <= 72) {
            fillTime = duration.toHours();
            key = "gui.hours";
        } else if (duration.toDays() <= 730) {
            // 2 years
            fillTime = duration.toDays();
            key = "gui.days";
        } else if (duration.toDays() / 365 < 1_000_000) {
            fillTime = duration.toDays() / 365;
            key = "common.gtceu.years";
        } else {
            return Component.translatable("gui.gtceu.machine.power_substation.time_forever");
        }
        return Component.translatable(key, FormattingUtil.formatNumbers(fillTime));
    }
}
