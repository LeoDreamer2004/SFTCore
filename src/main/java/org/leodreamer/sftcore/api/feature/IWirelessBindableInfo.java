package org.leodreamer.sftcore.api.feature;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IWirelessBindableInfo {

    boolean isTransmitter();

    boolean isBound();

    String getBindPos();
}
