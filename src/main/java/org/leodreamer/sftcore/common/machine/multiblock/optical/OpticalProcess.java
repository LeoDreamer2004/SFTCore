package org.leodreamer.sftcore.common.machine.multiblock.optical;

import org.leodreamer.sftcore.common.optics.OpticalDevice;

import net.minecraft.network.chat.Component;

import org.jetbrains.annotations.Nullable;

/** A process readout accompanies the individual input beams in the controller overlay. */
public interface OpticalProcess extends OpticalDevice {

    default @Nullable Component getProcessStatus() {
        return null;
    }
}
