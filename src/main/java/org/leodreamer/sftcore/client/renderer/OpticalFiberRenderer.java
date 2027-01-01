package org.leodreamer.sftcore.client.renderer;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.common.block.OpticalFiberBlock;
import org.leodreamer.sftcore.common.block.OpticalFiberBlockEntity;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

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
        var center = fiber.getBlockPos().getCenter();
        var direction = Vec3.atLowerCornerOf(light.direction().getNormal());
        var flux = light.flux();
        VISIBLE.put(
            fiber, new Segment(
                center, new AABB(fiber.getBlockPos()), direction.scale(-0.5), direction.scale(0.5),
                flux.band(), OpticalBeamEffect.radius(flux.flux())
            )
        );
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
            EFFECT.begin(
                pose, (float) (center.x - eye.x), (float) (center.y - eye.y),
                (float) (center.z - eye.z)
            );
            EFFECT.beam(buffer, segment.start, segment.end, segment.band, segment.radius);
        });
        client.renderBuffers().bufferSource().endBatch(OpticalBeamEffect.LAYER);
    }

    private record Segment(Vec3 center, AABB bounds, Vec3 start, Vec3 end, OpticalBand band, float radius) {}
}
