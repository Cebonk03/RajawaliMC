// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization;

import java.util.function.UnaryOperator;
import javax.annotation.CheckReturnValue;
import java.util.stream.LongStream;
import java.util.stream.IntStream;
import java.nio.ByteBuffer;
import java.util.stream.Stream;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import java.util.stream.Collector;
import com.mojang.datafixers.util.Pair;
import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import javax.annotation.Nullable;

public class Dynamic<T> extends DynamicLike<T>
{
    private static final boolean DEBUG_MISSING_KEYS;
    private final T value;
    
    public Dynamic(final DynamicOps<T> ops) {
        this((DynamicOps<Object>)ops, ops.empty());
    }
    
    public Dynamic(final DynamicOps<T> ops, @Nullable final T value) {
        super(ops);
        this.value = ((value == null) ? ops.empty() : value);
    }
    
    public T getValue() {
        return this.value;
    }
    
    public Dynamic<T> map(final Function<? super T, ? extends T> function) {
        return new Dynamic<T>(this.ops, (T)function.apply(this.value));
    }
    
    public <U> Dynamic<U> castTyped(final DynamicOps<U> ops) {
        if (!Objects.equals(this.ops, ops)) {
            throw new IllegalStateException("Dynamic type doesn't match");
        }
        return (Dynamic<U>)this;
    }
    
    public <U> U cast(final DynamicOps<U> ops) {
        return this.castTyped(ops).getValue();
    }
    
    public OptionalDynamic<T> merge(final Dynamic<?> value) {
        final DataResult<T> merged = this.ops.mergeToList(this.value, (T)value.cast((DynamicOps<?>)this.ops));
        return new OptionalDynamic<T>(this.ops, merged.map(m -> new Dynamic((DynamicOps<Object>)this.ops, m)));
    }
    
    public OptionalDynamic<T> merge(final Dynamic<?> key, final Dynamic<?> value) {
        final DataResult<T> merged = this.ops.mergeToMap(this.value, (T)key.cast((DynamicOps<?>)this.ops), (T)value.cast((DynamicOps<?>)this.ops));
        return new OptionalDynamic<T>(this.ops, merged.map(m -> new Dynamic((DynamicOps<Object>)this.ops, m)));
    }
    
    public DataResult<Map<Dynamic<T>, Dynamic<T>>> getMapValues() {
        return this.ops.getMapValues(this.value).map(map -> {
            final ImmutableMap.Builder<Dynamic<T>, Dynamic<T>> builder = ImmutableMap.builder();
            map.forEach(entry -> builder.put(new Dynamic((DynamicOps<Object>)this.ops, entry.getFirst()), new Dynamic((DynamicOps<Object>)this.ops, entry.getSecond())));
            return builder.build();
        });
    }
    
    public Dynamic<T> updateMapValues(final Function<Pair<Dynamic<?>, Dynamic<?>>, Pair<Dynamic<?>, Dynamic<?>>> updater) {
        return DataFixUtils.orElse((Optional<? extends Dynamic>)this.getMapValues().map(map -> map.entrySet().stream().map(e -> {
            final Pair<Dynamic<?>, Dynamic<?>> pair = updater.apply(Pair.of((Object)e.getKey(), (Object)e.getValue()));
            return Pair.of(pair.getFirst().castTyped(this.ops), pair.getSecond().castTyped(this.ops));
        }).collect(Pair.toMap())).map((Function<? super Object, ?>)this::createMap).result(), this);
    }
    
    @Override
    public DataResult<Number> asNumber() {
        return this.ops.getNumberValue(this.value);
    }
    
    @Override
    public DataResult<String> asString() {
        return this.ops.getStringValue(this.value);
    }
    
    @Override
    public DataResult<Boolean> asBoolean() {
        return this.ops.getBooleanValue(this.value);
    }
    
    @Override
    public DataResult<Stream<Dynamic<T>>> asStreamOpt() {
        return this.ops.getStream(this.value).map(s -> s.map(e -> new Dynamic((DynamicOps<Object>)this.ops, e)));
    }
    
    @Override
    public DataResult<Stream<Pair<Dynamic<T>, Dynamic<T>>>> asMapOpt() {
        return this.ops.getMapValues(this.value).map(s -> s.map(p -> Pair.of(new Dynamic(this.ops, p.getFirst()), new Dynamic(this.ops, p.getSecond()))));
    }
    
    @Override
    public DataResult<ByteBuffer> asByteBufferOpt() {
        return this.ops.getByteBuffer(this.value);
    }
    
    @Override
    public DataResult<IntStream> asIntStreamOpt() {
        return this.ops.getIntStream(this.value);
    }
    
    @Override
    public DataResult<LongStream> asLongStreamOpt() {
        return this.ops.getLongStream(this.value);
    }
    
    @Override
    public OptionalDynamic<T> get(final String key) {
        return new OptionalDynamic<T>(this.ops, this.ops.getMap(this.value).flatMap(m -> {
            final T value = m.get(key);
            if (value == null) {
                return DataResult.error(() -> Dynamic.DEBUG_MISSING_KEYS ? ("key missing: " + key + " in " + String.valueOf(this.value)) : ("key missing: " + key));
            }
            else {
                return (DataResult<Object>)DataResult.success(new Dynamic(this.ops, value));
            }
        }));
    }
    
    @Override
    public DataResult<T> getGeneric(final T key) {
        return this.ops.getGeneric(this.value, key);
    }
    
    @CheckReturnValue
    public Dynamic<T> remove(final String key) {
        return this.map(v -> this.ops.remove((T)v, key));
    }
    
    @CheckReturnValue
    public Dynamic<T> set(final String key, final Dynamic<?> value) {
        return this.map(v -> this.ops.set((T)v, key, (T)value.cast(this.ops)));
    }
    
    @CheckReturnValue
    public Dynamic<T> update(final String key, final Function<Dynamic<?>, Dynamic<?>> function) {
        return this.map(v -> this.ops.update((T)v, key, value -> function.apply(new Dynamic((DynamicOps<Object>)this.ops, value)).cast(this.ops)));
    }
    
    @CheckReturnValue
    public Dynamic<T> updateGeneric(final T key, final Function<T, T> function) {
        return this.map(v -> this.ops.updateGeneric((T)v, (T)key, function));
    }
    
    @CheckReturnValue
    public Dynamic<T> setFieldIfPresent(final String field, final Optional<? extends Dynamic<?>> value) {
        if (value.isEmpty()) {
            return this;
        }
        return this.set(field, (Dynamic<?>)value.get());
    }
    
    @CheckReturnValue
    public Dynamic<T> renameField(final String oldFieldName, final String newFieldName) {
        return this.renameAndFixField(oldFieldName, newFieldName, UnaryOperator.identity());
    }
    
    @CheckReturnValue
    public Dynamic<T> replaceField(final String oldFieldName, final String newFieldName, final Optional<? extends Dynamic<?>> newValue) {
        return this.remove(oldFieldName).setFieldIfPresent(newFieldName, newValue);
    }
    
    @CheckReturnValue
    public Dynamic<T> renameAndFixField(final String oldFieldName, final String newFieldName, final UnaryOperator<Dynamic<?>> fixer) {
        return this.remove(oldFieldName).setFieldIfPresent(newFieldName, this.get(oldFieldName).result().map((Function<? super Dynamic<T>, ? extends Dynamic<?>>)fixer));
    }
    
    @Override
    public DataResult<T> getElement(final String key) {
        return this.getElementGeneric(this.ops.createString(key));
    }
    
    @Override
    public DataResult<T> getElementGeneric(final T key) {
        return this.ops.getGeneric(this.value, key);
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        final Dynamic<?> dynamic = (Dynamic<?>)o;
        return Objects.equals(this.ops, dynamic.ops) && Objects.equals(this.value, dynamic.value);
    }
    
    @Override
    public int hashCode() {
        int result = this.value.hashCode();
        result = 31 * result + this.ops.hashCode();
        return result;
    }
    
    @Override
    public String toString() {
        return String.format("%s[%s]", this.ops, this.value);
    }
    
    public <R> Dynamic<R> convert(final DynamicOps<R> outOps) {
        return new Dynamic<R>(outOps, convert(this.ops, outOps, this.value));
    }
    
    public <V> V into(final Function<? super Dynamic<T>, ? extends V> action) {
        return (V)action.apply(this);
    }
    
    @Override
    public <A> DataResult<Pair<A, T>> decode(final Decoder<? extends A> decoder) {
        return decoder.decode(this.ops, this.value).map(p -> p.mapFirst(Function.identity()));
    }
    
    public static <S, T> T convert(final DynamicOps<S> inOps, final DynamicOps<T> outOps, final S input) {
        if (Objects.equals(inOps, outOps)) {
            return (T)input;
        }
        return inOps.convertTo(outOps, input);
    }
    
    @CheckReturnValue
    public static Dynamic<?> copyField(final Dynamic<?> source, final String sourceFieldName, final Dynamic<?> target, final String targetFieldName) {
        return copyAndFixField(source, sourceFieldName, target, targetFieldName, UnaryOperator.identity());
    }
    
    @CheckReturnValue
    public static <T> Dynamic<?> copyAndFixField(final Dynamic<T> source, final String sourceFieldName, final Dynamic<?> target, final String targetFieldName, final UnaryOperator<Dynamic<T>> fixer) {
        final Optional<Dynamic<T>> value = source.get(sourceFieldName).result();
        if (value.isPresent()) {
            return target.set(targetFieldName, fixer.apply(value.get()));
        }
        return target;
    }
    
    static {
        DEBUG_MISSING_KEYS = Boolean.getBoolean("Paper.debugDynamicMissingKeys");
    }
}
