package org.leodreamer.sftcore.common.item;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.gui.monitor.*;
import org.leodreamer.sftcore.api.wireless.energy.WirelessEnergyContainer;
import org.leodreamer.sftcore.api.wireless.energy.feature.IWirelessMonitor;
import org.leodreamer.sftcore.client.gui.WirelessHudLayout;
import org.leodreamer.sftcore.util.NumberFormatting;
import org.leodreamer.sftcore.util.NumberUtils;
import org.leodreamer.sftcore.util.TagUtils;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.item.armor.ArmorUtils;
import com.gregtechceu.gtceu.api.item.component.IItemHUDProvider;
import com.gregtechceu.gtceu.api.mui.IItemUIHolder;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.value.sync.StringSyncValue;
import brachy.modularui.widgets.layout.Flow;
import lombok.Getter;
import lombok.Setter;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class WirelessEnergyTerminalBehavior implements IItemUIHolder, IItemHUDProvider {

    @RegisterLanguage("Electricity Statistics：%s     Display Format：%s    Power status：%s\nSorting rules：%s")
    public static final String TOOLTIP_STATISTICS_ENERGY = "sftcore.machine.wireless_monitor.tooltip.statistics.energy";

    @RegisterLanguage("CWU Statistics：%s     Display Format：%s    CWU status：%s")
    public static final String TOOLTIP_STATISTICS_CWU = "sftcore.machine.wireless_monitor.tooltip.statistics.cwu";

    @RegisterLanguage("Average Net ALL：%s EU (%s A %s§r)")
    public static final String HUD_1 = "item.sftcore.wireless_energy_terminal.hud.1";

    @RegisterLanguage("Average Net IN：%s EU (%s A %s§r)")
    public static final String HUD_2 = "item.sftcore.wireless_energy_terminal.hud.2";

    @RegisterLanguage("Average Net OUT：%s EU (%s A %s§r)")
    public static final String HUD_3 = "item.sftcore.wireless_energy_terminal.hud.3";

    @RegisterLanguage("Total Energy：%s EU (%s A %s§r)")
    public static final String HUD_4 = "item.sftcore.wireless_energy_terminal.hud.4";

    @OnlyIn(Dist.CLIENT)
    private WirelessHudLayout hud;

    private static final String STATISTICS = "statistics";

    private static final String FORMAT = "format";

    private static final String POWER_STATUS = "power_status";

    private static final String SORTING_RULES = "sorting_rules";

    public WirelessEnergyTerminalBehavior() {
        if (GTCEu.isClientSide() && !GTCEu.isDataGen()) {
            this.hud = new WirelessHudLayout();
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public ModularPanel<?> buildUI(PlayerInventoryGuiData<?> data, PanelSyncManager syncManager, UISettings settings) {
        var stack = data.getUsedItemStack();
        if (!TagUtils.hasTagKey("UUID", stack)) {
            TagUtils.setUUID(data.getPlayer().getUUID(), stack);
        }
        var monitor = new WirelessMonitor(data.getPlayer().getUUID(), data.getPlayer().level());
        var display = new StringSyncValue(() -> "", () -> buildDisplayString(monitor, stack));
        syncManager.syncValue("wireless_energy_terminal_display", display);
        return ModularPanel.defaultPanel("wireless_energy_terminal", WirelessMonitorUI.TEXT_WIDTH + 24, 178)
            .background(GTGuiTextures.BACKGROUND).child(
                Flow.column().margin(7).childPadding(4).widthRel(1).heightRel(1)
                    .child(Text.of(stack.getHoverName()).asWidget().horizontalCenter()).child(createButtons(stack))
                    .child(
                        WirelessMonitorUI.display(display, 128).widthRel(1)
                    )
            );
    }

    private String buildDisplayString(WirelessMonitor monitor, ItemStack stack) {
        var text = monitor
            .getDisplayText(getStatistics(stack), getFormat(stack), getPowerStatus(stack), getSortingRules(stack));
        return text.stream().map(Component::getString).collect(Collectors.joining("\n"));
    }

    private Flow createButtons(ItemStack stack) {
        return WirelessMonitorUI.options(
            WirelessMonitorUI.cycle(() -> getStatistics(stack), value -> setStatistics(value, stack)),
            WirelessMonitorUI.cycle(() -> getFormat(stack), value -> setFormat(value, stack)),
            WirelessMonitorUI.cycle(() -> getPowerStatus(stack), value -> setPowerStatus(value, stack)),
            WirelessMonitorUI.cycle(() -> getSortingRules(stack), value -> setSortingRules(value, stack))
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void drawHUD(ItemStack stack, ArmorUtils.ModularHUD hudStrings, GuiGraphics guiGraphics) {
        var uuid = TagUtils.getUUID(stack);
        var all = BigDecimal.ZERO;
        var in = BigDecimal.ZERO;
        var out = BigDecimal.ZERO;
        var storage = BigInteger.ZERO;
        if (uuid != null) {
            var container = WirelessEnergyContainer.getOrCreateContainer(uuid);
            if (container != null) {
                all = container.getEnergyStat().getAvg(Status.ALL);
                in = container.getEnergyStat().getAvg(Status.IN);
                out = container.getEnergyStat().getAvg(Status.OUT);
                storage = container.getStorage();
            }
        }
        this.hud
            .newString(
                Component.translatable(
                    HUD_1,
                    Component.literal(NumberUtils.formatBigDecimalNumberOrSic(all))
                        .withStyle(ChatFormatting.DARK_PURPLE),
                    Component.literal(NumberUtils.formatBigDecimalNumberOrSic(NumberFormatting.voltageAmperage(all))),
                    NumberFormatting.voltageName(all)
                )
            );
        this.hud.newString(
            Component.translatable(
                HUD_2,
                Component.literal(NumberUtils.formatBigDecimalNumberOrSic(in)).withStyle(ChatFormatting.DARK_BLUE),
                Component.literal(NumberUtils.formatBigDecimalNumberOrSic(NumberFormatting.voltageAmperage(in))),
                NumberFormatting.voltageName(in)
            )
        );
        this.hud.newString(
            Component.translatable(
                HUD_3,
                Component.literal(NumberUtils.formatBigDecimalNumberOrSic(out)).withStyle(ChatFormatting.DARK_RED),
                Component.literal(NumberUtils.formatBigDecimalNumberOrSic(NumberFormatting.voltageAmperage(out))),
                NumberFormatting.voltageName(out)
            )
        );
        this.hud.newString(
            Component.translatable(
                HUD_4,
                Component.literal(NumberUtils.formatBigIntegerNumberOrSic(storage)).withStyle(ChatFormatting.DARK_AQUA),
                Component.literal(
                    NumberUtils.formatBigDecimalNumberOrSic(NumberFormatting.voltageAmperage(new BigDecimal(storage)))
                ), NumberFormatting.voltageName(new BigDecimal(storage))
            )
        );
        this.hud.draw(guiGraphics);
        this.hud.reset();
    }

    private void setStatistics(Statistics enumType, ItemStack stack) {
        TagUtils.setEnumTag(STATISTICS, enumType, stack);
    }

    private Statistics getStatistics(ItemStack stack) {
        return TagUtils.getEnumTag(STATISTICS, stack, Statistics.class, Statistics::getDefaultValue);
    }

    private void setFormat(Format enumType, ItemStack stack) {
        TagUtils.setEnumTag(FORMAT, enumType, stack);
    }

    private Format getFormat(ItemStack stack) {
        return TagUtils.getEnumTag(FORMAT, stack, Format.class, Format::getDefaultValue);
    }

    private void setPowerStatus(Status enumType, ItemStack stack) {
        TagUtils.setEnumTag(POWER_STATUS, enumType, stack);
    }

    private Status getPowerStatus(ItemStack stack) {
        return TagUtils.getEnumTag(POWER_STATUS, stack, Status.class, Status::getDefaultValue);
    }

    private void setSortingRules(Sorting enumType, ItemStack stack) {
        TagUtils.setEnumTag(SORTING_RULES, enumType, stack);
    }

    private Sorting getSortingRules(ItemStack stack) {
        return TagUtils.getEnumTag(SORTING_RULES, stack, Sorting.class, Sorting::getDefaultValue);
    }

    private static class WirelessMonitor implements IWirelessMonitor {

        private WirelessMonitor(UUID uuid, Level level) {
            this.uuid = uuid;
            this.level = level;
        }

        private final UUID uuid;

        private final Level level;

        @Getter
        @Setter
        private WirelessEnergyContainer wirelessEnergyContainerCache;

        @Override
        @Nullable
        public UUID getUUID() {
            return uuid;
        }

        @Override
        public boolean display() {
            return false;
        }

        @Override
        public Level getMonitorLevel() {
            return level;
        }
    }
}
