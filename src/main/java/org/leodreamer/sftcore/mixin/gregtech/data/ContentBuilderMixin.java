package org.leodreamer.sftcore.mixin.gregtech.data;

import org.leodreamer.sftcore.integration.gregtech.ContentEventDispatcher;

import com.gregtechceu.gtceu.api.events.ContentModificationEvent;
import com.gregtechceu.gtceu.api.registry.registrate.builder.GTRecipeTypeBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.builder.MachineBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.builder.TagPrefixBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.neoforged.bus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = { MachineBuilder.class, TagPrefixBuilder.class, GTRecipeTypeBuilder.class }, remap = false)
public abstract class ContentBuilderMixin {

    // Each builder has a different covariant return type. Only the implementation dispatches the event.
    @WrapWithCondition(
        method = "createEntry*",
        allow = 1,
        at = @At(value = "INVOKE", target = "Lnet/neoforged/fml/ModLoader;postEvent(Lnet/neoforged/bus/api/Event;)V")
    )
    private static boolean sftcore$dispatchContentEvent(Event e) {
        return !(e instanceof ContentModificationEvent<?> modification) ||
            !ContentEventDispatcher.tryPost(modification);
    }
}
