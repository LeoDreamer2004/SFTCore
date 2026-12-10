package org.leodreamer.sftcore.api.wireless.cwu.record;

import org.leodreamer.sftcore.api.wireless.cwu.feature.ITransferData;

import com.gregtechceu.gtceu.api.machine.MetaMachine;

import java.util.UUID;

public record BasicTransferData(UUID ownerId, int throughput, MetaMachine machine) implements ITransferData {}
