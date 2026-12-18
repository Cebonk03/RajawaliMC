// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.commons.lang3.mutable;

import java.util.function.Supplier;

public interface Mutable<T> extends Supplier<T>
{
    default T get() {
        return this.getValue();
    }
    
    @Deprecated
    T getValue();
    
    void setValue(final T p0);
}
