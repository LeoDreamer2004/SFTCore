package org.leodreamer.sftcore.integration.gregtech;

import com.gregtechceu.gtceu.api.events.ContentModificationEvent;

import net.minecraft.MethodsReturnNonnullByDefault;

import net.neoforged.bus.EventBus;
import net.neoforged.bus.ListenerList;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModLoader;
import org.jetbrains.annotations.Nullable;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@SuppressWarnings("UnstableApiUsage")
public final class ContentEventDispatcher {

    private static final EventPriority[] PHASES = EventPriority.values();
    private static final @Nullable MethodHandle GET_LISTENERS = findListenerLookup();

    private ContentEventDispatcher() {}

    // FML's bus is loaded before mixins. Only use the fast path on the known bus implementation.
    private static @Nullable MethodHandle findListenerLookup() {
        try {
            return MethodHandles.privateLookupIn(EventBus.class, MethodHandles.lookup())
                .findVirtual(EventBus.class, "getListenerList", MethodType.methodType(ListenerList.class, Class.class));
        } catch (ReflectiveOperationException | SecurityException ignored) {
            return null;
        }
    }

    public static boolean tryPost(ContentModificationEvent<?> event) {
        var lookup = GET_LISTENERS;
        if (lookup == null || ModLoader.hasErrors()) {
            return false;
        }
        var type = event.getClass();
        var mods = ModList.get().getSortedMods();
        for (var phase : PHASES) {
            for (var mod : mods) {
                var bus = mod.getEventBus();
                if (bus != null && hasListeners(lookup, bus, type, phase)) {
                    mod.acceptEvent(phase, event);
                }
            }
        }
        return true;
    }

    private static boolean hasListeners(MethodHandle lookup, IEventBus bus, Class<?> type, EventPriority phase) {
        if (bus.getClass() != EventBus.class) {
            return true;
        }
        // Other mods can still subscribe during construction. Never cache a negative answer.
        try {
            var list = (ListenerList) lookup.invokeExact((EventBus) bus, type);
            return list.getPhaseListeners(phase).length != 0;
        } catch (Error error) {
            throw error;
        } catch (Throwable ignored) {
            // Fall back for this dispatch only: earlier phases may already have run.
            return true;
        }
    }
}
