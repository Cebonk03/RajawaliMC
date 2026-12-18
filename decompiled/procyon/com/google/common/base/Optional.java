// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.base;

import java.util.Iterator;
import java.util.Set;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.GwtCompatible;
import com.google.errorprone.annotations.DoNotMock;
import java.io.Serializable;

@DoNotMock("Use Optional.of(value) or Optional.absent()")
@GwtCompatible
public abstract class Optional<T> implements Serializable
{
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = 0L;
    
    public static <T> Optional<T> absent() {
        return Absent.withType();
    }
    
    public static <T> Optional<T> of(final T reference) {
        return new Present<T>(Preconditions.checkNotNull(reference));
    }
    
    public static <T> Optional<T> fromNullable(final T nullableReference) {
        return (nullableReference == null) ? absent() : new Present<T>(nullableReference);
    }
    
    public static <T> Optional<T> fromJavaUtil(final java.util.Optional<T> javaUtilOptional) {
        return (javaUtilOptional == null) ? null : fromNullable(javaUtilOptional.orElse(null));
    }
    
    public static <T> java.util.Optional<T> toJavaUtil(final Optional<T> googleOptional) {
        return (googleOptional == null) ? null : googleOptional.toJavaUtil();
    }
    
    public java.util.Optional<T> toJavaUtil() {
        return java.util.Optional.ofNullable(this.orNull());
    }
    
    Optional() {
    }
    
    public abstract boolean isPresent();
    
    public abstract T get();
    
    public abstract T or(final T defaultValue);
    
    public abstract Optional<T> or(final Optional<? extends T> secondChoice);
    
    public abstract T or(final Supplier<? extends T> supplier);
    
    public abstract T orNull();
    
    public abstract Set<T> asSet();
    
    public abstract <V> Optional<V> transform(final Function<? super T, V> function);
    
    @Override
    public abstract boolean equals(final Object object);
    
    @Override
    public abstract int hashCode();
    
    @Override
    public abstract String toString();
    
    public static <T> Iterable<T> presentInstances(final Iterable<? extends Optional<? extends T>> optionals) {
        Preconditions.checkNotNull(optionals);
        return () -> new Optional.Optional$1(optionals);
    }
}
