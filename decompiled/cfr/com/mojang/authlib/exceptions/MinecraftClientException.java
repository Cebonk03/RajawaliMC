/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.authlib.exceptions;

import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;

public class MinecraftClientException
extends RuntimeException {
    protected final ErrorType type;
    private static transient /* synthetic */ String JDRlGGRUTV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    protected MinecraftClientException(ErrorType type, String message) {
        super(message);
        this.type = type;
    }

    public MinecraftClientException(ErrorType type, String message, Throwable cause) {
        super(message, cause);
        this.type = type;
    }

    public ErrorType getType() {
        return this.type;
    }

    public AuthenticationException toAuthenticationException() {
        if (this.type == ErrorType.SERVICE_UNAVAILABLE) {
            return new AuthenticationUnavailableException();
        }
        return new AuthenticationException(this);
    }

    public static enum ErrorType {
        SERVICE_UNAVAILABLE,
        HTTP_ERROR,
        JSON_ERROR;

    }
}

