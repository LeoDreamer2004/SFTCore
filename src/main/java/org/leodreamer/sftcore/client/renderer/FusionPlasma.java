package org.leodreamer.sftcore.client.renderer;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;

import javax.annotation.ParametersAreNonnullByDefault;

/** Lathed plasma columns in controller-local coordinates, with +Z facing the operator. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class FusionPlasma {

    static final int RANGE = 40;
    private static final int SIDES = 16;
    private static final Rim[] RIM = Rim.create();
    private static final int PERIOD = 48;
    private static final FusionPlasma PRIMARY = new FusionPlasma(12.49f, 12.49f, 1.05f, 1.87f, 3.2f, 0.64f);
    private static final FusionPlasma BOOSTER = new FusionPlasma(6.49f, 6.49f, 1.05f, 1.4f, 3.35f, 0.64f);
    private static final FusionPlasma CROSS = new FusionPlasma(30.49f, 30.49f, 1.63f, 4.03f, 5.5f, 0.46f);
    private static final FusionPlasma SPINE = new FusionPlasma(19.49f, 13.49f, 1.55f, 4.11f, 5.2f, 0.46f);

    private final Ring[] rings;

    private FusionPlasma(float back, float front, float radius, float bulge, float width, float twist) {
        int segments = Mth.ceil((back + front) * 2.5f);
        rings = new Ring[segments + 1];
        for (int i = 0; i <= segments; i++) {
            float position = Mth.lerp((float) i / segments, -back, front);
            float x = position / width;
            float size = radius + bulge * (float) Math.exp(-x * x);
            float travel = Math.abs(position) / (position < 0 ? back : front);
            rings[i] = new Ring(position, size, travel, position * twist);
        }
    }

    static void draw(VertexConsumer out, Matrix4f pose, Vec3 eye, int tier, double time, float opacity) {
        float phase = (float) (time % PERIOD / PERIOD);
        PRIMARY.drawColumn(out, pose, eye, 0, 7, -11, false, phase, opacity);
        if (tier >= 2) {
            BOOSTER.drawColumn(out, pose, eye, -26, 7, -11, false, phase + 0.18f, opacity);
            BOOSTER.drawColumn(out, pose, eye, 26, 7, -11, false, phase + 0.18f, opacity);
        }
        if (tier >= 3) {
            CROSS.drawColumn(out, pose, eye, 0, 12, -36, false, phase - 0.18f, opacity);
            SPINE.drawColumn(out, pose, eye, 0, 12, -36, true, phase - 0.18f, opacity);
        }
    }

    private void drawColumn(
        VertexConsumer out, Matrix4f pose, Vec3 eye, int x, int y, int z, boolean longitudinal, float phase,
        float opacity
    ) {
        float axial = (float) (longitudinal ? eye.z - z : eye.x - x);
        float lateral = (float) (longitudinal ? x - eye.x : eye.z - z);
        float height = (float) (eye.y - y);
        float radialSq = lateral * lateral + height * height;
        float closest = Mth.clamp(axial, rings[0].position, rings[rings.length - 1].position);
        if (radialSq + Mth.square(axial - closest) >= RANGE * RANGE) {
            return;
        }
        var local = new Matrix4f(pose).translate(x, y, z);
        if (longitudinal) {
            local.rotateY(-Mth.HALF_PI);
        }
        float view = (float) Math.atan2(lateral, height);
        local.rotateX(view);
        float spin = phase * Mth.TWO_PI + view;
        float radial = Mth.sqrt(radialSq);
        var a = new Section();
        var b = new Section();
        float pulse = rings[0].pulse(phase);
        float previousRadius = rings[0].radius(pulse);
        for (int i = 0; i < rings.length; i++) {
            var ring = rings[i];
            var next = rings[Math.min(i + 1, rings.length - 1)];
            float nextPulse = next.pulse(phase);
            float slope = (next.radius(nextPulse) - previousRadius) /
                (next.position - rings[Math.max(0, i - 1)].position);
            b.project(ring, pulse, spin, axial, radialSq, slope, opacity);
            if (i > 0 && (a.opacity > 0 || b.opacity > 0)) {
                for (int side = 0; side < SIDES; side++) {
                    var start = RIM[side];
                    var end = RIM[side + 1];
                    if (radial * Math.max(start.cos, end.cos) <= Math.min(a.horizon, b.horizon)) {
                        continue;
                    }
                    a.vertex(out, local, start, radial);
                    a.vertex(out, local, end, radial);
                    b.vertex(out, local, end, radial);
                    b.vertex(out, local, start, radial);
                }
            }
            previousRadius = b.radius;
            pulse = nextPulse;
            var swap = a;
            a = b;
            b = swap;
        }
    }

    private record Rim(float angle, float cos, float sin) {

        private static Rim[] create() {
            var rim = new Rim[SIDES + 1];
            for (int i = 0; i <= SIDES; i++) {
                float angle = i * (Mth.TWO_PI / SIDES);
                rim[i] = new Rim(angle, Mth.cos(angle), Mth.sin(angle));
            }
            return rim;
        }
    }

    private record Ring(float position, float size, float travel, float winding) {

        private float radius(float pulse) {
            return size * (0.82f + 0.18f * pulse);
        }

        // Both ends reach the pinch together even in the asymmetric longitudinal chamber.
        private float pulse(float phase) {
            float wave = 0.5f + 0.5f * Mth.cos(Mth.TWO_PI * (phase + 0.72f * travel));
            float peak = wave * wave * wave;
            return peak * peak;
        }
    }

    // Two adjacent sections are enough to stream the entire surface.
    private static final class Section {

        private float position, radius, winding, pulse, opacity;
        private float horizon, softness;

        private void project(
            Ring ring, float pulse, float spin, float axial, float radialSq, float slope, float power
        ) {
            position = ring.position;
            radius = ring.radius(pulse);
            winding = spin - ring.winding;
            this.pulse = pulse;
            float dx = axial - position;
            float distance = Mth.sqrt(radialSq + dx * dx);
            opacity = power * Mth.clamp((RANGE - distance) / 8, 0, 1);
            // A tangent to the moving profile separates the visible surface from its back side.
            horizon = radius + dx * slope;
            softness = 1 / Math.max(0.01f, distance * Mth.sqrt(1 + slope * slope));
        }

        private void vertex(VertexConsumer out, Matrix4f pose, Rim rim, float radial) {
            float facing = Mth.clamp((radial * rim.cos - horizon) * softness, 0, 1);
            out.addVertex(pose, position, radius * rim.cos, radius * rim.sin)
                .setUv(position, rim.angle + winding)
                .setColor(pulse, 0.5f + 0.5f * rim.sin, facing, opacity);
        }
    }
}
