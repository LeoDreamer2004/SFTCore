package org.leodreamer.sftcore.client.renderer;

import org.leodreamer.sftcore.common.machine.multiblock.PulsedPhaseTransitionMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.MapCodec;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.LEFT;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PulsedPhaseTransitionRenderer
    extends DynamicRender<PulsedPhaseTransitionMachine, PulsedPhaseTransitionRenderer> {

    public static final DynamicRenderType<PulsedPhaseTransitionMachine, PulsedPhaseTransitionRenderer> TYPE = new DynamicRenderType<>(
        MapCodec.unit(PulsedPhaseTransitionRenderer::new)
    );

    private final Matrix4f transform = new Matrix4f();
    private final Pulse effect = new Pulse();

    @Override
    public DynamicRenderType<PulsedPhaseTransitionMachine, PulsedPhaseTransitionRenderer> getType() {
        return TYPE;
    }

    @Override
    public int getViewDistance() {
        return 48;
    }

    @Override
    public AABB getRenderBoundingBox(PulsedPhaseTransitionMachine machine) {
        return new AABB(machine.samplePos()).inflate(2.5, 0.5, 2.5);
    }

    @Override
    public boolean shouldRender(PulsedPhaseTransitionMachine machine, Vec3 cameraPos) {
        return machine.getAnvilTier() > 0 && machine.recipeLogic.isWorking() &&
            machine.samplePos().closerToCenterThan(cameraPos, getViewDistance());
    }

    @Override
    public void render(
        PulsedPhaseTransitionMachine machine, float partialTick, PoseStack poses, MultiBufferSource buffers,
        int packedLight, int packedOverlay
    ) {
        var level = machine.getLevel();
        if (level == null || machine.getAnvilTier() == 0 || !machine.recipeLogic.isWorking()) {
            return;
        }
        var sample = machine.samplePos();
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        var front = machine.getFrontFacing();
        var port = sample.relative(LEFT.getRelativeFacing(front, machine.getUpwardsFacing()), 3);
        boolean illuminated = level.getBlockEntity(port) instanceof OpticalPortMachine input && input.getFlux() > 0;
        var offset = sample.subtract(machine.getBlockPos());
        transform.translation(offset.getX() + 0.5f, offset.getY() + 0.5f, offset.getZ() + 0.5f)
            .rotateY(-front.toYRot() * Mth.DEG_TO_RAD);
        effect.prepare(poses.last().pose(), transform, camera, sample.getCenter(), 0, 1);
        float phase = (level.getGameTime() % 47 + partialTick) / 47;
        effect.draw(buffers.getBuffer(PulseEffect.LAYER), machine.getAnvilTier(), phase, illuminated);
    }

    private static final class Pulse extends PulseEffect {

        private final Vector3f start = new Vector3f();
        private final Vector3f end = new Vector3f();

        private void draw(VertexConsumer out, int tier, float phase, boolean illuminated) {
            int tint = switch (tier) {
                case 1 -> 0xFFFF9C1D;
                case 2 -> 0xFF0AC5E8;
                default -> 0xFFB05EF6;
            };
            float impact = (float) Math.exp(-Mth.square((phase - 0.625f) * 11));
            if (illuminated) {
                orient(1, 0, 0);
                ribbon(out, start.zero(), end.set(2.5f, 0, 0), 0.17f, tint, tint);
                glow(out, 2.5f * (1 - Mth.frac(phase * 2)), 0, 0, 0.32f, 0.32f, tint, 0.8f);
            }
            orient(0, 1, 0);
            int beam = alpha(tint, 0.55f + 0.45f * impact);
            ribbon(out, start.set(0, -0.5f, 0), end.set(0, 0.5f, 0), 0.29f, beam, beam);
            float gap = Math.max(0, 0.5f - phase * 0.8f);
            if (gap > 0) {
                glow(out, 0, gap, 0, 0.34f, 0.11f, tint, 1);
                glow(out, 0, -gap, 0, 0.34f, 0.11f, tint, 1);
            }
            if (phase > 0.56f && phase < 0.96f) {
                float wave = (phase - 0.56f) / 0.4f;
                wave = wave * wave * (3 - 2 * wave);
                float radius = 0.29f + 1.31f * wave;
                int color = alpha(tint, Mth.sin(wave * Mth.PI));
                start.set(radius, 0, 0);
                for (int i = 1; i <= 32; i++) {
                    float angle = i * Mth.TWO_PI / 32;
                    end.set(radius * Mth.cos(angle), 0, radius * Mth.sin(angle));
                    orient(end.x - start.x, 0, end.z - start.z);
                    ribbon(out, start, end, 0.072f, color, color);
                    start.set(end);
                }
            }
            float size = 0.7f + 0.33f * impact;
            glow(out, 0, 0, 0, size, size, tint, 1);
            glow(out, 0, 0, 0, size * 0.6f, size * 0.6f, tint, 1);
        }
    }
}
