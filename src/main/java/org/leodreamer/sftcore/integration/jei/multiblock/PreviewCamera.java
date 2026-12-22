package org.leodreamer.sftcore.integration.jei.multiblock;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import javax.annotation.ParametersAreNonnullByDefault;

/** Orthographic coordinates are local to the recipe. Picking inverts the same transform, without a GPU readback. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class PreviewCamera {

    private static final float PITCH = 0.44f;
    private final float centerX;
    private final float centerY;
    private final float fitWidth;
    private final float fitHeight;
    private final float initialYaw;
    private final PoseStack inverse = new PoseStack();
    private @Nullable BoundingBox projectedBounds;
    private float yaw;
    private float pitch;
    private float zoom;
    private float panX;
    private float panY;

    PreviewCamera(Direction front, ScreenRectangle viewport, int sidebarLeft) {
        centerX = (sidebarLeft - 2 + viewport.left()) * 0.5f;
        centerY = viewport.top() + viewport.height() * 0.5f - 1;
        fitWidth = sidebarLeft - viewport.left() - 10;
        fitHeight = viewport.height() - 12;
        initialYaw = (front.getAxis().isHorizontal() ? front.toYRot() * Mth.DEG_TO_RAD : 0) - 0.65f;
        reset();
    }

    void reset() {
        projectedBounds = null;
        yaw = initialYaw;
        pitch = PITCH;
        zoom = 1;
        panX = 0;
        panY = 0;
    }

    void drag(double x, double y, boolean pan) {
        projectedBounds = null;
        if (pan) {
            panX = Mth.clamp(panX + (float) x, -54, 54);
            panY = Mth.clamp(panY + (float) y, -62, 62);
        } else {
            yaw += (float) x * 0.025f;
            pitch = Mth.clamp(pitch + (float) y * 0.022f, -1.54f, 1.54f);
        }
    }

    void zoom(double amount) {
        projectedBounds = null;
        zoom = Mth.clamp(zoom * (float) Math.pow(1.12, amount), 0.5f, 3.0f);
    }

    // Fit once at the home angle. Rotating a long machine must not pump the zoom in and out.
    private float scale(BoundingBox box) {
        float cos = Math.abs(Mth.cos(initialYaw));
        float sin = Math.abs(Mth.sin(initialYaw));
        float width = cos * box.getXSpan() + sin * box.getZSpan();
        float depth = sin * box.getXSpan() + cos * box.getZSpan();
        float height = Mth.cos(PITCH) * box.getYSpan() + Mth.sin(PITCH) * depth;
        return zoom * Math.min(fitWidth / width, fitHeight / height);
    }

    private static float center(int min, int max) {
        return (min + max + 1) * 0.5f;
    }

    float apply(PoseStack pose, BoundingBox box) {
        pose.translate(centerX + panX, centerY + panY, 0);
        float scale = scale(box);
        pose.scale(scale, -scale, scale);
        pose.mulPose(Axis.XP.rotation(pitch));
        pose.mulPose(Axis.YP.rotation(yaw));
        pose.translate(
            -center(box.minX(), box.maxX()), -center(box.minY(), box.maxY()),
            -center(box.minZ(), box.maxZ())
        );
        return scale;
    }

    ClipContext ray(BoundingBox box, double x, double y) {
        if (projectedBounds != box) {
            inverse.setIdentity();
            apply(inverse, box);
            inverse.last().pose().invert();
            projectedBounds = box;
        }
        var matrix = inverse.last().pose();
        return new ClipContext(
            unproject(matrix, x, y, 512), unproject(matrix, x, y, -512),
            ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, CollisionContext.empty()
        );
    }

    private static Vec3 unproject(Matrix4f inverse, double x, double y, float z) {
        var point = inverse.transformPosition((float) x, (float) y, z, new Vector3f());
        return new Vec3(point.x, point.y, point.z);
    }
}
