// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.authlib.exceptions;

import java.util.function.Predicate;
import org.apache.commons.lang3.StringUtils;
import java.util.function.Function;
import java.util.StringJoiner;
import java.util.Optional;
import javax.annotation.Nullable;
import com.mojang.authlib.yggdrasil.response.ErrorResponse;

public class MinecraftClientHttpException extends MinecraftClientException
{
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    private final int status;
    @Nullable
    private final ErrorResponse response;
    
    public MinecraftClientHttpException(final int status) {
        super(MinecraftClientException.ErrorType.HTTP_ERROR, getErrorMessage(status, null));
        this.status = status;
        this.response = null;
    }
    
    public MinecraftClientHttpException(final int status, final ErrorResponse response) {
        super(MinecraftClientException.ErrorType.HTTP_ERROR, getErrorMessage(status, response));
        this.status = status;
        this.response = response;
    }
    
    public int getStatus() {
        return this.status;
    }
    
    public Optional<ErrorResponse> getResponse() {
        return Optional.ofNullable(this.response);
    }
    
    @Override
    public String toString() {
        return new StringJoiner((CharSequence)", ", MinecraftClientHttpException.class.getSimpleName(), (CharSequence)"]").add("type=" + String.valueOf(this.type)).add("status=" + this.status).add("response=" + String.valueOf(this.response)).toString();
    }
    
    @Override
    public AuthenticationException toAuthenticationException() {
        if (this.hasError("ForbiddenOperationException")) {
            return (AuthenticationException)new InvalidCredentialsException(this.getMessage());
        }
        if (this.hasError("multiplayer.access.banned")) {
            return (AuthenticationException)new UserBannedException();
        }
        if (this.hasError("FORCED_USERNAME_CHANGE")) {
            return (AuthenticationException)new ForcedUsernameChangeException();
        }
        if (this.hasError("InsufficientPrivilegesException")) {
            return (AuthenticationException)new InsufficientPrivilegesException(this.getMessage(), (Throwable)this);
        }
        if (this.status == 401) {
            return (AuthenticationException)new InvalidCredentialsException(this.getMessage(), (Throwable)this);
        }
        if (this.status >= 500) {
            return new AuthenticationUnavailableException(this.getMessage(), this);
        }
        return new AuthenticationException(this.getMessage(), this);
    }
    
    private Optional<String> getError() {
        return this.getResponse().map((Function<? super ErrorResponse, ? extends String>)ErrorResponse::error).filter(StringUtils::isNotEmpty);
    }
    
    private static String getErrorMessage(final int status, final ErrorResponse response) {
        String errorMessage;
        if (response != null) {
            if (StringUtils.isNotEmpty(response.errorMessage())) {
                errorMessage = response.errorMessage();
            }
            else if (StringUtils.isNotEmpty(response.error())) {
                errorMessage = response.error();
            }
            else {
                errorMessage = "Status: " + status;
            }
        }
        else {
            errorMessage = "Status: " + status;
        }
        return errorMessage;
    }
    
    private boolean hasError(final String error) {
        return this.getError().filter(value -> value.equalsIgnoreCase(error)).isPresent();
    }
}
