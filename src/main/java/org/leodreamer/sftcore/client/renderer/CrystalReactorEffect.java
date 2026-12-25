package org.leodreamer.sftcore.client.renderer;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Camera;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import javax.annotation.ParametersAreNonnullByDefault;

/** Draws in chamber coordinates, with the origin on the charger's top contact. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class CrystalReactorEffect {

    private static final int SEGMENTS = 12;
    private static final int PERIOD = 49;
    private static final int DETAIL_RANGE = 16;
    private static final float TIP_HEIGHT = 0.87f;
    private static final int ICE = 0xFF37CFFF;
    private static final int VIOLET = 0xFF9550FF;
    private static final int PEARL = 0xFFF8E9FF;

    // All reactors using this model share one set of render-thread scratch vectors.
    private final Matrix4f pose = new Matrix4f();
    private final Vector3f right = new Vector3f();
    private final Vector3f up = new Vector3f();
    private final Vector3f normal = new Vector3f();
    private final Vector3f vertex = new Vector3f();
    private final Vector3f side = new Vector3f();
    private final Vector3f spark = new Vector3f();
    private final Vector3f[] path = new Vector3f[SEGMENTS + 1];
    private float opacity;

    CrystalReactorEffect() {
        for (int i = 0; i < path.length; i++) {
            path[i] = new Vector3f();
        }
    }

    void draw(
        VertexConsumer out, Matrix4f model, Matrix4f chamber, Camera camera, Vec3 center,
        double ticks, float power, float opacity, float distance
    ) {
        pose.set(model).mul(chamber);
        right.set(camera.getLeftVector()).negate().mulTransposeDirection(chamber);
        up.set(camera.getUpVector()).mulTransposeDirection(chamber);
        this.opacity = opacity;

        float beat = (float) (ticks % PERIOD);
        float hit = Mth.clamp(1 - Math.abs(beat - 22) / 7, 0, 1);
        float angle = (float) (ticks * (Mth.TWO_PI / 168) % Mth.TWO_PI);
        float height = power * (0.46f + 0.025f * Mth.sin(angle * 2));
        var eye = camera.getPosition();
        normal.set((float) (eye.x - center.x), (float) (eye.y - center.y), (float) (eye.z - center.z))
            .mulTransposeDirection(chamber).add(0, 0.5f - height, 0);
        if (normal.lengthSquared() < 1e-6f) {
            right.cross(up, normal);
        } else {
            normal.normalize();
        }
        boolean detailed = distance < DETAIL_RANGE;
        float width = Mth.clampedLerp(0.069f, 0.12f, (distance - 12) / 12);
        // Morph between independent shapes at 7.2 Hz, keeping the endpoints pinned.
        double clock = ticks * 0.36;
        int frame = (int) (long) clock;
        float blend = (float) (clock - Math.floor(clock));
        blend *= blend * (3 - 2 * blend);

        glow(out, 0, height, 0, 0.72f + 0.09f * hit, 0.69f, VIOLET, 0.47f + hit * 0.2f);
        if (detailed) {
            glow(out, 0, 0.025f, 0, 0.38f, 0.085f, VIOLET, 0.78f);
            path[0].set(0, 0, 0);
            path[1].set(0, height, 0);
            orient(0, 1, 0);
            ribbon(out, path[0], path[1], 0.042f, alpha(VIOLET, 0.7f), alpha(PEARL, 0.1f));
            motes(out, angle);
        }
        for (int i = 0; i < 4; i++) {
            arc(out, i, frame, blend, beat, height, power, width, detailed);
        }
        crystal(out, height, angle, power * (1 + 0.075f * hit));
        glow(out, 0, height, 0, 0.135f * power, 0.24f * power, PEARL, 0.68f + 0.22f * hit);
    }

    private void arc(
        VertexConsumer out, int index, int frame, float blend, float beat, float height, float power, float width,
        boolean detailed
    ) {
        int x = (index & 1) == 0 ? -1 : 1;
        int z = (index & 2) == 0 ? -1 : 1;
        float phase = (beat + PERIOD - index * 3) % PERIOD;
        float travel = Mth.clamp(phase / 18, 0, 1);
        float span = Mth.clamp((power - 0.06f * index) * 1.25f, 0, 1);
        if (span <= 0) {
            return;
        }

        int segments = detailed ? SEGMENTS : SEGMENTS / 2;
        width *= 0.94f + 0.1f * Mth.sin(phase * Mth.TWO_PI / PERIOD);
        // Project jitter across the strip and reduce it end-on so the ribbon cannot fold over itself.
        float spread = Math.min(1, orient(-x, height - TIP_HEIGHT, -z));
        float lateral = x * side.z - z * side.x;
        path[0].set(x, TIP_HEIGHT, z);
        int color = alpha(ICE, 1);
        for (int i = 1; i <= segments; i++) {
            float t = span * i / segments;
            float taper = 4 * t * (1 - t);
            int seed = (index * SEGMENTS + (detailed ? i : 2 * i)) * 7919;
            float kink = noise(frame + seed, blend) * 0.056f * taper;
            float rise = (x * z * 0.105f + noise(frame - seed, blend) * 0.092f) * taper;
            path[i].set(x * (1 - t), Mth.lerp(t, TIP_HEIGHT, height), z * (1 - t))
                .fma(spread * (side.y * rise + lateral * kink), side);
            int next = alpha(ARGB32.lerp(t * t, ICE, VIOLET), 1);
            ribbon(out, path[i - 1], path[i], width, color, next);
            color = next;
        }

        if (!detailed) {
            return;
        }
        glow(out, x, TIP_HEIGHT, z, 0.18f, 0.18f, ICE, 0.95f);
        if (travel < span) {
            float position = travel * segments / span;
            int i = Math.min((int) position, segments - 1);
            spark.set(path[i]).lerp(path[i + 1], position - i);
            glow(out, spark.x, spark.y, spark.z, 0.17f, 0.17f, 0xFFAEF8FF, Mth.sin(travel * Mth.PI));
        }
        if (span == 1) {
            var root = path[4];
            spark.set(-0.11f * x, 0.13f * x * z, -0.04f * z);
            orient(spark.x, spark.y, spark.z);
            spark.add(root);
            ribbon(out, root, spark, 0.034f, alpha(ICE, 0.8f), alpha(PEARL, 0));
        }
    }

    private static float noise(int frame, float blend) {
        float a = Mth.murmurHash3Mixer(frame);
        float b = Mth.murmurHash3Mixer(frame + 1);
        return Mth.lerp(blend, a, b) / Integer.MAX_VALUE;
    }

    private void motes(VertexConsumer out, float angle) {
        for (int i = 0; i < 14; i++) {
            float life = Mth.frac(angle * 4 / Mth.TWO_PI + i * 0.618f);
            float spin = angle + i * 2.4f;
            float radius = (0.28f + i % 5 * 0.15f) * (1 - 0.42f * life);
            float size = 0.026f + (i % 3) * 0.009f;
            glow(
                out, radius * Mth.cos(spin), 0.1f + life * 0.78f, radius * Mth.sin(spin),
                size, size, (i & 1) == 0 ? ICE : PEARL, Mth.sin(life * Mth.PI)
            );
        }
    }

    private void crystal(VertexConsumer out, float height, float angle, float scale) {
        float radius = scale * 0.145f;
        float top = height + scale * 0.27f;
        float bottom = height - scale * 0.25f;
        float shoulder = height + scale * 0.07f;
        float base = height - scale * 0.065f;
        float x = Mth.cos(angle) * radius;
        float z = Mth.sin(angle) * radius;
        int tip = alpha(PEARL, 1);
        for (int i = 1; i <= 6; i++) {
            float theta = angle + i * (Mth.TWO_PI / 6);
            float nextX = Mth.cos(theta) * radius;
            float nextZ = Mth.sin(theta) * radius;
            float light = 0.5f + 0.5f * Mth.sin(theta + 0.4f);
            int high = alpha(ARGB32.lerp(light, 0xFF7867FF, 0xFFBFFFFF), 1);
            int mid = alpha(ARGB32.lerp(light, 0xFF5537B8, 0xFFA7A1FF), 1);
            int low = alpha(ARGB32.lerp(light, 0xFF371983, 0xFFA952EC), 1);

            facet(out, x, shoulder, z, high);
            facet(out, 0, top, 0, tip);
            facet(out, 0, top, 0, tip);
            facet(out, nextX, shoulder, nextZ, high);
            facet(out, x, base, z, low);
            facet(out, x, shoulder, z, mid);
            facet(out, nextX, shoulder, nextZ, mid);
            facet(out, nextX, base, nextZ, low);
            facet(out, x, base, z, low);
            facet(out, nextX, base, nextZ, low);
            facet(out, 0, bottom, 0, mid);
            facet(out, 0, bottom, 0, mid);
            x = nextX;
            z = nextZ;
        }
    }

    private void facet(VertexConsumer out, float x, float y, float z, int color) {
        point(out, x, y, z, 2, 0, color);
    }

    // Share a single transverse axis along the arc so adjacent quads meet exactly, even at sharp bends.
    private float orient(float dx, float dy, float dz) {
        float length = side.set(dx, dy, dz).cross(normal).length();
        if (length < 1e-5f) {
            side.set(right);
        } else {
            side.div(length);
        }
        return length;
    }

    private void ribbon(VertexConsumer out, Vector3f a, Vector3f b, float width, int start, int end) {
        float dx = side.x * width;
        float dy = side.y * width;
        float dz = side.z * width;
        point(out, a.x - dx, a.y - dy, a.z - dz, -1, 2, start);
        point(out, a.x + dx, a.y + dy, a.z + dz, 1, 2, start);
        point(out, b.x + dx, b.y + dy, b.z + dz, 1, 2, end);
        point(out, b.x - dx, b.y - dy, b.z - dz, -1, 2, end);
    }

    private void glow(VertexConsumer out, float x, float y, float z, float w, float h, int tint, float strength) {
        int color = alpha(tint, strength);
        corner(out, x, y, z, w, h, -1, -1, color);
        corner(out, x, y, z, w, h, 1, -1, color);
        corner(out, x, y, z, w, h, 1, 1, color);
        corner(out, x, y, z, w, h, -1, 1, color);
    }

    private void corner(
        VertexConsumer out, float x, float y, float z, float w, float h, int u, int v, int color
    ) {
        point(
            out, x + right.x * w * u + up.x * h * v, y + right.y * w * u + up.y * h * v,
            z + right.z * w * u + up.z * h * v, u, v, color
        );
    }

    private void point(VertexConsumer out, float x, float y, float z, float u, float v, int color) {
        pose.transformPosition(x, y, z, vertex);
        out.addVertex(vertex.x, vertex.y, vertex.z).setUv(u, v).setColor(color);
    }

    private int alpha(int color, float weight) {
        return ARGB32.color(Math.round(255 * opacity * weight), color);
    }
}
