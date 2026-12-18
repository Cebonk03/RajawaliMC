// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.util;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

public interface Lazy<T> extends Supplier<T>
{
    T value();
    
    default T get() {
        return this.value();
    }
    
    default <R> Lazy<R> map(final Function<? super T, ? extends R> function) {
        return lazy(() -> function.apply(this.value()));
    }
    
    boolean isInitialized();
    
    void set(final T newValue);
    
    default <T> Lazy<T> lazy(final Supplier<T> supplier) {
        Objects.requireNonNull(supplier);
        return new LazyUtil.SafeLazy<T>(supplier);
    }
    
    default <T> Lazy<T> value(final T value) {
        return (Lazy<T>)new LazyUtil.Constant((Object)value);
    }
    
    default <T> Lazy<T> weak(final T value) {
        return (Lazy<T>)new LazyUtil.WeakConstant((Object)value);
    }
    
    default <T> Lazy<T> pure(final Supplier<T> supplier) {
        Objects.requireNonNull(supplier);
        return (Lazy<T>)new LazyUtil.PureLazy((Supplier)supplier);
    }
}
