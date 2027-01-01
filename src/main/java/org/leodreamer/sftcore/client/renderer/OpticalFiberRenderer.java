package org.leodreamer.sftcore.client.renderer;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.common.block.OpticalFiberBlock;
import org.leodreamer.sftcore.common.block.OpticalFiberBlockEntity;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.joml.Matrix4f;

import javax.annotation.ParametersAreNonnullByDefault;

/** Batch only lit windows, before translucent glass. Closed pipes have no renderer or render-loop entry. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
public final class OpticalFiberRenderer {

    private static final Cache<OpticalFiberBlockEntity, Segment> VISIBLE = CacheBuilder.newBuilder().weakKeys().build();
    private static final OpticalBeamEffect EFFECT = new OpticalBeamEffect();

    private OpticalFiberRenderer() {}

    public static void update(OpticalFiberBlockEntity fiber) {
        var light = fiber.visible();
        if (light == null || fiber.isRemoved() || !fiber.getBlockState().getValue(OpticalFiberBlock.WINDOWED)) {
            VISIBLE.invalidate(fiber);
            return;
        }
        VISIBLE.put(fiber, new Segment(fiber.getBlockPos(), light.direction(), light.flux()));
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            VISIBLE.asMap().keySet().removeIf(fiber -> fiber.getLevel() == event.getLevel());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES || VISIBLE.asMap().isEmpty()) {
            return;
        }
        var client = Minecraft.getInstance();
        if (client.level == null) {
            return;
        }
        var camera = event.getCamera();
        var eye = camera.getPosition();
        var pose = event.getPoseStack().last().pose();
        var buffer = client.renderBuffers().bufferSource().getBuffer(OpticalBeamEffect.LAYER);
        VISIBLE.asMap().forEach((fiber, segment) -> {
            var center = segment.center;
            var state = fiber.getBlockState();
            if (
                fiber.getLevel() != client.level || !state.getValue(OpticalFiberBlock.WINDOWED) ||
                    !center.closerThan(eye, 64) || !event.getFrustum().isVisible(segment.bounds)
            ) {
                return;
            }
            segment.render(pose, buffer, eye);
        });
        client.renderBuffers().bufferSource().endBatch(OpticalBeamEffect.LAYER);
    }

    /** Also usable by a local scene without adding its fibers to the world renderer. */
    public record Segment(Vec3 center, AABB bounds, Vec3 start, Vec3 end, OpticalFlux light, float radius) {

        public Segment(BlockPos pos, Direction direction, OpticalFlux light) {
            this(
                pos.getCenter(), new AABB(pos), Vec3.atLowerCornerOf(direction.getNormal()).scale(-0.5),
                Vec3.atLowerCornerOf(direction.getNormal()).scale(0.5), light, OpticalBeamEffect.radius(light.flux())
            );
        }

        public void render(Matrix4f pose, MultiBufferSource buffers) {
            render(pose, buffers.getBuffer(OpticalBeamEffect.LAYER), Vec3.ZERO);
        }

        private void render(Matrix4f pose, VertexConsumer buffer, Vec3 eye) {
            EFFECT.begin(pose, (float) (center.x - eye.x), (float) (center.y - eye.y), (float) (center.z - eye.z));
            EFFECT.beam(buffer, start, end, light.band(), radius);
        }
    }
}
