package org.leodreamer.sftcore.common.item.mekterminal.gui.impl;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.builder.impl.ThermalBoilerBuilder;
import org.leodreamer.sftcore.common.item.mekterminal.config.impl.ThermalBoilerConfig;
import org.leodreamer.sftcore.common.item.mekterminal.gui.MekTerminalTab;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.layout.Flow;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class ThermalBoilerTab extends MekTerminalTab<ThermalBoilerBuilder> {

    @RegisterLanguage("Thermoelectric Boiler")
    public static final String TITLE = "item.sftcore.mek_terminal.tab.thermal_boiler";

    @RegisterLanguage("Width")
    public static final String WIDTH = "item.sftcore.mek_terminal.thermal_boiler.width";

    @RegisterLanguage("Height")
    public static final String HEIGHT = "item.sftcore.mek_terminal.thermal_boiler.height";

    @RegisterLanguage("Depth")
    public static final String DEPTH = "item.sftcore.mek_terminal.thermal_boiler.depth";

    @RegisterLanguage("Lower Layers")
    public static final String LOWER_HEIGHT = "item.sftcore.mek_terminal.thermal_boiler.lower_height";

    public ThermalBoilerTab(ThermalBoilerBuilder builder, ItemStack terminal, PanelSyncManager syncManager) {
        super(builder, terminal, syncManager);
    }

    @Override
    public Component title() {
        return Component.translatable(TITLE);
    }

    @Override
    protected Flow createContent(Flow container) {
        var config = ThermalBoilerConfig.resolve(MekTerminalData.read(terminal));
        config.bind(terminal);
        return container.child(intRow("width", WIDTH, config.width::get, config.width::set))
            .child(intRow("height", HEIGHT, config.height::get, config.height::set))
            .child(intRow("depth", DEPTH, config.depth::get, config.depth::set))
            .child(intRow("lower", LOWER_HEIGHT, config.lowerHeight::get, config.lowerHeight::set));
    }
}
