// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.util;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class NumberConversions
{
    private NumberConversions() {
    }
    
    public static int floor(final double num) {
        final int floor = (int)num;
        return (floor == num) ? floor : (floor - (int)(Double.doubleToRawLongBits(num) >>> 63));
    }
    
    public static int ceil(final double num) {
        final int floor = (int)num;
        return (floor == num) ? floor : (floor + (int)(~Double.doubleToRawLongBits(num) >>> 63));
    }
    
    public static int round(final double num) {
        return floor(num + 0.5);
    }
    
    public static double square(final double num) {
        return num * num;
    }
    
    public static int toInt(@Nullable final Object object) {
        if (object instanceof final Number n) {
            return n.intValue();
        }
        try {
            return Integer.parseInt(object.toString());
        }
        catch (final NumberFormatException ex) {}
        catch (final NullPointerException ex2) {}
        return 0;
    }
    
    public static float toFloat(@Nullable final Object object) {
        if (object instanceof final Number n) {
            return n.floatValue();
        }
        try {
            return Float.parseFloat(object.toString());
        }
        catch (final NumberFormatException ex) {}
        catch (final NullPointerException ex2) {}
        return 0.0f;
    }
    
    public static double toDouble(@Nullable final Object object) {
        if (object instanceof final Number n) {
            return n.doubleValue();
        }
        try {
            return Double.parseDouble(object.toString());
        }
        catch (final NumberFormatException ex) {}
        catch (final NullPointerException ex2) {}
        return 0.0;
    }
    
    public static long toLong(@Nullable final Object object) {
        if (object instanceof final Number n) {
            return n.longValue();
        }
        try {
            return Long.parseLong(object.toString());
        }
        catch (final NumberFormatException ex) {}
        catch (final NullPointerException ex2) {}
        return 0L;
    }
    
    public static short toShort(@Nullable final Object object) {
        if (object instanceof final Number n) {
            return n.shortValue();
        }
        try {
            return Short.parseShort(object.toString());
        }
        catch (final NumberFormatException ex) {}
        catch (final NullPointerException ex2) {}
        return 0;
    }
    
    public static byte toByte(@Nullable final Object object) {
        if (object instanceof final Number n) {
            return n.byteValue();
        }
        try {
            return Byte.parseByte(object.toString());
        }
        catch (final NumberFormatException ex) {}
        catch (final NullPointerException ex2) {}
        return 0;
    }
    
    public static boolean isFinite(final double d) {
        return Math.abs(d) <= Double.MAX_VALUE;
    }
    
    public static boolean isFinite(final float f) {
        return Math.abs(f) <= Float.MAX_VALUE;
    }
    
    public static void checkFinite(final double d, @NotNull final String message) {
        if (!isFinite(d)) {
            throw new IllegalArgumentException(message);
        }
    }
    
    public static void checkFinite(final float d, @NotNull final String message) {
        if (!isFinite(d)) {
            throw new IllegalArgumentException(message);
        }
    }
}
