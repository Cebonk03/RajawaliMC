// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization;

import java.util.LinkedHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.stream.LongStream;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.stream.IntStream;
import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import javax.annotation.Nullable;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.Iterator;
import java.util.function.Function;
import com.mojang.datafixers.util.Pair;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableList;
import it.unimi.dsi.fastutil.longs.LongList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.nio.ByteBuffer;
import it.unimi.dsi.fastutil.bytes.ByteList;
import java.util.List;
import java.util.Map;

public class JavaOps implements DynamicOps<Object>
{
    public static final JavaOps INSTANCE;
    
    private JavaOps() {
    }
    
    @Override
    public Object empty() {
        return null;
    }
    
    @Override
    public Object emptyMap() {
        return Map.of();
    }
    
    @Override
    public Object emptyList() {
        return List.of();
    }
    
    @Override
    public <U> U convertTo(final DynamicOps<U> outOps, final Object input) {
        if (input == null) {
            return outOps.empty();
        }
        if (input instanceof Map) {
            return this.convertMap(outOps, input);
        }
        if (input instanceof final ByteList value) {
            return outOps.createByteList(ByteBuffer.wrap(value.toByteArray()));
        }
        if (input instanceof final IntList value2) {
            return outOps.createIntList(value2.intStream());
        }
        if (input instanceof final LongList value3) {
            return outOps.createLongList(value3.longStream());
        }
        if (input instanceof List) {
            return this.convertList(outOps, input);
        }
        if (input instanceof final String value4) {
            return outOps.createString(value4);
        }
        if (input instanceof final Boolean value5) {
            return outOps.createBoolean(value5);
        }
        if (input instanceof final Byte value6) {
            return outOps.createByte(value6);
        }
        if (input instanceof final Short value7) {
            return outOps.createShort(value7);
        }
        if (input instanceof final Integer value8) {
            return outOps.createInt(value8);
        }
        if (input instanceof final Long value9) {
            return outOps.createLong(value9);
        }
        if (input instanceof final Float value10) {
            return outOps.createFloat(value10);
        }
        if (input instanceof final Double value11) {
            return outOps.createDouble(value11);
        }
        if (input instanceof final Number value12) {
            return outOps.createNumeric(value12);
        }
        throw new IllegalStateException("Don't know how to convert " + String.valueOf(input));
    }
    
    @Override
    public DataResult<Number> getNumberValue(final Object input) {
        if (input instanceof final Number value) {
            return DataResult.success(value);
        }
        return DataResult.error(() -> "Not a number: " + String.valueOf(input));
    }
    
    @Override
    public Object createNumeric(final Number value) {
        return value;
    }
    
    @Override
    public Object createByte(final byte value) {
        return value;
    }
    
    @Override
    public Object createShort(final short value) {
        return value;
    }
    
    @Override
    public Object createInt(final int value) {
        return value;
    }
    
    @Override
    public Object createLong(final long value) {
        return value;
    }
    
    @Override
    public Object createFloat(final float value) {
        return value;
    }
    
    @Override
    public Object createDouble(final double value) {
        return value;
    }
    
    @Override
    public DataResult<Boolean> getBooleanValue(final Object input) {
        if (input instanceof final Boolean value) {
            return DataResult.success(value);
        }
        return DataResult.error(() -> "Not a boolean: " + String.valueOf(input));
    }
    
    @Override
    public Object createBoolean(final boolean value) {
        return value;
    }
    
    @Override
    public DataResult<String> getStringValue(final Object input) {
        if (input instanceof final String value) {
            return DataResult.success(value);
        }
        return DataResult.error(() -> "Not a string: " + String.valueOf(input));
    }
    
    @Override
    public Object createString(final String value) {
        return value;
    }
    
    @Override
    public DataResult<Object> mergeToList(final Object input, final Object value) {
        if (input == this.empty()) {
            return (DataResult<Object>)DataResult.success(List.of(value));
        }
        if (!(input instanceof List)) {
            return DataResult.error(() -> "Not a list: " + String.valueOf(input));
        }
        final List<?> list = (List<?>)input;
        if (list.isEmpty()) {
            return (DataResult<Object>)DataResult.success(List.of(value));
        }
        return (DataResult<Object>)DataResult.success(ImmutableList.builder().addAll(list).add(value).build());
    }
    
    @Override
    public DataResult<Object> mergeToList(final Object input, final List<Object> values) {
        if (input == this.empty()) {
            return (DataResult<Object>)DataResult.success(values);
        }
        if (!(input instanceof List)) {
            return DataResult.error(() -> "Not a list: " + String.valueOf(input));
        }
        final List<?> list = (List<?>)input;
        if (values.isEmpty()) {
            return (DataResult<Object>)DataResult.success(list);
        }
        if (list.isEmpty()) {
            return (DataResult<Object>)DataResult.success(values);
        }
        return (DataResult<Object>)DataResult.success(ImmutableList.builder().addAll(list).addAll(values).build());
    }
    
    @Override
    public DataResult<Object> mergeToMap(final Object input, final Object key, final Object value) {
        if (input == this.empty()) {
            return (DataResult<Object>)DataResult.success(Map.of(key, value));
        }
        if (!(input instanceof Map)) {
            return DataResult.error(() -> "Not a map: " + String.valueOf(input));
        }
        final Map<?, ?> map = (Map<?, ?>)input;
        if (map.isEmpty()) {
            return (DataResult<Object>)DataResult.success(Map.of(key, value));
        }
        final ImmutableMap.Builder<Object, Object> result = ImmutableMap.builderWithExpectedSize(map.size() + 1);
        result.putAll(map);
        result.put(key, value);
        return (DataResult<Object>)DataResult.success(result.buildKeepingLast());
    }
    
    @Override
    public DataResult<Object> mergeToMap(final Object input, final Map<Object, Object> values) {
        if (input == this.empty()) {
            return (DataResult<Object>)DataResult.success(values);
        }
        if (!(input instanceof Map)) {
            return DataResult.error(() -> "Not a map: " + String.valueOf(input));
        }
        final Map<?, ?> map = (Map<?, ?>)input;
        if (values.isEmpty()) {
            return (DataResult<Object>)DataResult.success(map);
        }
        if (map.isEmpty()) {
            return (DataResult<Object>)DataResult.success(values);
        }
        final ImmutableMap.Builder<Object, Object> result = ImmutableMap.builderWithExpectedSize(map.size() + values.size());
        result.putAll(map);
        result.putAll(values);
        return (DataResult<Object>)DataResult.success(result.buildKeepingLast());
    }
    
    private static Map<Object, Object> mapLikeToMap(final MapLike<Object> values) {
        return values.entries().collect(ImmutableMap.toImmutableMap((Function<? super Pair<Object, Object>, ?>)Pair::getFirst, (Function<? super Pair<Object, Object>, ?>)Pair::getSecond));
    }
    
    @Override
    public DataResult<Object> mergeToMap(final Object input, final MapLike<Object> values) {
        if (input == this.empty()) {
            return (DataResult<Object>)DataResult.success(mapLikeToMap(values));
        }
        if (!(input instanceof Map)) {
            return DataResult.error(() -> "Not a map: " + String.valueOf(input));
        }
        final Map<?, ?> map = (Map<?, ?>)input;
        if (map.isEmpty()) {
            return (DataResult<Object>)DataResult.success(mapLikeToMap(values));
        }
        final Iterator<Pair<Object, Object>> valuesIterator = values.entries().iterator();
        if (!valuesIterator.hasNext()) {
            return (DataResult<Object>)DataResult.success(map);
        }
        final ImmutableMap.Builder<Object, Object> result = ImmutableMap.builderWithExpectedSize(map.size());
        result.putAll(map);
        valuesIterator.forEachRemaining(e -> result.put(e.getFirst(), e.getSecond()));
        return (DataResult<Object>)DataResult.success(result.buildKeepingLast());
    }
    
    private static Stream<Pair<Object, Object>> getMapEntries(final Map<?, ?> input) {
        return input.entrySet().stream().map(e -> Pair.of(e.getKey(), e.getValue()));
    }
    
    @Override
    public DataResult<Stream<Pair<Object, Object>>> getMapValues(final Object input) {
        if (input instanceof Map) {
            final Map<?, ?> map = (Map<?, ?>)input;
            return DataResult.success(getMapEntries(map));
        }
        return DataResult.error(() -> "Not a map: " + String.valueOf(input));
    }
    
    @Override
    public DataResult<Consumer<BiConsumer<Object, Object>>> getMapEntries(final Object input) {
        if (input instanceof Map) {
            final Map obj;
            final Map<?, ?> map = obj = (Map)input;
            Objects.requireNonNull(obj);
            return DataResult.success((Consumer<BiConsumer<Object, Object>>)obj::forEach);
        }
        return DataResult.error(() -> "Not a map: " + String.valueOf(input));
    }
    
    @Override
    public Object createMap(final Stream<Pair<Object, Object>> map) {
        return map.collect(ImmutableMap.toImmutableMap((Function<? super Pair<Object, Object>, ?>)Pair::getFirst, (Function<? super Pair<Object, Object>, ?>)Pair::getSecond));
    }
    
    @Override
    public DataResult<MapLike<Object>> getMap(final Object input) {
        if (input instanceof Map) {
            final Map<?, ?> map = (Map<?, ?>)input;
            return (DataResult<MapLike<Object>>)DataResult.success(new MapLike<Object>() {
                @Nullable
                @Override
                public Object get(final Object key) {
                    return map.get(key);
                }
                
                @Nullable
                @Override
                public Object get(final String key) {
                    return map.get(key);
                }
                
                @Override
                public Stream<Pair<Object, Object>> entries() {
                    return JavaOps.getMapEntries(map);
                }
                
                @Override
                public String toString() {
                    return "MapLike[" + String.valueOf(map);
                }
            });
        }
        return DataResult.error(() -> "Not a map: " + String.valueOf(input));
    }
    
    @Override
    public Object createMap(final Map<Object, Object> map) {
        return map;
    }
    
    @Override
    public DataResult<Stream<Object>> getStream(final Object input) {
        if (input instanceof List) {
            final List<?> list = (List<?>)input;
            return DataResult.success(list.stream().map(o -> o));
        }
        return DataResult.error(() -> "Not an list: " + String.valueOf(input));
    }
    
    @Override
    public DataResult<Consumer<Consumer<Object>>> getList(final Object input) {
        if (input instanceof List) {
            final List obj;
            final List<?> list = obj = (List)input;
            Objects.requireNonNull(obj);
            return DataResult.success((Consumer<Consumer<Object>>)obj::forEach);
        }
        return DataResult.error(() -> "Not an list: " + String.valueOf(input));
    }
    
    @Override
    public Object createList(final Stream<Object> input) {
        return input.toList();
    }
    
    @Override
    public DataResult<ByteBuffer> getByteBuffer(final Object input) {
        if (input instanceof final ByteList value) {
            return DataResult.success(ByteBuffer.wrap(value.toByteArray()));
        }
        return DataResult.error(() -> "Not a byte list: " + String.valueOf(input));
    }
    
    @Override
    public Object createByteList(final ByteBuffer input) {
        final ByteBuffer wholeBuffer = input.duplicate().clear();
        final ByteArrayList result = new ByteArrayList();
        result.size(wholeBuffer.capacity());
        wholeBuffer.get(0, result.elements(), 0, result.size());
        return result;
    }
    
    @Override
    public DataResult<IntStream> getIntStream(final Object input) {
        if (input instanceof final IntList value) {
            return DataResult.success(value.intStream());
        }
        return DataResult.error(() -> "Not an int list: " + String.valueOf(input));
    }
    
    @Override
    public Object createIntList(final IntStream input) {
        return IntArrayList.toList(input);
    }
    
    @Override
    public DataResult<LongStream> getLongStream(final Object input) {
        if (input instanceof final LongList value) {
            return DataResult.success(value.longStream());
        }
        return DataResult.error(() -> "Not a long list: " + String.valueOf(input));
    }
    
    @Override
    public Object createLongList(final LongStream input) {
        return LongArrayList.toList(input);
    }
    
    @Override
    public Object remove(final Object input, final String key) {
        if (input instanceof Map) {
            final Map<?, ?> map = (Map<?, ?>)input;
            final Map<Object, Object> result = new LinkedHashMap<Object, Object>(map);
            result.remove(key);
            return Map.copyOf((Map<?, ?>)result);
        }
        return input;
    }
    
    @Override
    public RecordBuilder<Object> mapBuilder() {
        return (RecordBuilder<Object>)new FixedMapBuilder(this);
    }
    
    @Override
    public String toString() {
        return "Java";
    }
    
    static {
        INSTANCE = new JavaOps();
    }
    
    private static final class FixedMapBuilder<T> extends RecordBuilder.AbstractUniversalBuilder<T, ImmutableMap.Builder<T, T>>
    {
        public FixedMapBuilder(final DynamicOps<T> ops) {
            super(ops);
        }
        
        @Override
        protected ImmutableMap.Builder<T, T> initBuilder() {
            return ImmutableMap.builder();
        }
        
        @Override
        protected ImmutableMap.Builder<T, T> append(final T key, final T value, final ImmutableMap.Builder<T, T> builder) {
            return builder.put(key, value);
        }
        
        @Override
        protected DataResult<T> build(final ImmutableMap.Builder<T, T> builder, final T prefix) {
            final ImmutableMap<T, T> result = builder.buildKeepingLast();
            return this.ops().mergeToMap(prefix, result);
        }
    }
}
