package org.leodreamer.sftcore.common.item.terminal;

import org.leodreamer.sftcore.client.gui.FittedText;
import org.leodreamer.sftcore.integration.ae2.gui.AEMuiStyle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

import appeng.client.gui.Icon;
import brachy.modularui.screen.viewport.ModularGuiContext;
import brachy.modularui.theme.WidgetTheme;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

import static org.leodreamer.sftcore.common.item.terminal.TerminalText.*;

/** Hit areas and labels are laid out together, in local MUI coordinates. */
final class TerminalControls {

    record Target(ScreenRectangle bounds, IntConsumer press) {}

    static final int TEXT = AEMuiStyle.textColor();
    static final int ACCENT = 0xFF345D83;
    static final int DANGER = 0xFF993D39;
    static final int GOOD = 0xFF1D7062;
    static final int MUTED = 0xFF5B6671;
    private static final int LIGHT = 0xFFF4F7FC;
    private static final int EDGE = 0xFF747D89;
    final List<Target> targets = new ArrayList<>();
    @Nullable
    Component tooltip;
    private final Font font = Minecraft.getInstance().font;
    private final ModularGuiContext context;
    private final WidgetTheme theme;
    final GuiGraphics graphics;

    TerminalControls(ModularGuiContext context, WidgetTheme theme) {
        this.context = context;
        this.theme = theme;
        graphics = context.getGraphics();
    }

    static Component text(String key, Object... args) {
        return Component.translatable(key, args);
    }

    boolean over(int x, int y, int w, int h) {
        float mx = context.getMouseX();
        float my = context.getMouseY();
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }

    void label(Component name, int x, int y, int width, int color) {
        var measured = FittedText.of(name);
        if (measured.width() * 3 <= width * 4) {
            measured.draw(graphics, x, y, color, width);
            return;
        }
        String title = name.getString();
        if (font.width(title) > width) {
            if (over(x, y - 2, width, 13)) {
                tooltip = name;
            }
            title = font.plainSubstrByWidth(title, width - font.width("…")) + "…";
        }
        graphics.drawString(font, title, x, y, color, false);
    }

    void center(Component name, int x, int y, int width, int color) {
        int offset = Math.max(0, (width - font.width(name)) / 2);
        label(name, x + offset, y, width - offset, color);
    }

    void inset(int x, int y, int w, int h) {
        AEMuiStyle.INSET.draw(context, x, y, w, h, theme);
    }

    boolean row(int x, int y, int w, int h, Component hint, @Nullable IntConsumer press) {
        if (press != null) {
            targets.add(new Target(new ScreenRectangle(x, y, w, h), press));
        }
        boolean hot = over(x, y, w, h);
        if (hot) {
            graphics.fill(x, y, x + w, y + h, 0x453F81B9);
            tooltip = hint;
        }
        return hot;
    }

    void button(int x, int y, int width, Icon icon, Component hint, boolean selected, Runnable action) {
        boolean hot = row(x, y, width, 18, hint, ignored -> action.run());
        if (selected) {
            AEMuiStyle.SLOT.draw(context, x, y, width, 18, theme);
            graphics.fill(x + 1, y + 15, x + width - 1, y + 17, 0xFF69D5FF);
        } else {
            (hot ? AEMuiStyle.BUTTON_HOVERED : AEMuiStyle.BUTTON).draw(context, x, y, width, 18, theme);
        }
        icon.getBlitter().dest(x + (width - 14) / 2, y + 2, 14, 14).blit(graphics);
    }

    void stepper(int x, int y, int width, Component label, IntConsumer adjust) {
        button(x, y, 18, Icon.ARROW_LEFT, text(PREVIOUS), false, () -> adjust.accept(-1));
        center(label, x + 19, y + 5, width - 38, TEXT);
        button(x + width - 18, y, 18, Icon.ARROW_RIGHT, text(NEXT), false, () -> adjust.accept(1));
    }

    void toggle(int x, int y, boolean enabled, boolean danger) {
        graphics.fill(x, y, x + 22, y + 11, EDGE);
        graphics.fill(x + 1, y + 1, x + 21, y + 10, enabled ? danger ? DANGER : GOOD : 0xFF9299A4);
        int knob = x + (enabled ? 12 : 2);
        graphics.fill(knob, y + 2, knob + 8, y + 9, LIGHT);
        graphics.fill(knob, y + 8, knob + 8, y + 9, 0xFFB5C1CB);
    }

    void item(Block block, int x, int y) {
        AEMuiStyle.SLOT.draw(context, x, y, 18, 18, theme);
        var item = block.asItem().getDefaultInstance();
        if (item.isEmpty()) {
            item = block.defaultBlockState().getFluidState().getType().getBucket().getDefaultInstance();
        }
        graphics.renderItem(item, x + 1, y + 1);
    }
}
