package org.leodreamer.sftcore.api.gui.monitor;

public enum Statistics {

    TEAM,
    GLOBAL;

    public static Statistics getDefaultValue() {
        return TEAM;
    }
}
