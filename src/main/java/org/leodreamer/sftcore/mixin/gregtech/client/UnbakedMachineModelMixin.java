package org.leodreamer.sftcore.mixin.gregtech.client;

import org.leodreamer.sftcore.client.model.MachineModelBaking;

import com.gregtechceu.gtceu.client.model.machine.MachineRenderState;
import com.gregtechceu.gtceu.client.model.machine.UnbakedMachineModel;
import com.gregtechceu.gtceu.client.model.machine.multipart.MultiPartBakedModel;
import com.gregtechceu.gtceu.client.model.machine.multipart.MultiPartUnbakedModel;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.UnbakedModel;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;
import java.util.function.BiConsumer;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = UnbakedMachineModel.class, remap = false)
public abstract class UnbakedMachineModelMixin {

    @Shadow
    @Final
    private Map<MachineRenderState, UnbakedModel> models;

    @Shadow
    @Final
    @Nullable
    private MultiPartUnbakedModel multiPart;

    @WrapOperation(
        method = "bake",
        at = @At(value = "INVOKE", target = "Ljava/util/Map;forEach(Ljava/util/function/BiConsumer;)V")
    )
    private void sftcore$bakeDistinctModels(
        Map<MachineRenderState, UnbakedModel> states, BiConsumer<MachineRenderState, UnbakedModel> action,
        Operation<Void> original, @Local(name = "baseModels") Map<MachineRenderState, BakedModel> baseModels
    ) {
        if (multiPart == null && states.size() <= 1) {
            original.call(states, action);
            return;
        }
        original.call(states, new MachineModelBaking(action, baseModels, multiPart));
    }

    @ModifyExpressionValue(
        method = "bake",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/client/model/machine/multipart/MultiPartUnbakedModel;bake(Lnet/minecraft/client/resources/model/ModelBaker;Ljava/util/function/Function;Lnet/minecraft/client/resources/model/ModelState;)Lcom/gregtechceu/gtceu/client/model/machine/multipart/MultiPartBakedModel;"
        )
    )
    private MultiPartBakedModel sftcore$restoreUnmatchedStates(
        MultiPartBakedModel baked, @Local(name = "baseModels") Map<MachineRenderState, BakedModel> baseModels
    ) {
        // Keep GT's default part as a fallback when a resource pack has no selector for this state.
        models.forEach((state, model) -> {
            if (model == multiPart && !baseModels.containsKey(state) && baked.getSelectors(state).isEmpty()) {
                baseModels.put(state, baked);
            }
        });
        return baked;
    }
}
