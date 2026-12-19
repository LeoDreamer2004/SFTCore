package org.leodreamer.sftcore.client.gui.tooltip;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.integration.IntegrateMods;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.util.FastColor;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
enum TooltipTheme {

    PLAIN(0x242528, 0xc0c3c9, -1),
    GREGTECH(0x182836, 0x77c6ed, 0),
    CREATE(0x322818, 0xffca57, 16),
    AE2(0x2a223e, 0xbe9dff, 32),
    MEKANISM(0x183029, 0x5adbaa, 48);

    final int background;
    final int accent;
    final int highlight;
    final int border;
    final int rule;
    final int watermark;
    final int stampU;

    TooltipTheme(int background, int accent, int stampU) {
        this.background = 0xff000000 | background;
        this.accent = 0xff000000 | accent;
        this.stampU = stampU;
        highlight = mix(this.background, this.accent, .50f);
        border = mix(this.background, this.accent, .19f);
        rule = mix(this.background, this.accent, .28f);
        watermark = mix(this.background, mix(this.accent, -1, .17f), .16f);
    }

    static TooltipTheme of(String namespace) {
        return switch (namespace) {
            case IntegrateMods.GTM, SFTCore.MOD_ID -> GREGTECH;
            case IntegrateMods.CREATE -> CREATE;
            case IntegrateMods.AE -> AE2;
            case IntegrateMods.MEK, IntegrateMods.MEK_GENERATORS -> MEKANISM;
            default -> PLAIN;
        };
    }

    boolean hasStamp(int width) {
        // A short Create tooltip should stay compact, without a wrench beside the name.
        return stampU >= 0 && (this != CREATE || width >= 100);
    }

    static int tierBackground(int color) {
        // Dark tier names come from the translation itself. Lower the face brightness, keeping its edge tint.
        float luma = .2126f * FastColor.ARGB32.red(color) + .7152f * FastColor.ARGB32.green(color) +
            .0722f * FastColor.ARGB32.blue(color);
        float amount = Math.clamp((luma - 64) / 110, 0, 1);
        return mix(mix(0xff14131b, color, .18f), mix(PLAIN.background, color, .29f), amount);
    }

    static int mix(int from, int to, float amount) {
        return FastColor.ARGB32.lerp(amount, from, to) | 0xff000000;
    }
}
