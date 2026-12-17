package org.leodreamer.sftcore.integration.xaero;

import java.util.IdentityHashMap;

public final class XaeroHudCache {

    // Keyed by config manager or MapWorld. Never expose HUD state to the map reader thread.
    private static final ThreadLocal<IdentityHashMap<Object, Object>> ACTIVE = new ThreadLocal<>();
    private final IdentityHashMap<Object, Object> entries = new IdentityHashMap<>();

    public void render(Runnable draw) {
        if (ACTIVE.get() != null) {
            draw.run();
            return;
        }
        ACTIVE.set(entries);
        try {
            draw.run();
        } finally {
            ACTIVE.remove();
            entries.clear();
        }
    }

    public static Object get(Object owner) {
        var cache = ACTIVE.get();
        return cache == null ? null : cache.get(owner);
    }

    public static void put(Object owner, Object value) {
        var cache = ACTIVE.get();
        if (cache != null && value != null) {
            cache.put(owner, value);
        }
    }
}
