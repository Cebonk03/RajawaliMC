// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.util;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.Nullable;
import java.util.Map;
import java.util.Iterator;
import java.util.Collection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class CollectionUtils
{
    private CollectionUtils() {
    }
    
    public static int size(@NotNull final Iterable<?> data) {
        if (data instanceof Collection) {
            return ((Collection)data).size();
        }
        int counter = 0;
        for (final Object ignored : data) {
            ++counter;
        }
        return counter;
    }
    
    @Nullable
    public static <K, V> Map<K, V> newConcurrentHashMap(@Nullable final Map<K, V> map) {
        if (map != null) {
            return new ConcurrentHashMap<K, V>((Map<? extends K, ? extends V>)map);
        }
        return null;
    }
    
    @Nullable
    public static <K, V> Map<K, V> newHashMap(@Nullable final Map<K, V> map) {
        if (map != null) {
            return new HashMap<K, V>((Map<? extends K, ? extends V>)map);
        }
        return null;
    }
    
    @Nullable
    public static <T> List<T> newArrayList(@Nullable final List<T> list) {
        if (list != null) {
            return new ArrayList<T>((Collection<? extends T>)list);
        }
        return null;
    }
    
    @NotNull
    public static <K, V> Map<K, V> filterMapEntries(@NotNull final Map<K, V> map, @NotNull final Predicate<Map.Entry<K, V>> predicate) {
        final Map<K, V> filteredMap = new HashMap<K, V>();
        for (final Map.Entry<K, V> entry : map.entrySet()) {
            if (predicate.test(entry)) {
                filteredMap.put(entry.getKey(), entry.getValue());
            }
        }
        return filteredMap;
    }
    
    public interface Predicate<T>
    {
        boolean test(final T p0);
    }
}
