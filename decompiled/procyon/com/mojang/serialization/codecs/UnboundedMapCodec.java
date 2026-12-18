// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization.codecs;

import com.mojang.serialization.MapLike;
import com.mojang.serialization.Lifecycle;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.Map;
import com.mojang.serialization.Codec;

record UnboundedMapCodec<K, V>(Codec<K> keyCodec, Codec<V> elementCodec) implements BaseMapCodec<K, V>, Codec<Map<K, V>> {
    @Override
    public <T> DataResult<Pair<Map<K, V>, T>> decode(final DynamicOps<T> ops, final T input) {
        return ops.getMap(input).setLifecycle(Lifecycle.stable()).flatMap(map -> this.decode((DynamicOps<Object>)ops, map)).map(r -> Pair.of(r, input));
    }
    
    @Override
    public <T> DataResult<T> encode(final Map<K, V> input, final DynamicOps<T> ops, final T prefix) {
        return this.encode(input, ops, ops.mapBuilder()).build(prefix);
    }
    
    @Override
    public String toString() {
        return "UnboundedMapCodec[" + String.valueOf(this.keyCodec) + " -> " + String.valueOf(this.elementCodec);
    }
}
