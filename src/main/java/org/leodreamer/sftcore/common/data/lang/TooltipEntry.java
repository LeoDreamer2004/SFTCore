package org.leodreamer.sftcore.common.data.lang;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.util.ReflectUtils;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.InsertingContents;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import javax.annotation.ParametersAreNonnullByDefault;

/** Parameter labels share a palette and use the same bullet as instructional lines. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public enum TooltipEntry {

    MINT(0x78E3A1),
    TEAL(0x72DFE2),
    SKY(0x81B6FA),
    LILAC(0xB69AFD),
    MAUVE(0xF393D7),
    ROSE(0xFA8799),
    CORAL(0xFD8E70),
    PEACH(0xFFB275),
    SAND(0xF8D477),
    NOTE(0xAAB6C3);

    @Target(ElementType.FIELD)
    @Retention(RetentionPolicy.RUNTIME)
    public @interface Accent {

        TooltipEntry value();
    }

    private static final Style VALUE = Style.EMPTY.withColor(0xDFE6ED);
    private static final Pattern LABEL = Pattern.compile("^[^%:：]*[:：]");
    private static final Pattern ARGUMENT = Pattern.compile("%(?:(\\d+)\\$)?s|%%");
    private final Style style;

    TooltipEntry(int rgb) {
        style = Style.EMPTY.withColor(rgb).withBold(false).withItalic(false);
    }

    /** Build NeoForge translation templates once per language reload, keeping the caller's arguments live. */
    public static Map<String, Component> translations(Map<String, String> language, Map<String, Component> components) {
        var result = new HashMap<>(components);
        Labels.BY_KEY.forEach((key, accent) -> {
            String text = language.get(key);
            if (text != null && !result.containsKey(key)) {
                result.put(key, accent.entry(text));
            }
        });
        return Map.copyOf(result);
    }

    /** The marker and label use the accent, while numbers and other values stay readable on dark tooltips. */
    public MutableComponent entry(String text) {
        if (this == NOTE) {
            return Component.literal(SFTTooltipsBuilder.INDENT).setStyle(style).append(arguments(text));
        }
        var line = Component.literal(SFTTooltipsBuilder.BULLET).setStyle(style);
        var label = LABEL.matcher(text);
        if (!label.find()) {
            return line.append(arguments(text));
        }
        String body = text.substring(label.end());
        var valueStyle = switch (body.strip()) {
            case "✔" -> MINT.style;
            case "✘" -> ROSE.style;
            default -> VALUE;
        };
        return line.append(label.group()).append(arguments(body).setStyle(valueStyle));
    }

    // This is the same argument node NeoForge uses for rich translations loaded from JSON arrays.
    @SuppressWarnings("UnstableApiUsage")
    private MutableComponent arguments(String text) {
        var result = Component.empty();
        var matcher = ARGUMENT.matcher(text);
        int start = 0;
        int next = 0;
        while (matcher.find()) {
            if (matcher.start() > start) {
                result.append(text.substring(start, matcher.start()));
            }
            if ("%%".equals(matcher.group())) {
                result.append("%");
            } else {
                int index = matcher.group(1) == null ? next++ : Integer.parseInt(matcher.group(1)) - 1;
                var value = MutableComponent.create(new InsertingContents(index));
                result.append(this == NOTE ? value.setStyle(VALUE) : value);
            }
            start = matcher.end();
        }
        if (start < text.length()) {
            result.append(text.substring(start));
        }
        return result;
    }

    private static final class Labels {

        private static final Map<String, TooltipEntry> BY_KEY = collect();

        private static Map<String, TooltipEntry> collect() {
            var labels = new HashMap<>(SFTTooltipsBuilder.ENTRIES);
            // Use the mod's existing scan data so item behaviors can declare their own labels.
            ModList.get().getModFileById(SFTCore.MOD_ID).getFile().getScanResult()
                .getAnnotatedBy(Accent.class, ElementType.FIELD)
                .map(field -> field.clazz().getClassName())
                .distinct()
                .forEach(name -> add(labels, name));
            return Map.copyOf(labels);
        }

        private static void add(Map<String, TooltipEntry> labels, String name) {
            try {
                var group = Class.forName(name);
                for (var field : ReflectUtils.getStaticFieldsWithAnnotation(group, Accent.class, String.class)) {
                    labels.put(field.getValue(), field.getKey().value());
                }
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException("Missing tooltip owner: " + name, e);
            }
        }
    }
}
