package org.leodreamer.sftcore.api.feature;

import org.leodreamer.sftcore.common.machine.trait.WirelessGridHolder;

import com.gregtechceu.gtceu.integration.ae2.machine.feature.IGridConnectedMachine;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IWirelessAEMachine extends IGridConnectedMachine {

    WirelessGridHolder sftcore$getWirelessHolder();
}
