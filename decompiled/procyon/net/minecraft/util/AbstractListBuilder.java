// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.function.UnaryOperator;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.ListBuilder;

abstract class AbstractListBuilder<T, B> implements ListBuilder<T>
{
    private final DynamicOps<T> ops;
    protected DataResult<B> builder;
    
    protected AbstractListBuilder(final DynamicOps<T> ops) {
        this.builder = DataResult.success(this.initBuilder(), Lifecycle.stable());
        this.ops = ops;
    }
    
    @Override
    public DynamicOps<T> ops() {
        return this.ops;
    }
    
    protected abstract B initBuilder();
    
    protected abstract B append(final B p0, final T p1);
    
    protected abstract DataResult<T> build(final B p0, final T p1);
    
    @Override
    public ListBuilder<T> add(final T value) {
        this.builder = this.builder.map(object -> this.append(object, value));
        return this;
    }
    
    @Override
    public ListBuilder<T> add(final DataResult<T> value) {
        this.builder = this.builder.apply2stable(this::append, value);
        return this;
    }
    
    @Override
    public ListBuilder<T> withErrorsFrom(final DataResult<?> result) {
        this.builder = this.builder.flatMap(object -> result.map(object1 -> object));
        return this;
    }
    
    @Override
    public ListBuilder<T> mapError(final UnaryOperator<String> onError) {
        this.builder = this.builder.mapError(onError);
        return this;
    }
    
    @Override
    public DataResult<T> build(final T prefix) {
        final DataResult<T> dataResult = this.builder.flatMap(object -> this.build(object, prefix));
        this.builder = DataResult.success(this.initBuilder(), Lifecycle.stable());
        return dataResult;
    }
}
