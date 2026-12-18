// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import net.minecraft.network.chat.FormattedText;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;
import java.util.Optional;

public class StringDecomposer
{
    private static final char REPLACEMENT_CHAR = '\ufffd';
    private static final Optional<Object> STOP_ITERATION;
    
    private static boolean feedChar(final Style style, final FormattedCharSink sink, final int position, final char character) {
        return Character.isSurrogate(character) ? sink.accept(position, style, 65533) : sink.accept(position, style, character);
    }
    
    public static boolean iterate(final String text, final Style style, final FormattedCharSink sink) {
        for (int len = text.length(), i = 0; i < len; ++i) {
            final char c = text.charAt(i);
            if (Character.isHighSurrogate(c)) {
                if (i + 1 >= len) {
                    if (!sink.accept(i, style, 65533)) {
                        return false;
                    }
                    break;
                }
                else {
                    final char c2 = text.charAt(i + 1);
                    if (Character.isLowSurrogate(c2)) {
                        if (!sink.accept(i, style, Character.toCodePoint(c, c2))) {
                            return false;
                        }
                        ++i;
                    }
                    else if (!sink.accept(i, style, 65533)) {
                        return false;
                    }
                }
            }
            else if (!feedChar(style, sink, i, c)) {
                return false;
            }
        }
        return true;
    }
    
    public static boolean iterateBackwards(final String text, final Style style, final FormattedCharSink sink) {
        final int len = text.length();
        for (int i = len - 1; i >= 0; --i) {
            final char c = text.charAt(i);
            if (Character.isLowSurrogate(c)) {
                if (i - 1 < 0) {
                    if (!sink.accept(0, style, 65533)) {
                        return false;
                    }
                    break;
                }
                else {
                    final char c2 = text.charAt(i - 1);
                    if (Character.isHighSurrogate(c2)) {
                        if (!sink.accept(--i, style, Character.toCodePoint(c2, c))) {
                            return false;
                        }
                    }
                    else if (!sink.accept(i, style, 65533)) {
                        return false;
                    }
                }
            }
            else if (!feedChar(style, sink, i, c)) {
                return false;
            }
        }
        return true;
    }
    
    public static boolean iterateFormatted(final String text, final Style style, final FormattedCharSink sink) {
        return iterateFormatted(text, 0, style, sink);
    }
    
    public static boolean iterateFormatted(final String text, final int skip, final Style style, final FormattedCharSink sink) {
        return iterateFormatted(text, skip, style, style, sink);
    }
    
    public static boolean iterateFormatted(final String text, final int skip, final Style currentStyle, final Style defaultStyle, final FormattedCharSink sink) {
        final int len = text.length();
        Style style = currentStyle;
        for (int i = skip; i < len; ++i) {
            final char c = text.charAt(i);
            if (c == '§') {
                if (i + 1 >= len) {
                    break;
                }
                final char c2 = text.charAt(i + 1);
                final ChatFormatting byCode = ChatFormatting.getByCode(c2);
                if (byCode != null) {
                    style = ((byCode == ChatFormatting.RESET) ? defaultStyle : style.applyLegacyFormat(byCode));
                }
                ++i;
            }
            else if (Character.isHighSurrogate(c)) {
                if (i + 1 >= len) {
                    if (!sink.accept(i, style, 65533)) {
                        return false;
                    }
                    break;
                }
                else {
                    final char c2 = text.charAt(i + 1);
                    if (Character.isLowSurrogate(c2)) {
                        if (!sink.accept(i, style, Character.toCodePoint(c, c2))) {
                            return false;
                        }
                        ++i;
                    }
                    else if (!sink.accept(i, style, 65533)) {
                        return false;
                    }
                }
            }
            else if (!feedChar(style, sink, i, c)) {
                return false;
            }
        }
        return true;
    }
    
    public static boolean iterateFormatted(final FormattedText text, final Style style, final FormattedCharSink sink) {
        return text.visit((style1, content) -> iterateFormatted(content, 0, style1, sink) ? Optional.empty() : StringDecomposer.STOP_ITERATION, style).isEmpty();
    }
    
    public static String filterBrokenSurrogates(final String text) {
        final StringBuilder stringBuilder = new StringBuilder();
        iterate(text, Style.EMPTY, (position, style, codePoint) -> {
            stringBuilder.appendCodePoint(codePoint);
            return true;
        });
        return stringBuilder.toString();
    }
    
    public static String getPlainText(final FormattedText text) {
        final StringBuilder stringBuilder = new StringBuilder();
        iterateFormatted(text, Style.EMPTY, (position, style, codePoint) -> {
            stringBuilder.appendCodePoint(codePoint);
            return true;
        });
        return stringBuilder.toString();
    }
    
    static {
        STOP_ITERATION = Optional.of(Unit.INSTANCE);
    }
}
