// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.protocol;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import io.sentry.IUnknownPropertiesConsumer;

public final class SentryException implements IUnknownPropertiesConsumer
{
    @Nullable
    private String type;
    @Nullable
    private String value;
    @Nullable
    private String module;
    @Nullable
    private Long threadId;
    @Nullable
    private SentryStackTrace stacktrace;
    @Nullable
    private Mechanism mechanism;
    @Nullable
    private Map<String, Object> unknown;
    
    @Nullable
    public String getType() {
        return this.type;
    }
    
    public void setType(@Nullable final String type) {
        this.type = type;
    }
    
    @Nullable
    public String getValue() {
        return this.value;
    }
    
    public void setValue(@Nullable final String value) {
        this.value = value;
    }
    
    @Nullable
    public String getModule() {
        return this.module;
    }
    
    public void setModule(@Nullable final String module) {
        this.module = module;
    }
    
    @Nullable
    public Long getThreadId() {
        return this.threadId;
    }
    
    public void setThreadId(@Nullable final Long threadId) {
        this.threadId = threadId;
    }
    
    @Nullable
    public SentryStackTrace getStacktrace() {
        return this.stacktrace;
    }
    
    public void setStacktrace(@Nullable final SentryStackTrace stacktrace) {
        this.stacktrace = stacktrace;
    }
    
    @Nullable
    public Mechanism getMechanism() {
        return this.mechanism;
    }
    
    public void setMechanism(@Nullable final Mechanism mechanism) {
        this.mechanism = mechanism;
    }
    
    @ApiStatus.Internal
    @Override
    public void acceptUnknownProperties(@NotNull final Map<String, Object> unknown) {
        this.unknown = unknown;
    }
}
