// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.authlib.exceptions;

public class MinecraftClientException extends RuntimeException
{
    protected final MinecraftClientException.ErrorType type;
    
    protected MinecraftClientException(final MinecraftClientException.ErrorType type, final String message) {
        super(message);
        this.type = type;
    }
    
    public MinecraftClientException(final MinecraftClientException.ErrorType type, final String message, final Throwable cause) {
        super(message, cause);
        this.type = type;
    }
    
    public MinecraftClientException.ErrorType getType() {
        return this.type;
    }
    
    public AuthenticationException toAuthenticationException() {
        if (this.type == MinecraftClientException.ErrorType.SERVICE_UNAVAILABLE) {
            return new AuthenticationUnavailableException();
        }
        return new AuthenticationException(this);
    }
}
