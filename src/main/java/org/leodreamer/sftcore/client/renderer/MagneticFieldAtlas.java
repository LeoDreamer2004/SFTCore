package org.leodreamer.sftcore.client.renderer;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.MagneticField;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.FastColor.ABGR32;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.util.Mth;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import org.joml.Matrix4f;

import javax.annotation.ParametersAreNonnullByDefault;

/** One shared, immutable tile for each hundredth of a tesla. No text layout or texture uploads during a ramp. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class MagneticFieldAtlas {

    private static final int MAX = MagneticField.MAX_TESLA * 100;
    private static final int TILE = 27;
    private static final int COLUMNS = 32;
    private static final int ROWS = (MAX + 1) / COLUMNS + 1;
    private static final int[] COLORS = { 0x0a1838, 0x284994, 0x198ac3, 0x24cbcc, 0x95e6ab, 0xffce76, 0xff735f };
    // Each hexadecimal digit is one row of the four-pixel-wide instrument font.
    private static final int[] DIGITS = {
        0x6999996, 0x2622227, 0x691248F, 0xE11611E, 0x999F111,
        0xF88E11E, 0x688E996, 0xF112244, 0x6996996, 0x6997116
    };
    static final RenderType LAYER = create();

    private MagneticFieldAtlas() {}

    private static RenderType create() {
        var image = new NativeImage(TILE * COLUMNS, TILE * ROWS, false);
        image.fillRect(0, 0, image.getWidth(), image.getHeight(), ABGR32.fromArgb32(0xff0d2135));
        for (int i = 0; i <= MAX; i++) {
            int x = i % COLUMNS * TILE;
            int y = i / COLUMNS * TILE;
            float band = i * (COLORS.length - 1f) / MAX;
            int stop = Math.min((int) band, COLORS.length - 2);
            int rgb = ARGB32.lerp(band - stop, COLORS[stop], COLORS[stop + 1]);
            image.fillRect(x, y, TILE - 1, TILE - 1, ABGR32.fromArgb32(0xff000000 | rgb));
            int width = i < 1000 ? 17 : 22;
            number(image, x + (TILE - 1 - width) / 2, y + (TILE - 8) / 2, i, ink(rgb));
        }
        // The spare bottom-right tile supplies flat colors for the cursor and readout.
        image.fillRect(image.getWidth() - TILE, image.getHeight() - TILE, TILE, TILE, -1);
        var id = SFTCore.id("dynamic/magnetic_field");
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(image));
        // The entire grid is opaque and coplanar. Skip the standard text layer's per-frame quad sorting.
        return RenderType.create(
            id.toString(), DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS, 65536,
            RenderType.CompositeState.builder()
                .setShaderState(RenderStateShard.RENDERTYPE_TEXT_SHADER)
                .setTextureState(new RenderStateShard.TextureStateShard(id, false, false))
                .setLightmapState(RenderStateShard.LIGHTMAP)
                .createCompositeState(false)
        );
    }

    // At a relative luminance of 0.179 black and white have equal contrast against the tile.
    private static int ink(int rgb) {
        double luminance = .2126 * linear(ARGB32.red(rgb)) + .7152 * linear(ARGB32.green(rgb)) +
            .0722 * linear(ARGB32.blue(rgb));
        return luminance > .179 ? 0xff000000 : 0xffffffff;
    }

    private static double linear(int channel) {
        double value = channel / 255.0;
        return value <= .04045 ? value / 12.92 : Math.pow((value + .055) / 1.055, 2.4);
    }

    private static void number(NativeImage image, int x, int y, int value, int ink) {
        if (value >= 1000) {
            digit(image, x, y, value / 1000, ink);
            x += 5;
        }
        digit(image, x, y, value / 100 % 10, ink);
        image.fillRect(x + 5, y + 5, 2, 2, ink);
        digit(image, x + 8, y, value / 10 % 10, ink);
        digit(image, x + 13, y, value % 10, ink);
    }

    private static void digit(NativeImage image, int x, int y, int digit, int ink) {
        int bits = DIGITS[digit];
        for (int row = 6; row >= 0; row--) {
            for (int column = 3; column >= 0; column--, bits >>= 1) {
                if ((bits & 1) != 0) {
                    image.setPixelRGBA(x + column, y + row, ink);
                }
            }
        }
    }

    static int index(float strength) {
        return Mth.clamp(Math.round(strength * 100), 0, MAX);
    }

    static void cell(VertexConsumer out, Matrix4f pose, int x, int y, int index, boolean detailed) {
        float u = index % COLUMNS;
        float v = index / COLUMNS;
        if (!detailed) {
            // At a distance sample the plain strip above the digits to avoid shimmering.
            quad(out, pose, x, y, 1, 1, 0, -1, (u + 0.5f) / COLUMNS, (v + 0.2f) / ROWS, 0, 0);
            return;
        }
        quad(out, pose, x, y, 1, 1, 0, -1, u / COLUMNS, v / ROWS, 1f / COLUMNS, 1f / ROWS);
    }

    static void fill(VertexConsumer out, Matrix4f pose, float x, float y, float w, float h, float z, int color) {
        quad(out, pose, x, y, w, h, z, color, 1 - 0.5f / COLUMNS, 1 - 0.5f / ROWS, 0, 0);
    }

    private static void quad(
        VertexConsumer out, Matrix4f pose, float x, float y, float w, float h, float z, int color,
        float u, float v, float du, float dv
    ) {
        out.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setLight(LightTexture.FULL_BRIGHT);
        out.addVertex(pose, x, y + h, z).setColor(color).setUv(u, v + dv).setLight(LightTexture.FULL_BRIGHT);
        out.addVertex(pose, x + w, y + h, z).setColor(color).setUv(u + du, v + dv).setLight(LightTexture.FULL_BRIGHT);
        out.addVertex(pose, x + w, y, z).setColor(color).setUv(u + du, v).setLight(LightTexture.FULL_BRIGHT);
    }
}
