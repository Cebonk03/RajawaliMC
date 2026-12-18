// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization;

import java.util.function.Function;
import java.util.Optional;
import java.util.function.LongFunction;
import java.util.stream.LongStream;
import java.util.function.IntFunction;
import java.util.stream.IntStream;
import java.util.stream.Collectors;
import java.nio.ByteBuffer;
import java.util.stream.Collector;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import java.util.Map;
import com.google.common.collect.ImmutableMap;

public interface DynamicOps<T>
{
    T empty();
    
    default T emptyMap() {
        return (T)this.createMap(ImmutableMap.of());
    }
    
    default T emptyList() {
        return this.createList(Stream.empty());
    }
    
     <U> U convertTo(final DynamicOps<U> p0, final T p1);
    
    DataResult<Number> getNumberValue(final T p0);
    
    default Number getNumberValue(final T input, final Number defaultValue) {
        return this.getNumberValue(input).result().orElse(defaultValue);
    }
    
    T createNumeric(final Number p0);
    
    default T createByte(final byte value) {
        return this.createNumeric(value);
    }
    
    default T createShort(final short value) {
        return this.createNumeric(value);
    }
    
    default T createInt(final int value) {
        return this.createNumeric(value);
    }
    
    default T createLong(final long value) {
        return this.createNumeric(value);
    }
    
    default T createFloat(final float value) {
        return this.createNumeric(value);
    }
    
    default T createDouble(final double value) {
        return this.createNumeric(value);
    }
    
    default DataResult<Boolean> getBooleanValue(final T input) {
        return this.getNumberValue(input).map(number -> number.byteValue() != 0);
    }
    
    default T createBoolean(final boolean value) {
        return this.createByte((byte)(value ? 1 : 0));
    }
    
    DataResult<String> getStringValue(final T p0);
    
    T createString(final String p0);
    
    DataResult<T> mergeToList(final T p0, final T p1);
    
    default DataResult<T> mergeToList(final T list, final List<T> values) {
        DataResult<T> result = DataResult.success(list);
        for (final T value : values) {
            result = result.flatMap(r -> this.mergeToList(r, value));
        }
        return result;
    }
    
    DataResult<T> mergeToMap(final T p0, final T p1, final T p2);
    
    default DataResult<T> mergeToMap(final T map, final Map<T, T> values) {
        return this.mergeToMap(map, MapLike.forMap(values, this));
    }
    
    default DataResult<T> mergeToMap(final T map, final MapLike<T> values) {
        final AtomicReference<DataResult<T>> result = new AtomicReference<DataResult<T>>(DataResult.success(map));
        values.entries().forEach(entry -> result.setPlain(result.getPlain().flatMap(r -> this.mergeToMap(r, entry.getFirst(), entry.getSecond()))));
        return result.getPlain();
    }
    
    default DataResult<T> mergeToPrimitive(final T prefix, final T value) {
        if (!Objects.equals(prefix, this.empty())) {
            return DataResult.error(() -> "Do not know how to append a primitive value " + String.valueOf(value) + " to " + String.valueOf(prefix), value);
        }
        return DataResult.success(value);
    }
    
    DataResult<Stream<Pair<T, T>>> getMapValues(final T p0);
    
    default DataResult<Consumer<BiConsumer<T, T>>> getMapEntries(final T input) {
        return this.getMapValues(input).map(s -> c -> s.forEach(p -> c.accept(p.getFirst(), p.getSecond())));
    }
    
    T createMap(final Stream<Pair<T, T>> p0);
    
    default DataResult<MapLike<T>> getMap(final T input) {
        return this.getMapValues(input).flatMap(s -> {
            try {
                return DataResult.success(MapLike.forMap((Map<Object, Object>)s.collect(Pair.toMap()), (DynamicOps<Object>)this));
            }
            catch (final IllegalStateException e) {
                return DataResult.error(() -> "Error while building map: " + e.getMessage());
            }
        });
    }
    
    default T createMap(final Map<T, T> map) {
        return this.createMap(map.entrySet().stream().map(e -> Pair.of(e.getKey(), e.getValue())));
    }
    
    DataResult<Stream<T>> getStream(final T p0);
    
    default DataResult<Consumer<Consumer<T>>> getList(final T input) {
        return this.getStream(input).map(s -> {
            Objects.requireNonNull(s);
            return s::forEach;
        });
    }
    
    T createList(final Stream<T> p0);
    
    default DataResult<ByteBuffer> getByteBuffer(final T input) {
        return this.getStream(input).flatMap(stream -> {
            final List<T> list = stream.collect(Collectors.toList());
            if (list.stream().allMatch(element -> this.getNumberValue(element).isSuccess())) {
                final ByteBuffer buffer = ByteBuffer.wrap(new byte[list.size()]);
                for (int i = 0; i < list.size(); ++i) {
                    buffer.put(i, this.getNumberValue(list.get(i)).result().get().byteValue());
                }
                return DataResult.success(buffer);
            }
            else {
                return DataResult.error(() -> "Some elements are not bytes: " + String.valueOf(input));
            }
        });
    }
    
    default T createByteList(final ByteBuffer input) {
        return this.createList(IntStream.range(0, input.capacity()).mapToObj(i -> this.createByte(input.get(i))));
    }
    
    default DataResult<IntStream> getIntStream(final T input) {
        return this.getStream(input).flatMap(stream -> {
            final List<T> list = stream.toList();
            if (list.stream().allMatch(element -> this.getNumberValue(element).isSuccess())) {
                return DataResult.success(list.stream().mapToInt(element -> this.getNumberValue(element).getOrThrow().intValue()));
            }
            else {
                return DataResult.error(() -> "Some elements are not ints: " + String.valueOf(input));
            }
        });
    }
    
    default T createIntList(final IntStream input) {
        return this.createList(input.mapToObj((IntFunction<? extends T>)this::createInt));
    }
    
    default DataResult<LongStream> getLongStream(final T input) {
        return this.getStream(input).flatMap(stream -> {
            final List<T> list = stream.toList();
            if (list.stream().allMatch(element -> this.getNumberValue(element).isSuccess())) {
                return DataResult.success(list.stream().mapToLong(element -> this.getNumberValue(element).getOrThrow().longValue()));
            }
            else {
                return DataResult.error(() -> "Some elements are not longs: " + String.valueOf(input));
            }
        });
    }
    
    default T createLongList(final LongStream input) {
        return this.createList(input.mapToObj((LongFunction<? extends T>)this::createLong));
    }
    
    T remove(final T p0, final String p1);
    
    default boolean compressMaps() {
        return false;
    }
    
    default DataResult<T> get(final T input, final String key) {
        return this.getGeneric(input, this.createString(key));
    }
    
    default DataResult<T> getGeneric(final T input, final T key) {
        return this.getMap(input).flatMap(map -> Optional.ofNullable((Object)map.get(key)).map((Function<? super Object, ? extends DataResult<?>>)DataResult::success).orElseGet(() -> DataResult.error(() -> "No element " + String.valueOf(key) + " in the map " + String.valueOf(input))));
    }
    
    default T set(final T input, final String key, final T value) {
        return this.mergeToMap(input, this.createString(key), value).result().orElse(input);
    }
    
    default T update(final T input, final String key, final Function<T, T> function) {
        return this.get(input, key).map(value -> this.set(input, key, function.apply(value))).result().orElse(input);
    }
    
    default T updateGeneric(final T input, final T key, final Function<T, T> function) {
        return this.getGeneric(input, key).flatMap(value -> this.mergeToMap(input, key, function.apply(value))).result().orElse(input);
    }
    
    default ListBuilder<T> listBuilder() {
        return new ListBuilder.Builder<T>(this);
    }
    
    default RecordBuilder<T> mapBuilder() {
        return (RecordBuilder<T>)new RecordBuilder.MapBuilder(this);
    }
    
    default <E> Function<E, DataResult<T>> withEncoder(final Encoder<E> encoder) {
        return (Function<E, DataResult<T>>)(e -> encoder.encodeStart(this, e));
    }
    
    default <E> Function<T, DataResult<Pair<E, T>>> withDecoder(final Decoder<E> decoder) {
        return (Function<T, DataResult<Pair<E, T>>>)(t -> decoder.decode(this, t));
    }
    
    default <E> Function<T, DataResult<E>> withParser(final Decoder<E> decoder) {
        return (Function<T, DataResult<E>>)(t -> decoder.parse(this, t));
    }
    
    default <U> U convertList(final DynamicOps<U> outOps, final T input) {
        return outOps.createList(this.getStream(input).result().orElse(Stream.empty()).map(e -> this.convertTo((DynamicOps<Object>)outOps, e)));
    }
    
    default <U> U convertMap(final DynamicOps<U> outOps, final T input) {
        return outOps.createMap(this.getMapValues(input).result().orElse(Stream.empty()).map(e -> Pair.of((Object)this.convertTo((DynamicOps<F>)outOps, e.getFirst()), (Object)this.convertTo((DynamicOps<S>)outOps, e.getSecond()))));
    }
}
