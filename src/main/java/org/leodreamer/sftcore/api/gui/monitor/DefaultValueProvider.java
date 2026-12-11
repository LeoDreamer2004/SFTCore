package org.leodreamer.sftcore.api.gui.monitor;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface DefaultValueProvider<T extends Enum<T>> {

    T getDefaultValue();
}
