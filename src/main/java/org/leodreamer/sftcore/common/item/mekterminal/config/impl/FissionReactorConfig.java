package org.leodreamer.sftcore.common.item.mekterminal.config.impl;

import org.leodreamer.sftcore.common.item.mekterminal.config.BoundedIntEntry;
import org.leodreamer.sftcore.common.item.mekterminal.config.BuilderBaseConfig;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class FissionReactorConfig extends BuilderBaseConfig {

    public final BoundedIntEntry width;
    public final BoundedIntEntry height;
    public final BoundedIntEntry depth;

    public FissionReactorConfig(CompoundTag terminalTag) {
        super(terminalTag, "fission_reactor");
        this.width = entry("width", 3, 18, 5);
        this.height = entry("height", 4, 18, 5);
        this.depth = entry("depth", 3, 18, 5);
    }

    public static FissionReactorConfig resolve(CompoundTag terminalTag) {
        return new FissionReactorConfig(terminalTag);
    }
}
