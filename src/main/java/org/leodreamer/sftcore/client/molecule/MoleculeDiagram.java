package org.leodreamer.sftcore.client.molecule;

import java.util.List;

/** All geometry is in GUI pixels. No material, level, font or GPU resources are retained. */
record MoleculeDiagram(
    float left, float top, int width, int height, List<Stroke> bonds, List<Stroke> alternating,
    List<Stroke> circles, List<Label> labels
) {

    static final int SKELETON = 0xFFE2E8F0;

    boolean isLarge() {
        return width > 155 || height > 86;
    }

    record Stroke(float x1, float y1, float x2, float y2, float normalX, float normalY) {

        Stroke offset(float dx, float dy) {
            return new Stroke(x1 + dx, y1 + dy, x2 + dx, y2 + dy, normalX, normalY);
        }

        static Stroke between(float x1, float y1, float x2, float y2) {
            float dx = x2 - x1;
            float dy = y2 - y1;
            float length = (float) Math.hypot(dx, dy);
            if (length < 0.01f) {
                throw new IllegalArgumentException("Zero-length stroke");
            }
            return new Stroke(x1, y1, x2, y2, -dy / length, dx / length);
        }
    }

    record Label(String text, float x, float y, float scale, int color) {}
}
