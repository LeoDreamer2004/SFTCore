package org.leodreamer.sftcore.api.wireless.cwu.record;

import org.leodreamer.sftcore.api.wireless.cwu.feature.ITransferData;

import com.gregtechceu.gtceu.api.machine.MetaMachine;

import net.minecraft.MethodsReturnNonnullByDefault;

import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record BasicTransferData(UUID ownerId, int throughput, MetaMachine machine) implements ITransferData {}
