package org.leodreamer.sftcore.integration.ae2.feature;

import org.leodreamer.sftcore.integration.ae2.logic.WirelessGrid;

import com.gregtechceu.gtceu.integration.ae2.machine.feature.IGridConnectedMachine;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IWirelessAEMachine extends IGridConnectedMachine {

    void sftcore$setWirelessGrid(@Nullable WirelessGrid grid);
}
