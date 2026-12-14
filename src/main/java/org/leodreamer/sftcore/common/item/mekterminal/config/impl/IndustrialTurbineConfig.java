package org.leodreamer.sftcore.common.item.mekterminal.config.impl;

import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.config.BoundedIntEntry;
import org.leodreamer.sftcore.common.item.mekterminal.config.BuilderBaseConfig;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class IndustrialTurbineConfig extends BuilderBaseConfig {

    private static final String WIDTH = "width";

    public final BoundedIntEntry height;
    public final BoundedIntEntry rotors;

    private IndustrialTurbineConfig(MekTerminalData data) {
        super(data, "industrial_turbine");
        this.rotors = entry("rotors", 1, 14, 4);
        this.height = entry("height", this::getMinimumHeight, () -> 18, 8);
    }

    public static IndustrialTurbineConfig resolve(MekTerminalData data) {
        return data.resolve(IndustrialTurbineConfig.class, IndustrialTurbineConfig::new);
    }

    // Width (custom: odd, dynamic min from rotors, direction-aware rounding)

    public int getWidth() {
        return roundUpOdd(Math.clamp(values.getOrDefault(WIDTH, 5), getMinimumWidth(), 17));
    }

    public void setWidth(int requestedWidth) {
        int current = getWidth();
        int normalized = Math.clamp(requestedWidth, getMinimumWidth(), 17);
        // Both limits are odd, so rounding an even width in either direction stays in range.
        if ((normalized & 1) == 0) {
            normalized += requestedWidth < current ? -1 : 1;
        }
        values.put(WIDTH, normalized);
        changed();
    }

    public int getMinimumWidth() {
        return roundUpOdd(Math.max(5, rotors.get() / 2 + 3));
    }

    public int getMinimumHeight() {
        return rotors.get() + 4;
    }

    public int getComplexY() {
        return rotors.get() + 1;
    }

    public int getFirstUpperY() {
        return getComplexY() + 1;
    }

    private int roundUpOdd(int value) {
        return (value & 1) == 0 ? value + 1 : value;
    }
}
