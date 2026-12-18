// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.protocol;

import org.jetbrains.annotations.TestOnly;
import org.jetbrains.annotations.ApiStatus;
import java.util.concurrent.ConcurrentHashMap;
import io.sentry.util.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import io.sentry.IUnknownPropertiesConsumer;

public final class User implements IUnknownPropertiesConsumer
{
    @Nullable
    private String email;
    @Nullable
    private String id;
    @Nullable
    private String username;
    @Nullable
    private String ipAddress;
    @Nullable
    private Map<String, String> other;
    @Nullable
    private Map<String, Object> unknown;
    
    public User() {
    }
    
    public User(@NotNull final User user) {
        this.email = user.email;
        this.username = user.username;
        this.id = user.id;
        this.ipAddress = user.ipAddress;
        this.other = CollectionUtils.newConcurrentHashMap(user.other);
        this.unknown = CollectionUtils.newConcurrentHashMap(user.unknown);
    }
    
    @Nullable
    public String getEmail() {
        return this.email;
    }
    
    public void setEmail(@Nullable final String email) {
        this.email = email;
    }
    
    @Nullable
    public String getId() {
        return this.id;
    }
    
    public void setId(@Nullable final String id) {
        this.id = id;
    }
    
    @Nullable
    public String getUsername() {
        return this.username;
    }
    
    public void setUsername(@Nullable final String username) {
        this.username = username;
    }
    
    @Nullable
    public String getIpAddress() {
        return this.ipAddress;
    }
    
    public void setIpAddress(@Nullable final String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    @Nullable
    public Map<String, String> getOthers() {
        return this.other;
    }
    
    public void setOthers(@Nullable final Map<String, String> other) {
        this.other = CollectionUtils.newConcurrentHashMap(other);
    }
    
    @ApiStatus.Internal
    @Override
    public void acceptUnknownProperties(@NotNull final Map<String, Object> unknown) {
        this.unknown = new ConcurrentHashMap<String, Object>(unknown);
    }
    
    @TestOnly
    @Nullable
    Map<String, Object> getUnknown() {
        return this.unknown;
    }
}
