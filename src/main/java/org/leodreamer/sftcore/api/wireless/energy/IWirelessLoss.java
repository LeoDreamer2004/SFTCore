package org.leodreamer.sftcore.api.wireless.energy;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IWirelessLoss {

    LossType LossType();

    long LossNumber();
}
