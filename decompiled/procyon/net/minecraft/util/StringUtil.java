// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.regex.Matcher;
import org.apache.commons.lang3.StringUtils;
import java.util.Locale;
import java.util.regex.Pattern;

public class StringUtil
{
    private static final Pattern STRIP_COLOR_PATTERN;
    private static final Pattern LINE_PATTERN;
    private static final Pattern LINE_END_PATTERN;
    
    public static String formatTickDuration(final int ticks, final float ticksPerSecond) {
        int floor = Mth.floor(ticks / ticksPerSecond);
        int i = floor / 60;
        floor %= 60;
        final int i2 = i / 60;
        i %= 60;
        return (i2 > 0) ? String.format(Locale.ROOT, "%02d:%02d:%02d", i2, i, floor) : String.format(Locale.ROOT, "%02d:%02d", i, floor);
    }
    
    public static String stripColor(final String text) {
        return StringUtil.STRIP_COLOR_PATTERN.matcher(text).replaceAll("");
    }
    
    public static boolean isNullOrEmpty(final String string) {
        return StringUtils.isEmpty(string);
    }
    
    public static String truncateStringIfNecessary(final String string, final int maxSize, final boolean addEllipsis) {
        if (string.length() <= maxSize) {
            return string;
        }
        return (addEllipsis && maxSize > 3) ? (string.substring(0, maxSize - 3) + "...") : string.substring(0, maxSize);
    }
    
    public static int lineCount(final String string) {
        if (string.isEmpty()) {
            return 0;
        }
        final Matcher matcher = StringUtil.LINE_PATTERN.matcher(string);
        int i = 1;
        while (matcher.find()) {
            ++i;
        }
        return i;
    }
    
    public static boolean endsWithNewLine(final String string) {
        return StringUtil.LINE_END_PATTERN.matcher(string).find();
    }
    
    public static String trimChatMessage(final String string) {
        return truncateStringIfNecessary(string, 256, false);
    }
    
    public static boolean isAllowedChatCharacter(final int codePoint) {
        return codePoint != 167 && codePoint >= 32 && codePoint != 127;
    }
    
    public static boolean isValidPlayerName(final String playerName) {
        return playerName.length() <= 16 && playerName.chars().filter(i -> i <= 32 || i >= 127).findAny().isEmpty();
    }
    
    public static String filterText(final String text) {
        return filterText(text, false);
    }
    
    public static String filterText(final String text, final boolean allowLineBreaks) {
        final StringBuilder stringBuilder = new StringBuilder();
        for (final char c : text.toCharArray()) {
            if (isAllowedChatCharacter(c)) {
                stringBuilder.append(c);
            }
            else if (allowLineBreaks && c == '\n') {
                stringBuilder.append(c);
            }
        }
        return stringBuilder.toString();
    }
    
    public static boolean isReasonablePlayerName(final String name) {
        if (name.isEmpty() || name.length() > 16) {
            return false;
        }
        for (int i = 0, len = name.length(); i < len; ++i) {
            final char c = name.charAt(i);
            if ((c < 'a' || c > 'z') && (c < 'A' || c > 'Z') && (c < '0' || c > '9') && c != '_' && c != '.') {
                return false;
            }
        }
        return true;
    }
    
    public static boolean isWhitespace(final int character) {
        return Character.isWhitespace(character) || Character.isSpaceChar(character);
    }
    
    public static boolean isBlank(final String string) {
        return string == null || string.isEmpty() || string.chars().allMatch(StringUtil::isWhitespace);
    }
    
    static {
        STRIP_COLOR_PATTERN = Pattern.compile("(?i)\\u00A7[0-9A-FK-OR]");
        LINE_PATTERN = Pattern.compile("\\r\\n|\\v");
        LINE_END_PATTERN = Pattern.compile("(?:\\r\\n|\\v)$");
    }
}
