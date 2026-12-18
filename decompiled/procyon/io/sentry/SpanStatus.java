// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public enum SpanStatus
{
    OK(200, 299), 
    CANCELLED(499), 
    INTERNAL_ERROR(500), 
    UNKNOWN(500), 
    UNKNOWN_ERROR(500), 
    INVALID_ARGUMENT(400), 
    DEADLINE_EXCEEDED(504), 
    NOT_FOUND(404), 
    ALREADY_EXISTS(409), 
    PERMISSION_DENIED(403), 
    RESOURCE_EXHAUSTED(429), 
    FAILED_PRECONDITION(400), 
    ABORTED(409), 
    OUT_OF_RANGE(400), 
    UNIMPLEMENTED(501), 
    UNAVAILABLE(503), 
    DATA_LOSS(500), 
    UNAUTHENTICATED(401);
    
    private final int minHttpStatusCode;
    private final int maxHttpStatusCode;
    
    private SpanStatus(final int httpStatusCode) {
        this.minHttpStatusCode = httpStatusCode;
        this.maxHttpStatusCode = httpStatusCode;
    }
    
    private SpanStatus(final int minHttpStatusCode, final int maxHttpStatusCode) {
        this.minHttpStatusCode = minHttpStatusCode;
        this.maxHttpStatusCode = maxHttpStatusCode;
    }
    
    @Nullable
    public static SpanStatus fromHttpStatusCode(final int httpStatusCode) {
        for (final SpanStatus status : values()) {
            if (status.matches(httpStatusCode)) {
                return status;
            }
        }
        return null;
    }
    
    @NotNull
    public static SpanStatus fromHttpStatusCode(@Nullable final Integer httpStatusCode, @NotNull final SpanStatus defaultStatus) {
        final SpanStatus spanStatus = (httpStatusCode != null) ? fromHttpStatusCode(httpStatusCode) : defaultStatus;
        return (spanStatus != null) ? spanStatus : defaultStatus;
    }
    
    private boolean matches(final int httpStatusCode) {
        return httpStatusCode >= this.minHttpStatusCode && httpStatusCode <= this.maxHttpStatusCode;
    }
}
