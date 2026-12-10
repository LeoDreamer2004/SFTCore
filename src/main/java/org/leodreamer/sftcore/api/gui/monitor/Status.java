package org.leodreamer.sftcore.api.gui.monitor;

public enum Status {

    ALL,
    IN,
    OUT;

    public static Status getDefaultValue() {
        return ALL;
    }
}
