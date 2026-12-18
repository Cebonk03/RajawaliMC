/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import net.minecraft.util.Mth;

public class ByIdMap {
    private static transient /* synthetic */ String HPVUlwvDsc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private static <T> IntFunction<T> createMap(ToIntFunction<T> keyExtractor, T[] values) {
        if (values.length == 0) {
            throw new IllegalArgumentException("Empty value list");
        }
        Int2ObjectOpenHashMap<T> map = new Int2ObjectOpenHashMap<T>();
        for (T object : values) {
            int i = keyExtractor.applyAsInt(object);
            T object1 = map.put(i, object);
            if (object1 == null) continue;
            throw new IllegalArgumentException("Duplicate entry on id " + i + ": current=" + String.valueOf(object) + ", previous=" + String.valueOf(object1));
        }
        return map;
    }

    public static <T> IntFunction<T> sparse(ToIntFunction<T> keyExtractor, T[] values, T fallback) {
        IntFunction intFunction = ByIdMap.createMap(keyExtractor, values);
        return key -> Objects.requireNonNullElse(intFunction.apply(key), fallback);
    }

    private static <T> T[] createSortedArray(ToIntFunction<T> keyExtractor, T[] values) {
        int i = values.length;
        if (i == 0) {
            throw new IllegalArgumentException("Empty value list");
        }
        Object[] objects = (Object[])values.clone();
        Arrays.fill(objects, null);
        for (T object : values) {
            int i1 = keyExtractor.applyAsInt(object);
            if (i1 < 0 || i1 >= i) {
                throw new IllegalArgumentException("Values are not continous, found index " + i1 + " for value " + String.valueOf(object));
            }
            Object object1 = objects[i1];
            if (object1 != null) {
                throw new IllegalArgumentException("Duplicate entry on id " + i1 + ": current=" + String.valueOf(object) + ", previous=" + String.valueOf(object1));
            }
            objects[i1] = object;
        }
        for (int i2 = 0; i2 < i; ++i2) {
            if (objects[i2] != null) continue;
            throw new IllegalArgumentException("Missing value at index: " + i2);
        }
        return objects;
    }

    public static <T> IntFunction<T> continuous(ToIntFunction<T> keyExtractor, T[] values, OutOfBoundsStrategy outOfBoundsStrategy) {
        Object[] objects = ByIdMap.createSortedArray(keyExtractor, values);
        int i = objects.length;
        return switch (outOfBoundsStrategy.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                Object object = objects[0];
                yield key -> key >= 0 && key < i ? objects[key] : object;
            }
            case 1 -> key -> objects[Mth.positiveModulo(key, i)];
            case 2 -> key -> objects[Mth.clamp(key, 0, i - 1)];
        };
    }

    public static enum OutOfBoundsStrategy {
        ZERO,
        WRAP,
        CLAMP;

    }
}

