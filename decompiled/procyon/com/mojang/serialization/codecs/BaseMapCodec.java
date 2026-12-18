// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization.codecs;

import java.util.Iterator;
import com.mojang.serialization.RecordBuilder;
import java.util.Optional;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Lifecycle;
import com.mojang.datafixers.util.Unit;
import java.util.stream.Stream;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.Map;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Codec;

public interface BaseMapCodec<K, V>
{
    Codec<K> keyCodec();
    
    Codec<V> elementCodec();
    
    default <T> DataResult<Map<K, V>> decode(final DynamicOps<T> ops, final MapLike<T> input) {
        final Object2ObjectMap<K, V> read = new Object2ObjectArrayMap<K, V>();
        final Stream.Builder<Pair<T, T>> failed = Stream.builder();
        final DataResult<Unit> result = input.entries().reduce(DataResult.success(Unit.INSTANCE, Lifecycle.stable()), (r, pair) -> {
            final DataResult<K> key = this.keyCodec().parse(ops, pair.getFirst());
            final DataResult<V> value = this.elementCodec().parse(ops, pair.getSecond());
            final DataResult<Pair<K, V>> entryResult = (DataResult<Pair<K, V>>)key.apply2stable(Pair::of, value);
            final Optional<Pair<K, V>> entry = entryResult.resultOrPartial();
            if (entry.isPresent()) {
                final V existingValue = read.putIfAbsent(entry.get().getFirst(), entry.get().getSecond());
                if (existingValue != null) {
                    failed.add(pair);
                    return r.apply2stable((u, p) -> u, DataResult.error(() -> "Duplicate entry for key: '" + String.valueOf(entry.get().getFirst())));
                }
            }
            if (entryResult.isError()) {
                failed.add(pair);
            }
            return r.apply2stable((u, p) -> u, entryResult);
        }, (r1, r2) -> r1.apply2stable((u1, u2) -> u1, r2));
        final Map<K, V> elements = (Map<K, V>)ImmutableMap.copyOf((Map<?, ?>)read);
        final T errors = ops.createMap(failed.build());
        return result.map(unit -> elements).setPartial(elements).mapError(e -> e + " missed input: " + String.valueOf(errors));
    }
    
    default <T> RecordBuilder<T> encode(final Map<K, V> input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
        for (final Map.Entry<K, V> entry : input.entrySet()) {
            prefix.add(this.keyCodec().encodeStart(ops, entry.getKey()), this.elementCodec().encodeStart(ops, entry.getValue()));
        }
        return prefix;
    }
}
