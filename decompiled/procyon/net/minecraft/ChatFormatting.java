// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft;

import java.util.stream.Collectors;
import java.util.Arrays;
import com.mojang.serialization.DataResult;
import java.util.List;
import com.google.common.collect.Lists;
import java.util.Collection;
import org.jetbrains.annotations.Contract;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.Map;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum ChatFormatting implements StringRepresentable
{
    BLACK("BLACK", '0', 0, Integer.valueOf(0)), 
    DARK_BLUE("DARK_BLUE", '1', 1, Integer.valueOf(170)), 
    DARK_GREEN("DARK_GREEN", '2', 2, Integer.valueOf(43520)), 
    DARK_AQUA("DARK_AQUA", '3', 3, Integer.valueOf(43690)), 
    DARK_RED("DARK_RED", '4', 4, Integer.valueOf(11141120)), 
    DARK_PURPLE("DARK_PURPLE", '5', 5, Integer.valueOf(11141290)), 
    GOLD("GOLD", '6', 6, Integer.valueOf(16755200)), 
    GRAY("GRAY", '7', 7, Integer.valueOf(11184810)), 
    DARK_GRAY("DARK_GRAY", '8', 8, Integer.valueOf(5592405)), 
    BLUE("BLUE", '9', 9, Integer.valueOf(5592575)), 
    GREEN("GREEN", 'a', 10, Integer.valueOf(5635925)), 
    AQUA("AQUA", 'b', 11, Integer.valueOf(5636095)), 
    RED("RED", 'c', 12, Integer.valueOf(16733525)), 
    LIGHT_PURPLE("LIGHT_PURPLE", 'd', 13, Integer.valueOf(16733695)), 
    YELLOW("YELLOW", 'e', 14, Integer.valueOf(16777045)), 
    WHITE("WHITE", 'f', 15, Integer.valueOf(16777215)), 
    OBFUSCATED("OBFUSCATED", 'k', true), 
    BOLD("BOLD", 'l', true), 
    STRIKETHROUGH("STRIKETHROUGH", 'm', true), 
    UNDERLINE("UNDERLINE", 'n', true), 
    ITALIC("ITALIC", 'o', true), 
    RESET("RESET", 'r', -1, (Integer)null);
    
    public static final Codec<ChatFormatting> CODEC;
    public static final Codec<ChatFormatting> COLOR_CODEC;
    public static final char PREFIX_CODE = '§';
    private static final Map<String, ChatFormatting> FORMATTING_BY_NAME;
    private static final Pattern STRIP_FORMATTING_PATTERN;
    private final String name;
    public final char code;
    private final boolean isFormat;
    private final String toString;
    private final int id;
    private final Integer color;
    
    private static String cleanName(final String string) {
        return string.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
    }
    
    private ChatFormatting(final String name, final char code, final int id, final Integer color) {
        this(name, code, false, id, color);
    }
    
    private ChatFormatting(final String name, final char code, final boolean isFormat) {
        this(name, code, isFormat, -1, null);
    }
    
    private ChatFormatting(final String name, final char code, final boolean isFormat, final int id, final Integer color) {
        this.name = name;
        this.code = code;
        this.isFormat = isFormat;
        this.id = id;
        this.color = color;
        this.toString = "§" + code;
    }
    
    public char getChar() {
        return this.code;
    }
    
    public int getId() {
        return this.id;
    }
    
    public boolean isFormat() {
        return this.isFormat;
    }
    
    public boolean isColor() {
        return !this.isFormat && this != ChatFormatting.RESET;
    }
    
    public Integer getColor() {
        return this.color;
    }
    
    public String getName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
    
    @Override
    public String toString() {
        return this.toString;
    }
    
    @Contract("!null->!null;_->_")
    public static String stripFormatting(final String text) {
        return (text == null) ? null : ChatFormatting.STRIP_FORMATTING_PATTERN.matcher(text).replaceAll("");
    }
    
    public static ChatFormatting getByName(final String friendlyName) {
        return (friendlyName == null) ? null : ChatFormatting.FORMATTING_BY_NAME.get(cleanName(friendlyName));
    }
    
    public static ChatFormatting getByHexValue(final int color) {
        for (final ChatFormatting value : values()) {
            if (value.getColor() != null && value.getColor() == color) {
                return value;
            }
        }
        return null;
    }
    
    public static ChatFormatting getById(final int index) {
        if (index < 0) {
            return ChatFormatting.RESET;
        }
        for (final ChatFormatting chatFormatting : values()) {
            if (chatFormatting.getId() == index) {
                return chatFormatting;
            }
        }
        return null;
    }
    
    public static ChatFormatting getByCode(final char formattingCode) {
        final char c = Character.toLowerCase(formattingCode);
        for (final ChatFormatting chatFormatting : values()) {
            if (chatFormatting.code == c) {
                return chatFormatting;
            }
        }
        return null;
    }
    
    public static Collection<String> getNames(final boolean getColor, final boolean getFancyStyling) {
        final List<String> list = (List<String>)Lists.newArrayList();
        for (final ChatFormatting chatFormatting : values()) {
            if ((!chatFormatting.isColor() || getColor) && (!chatFormatting.isFormat() || getFancyStyling)) {
                list.add(chatFormatting.getName());
            }
        }
        return list;
    }
    
    @Override
    public String getSerializedName() {
        return this.getName();
    }
    
    static {
        CODEC = StringRepresentable.fromEnum(ChatFormatting::values);
        COLOR_CODEC = ChatFormatting.CODEC.validate(chatFormatting -> chatFormatting.isFormat() ? DataResult.error(() -> "Formatting was not a valid color: " + String.valueOf(chatFormatting)) : DataResult.success(chatFormatting));
        FORMATTING_BY_NAME = Arrays.stream(values()).collect(Collectors.toMap(chatFormatting -> cleanName(chatFormatting.name), chatFormatting -> chatFormatting));
        STRIP_FORMATTING_PATTERN = Pattern.compile("(?i)§[0-9A-FK-OR]");
    }
}
