package org.leodreamer.sftcore.api.wireless.cwu.feature;

import org.leodreamer.sftcore.api.gui.monitor.Format;
import org.leodreamer.sftcore.util.NumberUtils;
import org.leodreamer.sftcore.util.TeamUtils;

import com.gregtechceu.gtceu.api.machine.MetaMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;

import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface ITransferData {

    UUID ownerId();

    int throughput();

    MetaMachine machine();

    default Component getInfo(Format format) {
        var machine = machine();
        int cwu = throughput();
        String pos = machine.getBlockPos().toShortString();
        return Component.translatable(machine.getBlockState().getBlock().getDescriptionId())
            .withStyle(
                Style.EMPTY.withHoverEvent(
                    new HoverEvent(
                        HoverEvent.Action.SHOW_TEXT,
                        Component
                            .translatable(
                                "recipe.condition.dimension.tooltip", machine.getLevel().dimension().location()
                            ).append(" [").append(pos).append("] ")
                            .append(
                                Component.translatable(
                                    "sftcore.machine.wireless_monitor.tooltip.0",
                                    TeamUtils.getName(machine.getLevel(), ownerId())
                                )
                            )
                    )
                )
            ).append((cwu > 0 ? " +" : " ") + NumberUtils.formatInt(cwu, format));
    }
}
