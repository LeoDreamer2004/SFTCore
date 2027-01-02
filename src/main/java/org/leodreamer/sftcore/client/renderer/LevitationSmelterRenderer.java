package org.leodreamer.sftcore.client.renderer;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.machine.multiblock.optical.OpticalWorkableMachine;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.MapCodec;
import org.joml.Matrix4f;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class LevitationSmelterRenderer extends DynamicRender<OpticalWorkableMachine, LevitationSmelterRenderer> {

    public static final DynamicRenderType<OpticalWorkableMachine, LevitationSmelterRenderer> TYPE = new DynamicRenderType<>(
        MapCodec.unit(LevitationSmelterRenderer::new)
    );

    private static final ResourceLocation DROP = SFTCore.id("block/magnetic/levitation_melt_drop");
    private static final RenderType LAYER = RenderType.entityTranslucentEmissive(InventoryMenu.BLOCK_ATLAS);
    private static final float HALF_SIZE = 0.625f;
    private final Matrix4f pose = new Matrix4f();

    @Override
    public DynamicRenderType<OpticalWorkableMachine, LevitationSmelterRenderer> getType() {
        return TYPE;
    }

    @Override
    public int getViewDistance() {
        return 48;
    }

    @Override
    public AABB getRenderBoundingBox(OpticalWorkableMachine machine) {
        // A two-block cube encloses the billboard's diagonal and vertical motion at any viewing angle.
        return new AABB(machine.getBlockPos().relative(machine.getFrontFacing(), -3).above(3)).inflate(0.5);
    }

    @Override
    public boolean shouldRender(OpticalWorkableMachine machine, Vec3 cameraPos) {
        return machine.isFormed() && machine.recipeLogic.isWorking() &&
            machine.getBlockPos().closerToCenterThan(cameraPos, getViewDistance());
    }

    @Override
    public void render(
        OpticalWorkableMachine machine, float partialTick, PoseStack poses, MultiBufferSource buffers,
        int packedLight, int packedOverlay
    ) {
        var level = machine.getLevel();
        if (level == null) {
            return;
        }
        var client = Minecraft.getInstance();
        var front = machine.getFrontFacing();
        float bob = Mth.sin((level.getGameTime() % 60 + partialTick) * (Mth.TWO_PI / 60)) / 16;
        pose.set(poses.last().pose())
            .translate(0.5f - 3 * front.getStepX(), 3.5f + bob, 0.5f - 3 * front.getStepZ())
            .rotate(client.gameRenderer.getMainCamera().rotation());

        var sprite = client.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(DROP);
        var out = buffers.getBuffer(LAYER);
        vertex(out, -HALF_SIZE, -HALF_SIZE, sprite.getU0(), sprite.getV1());
        vertex(out, HALF_SIZE, -HALF_SIZE, sprite.getU1(), sprite.getV1());
        vertex(out, HALF_SIZE, HALF_SIZE, sprite.getU1(), sprite.getV0());
        vertex(out, -HALF_SIZE, HALF_SIZE, sprite.getU0(), sprite.getV0());
    }

    private void vertex(VertexConsumer out, float x, float y, float u, float v) {
        out.addVertex(pose, x, y, 0).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(LightTexture.FULL_BRIGHT).setNormal(0, 0, 1);
    }
}
