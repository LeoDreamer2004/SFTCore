package org.leodreamer.sftcore.api.wireless.energy.record;

import org.leodreamer.sftcore.api.wireless.energy.feature.ITransferData;

import com.gregtechceu.gtceu.api.machine.MetaMachine;

import java.math.BigInteger;
import java.util.UUID;

public record BasicTransferData(UUID ownerId, BigInteger throughput, MetaMachine machine) implements ITransferData {}
