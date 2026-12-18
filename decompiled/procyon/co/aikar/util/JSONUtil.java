// 
// Decompiled by Procyon v0.6.0
// 

package co.aikar.util;

import com.google.common.collect.Maps;
import java.util.Iterator;
import com.google.common.base.Function;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval = true)
public final class JSONUtil
{
    private JSONUtil() {
    }
    
    @NotNull
    public static JSONPair pair(@NotNull final String key, @Nullable final Object obj) {
        return new JSONPair(key, obj);
    }
    
    @NotNull
    public static JSONPair pair(final long key, @Nullable final Object obj) {
        return new JSONPair(String.valueOf(key), obj);
    }
    
    @NotNull
    public static Map<String, Object> createObject(@NotNull final JSONPair... data) {
        return appendObjectData(new LinkedHashMap(), data);
    }
    
    @NotNull
    public static Map<String, Object> appendObjectData(@NotNull final Map parent, @NotNull final JSONPair... data) {
        for (final JSONPair JSONPair : data) {
            parent.put(JSONPair.key, JSONPair.val);
        }
        return parent;
    }
    
    @NotNull
    public static List toArray(@NotNull final Object... data) {
        return Lists.newArrayList(data);
    }
    
    @NotNull
    public static <E> List toArrayMapper(@NotNull final E[] collection, @NotNull final Function<E, Object> mapper) {
        return toArrayMapper(Lists.newArrayList(collection), mapper);
    }
    
    @NotNull
    public static <E> List toArrayMapper(@NotNull final Iterable<E> collection, @NotNull final Function<E, Object> mapper) {
        final List array = Lists.newArrayList();
        for (final E e : collection) {
            final Object object = mapper.apply(e);
            if (object != null) {
                array.add(object);
            }
        }
        return array;
    }
    
    @NotNull
    public static <E> Map toObjectMapper(@NotNull final E[] collection, @NotNull final Function<E, JSONPair> mapper) {
        return toObjectMapper(Lists.newArrayList(collection), mapper);
    }
    
    @NotNull
    public static <E> Map toObjectMapper(@NotNull final Iterable<E> collection, @NotNull final Function<E, JSONPair> mapper) {
        final Map object = Maps.newLinkedHashMap();
        for (final E e : collection) {
            final JSONPair JSONPair = mapper.apply(e);
            if (JSONPair != null) {
                object.put(JSONPair.key, JSONPair.val);
            }
        }
        return object;
    }
    
    public static class JSONPair
    {
        final String key;
        final Object val;
        
        JSONPair(@NotNull final String key, @NotNull final Object val) {
            this.key = key;
            this.val = val;
        }
    }
}
