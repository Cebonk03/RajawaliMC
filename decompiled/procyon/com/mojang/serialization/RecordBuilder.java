// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.UnaryOperator;

public interface RecordBuilder<T>
{
    DynamicOps<T> ops();
    
    RecordBuilder<T> add(final T p0, final T p1);
    
    RecordBuilder<T> add(final T p0, final DataResult<T> p1);
    
    RecordBuilder<T> add(final DataResult<T> p0, final DataResult<T> p1);
    
    RecordBuilder<T> withErrorsFrom(final DataResult<?> p0);
    
    RecordBuilder<T> setLifecycle(final Lifecycle p0);
    
    RecordBuilder<T> mapError(final UnaryOperator<String> p0);
    
    DataResult<T> build(final T p0);
    
    default DataResult<T> build(final DataResult<T> prefix) {
        return prefix.flatMap((Function<? super T, ? extends DataResult<T>>)this::build);
    }
    
    default RecordBuilder<T> add(final String key, final T value) {
        return this.add(this.ops().createString(key), value);
    }
    
    default RecordBuilder<T> add(final String key, final DataResult<T> value) {
        return this.add(this.ops().createString(key), value);
    }
    
    default <E> RecordBuilder<T> add(final String key, final E value, final Encoder<E> encoder) {
        return this.add(key, encoder.encodeStart(this.ops(), value));
    }
    
    public abstract static class AbstractBuilder<T, R> implements RecordBuilder<T>
    {
        private final DynamicOps<T> ops;
        protected DataResult<R> builder;
        
        protected AbstractBuilder(final DynamicOps<T> ops) {
            this.builder = DataResult.success(this.initBuilder(), Lifecycle.stable());
            this.ops = ops;
        }
        
        @Override
        public DynamicOps<T> ops() {
            return this.ops;
        }
        
        protected abstract R initBuilder();
        
        protected abstract DataResult<T> build(final R p0, final T p1);
        
        @Override
        public DataResult<T> build(final T prefix) {
            final DataResult<T> result = this.builder.flatMap(b -> this.build(b, prefix));
            this.builder = DataResult.success(this.initBuilder(), Lifecycle.stable());
            return result;
        }
        
        @Override
        public RecordBuilder<T> withErrorsFrom(final DataResult<?> result) {
            this.builder = this.builder.flatMap(v -> result.map(r -> v));
            return this;
        }
        
        @Override
        public RecordBuilder<T> setLifecycle(final Lifecycle lifecycle) {
            this.builder = this.builder.setLifecycle(lifecycle);
            return this;
        }
        
        @Override
        public RecordBuilder<T> mapError(final UnaryOperator<String> onError) {
            this.builder = this.builder.mapError(onError);
            return this;
        }
    }
    
    public abstract static class AbstractStringBuilder<T, R> extends AbstractBuilder<T, R>
    {
        protected AbstractStringBuilder(final DynamicOps<T> ops) {
            super(ops);
        }
        
        protected abstract R append(final String p0, final T p1, final R p2);
        
        @Override
        public RecordBuilder<T> add(final String key, final T value) {
            this.builder = (DataResult<R>)this.builder.map(b -> this.append(key, value, b));
            return this;
        }
        
        @Override
        public RecordBuilder<T> add(final String key, final DataResult<T> value) {
            this.builder = (DataResult<R>)this.builder.apply2stable((b, v) -> this.append(key, v, b), value);
            return this;
        }
        
        @Override
        public RecordBuilder<T> add(final T key, final T value) {
            this.builder = (DataResult<R>)this.ops().getStringValue(key).flatMap(k -> {
                this.add(k, value);
                return this.builder;
            });
            return this;
        }
        
        @Override
        public RecordBuilder<T> add(final T key, final DataResult<T> value) {
            this.builder = (DataResult<R>)this.ops().getStringValue(key).flatMap(k -> {
                this.add(k, value);
                return this.builder;
            });
            return this;
        }
        
        @Override
        public RecordBuilder<T> add(final DataResult<T> key, final DataResult<T> value) {
            final DynamicOps<T> ops = this.ops();
            Objects.requireNonNull(ops);
            this.builder = (DataResult<R>)key.flatMap((Function<? super T, ? extends DataResult<Object>>)ops::getStringValue).flatMap(k -> {
                this.add(k, value);
                return this.builder;
            });
            return this;
        }
    }
    
    public abstract static class AbstractUniversalBuilder<T, R> extends AbstractBuilder<T, R>
    {
        protected AbstractUniversalBuilder(final DynamicOps<T> ops) {
            super(ops);
        }
        
        protected abstract R append(final T p0, final T p1, final R p2);
        
        @Override
        public RecordBuilder<T> add(final T key, final T value) {
            this.builder = (DataResult<R>)this.builder.map(b -> this.append(key, value, b));
            return this;
        }
        
        @Override
        public RecordBuilder<T> add(final T key, final DataResult<T> value) {
            this.builder = (DataResult<R>)this.builder.apply2stable((b, v) -> this.append(key, v, b), value);
            return this;
        }
        
        @Override
        public RecordBuilder<T> add(final DataResult<T> key, final DataResult<T> value) {
            this.builder = (DataResult<R>)this.builder.ap((DataResult<Function<R, R>>)key.apply2stable((k, v) -> b -> this.append(k, v, b), value));
            return this;
        }
    }
}
