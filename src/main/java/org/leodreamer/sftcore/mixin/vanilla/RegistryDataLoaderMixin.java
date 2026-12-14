package org.leodreamer.sftcore.mixin.vanilla;

import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManager;

import com.mojang.serialization.Decoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(RegistryDataLoader.class)
public abstract class RegistryDataLoaderMixin {

    /**
     * Skip the GTM Ores
     */
    @Inject(method = "loadContentsFromManager", at = @At("HEAD"), cancellable = true)
    private static <T> void sftcore$skipOreVeins(
        ResourceManager resourceManager, RegistryOps.RegistryInfoLookup lookup,
        WritableRegistry<T> registry, Decoder<T> codec,
        Map<ResourceKey<?>, Exception> loadingErrors, CallbackInfo ci
    ) {
        if (GTRegistries.Keys.ORE_VEIN.equals(registry.key())) {
            ci.cancel();
        }
    }
}
