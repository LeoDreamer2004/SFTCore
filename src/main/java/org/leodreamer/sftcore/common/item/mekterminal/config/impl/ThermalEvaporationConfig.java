package org.leodreamer.sftcore.common.item.mekterminal.config.impl;

import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.config.BoundedIntEntry;
import org.leodreamer.sftcore.common.item.mekterminal.config.BuilderBaseConfig;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class ThermalEvaporationConfig extends BuilderBaseConfig {

    public static final int WIDTH = 4;
    public static final int DEPTH = 4;

    public final BoundedIntEntry height;

    private ThermalEvaporationConfig(MekTerminalData data) {
        super(data, "thermal_evaporation");
        this.height = entry("height", 3, 18, 4);
    }

    public static ThermalEvaporationConfig resolve(MekTerminalData data) {
        return data.resolve(ThermalEvaporationConfig.class, ThermalEvaporationConfig::new);
    }
}
