// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.primitives;

import java.util.Arrays;
import com.google.common.annotations.VisibleForTesting;
import java.util.Comparator;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.common.base.Preconditions;
import com.google.errorprone.annotations.InlineMe;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.J2ktIncompatible;

@J2ktIncompatible
@GwtIncompatible
public final class UnsignedBytes
{
    public static final byte MAX_POWER_OF_TWO = Byte.MIN_VALUE;
    public static final byte MAX_VALUE = -1;
    private static final int UNSIGNED_MASK = 255;
    
    private UnsignedBytes() {
    }
    
    @InlineMe(replacement = "Byte.toUnsignedInt(value)")
    public static int toInt(final byte value) {
        return Byte.toUnsignedInt(value);
    }
    
    @CanIgnoreReturnValue
    public static byte checkedCast(final long value) {
        Preconditions.checkArgument(value >> 8 == 0L, "out of range: %s", value);
        return (byte)value;
    }
    
    public static byte saturatedCast(final long value) {
        if (value > Byte.toUnsignedInt((byte)(-1))) {
            return -1;
        }
        if (value < 0L) {
            return 0;
        }
        return (byte)value;
    }
    
    public static int compare(final byte a, final byte b) {
        return Byte.toUnsignedInt(a) - Byte.toUnsignedInt(b);
    }
    
    public static byte min(final byte... array) {
        Preconditions.checkArgument(array.length > 0);
        int min = Byte.toUnsignedInt(array[0]);
        for (int i = 1; i < array.length; ++i) {
            final int next = Byte.toUnsignedInt(array[i]);
            if (next < min) {
                min = next;
            }
        }
        return (byte)min;
    }
    
    public static byte max(final byte... array) {
        Preconditions.checkArgument(array.length > 0);
        int max = Byte.toUnsignedInt(array[0]);
        for (int i = 1; i < array.length; ++i) {
            final int next = Byte.toUnsignedInt(array[i]);
            if (next > max) {
                max = next;
            }
        }
        return (byte)max;
    }
    
    public static String toString(final byte x) {
        return toString(x, 10);
    }
    
    public static String toString(final byte x, final int radix) {
        Preconditions.checkArgument(radix >= 2 && radix <= 36, "radix (%s) must be between Character.MIN_RADIX and Character.MAX_RADIX", radix);
        return Integer.toString(Byte.toUnsignedInt(x), radix);
    }
    
    @CanIgnoreReturnValue
    public static byte parseUnsignedByte(final String string) {
        return parseUnsignedByte(string, 10);
    }
    
    @CanIgnoreReturnValue
    public static byte parseUnsignedByte(final String string, final int radix) {
        final int parse = Integer.parseInt(Preconditions.checkNotNull(string), radix);
        if (parse >> 8 == 0) {
            return (byte)parse;
        }
        throw new NumberFormatException("out of range: " + parse);
    }
    
    public static String join(final String separator, final byte... array) {
        Preconditions.checkNotNull(separator);
        if (array.length == 0) {
            return "";
        }
        final StringBuilder builder = new StringBuilder(array.length * (3 + separator.length()));
        builder.append(Byte.toUnsignedInt(array[0]));
        for (int i = 1; i < array.length; ++i) {
            builder.append(separator).append(toString(array[i]));
        }
        return builder.toString();
    }
    
    public static Comparator<byte[]> lexicographicalComparator() {
        return UnsignedBytes.LexicographicalComparatorHolder.BEST_COMPARATOR;
    }
    
    @VisibleForTesting
    static Comparator<byte[]> lexicographicalComparatorJavaImpl() {
        return (Comparator<byte[]>)UnsignedBytes.LexicographicalComparatorHolder.PureJavaComparator.INSTANCE;
    }
    
    private static byte flip(final byte b) {
        return (byte)(b ^ 0x80);
    }
    
    public static void sort(final byte[] array) {
        Preconditions.checkNotNull(array);
        sort(array, 0, array.length);
    }
    
    public static void sort(final byte[] array, final int fromIndex, final int toIndex) {
        Preconditions.checkNotNull(array);
        Preconditions.checkPositionIndexes(fromIndex, toIndex, array.length);
        for (int i = fromIndex; i < toIndex; ++i) {
            array[i] = flip(array[i]);
        }
        Arrays.sort(array, fromIndex, toIndex);
        for (int i = fromIndex; i < toIndex; ++i) {
            array[i] = flip(array[i]);
        }
    }
    
    public static void sortDescending(final byte[] array) {
        Preconditions.checkNotNull(array);
        sortDescending(array, 0, array.length);
    }
    
    public static void sortDescending(final byte[] array, final int fromIndex, final int toIndex) {
        Preconditions.checkNotNull(array);
        Preconditions.checkPositionIndexes(fromIndex, toIndex, array.length);
        for (int i = fromIndex; i < toIndex; ++i) {
            final int n = i;
            array[n] ^= 0x7F;
        }
        Arrays.sort(array, fromIndex, toIndex);
        for (int i = fromIndex; i < toIndex; ++i) {
            final int n2 = i;
            array[n2] ^= 0x7F;
        }
    }
}
