package org.leodreamer.sftcore.integration.ae2.gui;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.integration.ae2.feature.ISendToGTMachine;
import org.leodreamer.sftcore.integration.ae2.logic.AvailableGTRow;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;

import appeng.api.client.AEKeyRendering;
import appeng.client.Point;
import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.ICompositeWidget;
import appeng.client.gui.Tooltip;
import appeng.client.gui.style.BackgroundGenerator;
import appeng.client.gui.style.PaletteColor;
import appeng.client.gui.widgets.AE2Button;
import appeng.client.gui.widgets.Scrollbar;
import appeng.core.definitions.AEItems;
import appeng.menu.SlotSemantics;
import appeng.menu.me.items.PatternEncodingTermMenu;
import com.mojang.blaze3d.platform.InputConstants;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@DataGenScanned
public final class GTTransferPanel implements ICompositeWidget {

    @RegisterLanguage("Upload to")
    private static final String TITLE = "sftcore.mixin.ae2.gt_auto_transfer";

    @RegisterLanguage("Keep Pattern")
    private static final String KEEP = "sftcore.mixin.ae2.gt_auto_transfer.keep";

    private static final int MARGIN = 7;
    private static final int HEADER = 20;
    private static final int ROW_HEIGHT = 24;
    private static final int FOOTER = 30;
    private static final int BUTTON_HEIGHT = 18;

    private final ISendToGTMachine sender;
    private final Slot encodedPattern;
    private final Scrollbar scrollbar;
    private final AE2Button keep = new AE2Button(Component.translatable(KEEP), button -> setRows(List.of()));
    private List<AvailableGTRow> rows = List.of();
    private final Rect2i panel = new Rect2i(0, 0, 0, 0);
    private int panelTop;
    private int maxWidth;
    private int maxHeight;
    private int capacity;
    private int rowWidth;
    private int textColor;
    private int selectionColor;

    public GTTransferPanel(PatternEncodingTermMenu menu, Scrollbar scrollbar) {
        this.sender = (ISendToGTMachine) menu;
        this.encodedPattern = menu.getSlots(SlotSemantics.ENCODED_PATTERN).getFirst();
        this.scrollbar = scrollbar;
        scrollbar.setCaptureMouseWheel(false);
        scrollbar.setVisible(false);
        keep.visible = false;
    }

    public void setRows(List<AvailableGTRow> rows) {
        this.rows = rows;
        scrollbar.setCurrentScroll(0);
        layout();
    }

    @Override
    public void setPosition(Point position) {
        panel.setX(position.getX());
        panel.setY(position.getY());
    }

    @Override
    public void setSize(int width, int height) {
        maxWidth = width;
        maxHeight = height;
    }

    @Override
    public boolean isVisible() {
        return !rows.isEmpty();
    }

    @Override
    public Rect2i getBounds() {
        return panel;
    }

    @Override
    public void populateScreen(Consumer<AbstractWidget> addWidget, Rect2i bounds, AEBaseScreen<?> screen) {
        textColor = screen.getStyle().getColor(PaletteColor.DEFAULT_TEXT_COLOR).toARGB();
        selectionColor = screen.getStyle().getColor(PaletteColor.SELECTION_COLOR).toARGB();
        int left = bounds.getX() + panel.getX();
        panel.setWidth(Math.min(maxWidth, screen.width - left - 2));
        int height = Math.min(maxHeight, screen.height - bounds.getY() - panel.getY() - 2);
        capacity = Math.max(1, (height - HEADER - FOOTER) / ROW_HEIGHT);
        panel.setY(Math.max(panel.getY(), bounds.getHeight() - HEADER - capacity * ROW_HEIGHT - FOOTER));
        keep.setX(left + MARGIN);
        panelTop = bounds.getY() + panel.getY();
        addWidget.accept(keep);
        layout();
    }

    private void layout() {
        keep.visible = isVisible();
        scrollbar.setVisible(rows.size() > capacity);
        int listHeight = Math.min(capacity, rows.size()) * ROW_HEIGHT;
        panel.setHeight(HEADER + listHeight + FOOTER);
        int width = panel.getWidth() - 2 * MARGIN;
        rowWidth = width - (scrollbar.isVisible() ? scrollbar.getBounds().getWidth() + 4 : 0);
        scrollbar.setPosition(new Point(panel.getX() + MARGIN + rowWidth + 4, panel.getY() + HEADER));
        scrollbar.setHeight(listHeight);
        scrollbar.setRange(0, rows.size() - capacity, 1);
        keep.setWidth(width);
        keep.setHeight(BUTTON_HEIGHT);
        keep.setY(panelTop + HEADER + listHeight + 5);
    }

    @Override
    public void drawBackgroundLayer(GuiGraphics graphics, Rect2i bounds, Point mouse) {
        int x = bounds.getX() + panel.getX();
        int y = bounds.getY() + panel.getY();
        BackgroundGenerator.draw(panel.getWidth(), panel.getHeight(), graphics, x, y);
        var font = Minecraft.getInstance().font;
        int right = x + panel.getWidth() - MARGIN;
        String count = Integer.toString(rows.size());
        String title = Component.translatable(TITLE).getString();
        int titleWidth = panel.getWidth() - MARGIN * 2;
        if (font.width(title) + font.width(count) + 5 <= titleWidth) {
            graphics.drawString(font, count, right - font.width(count), y + 6, textColor, false);
        }
        graphics.drawString(font, fit(font, title, titleWidth), x + MARGIN, y + 6, textColor, false);

        int top = y + HEADER;
        int bottom = y + panel.getHeight() - FOOTER;
        graphics.fill(x + MARGIN - 1, top - 1, right + 1, bottom + 1, textColor);
        int hover = rowAt(mouse.getX(), mouse.getY());
        int first = scrollbar.getCurrentScroll();
        for (int i = first; i < Math.min(rows.size(), first + capacity); i++) {
            drawRow(graphics, font, rows.get(i), x + MARGIN, top, i == hover);
            top += ROW_HEIGHT;
        }
    }

    private void drawRow(GuiGraphics graphics, Font font, AvailableGTRow row, int x, int y, boolean hovered) {
        int right = x + rowWidth;
        graphics.fill(x, y, right, y + ROW_HEIGHT - 1, hovered ? selectionColor : 0xFFE1E3EB);
        graphics.fill(x, y + ROW_HEIGHT - 1, right, y + ROW_HEIGHT, 0xFFADB1C4);
        graphics.fill(x + 3, y + 3, x + 21, y + 21, 0xFFB8BDCF);
        AEKeyRendering.drawInGui(Minecraft.getInstance(), graphics, x + 4, y + 4, row.item());
        if (row.circuitMatch()) {
            graphics.fill(x, y, x + 2, y + ROW_HEIGHT - 1, 0xFF21766D);
        }
        int labelX = x + 24;
        int width = right - labelX - 3;
        String title = row.item().getDisplayName().getString();
        graphics.drawString(font, fit(font, title, width), labelX, y + 3, textColor, false);
        if (row.circuit() >= 0) {
            String circuit = "#" + row.circuit();
            int badge = font.width(circuit) + 5;
            if (width >= badge) {
                int color = row.circuitMatch() ? 0xFF21766D : 0xFF626781;
                graphics.fill(right - badge - 2, y + 12, right - 2, y + 22, color);
                graphics.drawString(font, circuit, right - badge, y + 13, 0xFFFFFFFF, false);
                width -= badge + 2;
            }
        }
        graphics.drawString(font, fit(font, row.subtitle(), width), labelX, y + 13, 0xFF525C74, false);
    }

    private static String fit(Font font, String text, int width) {
        if (font.width(text) <= width) {
            return text;
        }
        int remaining = width - font.width("…");
        return remaining > 0 ? font.plainSubstrByWidth(text, remaining) + "…" : "";
    }

    @Override
    public boolean onMouseDown(Point mouse, int button) {
        int index = rowAt(mouse.getX(), mouse.getY());
        if (index < 0 || button != InputConstants.MOUSE_BUTTON_LEFT) {
            return false;
        }
        if (AEItems.PROCESSING_PATTERN.is(encodedPattern.getItem())) {
            sender.sftcore$sendToGTMachine(index);
        }
        return true;
    }

    @Override
    public void tick() {
        if (!AEItems.PROCESSING_PATTERN.is(encodedPattern.getItem())) {
            setRows(List.of());
        }
    }

    @Override
    public boolean onMouseWheel(Point mouse, double delta) {
        scrollbar.onMouseWheel(mouse, delta);
        return true;
    }

    @Override
    public @Nullable Tooltip getTooltip(int mouseX, int mouseY) {
        int index = rowAt(mouseX, mouseY);
        if (index < 0) {
            return null;
        }
        var row = rows.get(index);
        var lines = new ArrayList<Component>();
        lines.add(row.item().getDisplayName());
        if (row.circuit() >= 0) {
            lines.add(
                Component.translatable("item.gtceu.int_circuit.configuration", row.circuit())
                    .withStyle(row.circuitMatch() ? ChatFormatting.GREEN : ChatFormatting.GRAY)
            );
        }
        lines.addAll(row.tooltips());
        return new Tooltip(lines);
    }

    private int rowAt(int mouseX, int mouseY) {
        int dx = mouseX - panel.getX() - MARGIN;
        int dy = mouseY - panel.getY() - HEADER;
        if (dx < 0 || dx >= rowWidth || dy < 0 || dy >= panel.getHeight() - HEADER - FOOTER) {
            return -1;
        }
        return scrollbar.getCurrentScroll() + dy / ROW_HEIGHT;
    }
}
