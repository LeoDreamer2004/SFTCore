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

    @WrapWithCondition(
        method = "register",
        at = @At(value = "INVOKE", target = "Lnet/neoforged/fml/ModLoader;postEvent(Lnet/neoforged/bus/api/Event;)V")
    )
    private static boolean sftcore$dispatchContentEvent(Event event) {
        return !(event instanceof ContentModificationEvent<?> modification) ||
            !ContentEventDispatcher.tryPost(modification);
    }
}
