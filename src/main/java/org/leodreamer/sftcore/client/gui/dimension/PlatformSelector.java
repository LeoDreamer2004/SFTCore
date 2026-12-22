package org.leodreamer.sftcore.client.gui.dimension;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.SFTBlocks;
import org.leodreamer.sftcore.common.dimension.SkySettings.Daylight;
import org.leodreamer.sftcore.common.dimension.platform.PlatformPreset;

import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.widget.Interactable;
import brachy.modularui.drawable.GuiDraw;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.viewport.ModularGuiContext;
import brachy.modularui.theme.WidgetThemeEntry;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.layout.Flow;

import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

import static brachy.modularui.widget.sizer.Unit.Measure.PIXEL;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
final class PlatformSelector {

    @RegisterLanguage("Platform...")
    private static final String PLATFORM = "sftcore.void_portal.platform";
    @RegisterLanguage("Void")
    private static final String VOID = "sftcore.void_portal.platform.void";
    @RegisterLanguage("Industrial Grid")
    private static final String GRID = "sftcore.void_portal.platform.grid";
    @RegisterLanguage("Utility Trenches")
    private static final String UTILITY = "sftcore.void_portal.platform.utility";
    @RegisterLanguage("Garden District")
    private static final String GARDEN = "sftcore.void_portal.platform.garden";
    @RegisterLanguage("Factory Yards")
    private static final String FACTORY = "sftcore.void_portal.platform.factory";
    @RegisterLanguage("Canal Docks")
    private static final String DOCKS = "sftcore.void_portal.platform.docks";
    @RegisterLanguage("Spawn pad only")
    private static final String PAD = "sftcore.void_portal.platform.pad";
    @RegisterLanguage("%1$s × %1$s chunks")
    private static final String CHUNKS = "sftcore.void_portal.platform.chunks";
    @RegisterLanguage("Tile edges")
    private static final String EDGES = "sftcore.void_portal.platform.edges";
    @RegisterLanguage("Cutaway")
    private static final String CUTAWAY = "sftcore.void_portal.platform.cutaway";
    @RegisterLanguage("Reset view")
    private static final String RESET = "sftcore.void_portal.platform.reset";

    private final PlatformView view;
    private PlatformPreset selected;
    private Daylight daylight;

    PlatformSelector(PlatformView view) {
        this.view = view;
    }

    ModularPanel<?> build(ModularPanel<?> parent) {
        var panel = new ModularPanel<>("platform_selector")
            .width(() -> Math.min(380, parent.getParentArea().width - 10), PIXEL).height(216)
            .background(GTGuiTextures.BACKGROUND).draggable(false).disablePanelsBelow(true)
            .onOpenAction(ignored -> {
                selected = view.preset;
                daylight = view.daylight;
            })
            .onCloseAction(ignored -> {
                // Escape, inventory and Cancel all discard the tentative selection.
                view.select(selected);
                view.daylight = daylight;
                view.boundaries = false;
                view.cutaway = false;
            });
        var entries = Flow.column().pos(9, 9).size(102, 168);
        for (var preset : PlatformPreset.values()) {
            entries.child(new Entry(preset).widthRel(1).height(28));
        }
        return panel.child(entries)
            .child(new PlatformPreview(view).pos(117, 9).right(9).height(168))
            .child(actions(panel).left(9).right(9).bottom(9));
    }

    private Flow actions(ModularPanel<?> panel) {
        var buttons = Flow.row().height(20).childPadding(3).collapseDisabledChildren();
        buttons.child(action(CommonComponents.GUI_CANCEL, panel::closeIfOpen))
            .child(
                new ButtonWidget<>().expanded().heightRel(1)
                    .overlay(
                        caption(
                            () -> Component.translatable(EDGES).withStyle(
                                view.preset == PlatformPreset.VOID ? ChatFormatting.GRAY :
                                    view.boundaries ? ChatFormatting.YELLOW : ChatFormatting.WHITE
                            )
                        )
                    )
                    .onMousePressed((context, button) -> {
                        if (view.preset == PlatformPreset.VOID) {
                            return false;
                        }
                        view.boundaries = !view.boundaries;
                        return true;
                    })
            );
        buttons.child(
            new ButtonWidget<>().expanded().heightRel(1).setEnabledIf(ignored -> view.tile().hasCutaway())
                .overlay(
                    caption(
                        () -> Component.translatable(CUTAWAY)
                            .withStyle(view.cutaway ? ChatFormatting.YELLOW : ChatFormatting.WHITE)
                    )
                )
                .onMousePressed((context, button) -> {
                    view.cutaway = !view.cutaway;
                    return true;
                })
        );
        return buttons.child(new ClockButton().expanded().heightRel(1))
            .child(action(Component.translatable(RESET), view::reset))
            .child(action(CommonComponents.GUI_DONE, () -> {
                selected = view.preset;
                daylight = view.daylight;
                panel.closeIfOpen();
            }));
    }

    private static ButtonWidget<?> action(Component label, Runnable click) {
        return new ButtonWidget<>().expanded().heightRel(1)
            .overlay(caption(() -> label))
            .onMousePressed((context, button) -> {
                click.run();
                return true;
            });
    }

    private static IDrawable caption(Supplier<Component> text) {
        return (context, x, y, width, height, theme) -> {
            var label = text.get();
            int length = Minecraft.getInstance().font.width(label);
            float scale = Math.min(1, (width - 6f) / length);
            GuiDraw.drawText(
                context.getGraphics(), label, x + (width - length * scale) / 2,
                y + (height - 8 * scale) / 2, scale, 0xFFFFFFFF, true
            );
        };
    }

    private static String key(PlatformPreset preset) {
        return switch (preset) {
            case VOID -> VOID;
            case GRID -> GRID;
            case UTILITY -> UTILITY;
            case GARDEN -> GARDEN;
            case FACTORY -> FACTORY;
            case DOCKS -> DOCKS;
        };
    }

    private static Block icon(PlatformPreset preset) {
        return switch (preset) {
            case VOID -> SFTBlocks.VOID_PORTAL.get();
            case GRID -> Blocks.SMOOTH_STONE;
            case UTILITY -> Blocks.CUT_COPPER;
            case GARDEN -> Blocks.GRASS_BLOCK;
            case FACTORY -> Blocks.BRICKS;
            case DOCKS -> Blocks.WAXED_OXIDIZED_CUT_COPPER;
        };
    }

    static IDrawable label(PlatformView view, boolean editable) {
        return (context, x, y, width, height, theme) -> {
            var graphics = context.getGraphics();
            var name = Component.translatable(key(view.preset));
            var text = editable ? Component.translatable(PLATFORM).append("  ")
                .append(name.withStyle(ChatFormatting.YELLOW)) : name;
            int length = Minecraft.getInstance().font.width(text);
            float scale = Math.min(1, (width - 23f) / length);
            int left = x + (width - 18 - (int) (length * scale)) / 2;
            GuiDraw.drawItem(
                graphics, icon(view.preset).asItem().getDefaultInstance(),
                left, y + (height - 14) / 2, 14, 14, context.getCurrentDrawingZ()
            );
            GuiDraw.drawText(
                graphics, text, left + 18, y + (height - 8 * scale) / 2, scale,
                editable ? 0xFFFFFFFF : 0xFF303030, editable
            );
        };
    }

    private final class Entry extends Widget<Entry> implements Interactable {

        private final PlatformPreset preset;
        private final Component name;
        private final Component size;

        private Entry(PlatformPreset preset) {
            this.preset = preset;
            name = Component.translatable(key(preset));
            size = preset == PlatformPreset.VOID ? Component.translatable(PAD) :
                Component.translatable(CHUNKS, preset.tile().size() / 16);
        }

        @Override
        public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
            var graphics = context.getGraphics();
            boolean active = view.preset == preset;
            int w = getArea().width;
            int h = getArea().height;
            int middle = h / 2;
            GuiDraw.drawRect(graphics, 0, 0, w, h, active ? 0xFFFFFFFF : 0xFF14151A);
            int fill = active ? 0xFF494B52 : isHovering() ? 0xFF383940 : 0xFF26272C;
            GuiDraw.drawRect(graphics, 1, 1, w - 2, h - 2, fill);
            GuiDraw.drawItem(
                graphics, icon(preset).asItem().getDefaultInstance(), 5, middle - 8,
                16, 16, context.getCurrentDrawingZ()
            );
            var font = Minecraft.getInstance().font;
            GuiDraw.drawText(
                graphics, name, 25, middle - 10, Math.min(1, (w - 29f) / font.width(name)),
                active ? 0xFFFFFF80 : 0xFFFFFFFF, true
            );
            GuiDraw.drawText(
                graphics, size, 25, middle + 2, Math.min(1, (w - 29f) / font.width(size)),
                0xFFB9BBC1, true
            );
        }

        @Override
        public Result onMousePressed(int button) {
            view.select(preset);
            Interactable.playButtonClickSound();
            return Result.SUCCESS;
        }
    }

    private final class ClockButton extends ButtonWidget<ClockButton> {

        private double distance;

        private ClockButton() {
            overlay(
                caption(
                    () -> Component.translatable(DimensionEditor.daylightLabel(view.daylight))
                        .withStyle(ChatFormatting.WHITE)
                )
            );
        }

        @Override
        public Result onMousePressed(int button) {
            distance = 0;
            return Result.SUCCESS;
        }

        @Override
        public void onMouseDrag(int button, double dragX, double dragY) {
            distance += Math.abs(dragX);
            if (distance > 2) {
                view.scrub((float) dragX * Mth.PI / getArea().width);
            }
        }

        @Override
        public boolean onMouseReleased(int button) {
            if (distance <= 2) {
                playClickSound();
                view.daylight = switch (view.daylight) {
                    case CYCLE -> Daylight.SUN;
                    case SUN -> Daylight.MOON;
                    case MOON -> Daylight.CYCLE;
                };
            }
            return true;
        }
    }
}
