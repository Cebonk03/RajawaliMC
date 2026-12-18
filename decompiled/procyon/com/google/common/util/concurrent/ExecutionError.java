// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.util.concurrent;

import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public class ExecutionError extends Error
{
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = 0L;
    
    @Deprecated
    protected ExecutionError() {
    }
    
    @Deprecated
    protected ExecutionError(final String message) {
        super(message);
    }
    
    public ExecutionError(final String message, final Error cause) {
        super(message, cause);
    }
    
    public ExecutionError(final Error cause) {
        super(cause);
    }
}
