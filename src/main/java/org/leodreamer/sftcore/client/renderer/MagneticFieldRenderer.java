package org.leodreamer.sftcore.client.renderer;

import org.leodreamer.sftcore.common.machine.multiblock.magnetic.MagneticField;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.MagneticFields;
import org.leodreamer.sftcore.common.machine.multiblock.part.MagneticControlHatchMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.MagneticFieldDisplay;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.util.Map;
import java.util.WeakHashMap;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.machine.multiblock.part.MagneticFieldDisplay.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MagneticFieldRenderer extends DynamicRender<MagneticControlHatchMachine, MagneticFieldRenderer> {

    public static final DynamicRenderType<MagneticControlHatchMachine, MagneticFieldRenderer> TYPE = new DynamicRenderType<>(
        MapCodec.unit(MagneticFieldRenderer::new)
    );

    private final Map<MagneticControlHatchMachine, Panel> panels = new WeakHashMap<>();

    @Override
    public DynamicRenderType<MagneticControlHatchMachine, MagneticFieldRenderer> getType() {
        return TYPE;
    }

    @Override
    public AABB getRenderBoundingBox(MagneticControlHatchMachine machine) {
        var bounds = new AABB(machine.getBlockPos().above(CENTER_HEIGHT));
        return machine.getFrontFacing().getAxis() == Direction.Axis.X ?
            bounds.inflate(0.01, RADIUS, RADIUS) : bounds.inflate(RADIUS, RADIUS, 0.01);
    }

    @Override
    public boolean shouldRender(MagneticControlHatchMachine machine, Vec3 cameraPos) {
        var pos = machine.getBlockPos();
        if (!pos.closerToCenterThan(cameraPos, getViewDistance())) {
            return false;
        }
        var front = machine.getFrontFacing();
        return (cameraPos.x - pos.getX() - 0.5) * front.getStepX() +
            (cameraPos.z - pos.getZ() - 0.5) * front.getStepZ() > 0.5;
    }

    @Override
    public void render(
        MagneticControlHatchMachine machine, float partialTick, PoseStack poses, MultiBufferSource buffers,
        int packedLight, int packedOverlay
    ) {
        var level = machine.getLevel();
        if (level == null || !machine.isFormed()) {
            return;
        }
        var field = MagneticFields.at(level, machine.getBlockPos());
        if (field == null) {
            return;
        }
        var front = machine.getFrontFacing();
        var panel = panels.get(machine);
        if (panel == null || panel.front != front) {
            panel = new Panel(machine.getBlockPos(), front);
            panels.put(machine, panel);
        }
        if (!level.isLoaded(panel.left) || !level.isLoaded(panel.right)) {
            return;
        }
        panel.render(level, field, poses, buffers);
    }

    public static final class Panel {

        private final BlockPos hatch;
        private final Direction front;
        private final BlockPos center;
        private final BlockPos left;
        private final BlockPos right;
        private final Matrix4f transform;
        private final Matrix4f pose = new Matrix4f();
        private final int[] tiles = new int[CELLS * CELLS];
        private @Nullable MagneticField sampled;

        public Panel(BlockPos hatch, Direction front) {
            this.hatch = hatch;
            this.front = front;
            center = hatch.above(CENTER_HEIGHT);
            var across = front.getCounterClockWise();
            left = center.relative(across, -RADIUS);
            right = center.relative(across, RADIUS);
            transform = MachineMonitor.controllerTransform(front)
                .translate(-WIDTH / 2, CENTER_HEIGHT + WIDTH / 2, 0.503f)
                .scale(WIDTH / CELLS, -WIDTH / CELLS, 1);
        }

        public void render(Level level, MagneticField field, PoseStack poses, MultiBufferSource buffers) {
            update(field);
            poses.last().pose().mul(transform, pose);
            var mc = Minecraft.getInstance();
            boolean detailed = level != mc.level ||
                center.closerToCenterThan(
                    mc.gameRenderer.getMainCamera().getPosition(), MagneticFieldSelection.READ_DISTANCE
                );
            var out = buffers.getBuffer(MagneticFieldAtlas.LAYER);
            for (int y = 0; y < CELLS; y++) {
                for (int x = 0; x < CELLS; x++) {
                    MagneticFieldAtlas.cell(out, pose, x, y, tiles[y * CELLS + x], detailed);
                }
            }
            if (level == mc.level) {
                MagneticFieldSelection.draw(hatch, front, field, pose, buffers, out);
            }
        }

        private void update(MagneticField field) {
            if (field.equals(sampled)) {
                return;
            }
            sampled = field;
            for (int y = 0; y < CELLS; y++) {
                for (int x = 0; x < CELLS; x++) {
                    var pos = MagneticFieldDisplay.position(field.center(), front, x, y);
                    tiles[y * CELLS + x] = MagneticFieldAtlas.index(field.strength(pos));
                }
            }
        }
    }
}
