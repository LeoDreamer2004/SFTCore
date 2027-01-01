package org.leodreamer.sftcore.client.renderer;

import org.leodreamer.sftcore.common.machine.multiblock.LargeImplosionCompressorMachine;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.MapCodec;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class LargeImplosionCompressorRenderer
    extends DynamicRender<LargeImplosionCompressorMachine, LargeImplosionCompressorRenderer> {

    public static final DynamicRenderType<LargeImplosionCompressorMachine, LargeImplosionCompressorRenderer> TYPE = new DynamicRenderType<>(
        MapCodec.unit(LargeImplosionCompressorRenderer::new)
    );

    private static final int RANGE = 48;
    private final Cache<LargeImplosionCompressorMachine, Chamber> chambers = CacheBuilder.newBuilder().weakKeys()
        .build();
    private final Implosion effect = new Implosion();

    @Override
    public DynamicRenderType<LargeImplosionCompressorMachine, LargeImplosionCompressorRenderer> getType() {
        return TYPE;
    }

    @Override
    public int getViewDistance() {
        return RANGE;
    }

    @Override
    public AABB getRenderBoundingBox(LargeImplosionCompressorMachine machine) {
        return chamber(machine).bounds;
    }

    @Override
    public boolean shouldRenderOffScreen(LargeImplosionCompressorMachine machine) {
        return machine.recipeLogic.isWorking();
    }

    @Override
    public boolean shouldRender(LargeImplosionCompressorMachine machine, Vec3 cameraPos) {
        return machine.recipeLogic.isWorking() && machine.getExpansionTier() > 0 &&
            chamber(machine).center.closerThan(cameraPos, RANGE);
    }

    @Override
    public void render(
        LargeImplosionCompressorMachine machine, float partialTick, PoseStack poses, MultiBufferSource buffers,
        int packedLight, int packedOverlay
    ) {
        var level = machine.getLevel();
        int tier = machine.getExpansionTier();
        if (level == null || tier == 0 || !machine.recipeLogic.isWorking()) {
            return;
        }
        var chamber = chamber(machine);
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        float distance = (float) camera.getPosition().distanceTo(chamber.center);
        float opacity = Mth.clamp((RANGE - distance) / 8, 0, 1);
        effect.prepare(poses.last().pose(), chamber.transform, camera, chamber.center, 0, opacity);
        // Short overclocked recipes can finish every tick. Keep the pulse legible at any throughput.
        float phase = (level.getGameTime() % 28 + partialTick) / 28;
        effect.draw(buffers.getBuffer(PulseEffect.LAYER), tier, phase, distance < 24);
    }

    private Chamber chamber(LargeImplosionCompressorMachine machine) {
        var chamber = chambers.getIfPresent(machine);
        var front = machine.getFrontFacing();
        if (chamber == null || chamber.front != front) {
            chamber = new Chamber(machine.getBlockPos(), front);
            chambers.put(machine, chamber);
        }
        return chamber;
    }

    private static final class Chamber {

        private final Direction front;
        private final Vec3 center;
        private final Matrix4f transform;
        private final AABB bounds;

        private Chamber(BlockPos pos, Direction front) {
            this.front = front;
            // All three layouts keep the anvils three blocks behind and three above the controller.
            var offset = BlockPos.ZERO.relative(front, -3).above(3);
            center = pos.offset(offset).getCenter();
            transform = new Matrix4f().translation(offset.getX() + 0.5f, 3.5f, offset.getZ() + 0.5f)
                .rotateY(-front.toYRot() * Mth.DEG_TO_RAD);
            boolean eastWest = front.getAxis() == Direction.Axis.X;
            bounds = new AABB(pos).minmax(AABB.ofSize(center, eastWest ? 3 : 13, 3, eastWest ? 13 : 3));
        }
    }

    private static final class Implosion extends PulseEffect {

        private final Vector3f from = new Vector3f();
        private final Vector3f to = new Vector3f();

        private void draw(VertexConsumer out, int tier, float phase, boolean detailed) {
            int tint = switch (tier) {
                case 1 -> 0xFFFFAD44;
                case 2 -> 0xFF91AFFF;
                default -> 0xFF35DAE9;
            };
            float t = Math.min(1, phase / 0.65f);
            float travel = t * t * (3 - 2 * t);
            float hit = Mth.square(Math.max(0, 1 - Math.abs(phase - 0.65f) / 0.23f));
            float trail = Math.min(1, phase * 9) * (1 - travel);
            float size = (tier == 3 ? 0.29f : 0.23f) * (0.8f + 0.7f * hit);

            core(out, size * 0.725f, alpha(0xFFFFFCED, 0.95f));
            beam(out, 0, 0.5f, 0.12f, alpha(tint, 0.32f + 0.6f * hit));
            if (tier == 3) {
                beam(out, 6.5f, 0, 0.25f + 0.16f * hit, alpha(tint, 0.72f + 0.28f * hit));
                float x = 6.25f - 5.9f * travel;
                float power = Math.min(1, trail * 7);
                glow(out, -x, 0, 0, 0.52f, 0.35f, tint, power);
                glow(out, x, 0, 0, 0.52f, 0.35f, tint, power);
            }
            if (detailed && trail > 0) {
                for (int i = 0; i < 12; i++) {
                    float angle = i * Mth.TWO_PI / 12;
                    float x = Mth.cos(angle);
                    float z = Mth.sin(angle);
                    float y = (i % 3 - 1) * 0.14f * (1 - travel);
                    float r = 0.21f + (i % 2 == 0 ? 0.99f : 0.75f) * (1 - travel);
                    float outer = r + 0.08f + 0.13f * trail;
                    orient(x, 0, z);
                    from.set(x * r, y, z * r);
                    to.set(x * outer, y, z * outer);
                    ribbon(out, from, to, 0.1f, alpha(tint, Math.min(1, 4 * trail)), alpha(tint, 0));
                }
                if (tier >= 2) {
                    float y = 0.38f - 0.3f * travel;
                    float r = 1.18f - 0.94f * travel;
                    int color = alpha(tint, Math.min(0.72f, 2.6f * trail));
                    ring(out, r, y, color);
                    ring(out, r, -y, color);
                }
            }
            glow(out, 0, 0, 0, size * 3.6f, size * 3.6f, tint, 0.85f);
            glow(out, 0, 0, 0, size * 2, size * 2, tint, 1);
        }

        private void core(VertexConsumer out, float r, int color) {
            float x = r;
            float z = -r;
            for (int i = 0; i < 4; i++) {
                facet(out, x, -r, z, color);
                facet(out, x, r, z, color);
                facet(out, -z, r, x, color);
                facet(out, -z, -r, x, color);
                float next = -z;
                z = x;
                x = next;
            }
            for (int sign = -1; sign <= 1; sign += 2) {
                float y = sign * r;
                facet(out, -r, y, -y, color);
                facet(out, -r, y, y, color);
                facet(out, r, y, y, color);
                facet(out, r, y, -y, color);
            }
        }

        private void beam(VertexConsumer out, float x, float y, float width, int color) {
            orient(x, y, 0);
            ribbon(out, from.set(-x, -y, 0), to.set(x, y, 0), width, color, color);
        }

        private void ring(VertexConsumer out, float radius, float y, int color) {
            side.set(0, 1, 0);
            from.set(radius, y, 0);
            for (int i = 1; i <= 24; i++) {
                float angle = i * Mth.TWO_PI / 24;
                to.set(radius * Mth.cos(angle), y, radius * Mth.sin(angle));
                ribbon(out, from, to, 0.074f, color, color);
                from.set(to);
            }
        }
    }
}
