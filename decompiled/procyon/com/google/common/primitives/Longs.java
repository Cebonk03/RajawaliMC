// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.primitives;

import java.util.Collections;
import java.util.List;
import java.util.Collection;
import java.util.Comparator;
import java.util.Arrays;
import com.google.common.base.Converter;
import com.google.common.base.Preconditions;
import com.google.errorprone.annotations.InlineMe;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public final class Longs
{
    public static final int BYTES = 8;
    public static final long MAX_POWER_OF_TWO = 4611686018427387904L;
    
    private Longs() {
    }
    
    @InlineMe(replacement = "Long.hashCode(value)")
    public static int hashCode(final long value) {
        return Long.hashCode(value);
    }
    
    @InlineMe(replacement = "Long.compare(a, b)")
    public static int compare(final long a, final long b) {
        return Long.compare(a, b);
    }
    
    public static boolean contains(final long[] array, final long target) {
        for (final long value : array) {
            if (value == target) {
                return true;
            }
        }
        return false;
    }
    
    public static int indexOf(final long[] array, final long target) {
        return indexOf(array, target, 0, array.length);
    }
    
    private static int indexOf(final long[] array, final long target, final int start, final int end) {
        for (int i = start; i < end; ++i) {
            if (array[i] == target) {
                return i;
            }
        }
        return -1;
    }
    
    public static int indexOf(final long[] array, final long[] target) {
        Preconditions.checkNotNull(array, (Object)"array");
        Preconditions.checkNotNull(target, (Object)"target");
        if (target.length == 0) {
            return 0;
        }
        int i = 0;
    Label_0023:
        while (i < array.length - target.length + 1) {
            for (int j = 0; j < target.length; ++j) {
                if (array[i + j] != target[j]) {
                    ++i;
                    continue Label_0023;
                }
            }
            return i;
        }
        return -1;
    }
    
    public static int lastIndexOf(final long[] array, final long target) {
        return lastIndexOf(array, target, 0, array.length);
    }
    
    private static int lastIndexOf(final long[] array, final long target, final int start, final int end) {
        for (int i = end - 1; i >= start; --i) {
            if (array[i] == target) {
                return i;
            }
        }
        return -1;
    }
    
    public static long min(final long... array) {
        Preconditions.checkArgument(array.length > 0);
        long min = array[0];
        for (int i = 1; i < array.length; ++i) {
            if (array[i] < min) {
                min = array[i];
            }
        }
        return min;
    }
    
    public static long max(final long... array) {
        Preconditions.checkArgument(array.length > 0);
        long max = array[0];
        for (int i = 1; i < array.length; ++i) {
            if (array[i] > max) {
                max = array[i];
            }
        }
        return max;
    }
    
    public static long constrainToRange(final long value, final long min, final long max) {
        Preconditions.checkArgument(min <= max, "min (%s) must be less than or equal to max (%s)", min, max);
        return Math.min(Math.max(value, min), max);
    }
    
    public static long[] concat(final long[]... arrays) {
        long length = 0L;
        for (final long[] array : arrays) {
            length += array.length;
        }
        final long[] result = new long[checkNoOverflow(length)];
        int pos = 0;
        for (final long[] array2 : arrays) {
            System.arraycopy(array2, 0, result, pos, array2.length);
            pos += array2.length;
        }
        return result;
    }
    
    private static int checkNoOverflow(final long result) {
        Preconditions.checkArgument(result == (int)result, "the total number of elements (%s) in the arrays must fit in an int", result);
        return (int)result;
    }
    
    public static byte[] toByteArray(long value) {
        final byte[] result = new byte[8];
        for (int i = 7; i >= 0; --i) {
            result[i] = (byte)(value & 0xFFL);
            value >>= 8;
        }
        return result;
    }
    
    public static long fromByteArray(final byte[] bytes) {
        Preconditions.checkArgument(bytes.length >= 8, "array too small: %s < %s", bytes.length, 8);
        return fromBytes(bytes[0], bytes[1], bytes[2], bytes[3], bytes[4], bytes[5], bytes[6], bytes[7]);
    }
    
    public static long fromBytes(final byte b1, final byte b2, final byte b3, final byte b4, final byte b5, final byte b6, final byte b7, final byte b8) {
        return ((long)b1 & 0xFFL) << 56 | ((long)b2 & 0xFFL) << 48 | ((long)b3 & 0xFFL) << 40 | ((long)b4 & 0xFFL) << 32 | ((long)b5 & 0xFFL) << 24 | ((long)b6 & 0xFFL) << 16 | ((long)b7 & 0xFFL) << 8 | ((long)b8 & 0xFFL);
    }
    
    public static Long tryParse(final String string) {
        return tryParse(string, 10);
    }
    
    public static Long tryParse(final String string, final int radix) {
        if (Preconditions.checkNotNull(string).isEmpty()) {
            return null;
        }
        if (radix < 2 || radix > 36) {
            throw new IllegalArgumentException("radix must be between MIN_RADIX and MAX_RADIX but was " + radix);
        }
        int index;
        final boolean negative = (index = ((string.charAt(0) == '-') ? 1 : 0)) != 0;
        if (index == string.length()) {
            return null;
        }
        int digit = Longs.AsciiDigits.digit(string.charAt(index++));
        if (digit < 0 || digit >= radix) {
            return null;
        }
        long accum = -digit;
        final long cap = Long.MIN_VALUE / radix;
        while (index < string.length()) {
            digit = Longs.AsciiDigits.digit(string.charAt(index++));
            if (digit < 0 || digit >= radix || accum < cap) {
                return null;
            }
            accum *= radix;
            if (accum < Long.MIN_VALUE + digit) {
                return null;
            }
            accum -= digit;
        }
        if (negative) {
            return accum;
        }
        if (accum == Long.MIN_VALUE) {
            return null;
        }
        return -accum;
    }
    
    public static Converter<String, Long> stringConverter() {
        return Longs.LongConverter.INSTANCE;
    }
    
    public static long[] ensureCapacity(final long[] array, final int minLength, final int padding) {
        Preconditions.checkArgument(minLength >= 0, "Invalid minLength: %s", minLength);
        Preconditions.checkArgument(padding >= 0, "Invalid padding: %s", padding);
        return (array.length < minLength) ? Arrays.copyOf(array, minLength + padding) : array;
    }
    
    public static String join(final String separator, final long... array) {
        Preconditions.checkNotNull(separator);
        if (array.length == 0) {
            return "";
        }
        final StringBuilder builder = new StringBuilder(array.length * 10);
        builder.append(array[0]);
        for (int i = 1; i < array.length; ++i) {
            builder.append(separator).append(array[i]);
        }
        return builder.toString();
    }
    
    public static Comparator<long[]> lexicographicalComparator() {
        return (Comparator<long[]>)Longs.LexicographicalComparator.INSTANCE;
    }
    
    public static void sortDescending(final long[] array) {
        Preconditions.checkNotNull(array);
        sortDescending(array, 0, array.length);
    }
    
    public static void sortDescending(final long[] array, final int fromIndex, final int toIndex) {
        Preconditions.checkNotNull(array);
        Preconditions.checkPositionIndexes(fromIndex, toIndex, array.length);
        Arrays.sort(array, fromIndex, toIndex);
        reverse(array, fromIndex, toIndex);
    }
    
    public static void reverse(final long[] array) {
        Preconditions.checkNotNull(array);
        reverse(array, 0, array.length);
    }
    
    public static void reverse(final long[] array, final int fromIndex, final int toIndex) {
        Preconditions.checkNotNull(array);
        Preconditions.checkPositionIndexes(fromIndex, toIndex, array.length);
        for (int i = fromIndex, j = toIndex - 1; i < j; ++i, --j) {
            final long tmp = array[i];
            array[i] = array[j];
            array[j] = tmp;
        }
    }
    
    public static void rotate(final long[] array, final int distance) {
        rotate(array, distance, 0, array.length);
    }
    
    public static void rotate(final long[] array, final int distance, final int fromIndex, final int toIndex) {
        Preconditions.checkNotNull(array);
        Preconditions.checkPositionIndexes(fromIndex, toIndex, array.length);
        if (array.length <= 1) {
            return;
        }
        final int length = toIndex - fromIndex;
        int m = -distance % length;
        m = ((m < 0) ? (m + length) : m);
        final int newFirstIndex = m + fromIndex;
        if (newFirstIndex == fromIndex) {
            return;
        }
        reverse(array, fromIndex, newFirstIndex);
        reverse(array, newFirstIndex, toIndex);
        reverse(array, fromIndex, toIndex);
    }
    
    public static long[] toArray(final Collection<? extends Number> collection) {
        if (collection instanceof Longs.LongArrayAsList) {
            return ((Longs.LongArrayAsList)collection).toLongArray();
        }
        final Object[] boxedArray = collection.toArray();
        final int len = boxedArray.length;
        final long[] array = new long[len];
        for (int i = 0; i < len; ++i) {
            array[i] = Preconditions.checkNotNull(boxedArray[i]).longValue();
        }
        return array;
    }
    
    public static List<Long> asList(final long... backingArray) {
        if (backingArray.length == 0) {
            return Collections.emptyList();
        }
        return (List<Long>)new Longs.LongArrayAsList(backingArray);
    }
}
