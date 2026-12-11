package org.leodreamer.sftcore.api.wireless.energy.feature;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.gui.monitor.Format;
import org.leodreamer.sftcore.api.wireless.energy.IWirelessLoss;
import org.leodreamer.sftcore.util.NumberFormatting;
import org.leodreamer.sftcore.util.NumberUtils;
import org.leodreamer.sftcore.util.TeamUtils;

import com.gregtechceu.gtceu.api.machine.MetaMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public interface ITransferData {

    @RegisterLanguage("Owner: %s")
    String ownertooltip = "sftcore.machine.wireless_monitor.tooltip.0";

    @RegisterLanguage("Transmission loss")
    String passive = "sftcore.machine.wireless_monitor.tooltip.1";

    UUID ownerId();

    BigInteger throughput();

    MetaMachine machine();

    default Component getInfo(Format format) {
        var machine = machine();
        var eut = new BigDecimal(throughput());
        String pos = machine.getBlockPos().toShortString();
        var laste = Component.translatable(machine.getBlockState().getBlock().getDescriptionId())
            .withStyle(
                Style.EMPTY.withHoverEvent(
                    new HoverEvent(
                        HoverEvent.Action.SHOW_TEXT,
                        Component.translatable(
                            "recipe.condition.dimension.tooltip", machine.getLevel().dimension().location()
                        ).append(" [").append(pos).append("] ").append(
                            Component.translatable(ownertooltip, TeamUtils.getName(machine.getLevel(), ownerId()))
                        )
                    )
                )
            )
            .append(
                (eut.compareTo(BigDecimal.ZERO) > 0 ? " +" : " ") + NumberUtils.formatBigDecimalNumberOrSic(eut, format)
            ).append(" EU/t (")
            .append(NumberUtils.formatBigDecimalNumberOrSic(NumberFormatting.voltageAmperage(eut), format) + " A ")
            .append(NumberFormatting.voltageName(eut)).append(")");
        if (machine instanceof IWirelessLoss lossmachine) {
            laste = laste.copy().append("\n").append(Component.translatable(passive))
                .append(NumberUtils.formatLong(lossmachine.LossNumber(), format)).append(" EU (")
                .append(
                    NumberUtils.formatBigDecimalNumberOrSic(
                        NumberFormatting.voltageAmperage(lossmachine.LossNumber()), format
                    ) + " A "
                ).append(NumberFormatting.voltageName(lossmachine.LossNumber())).append(")");
        }
        return laste;
    }
}
