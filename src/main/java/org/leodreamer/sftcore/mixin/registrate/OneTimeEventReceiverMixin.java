package org.leodreamer.sftcore.mixin.registrate;

import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.OneTimeEventReceiver;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = OneTimeEventReceiver.class, remap = false)
public abstract class OneTimeEventReceiverMixin {

    @Unique
    private static final Table<GTRegistrate, Class<?>, List<? extends Consumer<?>>> sftcore$batches = HashBasedTable
        .create();

    // Only the normal-priority overload used by Registrate's client builders.
    @WrapMethod(
        method = "addModListener(Lcom/tterrag/registrate/AbstractRegistrate;Ljava/lang/Class;Ljava/util/function/Consumer;)V"
    )
    private static <T extends Event & IModBusEvent> void sftcore$batchClientHandlers(
        AbstractRegistrate<?> owner, Class<T> evtClass, Consumer<T> listener, Operation<Void> original
    ) {
        if (
            !(owner instanceof GTRegistrate registrate) || owner.getModEventBus() == null ||
                (evtClass != RegisterColorHandlersEvent.Item.class &&
                    evtClass != RegisterColorHandlersEvent.Block.class &&
                    evtClass != RegisterClientExtensionsEvent.class && evtClass != FMLClientSetupEvent.class)
        ) {
            original.call(owner, evtClass, listener);
            return;
        }

        synchronized (sftcore$batches) {
            // Each column contains only handlers registered for this exact event class.
            @SuppressWarnings("unchecked")
            var batch = (List<Consumer<T>>) sftcore$batches.get(registrate, evtClass);
            if (batch != null) {
                batch.add(listener);
                return;
            }
            var handlers = new ArrayList<Consumer<T>>();
            handlers.add(listener);
            sftcore$batches.put(registrate, evtClass, handlers);
            Consumer<T> dispatch = event -> {
                synchronized (sftcore$batches) {
                    sftcore$batches.remove(registrate, evtClass);
                }
                handlers.forEach(handler -> handler.accept(event));
                handlers.clear();
            };
            original.call(owner, evtClass, dispatch);
        }
    }
}
