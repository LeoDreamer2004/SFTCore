package org.leodreamer.sftcore.mixin.gregtech.client;

import org.leodreamer.sftcore.client.model.OpticalFiberConnections;
import org.leodreamer.sftcore.client.renderer.structure.StructureLevel;
import org.leodreamer.sftcore.common.block.OpticalFiberBlock;

import com.gregtechceu.gtceu.client.model.ctm.CTMBakedModel;
import com.gregtechceu.gtceu.client.model.ctm.TextureConnections;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = CTMBakedModel.class, remap = false)
public abstract class CTMBakedModelMixin {

    @WrapOperation(
        method = "getQuads",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/client/model/ctm/TextureConnections;getInstance()Lcom/gregtechceu/gtceu/client/model/ctm/TextureConnections;"
        )
    )
    private TextureConnections sftcore$fiberConnections(
        Operation<TextureConnections> original, @Local(argsOnly = true) BlockState state
    ) {
        return state.getBlock() instanceof OpticalFiberBlock ? new OpticalFiberConnections() : original.call();
    }

    @WrapOperation(
        method = "getQuads",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/client/model/ctm/CTMMeshBuilder;buildCTMQuads(Lcom/gregtechceu/gtceu/client/model/ctm/TextureConnections;Ljava/util/List;Lnet/minecraft/core/Direction;)Ljava/util/List;"
        )
    )
    private List<BakedQuad> sftcore$reusePreviewFace(
        TextureConnections connections, List<BakedQuad> base, Direction cullFace, Operation<List<BakedQuad>> original,
        @Local(name = "level") BlockAndTintGetter level, @Local(argsOnly = true) BlockState state
    ) {
        if (level instanceof StructureLevel preview && base.size() == 1 && !state.hasBlockEntity()) {
            return preview.connectedFace(
                base.getFirst(), cullFace, connections, () -> original.call(connections, base, cullFace)
            );
        }
        return original.call(connections, base, cullFace);
    }
}
