// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.util.concurrent;

import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public class UncheckedExecutionException extends RuntimeException
{
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = 0L;
    
    @Deprecated
    protected UncheckedExecutionException() {
    }
    
    @Deprecated
    protected UncheckedExecutionException(final String message) {
        super(message);
    }
    
    public UncheckedExecutionException(final String message, final Throwable cause) {
        super(message, cause);
    }
    
    public UncheckedExecutionException(final Throwable cause) {
        super(cause);
    }
}
