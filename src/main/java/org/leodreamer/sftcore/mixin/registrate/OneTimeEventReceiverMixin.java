package org.leodreamer.sftcore.mixin.registrate;

import net.minecraftforge.eventbus.ListenerList;
import net.minecraftforge.eventbus.api.IEventListener;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tterrag.registrate.util.OneTimeEventReceiver;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

@Mixin(value = OneTimeEventReceiver.class, remap = false)
public class OneTimeEventReceiverMixin {

    @Shadow
    @Final
    private static Logger log;

    @Unique
    private static final ThreadLocal<Map<ListenerList, Set<Integer>>> sftcore$pendingCaches = new ThreadLocal<>();

    @Unique
    private static final IEventListener[] sftcore$emptyListeners = new IEventListener[0];

    @ModifyArg(
        method = "onLoadComplete",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraftforge/fml/event/lifecycle/FMLLoadCompleteEvent;enqueueWork(Ljava/lang/Runnable;)Ljava/util/concurrent/CompletableFuture;"
        ),
        index = 0
    )
    private static Runnable sftcore$batchCacheRebuilds(Runnable cleanup) {
        return () -> {
            var previous = sftcore$pendingCaches.get();
            var pending = new IdentityHashMap<ListenerList, Set<Integer>>();
            sftcore$pendingCaches.set(pending);
            try {
                cleanup.run();
            } finally {
                if (previous == null) {
                    sftcore$pendingCaches.remove();
                } else {
                    sftcore$pendingCaches.set(previous);
                }
                pending.forEach((list, buses) -> buses.forEach(busId -> {
                    try {
                        list.getListeners(busId);
                    } catch (Throwable ex) {
                        log.warn(
                            "Failed to clear listener list of one-time event receiver, so the receiver has leaked. This is not a big deal.",
                            ex
                        );
                    }
                }));
            }
        };
    }

    @WrapOperation(
        method = "lambda$onLoadComplete$0",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraftforge/eventbus/ListenerList;getListeners(I)[Lnet/minecraftforge/eventbus/api/IEventListener;"
        )
    )
    private static IEventListener[] sftcore$deferCacheRebuild(
        ListenerList list, int id, Operation<IEventListener[]> original
    ) {
        var pending = sftcore$pendingCaches.get();
        if (pending == null) {
            return original.call(list, id);
        }
        pending.computeIfAbsent(list, key -> new LinkedHashSet<>()).add(id);
        // Registrate discards this result; rebuild once after all unregister calls instead.
        return sftcore$emptyListeners;
    }
}
