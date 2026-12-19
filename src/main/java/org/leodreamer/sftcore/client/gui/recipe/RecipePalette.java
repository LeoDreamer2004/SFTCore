package org.leodreamer.sftcore.client.gui.recipe;

import com.gregtechceu.gtceu.api.GTValues;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.util.FastColor;

import java.util.Arrays;

import javax.annotation.ParametersAreNonnullByDefault;

/** Calculated once per voltage, including a contrast floor for the title and its icon. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class RecipePalette {

    static final int OUTLINE = 0xff413f54;
    static final int LABEL = 0xff505367;
    static final int VALUE = 0xff292a3c;
    static final int UNIT = 0xff45495f;
    static final int LIGHT = 0xffefeff3;

    private static final RecipePalette[] TIERS = Arrays.stream(GTValues.VCM)
        .mapToObj(RecipePalette::new).toArray(RecipePalette[]::new);
    static final RecipePalette KINETIC = new RecipePalette(0xd49a4c);

    final int tray, trayShade;
    final int header, ink, highlight, shadow, stripes;
    final int button, buttonLight, buttonShade, buttonBase;

    static RecipePalette forTier(int tier) {
        return TIERS[Math.clamp(tier, 0, TIERS.length - 1)];
    }

    private RecipePalette(int tint) {
        tray = blend(0xadb0c4, tint, .095);
        trayShade = blend(0x878fa5, tint, .08);
        button = blend(tint, 0xffffff, .43);
        buttonLight = blend(tint, 0xffffff, .77);
        buttonShade = blend(tint, OUTLINE, .16);
        buttonBase = blend(tint, OUTLINE, .53);

        double brightness = luminance(tint);
        int face = blend(0xeeeef4, tint, .38 * Math.min(1, .53 + brightness));
        int text = blend(0x141326, tint, .44 - .16 * brightness);
        for (int i = 0; i < 18 && luminance(face) + .05 < 7 * (luminance(text) + .05); i++) {
            if (i < 3) {
                text = blend(text, 0x121323, .13);
            } else {
                face = blend(face, 0xfcfcff, .06);
            }
        }
        header = face;
        ink = text;
        highlight = blend(face, 0xffffff, .72);
        shadow = blend(face, text, .18);
        stripes = blend(face, blend(tint, text, .56), .56);
    }

    private static int blend(int from, int to, double amount) {
        return FastColor.ARGB32.color(
            255,
            mix(FastColor.ARGB32.red(from), FastColor.ARGB32.red(to), amount),
            mix(FastColor.ARGB32.green(from), FastColor.ARGB32.green(to), amount),
            mix(FastColor.ARGB32.blue(from), FastColor.ARGB32.blue(to), amount)
        );
    }

    private static int mix(int from, int to, double amount) {
        return (int) Math.round(from * (1 - amount) + to * amount);
    }

    private static double luminance(int rgb) {
        return .2126 * linear(FastColor.ARGB32.red(rgb)) +
            .7152 * linear(FastColor.ARGB32.green(rgb)) + .0722 * linear(FastColor.ARGB32.blue(rgb));
    }

    private static double linear(int channel) {
        double value = channel / 255.0;
        return value <= .04045 ? value / 12.92 : Math.pow((value + .055) / 1.055, 2.4);
    }
}
