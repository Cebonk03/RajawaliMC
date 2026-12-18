// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.protocol;

import org.jetbrains.annotations.ApiStatus;
import io.sentry.util.Objects;
import org.jetbrains.annotations.Nullable;
import java.util.Map;
import org.jetbrains.annotations.NotNull;
import io.sentry.IUnknownPropertiesConsumer;

public final class SentryPackage implements IUnknownPropertiesConsumer
{
    @NotNull
    private String name;
    @NotNull
    private String version;
    @Nullable
    private Map<String, Object> unknown;
    
    public SentryPackage(@NotNull final String name, @NotNull final String version) {
        this.name = Objects.requireNonNull(name, "name is required.");
        this.version = Objects.requireNonNull(version, "version is required.");
    }
    
    @Deprecated
    public SentryPackage() {
        this("", "");
    }
    
    @NotNull
    public String getName() {
        return this.name;
    }
    
    public void setName(@NotNull final String name) {
        this.name = Objects.requireNonNull(name, "name is required.");
    }
    
    @NotNull
    public String getVersion() {
        return this.version;
    }
    
    public void setVersion(@NotNull final String version) {
        this.version = Objects.requireNonNull(version, "version is required.");
    }
    
    @ApiStatus.Internal
    @Override
    public void acceptUnknownProperties(@NotNull final Map<String, Object> unknown) {
        this.unknown = unknown;
    }
}
