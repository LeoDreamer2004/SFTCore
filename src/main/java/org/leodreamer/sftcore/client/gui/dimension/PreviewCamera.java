package org.leodreamer.sftcore.client.gui.dimension;

import org.leodreamer.sftcore.common.dimension.platform.PlatformPreset;
import org.leodreamer.sftcore.common.dimension.platform.PlatformTile;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.util.Mth;

import javax.annotation.ParametersAreNonnullByDefault;

/** The focus and zoom are in blocks, so resizing the GUI keeps the same subject in view. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class PreviewCamera {

    private final boolean pad;
    private float x;
    private float z;
    private float height;
    private float yaw;
    private float pitch;
    private float span;

    private PreviewCamera(float x, float z, float height, float yaw, float pitch, float span, boolean pad) {
        this.x = x;
        this.z = z;
        this.height = height;
        this.yaw = yaw;
        this.pitch = pitch;
        this.span = span;
        this.pad = pad;
    }

    static PreviewCamera initial(PlatformPreset preset, boolean overview) {
        var camera = switch (preset) {
            case VOID -> new PreviewCamera(8.5f, 8.5f, 0.35f, 0.60f, 0.254f, 20.3f, true);
            case GRID -> new PreviewCamera(50, 57, 1.2f, 0.47f, 0.245f, 135, false);
            case UTILITY -> new PreviewCamera(62, 57, 2, 0.62f, 0.235f, 74, false);
            case GARDEN -> new PreviewCamera(80, 72, 2, 1.14f, 0.206f, 161, false);
            case FACTORY -> new PreviewCamera(61, 76, 6.7f, 0.57f, 0.211f, 124, false);
            case DOCKS -> new PreviewCamera(104, 15, 4, 0.42f, 0.22f, 117, false);
        };
        if (overview && !camera.pad) {
            int side = preset.tile().size();
            camera.x = camera.z = side * 0.5f;
            camera.pitch = 0.82f;
            camera.span = 1.19f * side * (Mth.sin(camera.yaw) + Mth.cos(camera.yaw));
        }
        return camera;
    }

    void rotate(float dx, float dy) {
        yaw = Mth.positiveModulo(yaw + dx * 0.016f, Mth.TWO_PI);
        pitch = Mth.clamp(pitch + dy * 0.012f, -1.52f, 1.52f);
    }

    void lift(float dy, float viewport) {
        height = Mth.clamp(height - dy * span / viewport, 0, pad ? 12 : 140);
    }

    void pan(float dx, float dy, float viewport) {
        float scale = span / viewport;
        dy /= Math.max(0.41f, Mth.sin(pitch));
        x -= scale * (dx * Mth.cos(yaw) + dy * Mth.sin(yaw));
        z += scale * (dx * Mth.sin(yaw) - dy * Mth.cos(yaw));
        if (pad) {
            x = Mth.clamp(x, 5, 12);
            z = Mth.clamp(z, 5, 12);
        }
    }

    void zoom(double scroll, float dx, float dy, float viewport) {
        float old = span;
        span = Mth.clamp(old * (float) Math.exp(-scroll * 0.17), pad ? 6 : 12, pad ? 38 : 640);
        float follow = smooth(0.05f, 0.58f, pitch) * (span - old) / span;
        pan(dx * follow, dy * follow, viewport);
    }

    static float viewport(int width, int height) {
        // The editor is a center crop of the wide picker. Keep its vertical framing unchanged.
        return width == height ? height * 1.37f : Math.min(width, height * 1.37f);
    }

    Projection project(PlatformTile tile, boolean cutaway, int width, int height) {
        // A long lens makes the unit outline legible, a wider one reveals the horizon at street level.
        float focal = Math.max(height * 0.883f, width * 0.541f) * (1 + 3.5f * smooth(0.41f, 1.13f, pitch));
        float distance = focal * span / viewport(width, height);
        float orbit = distance * (pitch > 0 ? Mth.cos(pitch) : 1);
        float eyeX = x + Mth.sin(yaw) * orbit;
        float eyeZ = z + Mth.cos(yaw) * orbit;
        float eyeY = 1 + Math.max(1.58f, this.height + distance * Math.max(0, Mth.sin(pitch)));
        if (!pad) {
            int px = Math.floorMod(Mth.floor(eyeX), tile.size());
            int pz = Math.floorMod(Mth.floor(eyeZ), tile.size());
            int layer = Mth.floor(eyeY);
            if (layer <= tile.maxY() && tile.indexAt(px, layer, pz, cutaway) != 0) {
                for (int y = tile.maxY(); y >= layer; y--) {
                    if (tile.indexAt(px, y, pz, cutaway) != 0) {
                        eyeY = y + 1.8f;
                        break;
                    }
                }
            }
        }
        float nearFog = 0.89f * distance + Math.min(27, 0.22f * distance + 6);
        float farFog = distance + Math.max(234, span * 2.75f);
        return new Projection(eyeX, eyeY - tile.minY(), eyeZ, yaw, pitch, focal, nearFog, farFog);
    }

    private static float smooth(float start, float end, float value) {
        float t = Mth.clamp((value - start) / (end - start), 0, 1);
        return t * t * (3 - 2 * t);
    }

    record Projection(float x, float y, float z, float yaw, float pitch, float focal, float nearFog, float farFog) {}
}
