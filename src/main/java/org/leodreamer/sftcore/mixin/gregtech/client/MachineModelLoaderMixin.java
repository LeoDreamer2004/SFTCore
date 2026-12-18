package org.leodreamer.sftcore.mixin.gregtech.client;

import com.gregtechceu.gtceu.client.model.machine.MachineModelLoader;
import com.gregtechceu.gtceu.client.model.machine.variant.MultiVariantModel;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = MachineModelLoader.class, remap = false)
public abstract class MachineModelLoaderMixin {

    @WrapOperation(
        method = "read(Lcom/google/gson/JsonObject;Lcom/google/gson/JsonDeserializationContext;)Lcom/gregtechceu/gtceu/client/model/machine/UnbakedMachineModel;",
        at = @At(
            value = "INVOKE",
            target = "Lcom/google/gson/Gson;fromJson(Lcom/google/gson/JsonElement;Ljava/lang/Class;)Ljava/lang/Object;"
        )
    )
    private Object sftcore$reuseMachineVariants(
        Gson gson, JsonElement json, Class<?> classOfT, Operation<Object> original,
        @Share("variants") LocalRef<Map<JsonElement, MultiVariantModel>> variants
    ) {
        if (classOfT != MultiVariantModel.class || !sftcore$isSimpleVariant(json)) {
            return original.call(gson, json, classOfT);
        }
        // Keep the complete variant as the key, including rotation, UV lock and weight. The map dies with read().
        if (variants.get() == null) {
            variants.set(new HashMap<>());
        }
        return variants.get().computeIfAbsent(json, key -> (MultiVariantModel) original.call(gson, key, classOfT));
    }

    @Unique
    private static boolean sftcore$isSimpleVariant(JsonElement json) {
        if (!(json instanceof JsonObject variant) || !(variant.get("model") instanceof JsonObject model)) {
            return false;
        }
        // Only intern plain texture substitutions. Custom loaders can consume or mutate their JSON.
        return model.size() == 2 && model.has("parent") && model.has("textures");
    }
}
