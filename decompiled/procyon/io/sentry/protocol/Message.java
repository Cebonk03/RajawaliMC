// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.protocol;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import io.sentry.util.CollectionUtils;
import java.util.Map;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import io.sentry.IUnknownPropertiesConsumer;

public final class Message implements IUnknownPropertiesConsumer
{
    @Nullable
    private String formatted;
    @Nullable
    private String message;
    @Nullable
    private List<String> params;
    @Nullable
    private Map<String, Object> unknown;
    
    @Nullable
    public String getFormatted() {
        return this.formatted;
    }
    
    public void setFormatted(@Nullable final String formatted) {
        this.formatted = formatted;
    }
    
    @Nullable
    public String getMessage() {
        return this.message;
    }
    
    public void setMessage(@Nullable final String message) {
        this.message = message;
    }
    
    @Nullable
    public List<String> getParams() {
        return this.params;
    }
    
    public void setParams(@Nullable final List<String> params) {
        this.params = CollectionUtils.newArrayList(params);
    }
    
    @ApiStatus.Internal
    @Override
    public void acceptUnknownProperties(@NotNull final Map<String, Object> unknown) {
        this.unknown = unknown;
    }
}
