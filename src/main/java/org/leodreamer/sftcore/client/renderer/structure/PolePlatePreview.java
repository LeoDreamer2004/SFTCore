package org.leodreamer.sftcore.client.renderer.structure;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.longs.Long2ReferenceOpenHashMap;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

import java.util.ArrayList;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static org.leodreamer.sftcore.common.data.SFTBlocks.MAGNETIC_POLE_FACE;
import static org.leodreamer.sftcore.common.data.SFTBlocks.SUPERCONDUCTING_POLE_CASING;
import static org.leodreamer.sftcore.common.machine.multiblock.AdiabaticRefrigeratorMachine.*;

/** Bake a single plate with its own connected textures, then turn its active face toward the chamber on both sides. */
public final class PolePlatePreview implements PreviewScene.Animation {

    private static final int STROKE_MS = 2400;
    private static final int TRAVEL_MS = 1000;
    private final BoundingBox bounds;
    private final BlockPos center;
    private final Direction side;
    private final AABB slab;
    private final Quaternionf left;
    private final Quaternionf right;
    private final StructureMesh.Builder plate;
    @Nullable
    private StructureMesh mesh;
    private long start;
    private double distance;

    public PolePlatePreview(BoundingBox chamber, Direction front) {
        side = front.getClockWise();
        int travel = OPEN_DISTANCE - CLOSED_DISTANCE;
        bounds = chamber.inflatedBy(Math.abs(side.getStepX()) * travel, 0, Math.abs(side.getStepZ()) * travel);
        center = chamber.getCenter();
        slab = new AABB(center).inflate(
            Math.abs(front.getStepX()) * POLE_RADIUS, POLE_RADIUS, Math.abs(front.getStepZ()) * POLE_RADIUS
        );
        left = Axis.YP.rotationDegrees(-side.toYRot());
        right = Axis.YP.rotationDegrees(-side.getOpposite().toYRot());

        var face = MAGNETIC_POLE_FACE.getDefaultState().setValue(HORIZONTAL_FACING, Direction.NORTH);
        var rim = SUPERCONDUCTING_POLE_CASING.getDefaultState();
        int end = POLE_RADIUS * 2;
        var layout = new Long2ReferenceOpenHashMap<BlockState>();
        var positions = new ArrayList<BlockPos>();
        for (int y = 0; y <= end; y++) {
            for (int x = 0; x <= end; x++) {
                var pos = new BlockPos(x, y, 0);
                positions.add(pos);
                layout.put(pos.asLong(), x == 0 || x == end || y == 0 || y == end ? rim : face);
            }
        }
        plate = new StructureMesh.Builder(
            new PreviewWorld(layout), positions, new BoundingBox(0, 0, 0, end, end, 0), true
        );
    }

    @Override
    public BoundingBox bounds() {
        return bounds;
    }

    @Override
    public boolean occludes(Vec3 eye, Vec3 hit) {
        if (mesh == null) {
            return false;
        }
        double x = side.getStepX() * distance;
        double z = side.getStepZ() * distance;
        return slab.move(x, 0, z).clip(eye, hit).isPresent() || slab.move(-x, 0, -z).clip(eye, hit).isPresent();
    }

    @Override
    public void draw(GuiGraphics graphics, long deadline) {
        if (mesh == null) {
            mesh = plate.advance(deadline);
            if (mesh == null) {
                return;
            }
            start = Util.getMillis();
        }
        // Start open so the inward-facing 3×3 panels are visible. Pause at both ends of the stroke.
        long elapsed = (Util.getMillis() - start) % (2 * STROKE_MS);
        long travel = Math.abs(elapsed - STROKE_MS) - (STROKE_MS - TRAVEL_MS) / 2;
        double t = Mth.smoothstep(Mth.clamp((double) travel / TRAVEL_MS, 0, 1));
        distance = Mth.lerp(t, CLOSED_DISTANCE, OPEN_DISTANCE);
        drawPlate(graphics, mesh, left, distance);
        drawPlate(graphics, mesh, right, distance);
    }

    private void drawPlate(GuiGraphics graphics, StructureMesh model, Quaternionf rotation, double distance) {
        var pose = graphics.pose();
        pose.pushPose();
        try {
            pose.translate(center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5);
            pose.mulPose(rotation);
            pose.translate(-POLE_RADIUS - 0.5, -POLE_RADIUS - 0.5, distance - 0.5);
            model.draw(graphics);
        } finally {
            pose.popPose();
        }
    }
}
