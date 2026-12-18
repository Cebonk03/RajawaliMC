// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization;

import java.util.List;
import com.google.common.collect.ImmutableList;
import java.util.function.Function;
import java.util.function.UnaryOperator;

public interface ListBuilder<T>
{
    DynamicOps<T> ops();
    
    DataResult<T> build(final T p0);
    
    ListBuilder<T> add(final T p0);
    
    ListBuilder<T> add(final DataResult<T> p0);
    
    ListBuilder<T> withErrorsFrom(final DataResult<?> p0);
    
    ListBuilder<T> mapError(final UnaryOperator<String> p0);
    
    default DataResult<T> build(final DataResult<T> prefix) {
        return prefix.flatMap((Function<? super T, ? extends DataResult<T>>)this::build);
    }
    
    default <E> ListBuilder<T> add(final E value, final Encoder<E> encoder) {
        return this.add(encoder.encodeStart(this.ops(), value));
    }
    
    default <E> ListBuilder<T> addAll(final Iterable<E> values, final Encoder<E> encoder) {
        values.forEach(v -> encoder.encode(v, this.ops(), this.ops().empty()));
        return this;
    }
    
    public static final class Builder<T> implements ListBuilder<T>
    {
        private final DynamicOps<T> ops;
        private DataResult<ImmutableList.Builder<T>> builder;
        
        public Builder(final DynamicOps<T> ops) {
            this.builder = DataResult.success(ImmutableList.builder(), Lifecycle.stable());
            this.ops = ops;
        }
        
        @Override
        public DynamicOps<T> ops() {
            return this.ops;
        }
        
        @Override
        public ListBuilder<T> add(final T value) {
            this.builder = this.builder.map(b -> b.add(value));
            return this;
        }
        
        @Override
        public ListBuilder<T> add(final DataResult<T> value) {
            this.builder = (DataResult<ImmutableList.Builder<T>>)this.builder.apply2stable(ImmutableList.Builder::add, value);
            return this;
        }
        
        @Override
        public ListBuilder<T> withErrorsFrom(final DataResult<?> result) {
            this.builder = this.builder.flatMap(r -> result.map(v -> r));
            return this;
        }
        
        @Override
        public ListBuilder<T> mapError(final UnaryOperator<String> onError) {
            this.builder = this.builder.mapError(onError);
            return this;
        }
        
        @Override
        public DataResult<T> build(final T prefix) {
            final DataResult<T> result = this.builder.flatMap(b -> this.ops.mergeToList((T)prefix, b.build()));
            this.builder = DataResult.success(ImmutableList.builder(), Lifecycle.stable());
            return result;
        }
    }
}
