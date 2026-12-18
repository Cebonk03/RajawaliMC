// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.base;

import com.google.common.annotations.GwtCompatible;

@FunctionalInterface
@GwtCompatible
public interface Predicate<T> extends java.util.function.Predicate<T>
{
    boolean apply(@ParametricNullness final T input);
    
    boolean equals(final Object obj);
    
    default boolean test(@ParametricNullness final T input) {
        return this.apply(input);
    }
}
