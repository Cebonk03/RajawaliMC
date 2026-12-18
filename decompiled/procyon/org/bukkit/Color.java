// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import java.util.Locale;
import org.jetbrains.annotations.Nullable;
import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.Arrays;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

@SerializableAs("Color")
public final class Color implements ConfigurationSerializable
{
    private static final int BIT_MASK = 255;
    private static final int DEFAULT_ALPHA = 255;
    public static final Color WHITE;
    public static final Color SILVER;
    public static final Color GRAY;
    public static final Color BLACK;
    public static final Color RED;
    public static final Color MAROON;
    public static final Color YELLOW;
    public static final Color OLIVE;
    public static final Color LIME;
    public static final Color GREEN;
    public static final Color AQUA;
    public static final Color TEAL;
    public static final Color BLUE;
    public static final Color NAVY;
    public static final Color FUCHSIA;
    public static final Color PURPLE;
    public static final Color ORANGE;
    private final byte alpha;
    private final byte red;
    private final byte green;
    private final byte blue;
    
    @NotNull
    public static Color fromARGB(final int alpha, final int red, final int green, final int blue) throws IllegalArgumentException {
        return new Color(alpha, red, green, blue);
    }
    
    @NotNull
    public static Color fromRGB(final int red, final int green, final int blue) throws IllegalArgumentException {
        return new Color(255, red, green, blue);
    }
    
    @NotNull
    public static Color fromBGR(final int blue, final int green, final int red) throws IllegalArgumentException {
        return new Color(255, red, green, blue);
    }
    
    @NotNull
    public static Color fromRGB(final int rgb) throws IllegalArgumentException {
        Preconditions.checkArgument(rgb >> 24 == 0, "Extraneous data in: %s", rgb);
        return fromRGB(rgb >> 16 & 0xFF, rgb >> 8 & 0xFF, rgb & 0xFF);
    }
    
    @NotNull
    public static Color fromARGB(final int argb) {
        return fromARGB(argb >> 24 & 0xFF, argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF);
    }
    
    @NotNull
    public static Color fromBGR(final int bgr) throws IllegalArgumentException {
        Preconditions.checkArgument(bgr >> 24 == 0, "Extrenuous data in: %s", bgr);
        return fromBGR(bgr >> 16 & 0xFF, bgr >> 8 & 0xFF, bgr & 0xFF);
    }
    
    private Color(final int red, final int green, final int blue) {
        this(255, red, green, blue);
    }
    
    private Color(final int alpha, final int red, final int green, final int blue) {
        Preconditions.checkArgument(alpha >= 0 && alpha <= 255, "Alpha[%s] is not between 0-255", alpha);
        Preconditions.checkArgument(red >= 0 && red <= 255, "Red[%s] is not between 0-255", red);
        Preconditions.checkArgument(green >= 0 && green <= 255, "Green[%s] is not between 0-255", green);
        Preconditions.checkArgument(blue >= 0 && blue <= 255, "Blue[%s] is not between 0-255", blue);
        this.alpha = (byte)alpha;
        this.red = (byte)red;
        this.green = (byte)green;
        this.blue = (byte)blue;
    }
    
    public int getAlpha() {
        return 0xFF & this.alpha;
    }
    
    @NotNull
    public Color setAlpha(final int alpha) {
        return fromARGB(alpha, this.getRed(), this.getGreen(), this.getBlue());
    }
    
    public int getRed() {
        return 0xFF & this.red;
    }
    
    @NotNull
    public Color setRed(final int red) {
        return fromARGB(this.getAlpha(), red, this.getGreen(), this.getBlue());
    }
    
    public int getGreen() {
        return 0xFF & this.green;
    }
    
    @NotNull
    public Color setGreen(final int green) {
        return fromARGB(this.getAlpha(), this.getRed(), green, this.getBlue());
    }
    
    public int getBlue() {
        return 0xFF & this.blue;
    }
    
    @NotNull
    public Color setBlue(final int blue) {
        return fromARGB(this.getAlpha(), this.getRed(), this.getGreen(), blue);
    }
    
    public int asRGB() {
        return this.getRed() << 16 | this.getGreen() << 8 | this.getBlue();
    }
    
    public int asARGB() {
        return this.getAlpha() << 24 | this.getRed() << 16 | this.getGreen() << 8 | this.getBlue();
    }
    
    public int asBGR() {
        return this.getBlue() << 16 | this.getGreen() << 8 | this.getRed();
    }
    
    @NotNull
    public Color mixDyes(@NotNull final DyeColor... colors) {
        Preconditions.checkArgument(colors != null && Arrays.stream(colors).allMatch(Objects::nonNull), (Object)"DyeColor cannot be null or contain null values");
        final Color[] toPass = new Color[colors.length];
        for (int i = 0; i < colors.length; ++i) {
            toPass[i] = colors[i].getColor();
        }
        return this.mixColors(toPass);
    }
    
    @NotNull
    public Color mixColors(@NotNull final Color... colors) {
        Preconditions.checkArgument(colors != null && Arrays.stream(colors).allMatch(Objects::nonNull), (Object)"Colors cannot be null");
        int totalRed = this.getRed();
        int totalGreen = this.getGreen();
        int totalBlue = this.getBlue();
        int totalMax = Math.max(Math.max(totalRed, totalGreen), totalBlue);
        for (final Color color : colors) {
            totalRed += color.getRed();
            totalGreen += color.getGreen();
            totalBlue += color.getBlue();
            totalMax += Math.max(Math.max(color.getRed(), color.getGreen()), color.getBlue());
        }
        final float averageRed = (float)(totalRed / (colors.length + 1));
        final float averageGreen = (float)(totalGreen / (colors.length + 1));
        final float averageBlue = (float)(totalBlue / (colors.length + 1));
        final float averageMax = (float)(totalMax / (colors.length + 1));
        final float maximumOfAverages = Math.max(Math.max(averageRed, averageGreen), averageBlue);
        final float gainFactor = averageMax / maximumOfAverages;
        return fromRGB((int)(averageRed * gainFactor), (int)(averageGreen * gainFactor), (int)(averageBlue * gainFactor));
    }
    
    @Override
    public boolean equals(final Object o) {
        if (!(o instanceof Color)) {
            return false;
        }
        final Color that = (Color)o;
        return this.alpha == that.alpha && this.blue == that.blue && this.green == that.green && this.red == that.red;
    }
    
    @Override
    public int hashCode() {
        return this.asARGB() ^ Color.class.hashCode();
    }
    
    @NotNull
    @Override
    public Map<String, Object> serialize() {
        return (Map<String, Object>)ImmutableMap.of("ALPHA", Integer.valueOf(this.getAlpha()), "RED", Integer.valueOf(this.getRed()), "BLUE", Integer.valueOf(this.getBlue()), "GREEN", Integer.valueOf(this.getGreen()));
    }
    
    @NotNull
    public static Color deserialize(@NotNull final Map<String, Object> map) {
        return fromARGB(asInt("ALPHA", map, 255), asInt("RED", map), asInt("GREEN", map), asInt("BLUE", map));
    }
    
    private static int asInt(@NotNull final String string, @NotNull final Map<String, Object> map) {
        return asInt(string, map, null);
    }
    
    private static int asInt(@NotNull final String string, @NotNull final Map<String, Object> map, @Nullable final Object defaultValue) {
        final Object value = map.getOrDefault(string, defaultValue);
        if (value == null) {
            throw new IllegalArgumentException(string + " not in map " + String.valueOf(map));
        }
        if (!(value instanceof Number)) {
            throw new IllegalArgumentException(string + "(" + String.valueOf(value) + ") is not a number");
        }
        return ((Number)value).intValue();
    }
    
    @Override
    public String toString() {
        return "Color:[argb0x" + Integer.toHexString(this.asARGB()).toUpperCase(Locale.ROOT);
    }
    
    static {
        WHITE = fromRGB(16777215);
        SILVER = fromRGB(12632256);
        GRAY = fromRGB(8421504);
        BLACK = fromRGB(0);
        RED = fromRGB(16711680);
        MAROON = fromRGB(8388608);
        YELLOW = fromRGB(16776960);
        OLIVE = fromRGB(8421376);
        LIME = fromRGB(65280);
        GREEN = fromRGB(32768);
        AQUA = fromRGB(65535);
        TEAL = fromRGB(32896);
        BLUE = fromRGB(255);
        NAVY = fromRGB(128);
        FUCHSIA = fromRGB(16711935);
        PURPLE = fromRGB(8388736);
        ORANGE = fromRGB(16753920);
    }
}
