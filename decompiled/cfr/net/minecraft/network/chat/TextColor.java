/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Lifecycle;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import org.jspecify.annotations.Nullable;

public final class TextColor {
    private static final String CUSTOM_COLOR_PREFIX = "#";
    public static final Codec<TextColor> CODEC = Codec.STRING.comapFlatMap(TextColor::parseColor, TextColor::serialize);
    private static final char[] HEX_DIGITS = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};
    private static final Map<ChatFormatting, TextColor> LEGACY_FORMAT_TO_COLOR = Stream.of(ChatFormatting.values()).filter(ChatFormatting::isColor).collect(Collectors.toMap(Function.identity(), formatting -> new TextColor(formatting.getColor(), formatting.getName(), (ChatFormatting)formatting), (a, b) -> a, () -> new EnumMap(ChatFormatting.class)));
    private static final Map<String, TextColor> NAMED_COLORS = LEGACY_FORMAT_TO_COLOR.values().stream().collect(ImmutableMap.toImmutableMap(textColor -> textColor.name, Function.identity()));
    private final int value;
    public final @Nullable String name;
    public final @Nullable ChatFormatting format;
    public @Nullable String formattedValue;
    private static transient /* synthetic */ String uyJLudXedr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TextColor(int value, String name, ChatFormatting format) {
        this.value = value & 0xFFFFFF;
        this.name = name;
        this.format = format;
    }

    private TextColor(int value) {
        this.value = value & 0xFFFFFF;
        this.name = null;
        this.format = null;
    }

    public int getValue() {
        return this.value;
    }

    public String serialize() {
        return this.name != null ? this.name : this.formatValue();
    }

    private String formatValue() {
        if (this.formattedValue == null) {
            this.formattedValue = new String(new char[]{'#', HEX_DIGITS[this.value >> 20 & 0xF], HEX_DIGITS[this.value >> 16 & 0xF], HEX_DIGITS[this.value >> 12 & 0xF], HEX_DIGITS[this.value >> 8 & 0xF], HEX_DIGITS[this.value >> 4 & 0xF], HEX_DIGITS[this.value & 0xF]});
        }
        return this.formattedValue;
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other != null && this.getClass() == other.getClass()) {
            TextColor textColor = (TextColor)other;
            return this.value == textColor.value;
        }
        return false;
    }

    public int hashCode() {
        return Objects.hash(this.value, this.name);
    }

    public String toString() {
        return this.serialize();
    }

    public static @Nullable TextColor fromLegacyFormat(ChatFormatting formatting) {
        return LEGACY_FORMAT_TO_COLOR.get(formatting);
    }

    public static TextColor fromRgb(int color) {
        return new TextColor(color);
    }

    public static DataResult<TextColor> parseColor(String color) {
        if (color.charAt(0) == '#') {
            try {
                int i = Integer.parseInt(color.substring(1), 16);
                return i >= 0 && i <= 0xFFFFFF ? DataResult.success(TextColor.fromRgb(i), Lifecycle.stable()) : DataResult.error(() -> "Color value out of range: " + color);
            }
            catch (NumberFormatException var2) {
                return DataResult.error(() -> "Invalid color value: " + color);
            }
        }
        TextColor textColor = NAMED_COLORS.get(color);
        return textColor == null ? DataResult.error(() -> "Invalid color name: " + color) : DataResult.success(textColor, Lifecycle.stable());
    }
}

