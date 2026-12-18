// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.base;

import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public final class MoreObjects
{
    public static <T> T firstNonNull(final T first, final T second) {
        if (first != null) {
            return first;
        }
        if (second != null) {
            return second;
        }
        throw new NullPointerException("Both parameters are null");
    }
    
    public static MoreObjects.ToStringHelper toStringHelper(final Object self) {
        return new MoreObjects.ToStringHelper(self.getClass().getSimpleName(), (MoreObjects.MoreObjects$1)null);
    }
    
    public static MoreObjects.ToStringHelper toStringHelper(final Class<?> clazz) {
        return new MoreObjects.ToStringHelper(clazz.getSimpleName(), (MoreObjects.MoreObjects$1)null);
    }
    
    public static MoreObjects.ToStringHelper toStringHelper(final String className) {
        return new MoreObjects.ToStringHelper(className, (MoreObjects.MoreObjects$1)null);
    }
    
    private MoreObjects() {
    }
}
