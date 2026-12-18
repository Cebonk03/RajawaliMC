// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.exception;

public class ServerException extends Exception
{
    public ServerException(final String message) {
        super(message);
    }
    
    public ServerException(final String message, final Throwable cause) {
        super(message, cause);
    }
    
    public ServerException(final Throwable cause) {
        super(cause);
    }
    
    protected ServerException(final String message, final Throwable cause, final boolean enableSuppression, final boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
