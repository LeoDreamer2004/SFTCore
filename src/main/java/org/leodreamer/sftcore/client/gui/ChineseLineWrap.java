package org.leodreamer.sftcore.client.gui;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.ComponentCollector;
import net.minecraft.client.StringSplitter;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.StringDecomposer;

import com.ibm.icu.text.BreakIterator;
import it.unimi.dsi.fastutil.floats.FloatArrayList;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import javax.annotation.ParametersAreNonnullByDefault;

/** Choose breaks on visible text without losing styles across translation arguments or legacy formatting. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class ChineseLineWrap {

    private static final Pattern UNIT_SEPARATOR = Pattern.compile("/|(?<=\\d) (?=[\\p{IsLatin}\\p{IsGreek}°℃%])");

    private final String text;
    private final List<Style> styles = new ArrayList<>();
    private final FloatArrayList advances = new FloatArrayList();
    private final BreakIterator breaks = BreakIterator.getLineInstance(Locale.SIMPLIFIED_CHINESE);

    private ChineseLineWrap(StringSplitter splitter, FormattedText source) {
        var plain = new StringBuilder();
        advances.add(0);
        StringDecomposer.iterateFormatted(source, Style.EMPTY, (index, style, codePoint) -> {
            float end = advances.getFloat(plain.length()) +
                splitter.stringWidth(FormattedCharSequence.codepoint(codePoint, style));
            plain.appendCodePoint(codePoint);
            // ICU offsets count UTF-16 code units, including both halves of a supplementary character.
            while (styles.size() < plain.length()) {
                styles.add(style);
                advances.add(end);
            }
            return true;
        });
        text = plain.toString();
        // Protect quantities like "16 mB/t" only in the break iterator, keeping the original glyphs and widths.
        breaks.setText(UNIT_SEPARATOR.matcher(text).replaceAll("\u2060"));
    }

    public static List<FormattedText> split(StringSplitter splitter, FormattedText source, int width) {
        return new ChineseLineWrap(splitter, source).lines(width);
    }

    private List<FormattedText> lines(int limit) {
        var lines = new ArrayList<FormattedText>();
        int start = 0;
        while (start <= text.length()) {
            int end = text.indexOf('\n', start);
            if (end < 0) {
                end = text.length();
            }
            do {
                int next = width(start, end) <= limit ? end : lineBreak(start, end, limit);
                int visible = next;
                while (next < end && visible > start && text.charAt(visible - 1) == ' ') {
                    visible--;
                }
                lines.add(slice(start, visible));
                start = next;
                while (start < end && text.charAt(start) == ' ') {
                    start++;
                }
            } while (start < end);
            start = end + 1;
        }
        return lines;
    }

    private float width(int start, int end) {
        return advances.getFloat(end) - advances.getFloat(start);
    }

    private int lineBreak(int start, int end, int limit) {
        int fit = start;
        while (fit < end && width(start, fit + 1) <= limit) {
            fit++;
        }
        if (fit == start) {
            return text.offsetByCodePoints(start, 1);
        }
        int last = breaks.preceding(fit + 1);
        if (last <= start) {
            return fit;
        }
        // Prefer a clause boundary if it still fits in two lines and avoids a tiny first line.
        float minimum = width(start, end) / 3;
        for (int i = last; i > start && width(i, end) <= limit && width(start, i) >= minimum; i = breaks.previous()) {
            if ("。；，！？".indexOf(text.charAt(i - 1)) >= 0) {
                return i;
            }
        }
        return last;
    }

    private FormattedText slice(int start, int end) {
        var line = new ComponentCollector();
        while (start < end) {
            var style = styles.get(start);
            int next = start + 1;
            while (next < end && style.equals(styles.get(next))) {
                next++;
            }
            line.append(FormattedText.of(text.substring(start, next), style));
            start = next;
        }
        return line.getResultOrEmpty();
    }
}
