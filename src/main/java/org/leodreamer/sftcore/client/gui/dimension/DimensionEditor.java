package org.leodreamer.sftcore.client.gui.dimension;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.dimension.PersonalDimensionSettings;
import org.leodreamer.sftcore.common.dimension.SkySettings;
import org.leodreamer.sftcore.common.dimension.SkySettings.Daylight;

import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.IPanelHandler;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.DynamicDrawable;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.drawable.Rectangle;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.Color;
import brachy.modularui.value.BoolValue;
import brachy.modularui.value.DoubleValue;
import brachy.modularui.value.StringValue;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.SliderWidget;
import brachy.modularui.widgets.ToggleButton;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.regex.Pattern;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class DimensionEditor {

    @RegisterLanguage("Personal Dimension")
    private static final String TITLE = "sftcore.void_portal.title";

    @RegisterLanguage("Sky color")
    private static final String SKY = "sftcore.void_portal.sky";

    @RegisterLanguage("Daylight")
    private static final String DAYLIGHT = "sftcore.void_portal.daylight";

    @RegisterLanguage("Always day")
    private static final String SUN = "sftcore.void_portal.sun";

    @RegisterLanguage("Always night")
    private static final String MOON = "sftcore.void_portal.moon";

    @RegisterLanguage("Day cycle")
    private static final String CYCLE = "sftcore.void_portal.cycle";

    @RegisterLanguage("Defaults")
    private static final String DEFAULTS = "sftcore.void_portal.defaults";

    @RegisterLanguage("Create & enter")
    private static final String CREATE = "sftcore.void_portal.create";

    private static final Pattern HEX = Pattern.compile("#?[a-fA-F0-9]{0,6}");

    private final PlatformView view = new PlatformView();
    private final Rectangle swatch = new Rectangle();
    private final TextFieldWidget hex = new TextFieldWidget();
    private Component confirm = CommonComponents.EMPTY;
    private boolean loaded;
    private boolean creating;

    public void load(@Nullable PersonalDimensionSettings current) {
        creating = current == null;
        confirm = (creating ? Component.translatable(CREATE) : CommonComponents.GUI_DONE.copy())
            .withStyle(ChatFormatting.WHITE);
        var initial = current == null ? PersonalDimensionSettings.DEFAULT : current;
        view.select(initial.platform());
        applySky(initial.sky());
        loaded = true;
    }

    public ModularPanel<?> build(ModularPanel<?> panel, Consumer<PersonalDimensionSettings> save) {
        var picker = IPanelHandler.simple(panel, (parent, player) -> new PlatformSelector(view).build(parent), true);
        return panel.background(GTGuiTextures.BACKGROUND).draggable(false)
            .onCloseAction(ignored -> view.close())
            .child(Text.lang(TITLE).asWidget().horizontalCenter().top(8))
            .child(new PlatformPreview(view).pos(9, 23).size(130).setEnabledIf(ignored -> !picker.isPanelOpen()))
            .child(Text.lang(SKY).asWidget().pos(147, 23))
            .child(
                new Widget<>().pos(147, 36).size(50, 33).background(GTGuiTextures.DISPLAY)
                    .overlay(swatch.asIcon().size(48, 31))
            )
            .child(
                hex.pos(147, 72).size(50, 17)
                    .value(new StringValue.Dynamic(hex::getText, this::readHex))
                    .setPattern(HEX).setMaxLength(7).autoUpdateOnChange(true)
                    .setTextAlignment(Alignment.Center).setTextColor(Color.WHITE.main)
            )
            .child(
                Flow.column().pos(202, 36).size(99, 53).mainAxisAlignment(Alignment.MainAxis.SPACE_BETWEEN)
                    .child(channel("R", 16, ChatFormatting.DARK_RED))
                    .child(channel("G", 8, ChatFormatting.DARK_GREEN))
                    .child(channel("B", 0, ChatFormatting.DARK_BLUE))
            )
            .child(Text.lang(DAYLIGHT).asWidget().pos(147, 96))
            .child(
                Flow.row().pos(147, 109).size(154, 18).childPadding(2)
                    .child(mode(Daylight.CYCLE))
                    .child(mode(Daylight.SUN))
                    .child(mode(Daylight.MOON))
            )
            .child(
                new ButtonWidget<>().pos(147, 134).size(154, 19)
                    .setEnabledIf(ignored -> loaded && creating)
                    .overlay(PlatformSelector.label(view, true))
                    .onMousePressed((context, button) -> {
                        picker.openPanel();
                        return true;
                    })
            )
            .child(
                new Widget<>().pos(147, 134).size(154, 19)
                    .setEnabledIf(ignored -> loaded && !creating)
                    .overlay(PlatformSelector.label(view, false))
            )
            .child(actions(panel, save).pos(9, 161));
    }

    private Flow actions(ModularPanel<?> panel, Consumer<PersonalDimensionSettings> save) {
        return Flow.row().size(292, 18).childPadding(3)
            .child(
                new ButtonWidget<>().size(86, 18)
                    .overlay(Text.lang(DEFAULTS).withStyle(ChatFormatting.WHITE))
                    .onMousePressed((context, button) -> {
                        if (creating) {
                            view.select(PersonalDimensionSettings.DEFAULT.platform());
                        }
                        view.reset();
                        applySky(SkySettings.DEFAULT);
                        return true;
                    })
            )
            .child(
                new ButtonWidget<>().size(86, 18)
                    .overlay(Text.of(CommonComponents.GUI_CANCEL).withStyle(ChatFormatting.WHITE))
                    .onMousePressed((context, button) -> {
                        panel.closeIfOpen();
                        return true;
                    })
            )
            .child(
                new ButtonWidget<>().size(114, 18)
                    .background(
                        new DynamicDrawable(() -> valid() ? GuiTextures.MC_BUTTON : GuiTextures.MC_BUTTON_DISABLED)
                    )
                    .hoverBackground(
                        new DynamicDrawable(
                            () -> valid() ? GuiTextures.MC_BUTTON_HOVERED : GuiTextures.MC_BUTTON_DISABLED
                        )
                    )
                    .overlay(Text.dynamic(() -> confirm))
                    .onMousePressed((context, button) -> {
                        if (!valid()) {
                            return false;
                        }
                        save.accept(
                            new PersonalDimensionSettings(new SkySettings(view.color, view.daylight), view.preset)
                        );
                        panel.closeIfOpen();
                        return true;
                    })
            );
    }

    private Flow channel(String label, int shift, ChatFormatting tint) {
        var value = new DoubleValue.Dynamic(
            () -> view.color >> shift & 255,
            v -> setColor((view.color & ~(255 << shift)) | ((int) Math.round(v) << shift))
        );
        var slider = new SliderWidget() {

            @Override
            public boolean onMouseScrolled(double scrollX, double scrollY) {
                setValue(getSliderValue() + Math.signum(scrollY), true);
                return true;
            }
        };
        return Flow.row().widthRel(1).height(14)
            .child(Text.str(label).withStyle(tint).asWidget().size(12, 14))
            .child(
                slider.expanded().height(14).sliderWidth(8).bounds(0, 255).value(value)
                    .background(GTGuiTextures.DISPLAY)
            )
            .child(
                Text.dynamic(() -> Component.literal(Integer.toString((int) value.getDoubleValue())))
                    .asWidget().size(22, 14).textAlign(Alignment.CenterRight)
            );
    }

    static String daylightLabel(Daylight mode) {
        return switch (mode) {
            case CYCLE -> CYCLE;
            case SUN -> SUN;
            case MOON -> MOON;
        };
    }

    private ToggleButton mode(Daylight mode) {
        String key = daylightLabel(mode);
        float scale = Math.min(1, 46f / Minecraft.getInstance().font.width(Component.translatable(key)));
        return new ToggleButton().size(50, 18)
            .value(new BoolValue.Dynamic(() -> view.daylight == mode, ignored -> view.daylight = mode))
            .background(GuiTextures.MC_BUTTON).background(true, GuiTextures.MC_BUTTON_PRESSED)
            .hoverBackground(false, GuiTextures.MC_BUTTON_HOVERED)
            .hoverBackground(true, GuiTextures.MC_BUTTON_HOVERED_PRESSED)
            .overlay(false, Text.lang(key).withStyle(ChatFormatting.WHITE).scale(scale))
            .overlay(true, Text.lang(key).withStyle(ChatFormatting.YELLOW).scale(scale));
    }

    private void applySky(SkySettings settings) {
        view.daylight = settings.daylight();
        setColor(settings.color());
    }

    private void setColor(int rgb) {
        // Update the field before MUI commits its text on focus loss.
        hex.setText(String.format(Locale.ROOT, "#%06X", rgb));
        updatePreview(rgb);
    }

    private boolean valid() {
        return loaded && complete(hex.getText());
    }

    private static boolean complete(String text) {
        return text.length() == (text.startsWith("#") ? 7 : 6);
    }

    private void readHex(String text) {
        if (complete(text)) {
            updatePreview(Integer.parseInt(text, text.length() - 6, text.length(), 16));
        }
    }

    private void updatePreview(int rgb) {
        view.color = rgb;
        swatch.color(0xFF000000 | rgb);
    }
}
