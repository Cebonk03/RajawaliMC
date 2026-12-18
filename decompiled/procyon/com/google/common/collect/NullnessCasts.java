// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import com.google.common.annotations.GwtCompatible;

@GwtCompatible
final class NullnessCasts
{
    @ParametricNullness
    static <T> T uncheckedCastNullableTToT(final T t) {
        return t;
    }
    
    @ParametricNullness
    static <T> T unsafeNull() {
        return null;
    }
    
    private NullnessCasts() {
    }
}
