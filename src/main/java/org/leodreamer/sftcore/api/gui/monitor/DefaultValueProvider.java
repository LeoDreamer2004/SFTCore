package org.leodreamer.sftcore.api.gui.monitor;

public interface DefaultValueProvider<T extends Enum<T>> {

    T getDefaultValue();
}
