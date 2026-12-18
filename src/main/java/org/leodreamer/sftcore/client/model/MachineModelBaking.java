package org.leodreamer.sftcore.client.model;

import com.gregtechceu.gtceu.client.model.machine.MachineRenderState;
import com.gregtechceu.gtceu.client.model.machine.multipart.MultiPartUnbakedModel;
import com.gregtechceu.gtceu.client.model.machine.variant.MultiVariantModel;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.UnbakedModel;

import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.BiConsumer;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MachineModelBaking implements BiConsumer<MachineRenderState, UnbakedModel> {

    private final BiConsumer<MachineRenderState, UnbakedModel> bake;
    private final Map<MachineRenderState, BakedModel> baseModels;
    private final @Nullable MultiPartUnbakedModel multipart;
    private final Map<UnbakedModel, BakedModel> baked;

    public MachineModelBaking(
        BiConsumer<MachineRenderState, UnbakedModel> bake,
        Map<MachineRenderState, BakedModel> baseModels,
        @Nullable MultiPartUnbakedModel multipart
    ) {
        this.bake = bake;
        this.baseModels = baseModels;
        this.multipart = multipart != null && canShare(multipart) ? multipart : null;
        // One invocation has a single rotation, sprite getter and baker. Never retain models across invocations.
        this.baked = new IdentityHashMap<>(4);
    }

    @Override
    public void accept(MachineRenderState state, UnbakedModel model) {
        // GT fills unmatched states with the multipart object. MachineModel already renders its selected parts.
        if (model == multipart) {
            return;
        }
        var cached = baked.get(model);
        if (cached != null) {
            baseModels.put(state, cached);
            return;
        }
        bake.accept(state, model);
        if (model instanceof MultiVariantModel variant && canShare(variant)) {
            baked.put(model, baseModels.get(state));
        }
    }

    private static boolean canShare(MultiPartUnbakedModel model) {
        for (var selector : model.selectors()) {
            if (!canShare(selector.getVariant())) {
                return false;
            }
        }
        return true;
    }

    private static boolean canShare(MultiVariantModel model) {
        for (var variant : model.variants()) {
            var resolved = variant.getResolvedModel();
            if (
                !(resolved instanceof BlockModel block) || block.getClass() != BlockModel.class ||
                    block.customData.hasCustomGeometry() || !block.getOverrides().isEmpty()
            ) {
                return false;
            }
        }
        return true;
    }
}
