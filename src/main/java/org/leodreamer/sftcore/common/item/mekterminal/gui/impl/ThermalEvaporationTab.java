package org.leodreamer.sftcore.common.item.mekterminal.gui.impl;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.builder.impl.ThermalEvaporationBuilder;
import org.leodreamer.sftcore.common.item.mekterminal.config.impl.ThermalEvaporationConfig;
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
public final class ThermalEvaporationTab extends MekTerminalTab<ThermalEvaporationBuilder> {

    @RegisterLanguage("Thermal Evaporation Tower")
    public static final String TITLE = "item.sftcore.mek_terminal.tab.thermal_evaporation";

    @RegisterLanguage("Height")
    public static final String HEIGHT = "item.sftcore.mek_terminal.thermal_evaporation.height";

    public ThermalEvaporationTab(ThermalEvaporationBuilder builder, ItemStack terminal, PanelSyncManager syncManager) {
        super(builder, terminal, syncManager);
    }

    @Override
    public Component title() {
        return Component.translatable(TITLE);
    }

    @Override
    protected Flow createContent(Flow container) {
        var config = ThermalEvaporationConfig.resolve(MekTerminalData.read(terminal));
        config.bind(terminal);
        return container.child(intRow("height", HEIGHT, config.height::get, config.height::set));
    }
}
