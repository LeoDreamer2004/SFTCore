package org.leodreamer.sftcore.common.optics;

public interface OpticalDevice {

    OpticalPorts getOpticalPorts();

    void opticsChanged();

    default void supplyChanged() {
        opticsChanged();
    }
}
