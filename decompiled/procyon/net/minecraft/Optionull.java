// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft;

import java.util.Iterator;
import java.util.Collection;
import java.util.function.Supplier;
import java.util.function.Function;
import java.util.Objects;

public class Optionull
{
    @Deprecated
    public static <T> T orElse(final T value, final T defaultValue) {
        return Objects.requireNonNullElse(value, defaultValue);
    }
    
    public static <T, R> R map(final T value, final Function<T, R> mapper) {
        return (value == null) ? null : mapper.apply(value);
    }
    
    public static <T, R> R mapOrDefault(final T value, final Function<T, R> mapper, final R defaultValue) {
        return (value == null) ? defaultValue : mapper.apply(value);
    }
    
    public static <T, R> R mapOrElse(final T value, final Function<T, R> mapper, final Supplier<R> supplier) {
        return (value == null) ? supplier.get() : mapper.apply(value);
    }
    
    public static <T> T first(final Collection<T> collection) {
        final Iterator<T> iterator = collection.iterator();
        return iterator.hasNext() ? iterator.next() : null;
    }
    
    public static <T> T firstOrDefault(final Collection<T> collection, final T defaultValue) {
        final Iterator<T> iterator = collection.iterator();
        return iterator.hasNext() ? iterator.next() : defaultValue;
    }
    
    public static <T> T firstOrElse(final Collection<T> collection, final Supplier<T> supplier) {
        final Iterator<T> iterator = collection.iterator();
        return iterator.hasNext() ? iterator.next() : supplier.get();
    }
    
    public static <T> boolean isNullOrEmpty(final T[] array) {
        return array == null || array.length == 0;
    }
    
    public static boolean isNullOrEmpty(final boolean[] array) {
        return array == null || array.length == 0;
    }
    
    public static boolean isNullOrEmpty(final byte[] array) {
        return array == null || array.length == 0;
    }
    
    public static boolean isNullOrEmpty(final char[] array) {
        return array == null || array.length == 0;
    }
    
    public static boolean isNullOrEmpty(final short[] array) {
        return array == null || array.length == 0;
    }
    
    public static boolean isNullOrEmpty(final int[] array) {
        return array == null || array.length == 0;
    }
    
    public static boolean isNullOrEmpty(final long[] array) {
        return array == null || array.length == 0;
    }
    
    public static boolean isNullOrEmpty(final float[] array) {
        return array == null || array.length == 0;
    }
    
    public static boolean isNullOrEmpty(final double[] array) {
        return array == null || array.length == 0;
    }
}
