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
   private static final Map<ChatFormatting, TextColor> LEGACY_FORMAT_TO_COLOR = Stream.of(ChatFormatting.values())
      .filter(ChatFormatting::isColor)
      .collect(
         Collectors.toMap(
            Function.identity(),
            formatting -> new TextColor(formatting.getColor(), formatting.getName(), formatting),
            (a, b) -> a,
            () -> new EnumMap<>(ChatFormatting.class)
         )
      );
   private static final Map<String, TextColor> NAMED_COLORS = LEGACY_FORMAT_TO_COLOR.values()
      .stream()
      .collect(ImmutableMap.toImmutableMap(textColor -> textColor.name, Function.identity()));
   private final int value;
   public final @Nullable String name;
   public final @Nullable ChatFormatting format;
   public @Nullable String formattedValue;

   private TextColor(int value, String name, ChatFormatting format) {
      this.value = value & 16777215;
      this.name = name;
      this.format = format;
   }

   private TextColor(int value) {
      this.value = value & 16777215;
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
         this.formattedValue = new String(
            new char[]{
               '#',
               HEX_DIGITS[this.value >> 20 & 15],
               HEX_DIGITS[this.value >> 16 & 15],
               HEX_DIGITS[this.value >> 12 & 15],
               HEX_DIGITS[this.value >> 8 & 15],
               HEX_DIGITS[this.value >> 4 & 15],
               HEX_DIGITS[this.value & 15]
            }
         );
      }

      return this.formattedValue;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (other != null && this.getClass() == other.getClass()) {
         TextColor textColor = (TextColor)other;
         return this.value == textColor.value;
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.value, this.name);
   }

   @Override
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
      if (color.charAt(0) != '#') {
         TextColor textColor = NAMED_COLORS.get(color);
         return textColor == null ? DataResult.error(() -> "Invalid color name: " + color) : DataResult.success(textColor, Lifecycle.stable());
      }

      try {
         int i = Integer.parseInt(color.substring(1), 16);
         return i >= 0 && i <= 16777215 ? DataResult.success(fromRgb(i), Lifecycle.stable()) : DataResult.error(() -> "Color value out of range: " + color);
      } catch (NumberFormatException var2) {
         return DataResult.error(() -> "Invalid color value: " + color);
      }
   }
}
