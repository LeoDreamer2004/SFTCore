package org.leodreamer.sftcore.client.renderer;

import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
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

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import org.joml.Matrix4f;

import java.util.Map;
import java.util.WeakHashMap;

import javax.annotation.ParametersAreNonnullByDefault;

/** Shares a single draw layer between visible reactors while retaining GT's dynamic cover rendering. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class CrystalReactorRenderer
    extends DynamicRender<WorkableElectricMultiblockMachine, CrystalReactorRenderer> {

    public static final DynamicRenderType<WorkableElectricMultiblockMachine, CrystalReactorRenderer> TYPE = new DynamicRenderType<>(
        MapCodec.unit(CrystalReactorRenderer::new)
    );

    private static final int RANGE = 40;
    private final Map<WorkableElectricMultiblockMachine, Chamber> chambers = new WeakHashMap<>();
    private final CrystalReactorEffect effect = new CrystalReactorEffect();

    @Override
    public DynamicRenderType<WorkableElectricMultiblockMachine, CrystalReactorRenderer> getType() {
        return TYPE;
    }

    @Override
    public AABB getRenderBoundingBox(WorkableElectricMultiblockMachine machine) {
        return chamber(machine).bounds;
    }

    @Override
    public boolean shouldRender(WorkableElectricMultiblockMachine machine, Vec3 cameraPos) {
        return chamber(machine).visible(machine, cameraPos);
    }

    @Override
    public void render(
        WorkableElectricMultiblockMachine machine, float partialTick, PoseStack poses, MultiBufferSource buffers,
        int packedLight, int packedOverlay
    ) {
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        var chamber = chamber(machine);
        var level = machine.getLevel();
        if (level == null) {
            return;
        }

        double time = level.getGameTime() + (double) partialTick;
        float power = chamber.advance(time, machine.recipeLogic.isWorking());
        if (power > 0) {
            float distance = (float) camera.getPosition().distanceTo(chamber.center);
            float opacity = power * Mth.clamp((RANGE - distance) / 8f, 0, 1);
            effect.draw(
                buffers.getBuffer(PulseEffect.LAYER), poses.last().pose(), chamber.transform, camera, chamber.center,
                time + chamber.phase, power, opacity, distance
            );
        }
    }

    private Chamber chamber(WorkableElectricMultiblockMachine machine) {
        var front = machine.getFrontFacing();
        var up = machine.getUpwardsFacing();
        var chamber = chambers.get(machine);
        if (chamber == null || chamber.front != front || chamber.up != up) {
            chamber = new Chamber(machine.getBlockPos(), front, up);
            chambers.put(machine, chamber);
        }
        return chamber;
    }

    // Keep only client-side animation data. Values must never retain their weak machine keys.
    private static final class Chamber {

        private final Direction front;
        private final Direction up;
        private final Vec3 center;
        private final AABB bounds;
        private final Matrix4f transform;
        private final int phase;
        private double lastFrame = -1;
        private float power;

        private Chamber(BlockPos pos, Direction front, Direction up) {
            this.front = front;
            this.up = up;
            // crystal_reactor.mbp: K to the air block above S is three back and three up.
            // The four B positions are symmetric under both quarter turns and mirroring.
            var offset = BlockPos.ZERO.relative(front, -3).relative(up, 3);
            center = pos.offset(offset).getCenter();
            bounds = new AABB(pos).minmax(AABB.ofSize(center, 3, 3, 3));
            transform = new Matrix4f().translation(
                offset.getX() + 0.5f, offset.getY() + 0.5f, offset.getZ() + 0.5f
            ).rotate(up.getRotation()).translate(0, -0.5f, 0);
            phase = pos.hashCode() & 255;
        }

        private boolean visible(WorkableElectricMultiblockMachine machine, Vec3 cameraPos) {
            if (!machine.isFormed()) {
                power = 0;
                lastFrame = -1;
                return false;
            }
            return (machine.recipeLogic.isWorking() || power > 0) && center.closerThan(cameraPos, RANGE);
        }

        private float advance(double time, boolean working) {
            float elapsed = lastFrame < 0 ? 0 : (float) Math.max(0, time - lastFrame);
            power = Mth.clamp(power + elapsed * (working ? 1f / 12 : -1f / 9), 0, 1);
            lastFrame = !working && power == 0 ? -1 : time;
            return power * power * (3 - 2 * power);
        }
    }
}
