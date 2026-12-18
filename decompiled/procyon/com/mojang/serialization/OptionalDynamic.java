// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization;

import java.util.function.Supplier;
import java.util.stream.LongStream;
import java.util.stream.IntStream;
import java.nio.ByteBuffer;
import com.mojang.datafixers.util.Pair;
import java.util.stream.Stream;
import java.util.function.Function;
import java.util.Optional;

public final class OptionalDynamic<T> extends DynamicLike<T>
{
    private final DataResult<Dynamic<T>> delegate;
    
    public OptionalDynamic(final DynamicOps<T> ops, final DataResult<Dynamic<T>> delegate) {
        super(ops);
        this.delegate = delegate;
    }
    
    public DataResult<Dynamic<T>> get() {
        return this.delegate;
    }
    
    public Optional<Dynamic<T>> result() {
        return this.delegate.result();
    }
    
    public <U> DataResult<U> map(final Function<? super Dynamic<T>, U> mapper) {
        return this.delegate.map((Function<? super Dynamic<T>, ? extends U>)mapper);
    }
    
    public <U> DataResult<U> flatMap(final Function<? super Dynamic<T>, ? extends DataResult<U>> mapper) {
        return this.delegate.flatMap(mapper);
    }
    
    @Override
    public DataResult<Number> asNumber() {
        return this.flatMap((Function<? super Dynamic<T>, ? extends DataResult<Number>>)DynamicLike::asNumber);
    }
    
    @Override
    public DataResult<String> asString() {
        return this.flatMap((Function<? super Dynamic<T>, ? extends DataResult<String>>)DynamicLike::asString);
    }
    
    @Override
    public DataResult<Boolean> asBoolean() {
        return this.flatMap((Function<? super Dynamic<T>, ? extends DataResult<Boolean>>)DynamicLike::asBoolean);
    }
    
    @Override
    public DataResult<Stream<Dynamic<T>>> asStreamOpt() {
        return this.flatMap((Function<? super Dynamic<T>, ? extends DataResult<Stream<Dynamic<T>>>>)DynamicLike::asStreamOpt);
    }
    
    @Override
    public DataResult<Stream<Pair<Dynamic<T>, Dynamic<T>>>> asMapOpt() {
        return this.flatMap((Function<? super Dynamic<T>, ? extends DataResult<Stream<Pair<Dynamic<T>, Dynamic<T>>>>>)DynamicLike::asMapOpt);
    }
    
    @Override
    public DataResult<ByteBuffer> asByteBufferOpt() {
        return this.flatMap((Function<? super Dynamic<T>, ? extends DataResult<ByteBuffer>>)DynamicLike::asByteBufferOpt);
    }
    
    @Override
    public DataResult<IntStream> asIntStreamOpt() {
        return this.flatMap((Function<? super Dynamic<T>, ? extends DataResult<IntStream>>)DynamicLike::asIntStreamOpt);
    }
    
    @Override
    public DataResult<LongStream> asLongStreamOpt() {
        return this.flatMap((Function<? super Dynamic<T>, ? extends DataResult<LongStream>>)DynamicLike::asLongStreamOpt);
    }
    
    @Override
    public OptionalDynamic<T> get(final String key) {
        return new OptionalDynamic<T>(this.ops, this.delegate.flatMap(k -> k.get(key).delegate));
    }
    
    @Override
    public DataResult<T> getGeneric(final T key) {
        return this.flatMap(v -> v.getGeneric(key));
    }
    
    @Override
    public DataResult<T> getElement(final String key) {
        return this.flatMap(v -> v.getElement(key));
    }
    
    @Override
    public DataResult<T> getElementGeneric(final T key) {
        return this.flatMap(v -> v.getElementGeneric(key));
    }
    
    public Dynamic<T> orElseEmptyMap() {
        return this.result().orElseGet(this::emptyMap);
    }
    
    public Dynamic<T> orElseEmptyList() {
        return this.result().orElseGet(this::emptyList);
    }
    
    public <V> DataResult<V> into(final Function<? super Dynamic<T>, ? extends V> action) {
        return this.delegate.map(action);
    }
    
    @Override
    public <A> DataResult<Pair<A, T>> decode(final Decoder<? extends A> decoder) {
        return this.delegate.flatMap(t -> t.decode(decoder));
    }
}
