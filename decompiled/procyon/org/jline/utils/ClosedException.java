// 
// Decompiled by Procyon v0.6.0
// 

package org.jline.utils;

import java.io.IOException;

public class ClosedException extends IOException
{
    private static final long serialVersionUID = 3085420657077696L;
    
    public ClosedException() {
    }
    
    public ClosedException(final String message) {
        super(message);
    }
    
    public ClosedException(final String message, final Throwable cause) {
        super(message, cause);
    }
    
    public ClosedException(final Throwable cause) {
        super(cause);
    }
}
