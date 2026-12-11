package org.leodreamer.sftcore.common.item.mekterminal.config.impl;

import org.leodreamer.sftcore.common.item.mekterminal.config.BoundedIntEntry;
import org.leodreamer.sftcore.common.item.mekterminal.config.BuilderBaseConfig;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class InductionMatrixConfig extends BuilderBaseConfig {

    public final BoundedIntEntry width;
    public final BoundedIntEntry height;
    public final BoundedIntEntry depth;

    public InductionMatrixConfig(CompoundTag terminalTag) {
        super(terminalTag, "induction_matrix");
        this.width = entry("width", 3, 18, 5);
        this.height = entry("height", 3, 18, 5);
        this.depth = entry("depth", 3, 18, 5);
    }

    public static InductionMatrixConfig resolve(CompoundTag terminalTag) {
        return new InductionMatrixConfig(terminalTag);
    }
}
