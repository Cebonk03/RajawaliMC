// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import com.google.common.collect.ImmutableMap;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.function.Function;
import java.util.EnumMap;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.DataResult;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import java.util.Map;
import com.mojang.serialization.Codec;

public final class TextColor
{
    private static final String CUSTOM_COLOR_PREFIX = "#";
    public static final Codec<TextColor> CODEC;
    private static final char[] HEX_DIGITS;
    private static final Map<ChatFormatting, TextColor> LEGACY_FORMAT_TO_COLOR;
    private static final Map<String, TextColor> NAMED_COLORS;
    private final int value;
    public final String name;
    public final ChatFormatting format;
    public String formattedValue;
    
    private TextColor(final int value, final String name, final ChatFormatting format) {
        this.value = (value & 0xFFFFFF);
        this.name = name;
        this.format = format;
    }
    
    private TextColor(final int value) {
        this.value = (value & 0xFFFFFF);
        this.name = null;
        this.format = null;
    }
    
    public int getValue() {
        return this.value;
    }
    
    public String serialize() {
        return (this.name != null) ? this.name : this.formatValue();
    }
    
    private String formatValue() {
        if (this.formattedValue == null) {
            this.formattedValue = new String(new char[] { '#', TextColor.HEX_DIGITS[this.value >> 20 & 0xF], TextColor.HEX_DIGITS[this.value >> 16 & 0xF], TextColor.HEX_DIGITS[this.value >> 12 & 0xF], TextColor.HEX_DIGITS[this.value >> 8 & 0xF], TextColor.HEX_DIGITS[this.value >> 4 & 0xF], TextColor.HEX_DIGITS[this.value & 0xF] });
        }
        return this.formattedValue;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (other != null && this.getClass() == other.getClass()) {
            final TextColor textColor = (TextColor)other;
            return this.value == textColor.value;
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.value, this.name);
    }
    
    @Override
    public String toString() {
        return this.serialize();
    }
    
    public static TextColor fromLegacyFormat(final ChatFormatting formatting) {
        return TextColor.LEGACY_FORMAT_TO_COLOR.get(formatting);
    }
    
    public static TextColor fromRgb(final int color) {
        return new TextColor(color);
    }
    
    public static DataResult<TextColor> parseColor(final String color) {
        if (color.charAt(0) == '#') {
            try {
                final int i = Integer.parseInt(color.substring(1), 16);
                return (i >= 0 && i <= 16777215) ? DataResult.success(fromRgb(i), Lifecycle.stable()) : DataResult.error(() -> "Color value out of range: " + color);
            }
            catch (final NumberFormatException var2) {
                return DataResult.error(() -> "Invalid color value: " + color);
            }
        }
        final TextColor textColor = TextColor.NAMED_COLORS.get(color);
        return (textColor == null) ? DataResult.error(() -> "Invalid color name: " + color) : DataResult.success(textColor, Lifecycle.stable());
    }
    
    static {
        CODEC = Codec.STRING.comapFlatMap((Function<? super Object, ? extends DataResult<? extends TextColor>>)TextColor::parseColor, (Function<? super TextColor, ?>)TextColor::serialize);
        HEX_DIGITS = new char[] { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F' };
        LEGACY_FORMAT_TO_COLOR = Stream.of(ChatFormatting.values()).filter(ChatFormatting::isColor).collect((Collector<? super ChatFormatting, ?, Map<ChatFormatting, TextColor>>)Collectors.toMap((Function<? super ChatFormatting, ?>)Function.identity(), formatting -> new TextColor(formatting.getColor(), formatting.getName(), formatting), (a, b) -> a, () -> new EnumMap((Class<Enum>)ChatFormatting.class)));
        NAMED_COLORS = TextColor.LEGACY_FORMAT_TO_COLOR.values().stream().collect((Collector<? super TextColor, ?, Map<String, TextColor>>)ImmutableMap.toImmutableMap(textColor -> textColor.name, (Function<? super TextColor, ?>)Function.identity()));
    }
}
