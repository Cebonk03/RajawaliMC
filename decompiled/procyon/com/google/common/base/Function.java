// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.base;

import com.google.common.annotations.GwtCompatible;

@FunctionalInterface
@GwtCompatible
public interface Function<F, T> extends java.util.function.Function<F, T>
{
    @ParametricNullness
    T apply(@ParametricNullness final F input);
    
    boolean equals(final Object obj);
}
