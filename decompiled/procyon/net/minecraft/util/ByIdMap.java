// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.Arrays;
import java.util.Objects;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

public class ByIdMap
{
    private static <T> IntFunction<T> createMap(final ToIntFunction<T> keyExtractor, final T[] values) {
        if (values.length == 0) {
            throw new IllegalArgumentException("Empty value list");
        }
        final Int2ObjectMap<T> map = new Int2ObjectOpenHashMap<T>();
        for (final T object : values) {
            final int i = keyExtractor.applyAsInt(object);
            final T object2 = map.put(i, object);
            if (object2 != null) {
                throw new IllegalArgumentException("Duplicate entry on id " + i + ": current=" + String.valueOf(object) + ", previous=" + String.valueOf(object2));
            }
        }
        return map;
    }
    
    public static <T> IntFunction<T> sparse(final ToIntFunction<T> keyExtractor, final T[] values, final T fallback) {
        final IntFunction<T> intFunction = createMap(keyExtractor, values);
        return (IntFunction<T>)(key -> Objects.requireNonNullElse(intFunction.apply(key), fallback));
    }
    
    private static <T> T[] createSortedArray(final ToIntFunction<T> keyExtractor, final T[] values) {
        final int i = values.length;
        if (i == 0) {
            throw new IllegalArgumentException("Empty value list");
        }
        final T[] objects = values.clone();
        Arrays.fill(objects, null);
        for (final T object : values) {
            final int i2 = keyExtractor.applyAsInt(object);
            if (i2 < 0 || i2 >= i) {
                throw new IllegalArgumentException("Values are not continous, found index " + i2 + " for value " + String.valueOf(object));
            }
            final T object2 = objects[i2];
            if (object2 != null) {
                throw new IllegalArgumentException("Duplicate entry on id " + i2 + ": current=" + String.valueOf(object) + ", previous=" + String.valueOf(object2));
            }
            objects[i2] = object;
        }
        for (int i3 = 0; i3 < i; ++i3) {
            if (objects[i3] == null) {
                throw new IllegalArgumentException("Missing value at index: " + i3);
            }
        }
        return objects;
    }
    
    public static <T> IntFunction<T> continuous(final ToIntFunction<T> keyExtractor, final T[] values, final OutOfBoundsStrategy outOfBoundsStrategy) {
        final T[] objects = createSortedArray(keyExtractor, values);
        final int i = objects.length;
        return switch (outOfBoundsStrategy.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                final T object = objects[0];
                yield key -> (key >= 0 && key < i) ? objects[key] : object;
            }
            case 1 -> key -> objects[Mth.positiveModulo(key, i)];
            case 2 -> key -> objects[Mth.clamp(key, 0, i - 1)];
        };
    }
    
    public enum OutOfBoundsStrategy
    {
        ZERO, 
        WRAP, 
        CLAMP;
    }
}
