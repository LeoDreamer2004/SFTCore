package org.leodreamer.sftcore.client.renderer;

import org.leodreamer.sftcore.common.machine.multiblock.part.AdrStrokeSignalHatchMachine;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.client.model.machine.IControllerModelRenderer;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

/** GT otherwise retextures every formed hatch with the controller's cold chamber casing. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class StrokeSignalCasingRenderer
    extends DynamicRender<MultiblockControllerMachine, StrokeSignalCasingRenderer>
    implements IControllerModelRenderer {

    public static final DynamicRenderType<MultiblockControllerMachine, StrokeSignalCasingRenderer> TYPE = new DynamicRenderType<>(
        MapCodec.unit(StrokeSignalCasingRenderer::new)
    );

    @Override
    public DynamicRenderType<MultiblockControllerMachine, StrokeSignalCasingRenderer> getType() {
        return TYPE;
    }

    @Override
    public void renderPartModel(
        List<BakedQuad> quads, MultiblockControllerMachine controller, MultiblockPartMachine part,
        Direction frontFacing, @Nullable Direction side, RandomSource rand, ModelData modelData,
        @Nullable RenderType renderType
    ) {
        // Retain the signal face and rear connector. Only the four sides take the surrounding casing.
        if (
            !(part instanceof AdrStrokeSignalHatchMachine) || side == null || side.getAxis() == frontFacing.getAxis() ||
                (renderType != null && renderType != RenderType.cutout())
        ) {
            return;
        }
        var casing = controller.getPartAppearance(part, side, null, null);
        if (casing != null && casing != controller.getDefinition().getAppearance().get()) {
            var model = Minecraft.getInstance().getBlockRenderer().getBlockModel(casing);
            quads.addAll(model.getQuads(casing, side, rand, ModelData.EMPTY, renderType));
        }
    }

    // The casing is baked into the chunk just like GT's boiler hatches.
    @Override
    public boolean isBlockEntityRenderer() {
        return false;
    }

    @Override
    public boolean shouldRender(MultiblockControllerMachine machine, Vec3 cameraPos) {
        return false;
    }

    @Override
    public void render(
        MultiblockControllerMachine machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
        int packedLight, int packedOverlay
    ) {}
}
