// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.protocol;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import io.sentry.util.CollectionUtils;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import io.sentry.IUnknownPropertiesConsumer;

public final class Mechanism implements IUnknownPropertiesConsumer
{
    @Nullable
    private final transient Thread thread;
    @Nullable
    private String type;
    @Nullable
    private String description;
    @Nullable
    private String helpLink;
    @Nullable
    private Boolean handled;
    @Nullable
    private Map<String, Object> meta;
    @Nullable
    private Map<String, Object> data;
    @Nullable
    private Boolean synthetic;
    @Nullable
    private Map<String, Object> unknown;
    
    public Mechanism() {
        this(null);
    }
    
    public Mechanism(@Nullable final Thread thread) {
        this.thread = thread;
    }
    
    @Nullable
    public String getType() {
        return this.type;
    }
    
    public void setType(@Nullable final String type) {
        this.type = type;
    }
    
    @Nullable
    public String getDescription() {
        return this.description;
    }
    
    public void setDescription(@Nullable final String description) {
        this.description = description;
    }
    
    @Nullable
    public String getHelpLink() {
        return this.helpLink;
    }
    
    public void setHelpLink(@Nullable final String helpLink) {
        this.helpLink = helpLink;
    }
    
    @Nullable
    public Boolean isHandled() {
        return this.handled;
    }
    
    public void setHandled(@Nullable final Boolean handled) {
        this.handled = handled;
    }
    
    @Nullable
    public Map<String, Object> getMeta() {
        return this.meta;
    }
    
    public void setMeta(@Nullable final Map<String, Object> meta) {
        this.meta = CollectionUtils.newHashMap(meta);
    }
    
    @Nullable
    public Map<String, Object> getData() {
        return this.data;
    }
    
    public void setData(@Nullable final Map<String, Object> data) {
        this.data = CollectionUtils.newHashMap(data);
    }
    
    @Nullable
    Thread getThread() {
        return this.thread;
    }
    
    @Nullable
    public Boolean getSynthetic() {
        return this.synthetic;
    }
    
    public void setSynthetic(@Nullable final Boolean synthetic) {
        this.synthetic = synthetic;
    }
    
    @ApiStatus.Internal
    @Override
    public void acceptUnknownProperties(@NotNull final Map<String, Object> unknown) {
        this.unknown = unknown;
    }
}
