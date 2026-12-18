// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.protocol;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import io.sentry.IUnknownPropertiesConsumer;

public final class SentryThread implements IUnknownPropertiesConsumer
{
    @Nullable
    private Long id;
    @Nullable
    private Integer priority;
    @Nullable
    private String name;
    @Nullable
    private String state;
    @Nullable
    private Boolean crashed;
    @Nullable
    private Boolean current;
    @Nullable
    private Boolean daemon;
    @Nullable
    private SentryStackTrace stacktrace;
    @Nullable
    private Map<String, Object> unknown;
    
    @Nullable
    public Long getId() {
        return this.id;
    }
    
    public void setId(@Nullable final Long id) {
        this.id = id;
    }
    
    @Nullable
    public String getName() {
        return this.name;
    }
    
    public void setName(@Nullable final String name) {
        this.name = name;
    }
    
    @Nullable
    public Boolean isCrashed() {
        return this.crashed;
    }
    
    public void setCrashed(@Nullable final Boolean crashed) {
        this.crashed = crashed;
    }
    
    @Nullable
    public Boolean isCurrent() {
        return this.current;
    }
    
    public void setCurrent(@Nullable final Boolean current) {
        this.current = current;
    }
    
    @Nullable
    public SentryStackTrace getStacktrace() {
        return this.stacktrace;
    }
    
    public void setStacktrace(@Nullable final SentryStackTrace stacktrace) {
        this.stacktrace = stacktrace;
    }
    
    @Nullable
    public Integer getPriority() {
        return this.priority;
    }
    
    public void setPriority(@Nullable final Integer priority) {
        this.priority = priority;
    }
    
    @Nullable
    public Boolean isDaemon() {
        return this.daemon;
    }
    
    public void setDaemon(@Nullable final Boolean daemon) {
        this.daemon = daemon;
    }
    
    @Nullable
    public String getState() {
        return this.state;
    }
    
    public void setState(@Nullable final String state) {
        this.state = state;
    }
    
    @ApiStatus.Internal
    @Override
    public void acceptUnknownProperties(@NotNull final Map<String, Object> unknown) {
        this.unknown = unknown;
    }
}
