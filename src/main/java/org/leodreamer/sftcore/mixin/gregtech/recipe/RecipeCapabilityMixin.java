package org.leodreamer.sftcore.mixin.gregtech.recipe;

import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.content.Content;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.serialization.Codec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = RecipeCapability.class, remap = false)
public abstract class RecipeCapabilityMixin {

    @Unique
    private static final Map<RecipeCapability<?>, Codec<List<Content>>> sftcore$contentCodecs = new ConcurrentHashMap<>();

    @WrapMethod(method = "contentCodec")
    private static Codec<List<Content>> sftcore$reuseContentCodec(
        RecipeCapability<?> capability, Operation<Codec<List<Content>>> original
    ) {
        // Cache the immutable codec, not its decoded contents or registry context.
        return sftcore$contentCodecs.computeIfAbsent(capability, original::call);
    }
}
