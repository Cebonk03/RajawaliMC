// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization.codecs;

import com.mojang.serialization.MapLike;
import java.util.Optional;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.Lifecycle;
import com.mojang.datafixers.util.Unit;
import java.util.stream.Stream;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import com.mojang.datafixers.util.Pair;
import java.util.Iterator;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.function.Function;
import java.util.Map;
import com.mojang.serialization.Codec;

record DispatchedMapCodec<K, V>(Codec<K> keyCodec, Function<K, Codec<? extends V>> valueCodecFunction) implements Codec<Map<K, V>> {
    @Override
    public <T> DataResult<T> encode(final Map<K, V> input, final DynamicOps<T> ops, final T prefix) {
        final RecordBuilder<T> mapBuilder = ops.mapBuilder();
        for (final Map.Entry<K, V> entry : input.entrySet()) {
            mapBuilder.add(this.keyCodec.encodeStart(ops, entry.getKey()), this.encodeValue((Codec<Object>)this.valueCodecFunction.apply(entry.getKey()), entry.getValue(), ops));
        }
        return mapBuilder.build(prefix);
    }
    
    private <T, V2 extends V> DataResult<T> encodeValue(final Codec<V2> codec, final V input, final DynamicOps<T> ops) {
        return codec.encodeStart(ops, input);
    }
    
    @Override
    public <T> DataResult<Pair<Map<K, V>, T>> decode(final DynamicOps<T> ops, final T input) {
        return ops.getMap(input).flatMap(map -> {
            final Map<K, V> entries = new Object2ObjectArrayMap<K, V>();
            final Stream.Builder<Pair<Object, Object>> failed = Stream.builder();
            final DataResult<Unit> finalResult = (DataResult<Unit>)map.entries().reduce((Object)DataResult.success(Unit.INSTANCE, Lifecycle.stable()), (result, entry) -> this.parseEntry(result, ops, entry, entries, (Stream.Builder<Pair<Object, Object>>)failed), (r1, r2) -> r1.apply2stable((u1, u2) -> u1, r2));
            final Pair<Map<K, V>, Object> pair = Pair.of((Map<K, V>)ImmutableMap.copyOf((Map<?, ?>)entries), input);
            final Object errors = ops.createMap(failed.build());
            return finalResult.map(ignored -> pair).setPartial(pair).mapError(error -> error + " missed input: " + String.valueOf(errors));
        });
    }
    
    private <T> DataResult<Unit> parseEntry(final DataResult<Unit> result, final DynamicOps<T> ops, final Pair<T, T> input, final Map<K, V> entries, final Stream.Builder<Pair<T, T>> failed) {
        final DataResult<K> keyResult = this.keyCodec.parse(ops, input.getFirst());
        final DataResult<V> valueResult = keyResult.map((Function<? super K, ?>)this.valueCodecFunction).flatMap(valueCodec -> valueCodec.parse(ops, input.getSecond()).map(Function.identity()));
        final DataResult<Pair<K, V>> entryResult = (DataResult<Pair<K, V>>)keyResult.apply2stable(Pair::of, valueResult);
        final Optional<Pair<K, V>> entry = entryResult.resultOrPartial();
        if (entry.isPresent()) {
            final K key = (K)entry.get().getFirst();
            final V value = (V)entry.get().getSecond();
            if (entries.putIfAbsent(key, value) != null) {
                failed.add(input);
                return result.apply2stable((u, p) -> u, DataResult.error(() -> "Duplicate entry for key: '" + String.valueOf(key)));
            }
        }
        if (entryResult.isError()) {
            failed.add(input);
        }
        return result.apply2stable((u, p) -> u, (DataResult<Pair>)entryResult);
    }
}
