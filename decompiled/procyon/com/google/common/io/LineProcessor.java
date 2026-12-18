// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.io;

import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.io.IOException;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.J2ktIncompatible;

@J2ktIncompatible
@GwtIncompatible
public interface LineProcessor<T>
{
    @CanIgnoreReturnValue
    boolean processLine(final String line) throws IOException;
    
    @ParametricNullness
    T getResult();
}
