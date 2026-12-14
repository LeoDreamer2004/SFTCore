package org.leodreamer.sftcore.common.item.mekterminal.config.impl;

import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.config.BoundedIntEntry;
import org.leodreamer.sftcore.common.item.mekterminal.config.BuilderBaseConfig;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class ThermalBoilerConfig extends BuilderBaseConfig {

    public final BoundedIntEntry width;
    public final BoundedIntEntry height;
    public final BoundedIntEntry depth;
    public final BoundedIntEntry lowerHeight;

    private ThermalBoilerConfig(MekTerminalData data) {
        super(data, "thermal_boiler");
        this.width = entry("width", 3, 18, 5);
        this.height = entry("height", 5, 18, 6);
        this.depth = entry("depth", 3, 18, 5);
        this.lowerHeight = entry(
            "lower_height",
            () -> 1, this::maxLowerHeight, 2
        );
    }

    public static ThermalBoilerConfig resolve(MekTerminalData data) {
        return data.resolve(ThermalBoilerConfig.class, ThermalBoilerConfig::new);
    }

    public int getDisperserY() {
        return lowerHeight.get() + 1;
    }

    private int maxLowerHeight() {
        return height.get() - 4;
    }
}
