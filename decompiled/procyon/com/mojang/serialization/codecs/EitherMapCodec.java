// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization.codecs;

import java.util.stream.Stream;
import java.util.Objects;
import com.mojang.serialization.RecordBuilder;
import java.util.function.Function;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.DynamicOps;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;

public final class EitherMapCodec<F, S> extends MapCodec<Either<F, S>>
{
    private final MapCodec<F> first;
    private final MapCodec<S> second;
    
    public EitherMapCodec(final MapCodec<F> first, final MapCodec<S> second) {
        this.first = first;
        this.second = second;
    }
    
    @Override
    public <T> DataResult<Either<F, S>> decode(final DynamicOps<T> ops, final MapLike<T> input) {
        final DataResult<Either<F, S>> firstRead = this.first.decode(ops, input).map((Function<? super Object, ? extends Either<F, S>>)Either::left);
        if (firstRead.isSuccess()) {
            return firstRead;
        }
        final DataResult<Either<F, S>> secondRead = this.second.decode(ops, input).map((Function<? super Object, ? extends Either<F, S>>)Either::right);
        if (secondRead.isSuccess()) {
            return secondRead;
        }
        return (DataResult<Either<F, S>>)firstRead.apply2((f, s) -> s, (DataResult<Either>)secondRead);
    }
    
    @Override
    public <T> RecordBuilder<T> encode(final Either<F, S> input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
        return input.map(value1 -> this.first.encode(value1, ops, (RecordBuilder<Object>)prefix), value2 -> this.second.encode(value2, ops, (RecordBuilder<Object>)prefix));
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        final EitherMapCodec<?, ?> eitherCodec = (EitherMapCodec<?, ?>)o;
        return Objects.equals(this.first, eitherCodec.first) && Objects.equals(this.second, eitherCodec.second);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.first, this.second);
    }
    
    @Override
    public String toString() {
        return "EitherMapCodec[" + String.valueOf(this.first) + ", " + String.valueOf(this.second);
    }
    
    @Override
    public <T> Stream<T> keys(final DynamicOps<T> ops) {
        return Stream.concat((Stream<? extends T>)this.first.keys((DynamicOps<? extends T>)ops), (Stream<? extends T>)this.second.keys((DynamicOps<? extends T>)ops));
    }
}
