package org.leodreamer.sftcore.common.item.mekterminal.config.impl;

import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.config.BoundedIntEntry;
import org.leodreamer.sftcore.common.item.mekterminal.config.BuilderBaseConfig;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class InductionMatrixConfig extends BuilderBaseConfig {

    public final BoundedIntEntry width;
    public final BoundedIntEntry height;
    public final BoundedIntEntry depth;

    private InductionMatrixConfig(MekTerminalData data) {
        super(data, "induction_matrix");
        this.width = entry("width", 3, 18, 5);
        this.height = entry("height", 3, 18, 5);
        this.depth = entry("depth", 3, 18, 5);
    }

    public static InductionMatrixConfig resolve(MekTerminalData data) {
        return data.resolve(InductionMatrixConfig.class, InductionMatrixConfig::new);
    }
}
