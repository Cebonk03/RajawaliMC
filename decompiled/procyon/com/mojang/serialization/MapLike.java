// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization;

import java.util.Map;
import com.mojang.datafixers.util.Pair;
import java.util.stream.Stream;
import javax.annotation.Nullable;

public interface MapLike<T>
{
    public static final MapLike<Object> EMPTY = new MapLike.MapLike$1();
    
    default <T> MapLike<T> empty() {
        return (MapLike<T>)MapLike.EMPTY;
    }
    
    @Nullable
    T get(final T p0);
    
    @Nullable
    T get(final String p0);
    
    Stream<Pair<T, T>> entries();
    
    default <T> MapLike<T> forMap(final Map<T, T> map, final DynamicOps<T> ops) {
        if (map.isEmpty()) {
            return empty();
        }
        return (MapLike<T>)new MapLike.MapLike$2((Map)map, (DynamicOps)ops);
    }
}
