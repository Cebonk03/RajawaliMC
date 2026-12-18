// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.ArrayList;
import java.util.HashMap;
import io.sentry.util.CollectionUtils;
import org.jetbrains.annotations.ApiStatus;
import io.sentry.exception.ExceptionMechanismException;
import java.util.List;
import io.sentry.protocol.User;
import java.util.Map;
import io.sentry.protocol.Request;
import io.sentry.protocol.SdkVersion;
import org.jetbrains.annotations.NotNull;
import io.sentry.protocol.Contexts;
import org.jetbrains.annotations.Nullable;
import io.sentry.protocol.SentryId;

public abstract class SentryBaseEvent
{
    public static final String DEFAULT_PLATFORM = "java";
    @Nullable
    private SentryId eventId;
    @NotNull
    private final Contexts contexts;
    @Nullable
    private SdkVersion sdk;
    @Nullable
    private Request request;
    @Nullable
    private Map<String, String> tags;
    @Nullable
    private String release;
    @Nullable
    private String environment;
    @Nullable
    private String platform;
    @Nullable
    private User user;
    @Nullable
    protected transient Throwable throwable;
    @Nullable
    private String serverName;
    @Nullable
    private String dist;
    @Nullable
    private List<Breadcrumb> breadcrumbs;
    @Nullable
    private Map<String, Object> extra;
    
    protected SentryBaseEvent(@NotNull final SentryId eventId) {
        this.contexts = new Contexts();
        this.eventId = eventId;
    }
    
    protected SentryBaseEvent() {
        this(new SentryId());
    }
    
    @Nullable
    public SentryId getEventId() {
        return this.eventId;
    }
    
    public void setEventId(@Nullable final SentryId eventId) {
        this.eventId = eventId;
    }
    
    @NotNull
    public Contexts getContexts() {
        return this.contexts;
    }
    
    @Nullable
    public SdkVersion getSdk() {
        return this.sdk;
    }
    
    public void setSdk(@Nullable final SdkVersion sdk) {
        this.sdk = sdk;
    }
    
    @Nullable
    public Request getRequest() {
        return this.request;
    }
    
    public void setRequest(@Nullable final Request request) {
        this.request = request;
    }
    
    @Nullable
    public Throwable getThrowable() {
        final Throwable ex = this.throwable;
        if (ex instanceof ExceptionMechanismException) {
            return ((ExceptionMechanismException)ex).getThrowable();
        }
        return ex;
    }
    
    @Deprecated
    @Nullable
    public Throwable getOriginThrowable() {
        return this.getThrowable();
    }
    
    @Nullable
    Throwable getThrowableMechanism() {
        return this.throwable;
    }
    
    public void setThrowable(@Nullable final Throwable throwable) {
        this.throwable = throwable;
    }
    
    @ApiStatus.Internal
    @Nullable
    public Map<String, String> getTags() {
        return this.tags;
    }
    
    public void setTags(@Nullable final Map<String, String> tags) {
        this.tags = CollectionUtils.newHashMap(tags);
    }
    
    public void removeTag(@NotNull final String key) {
        if (this.tags != null) {
            this.tags.remove(key);
        }
    }
    
    @Nullable
    public String getTag(@NotNull final String key) {
        if (this.tags != null) {
            return this.tags.get(key);
        }
        return null;
    }
    
    public void setTag(@NotNull final String key, @NotNull final String value) {
        if (this.tags == null) {
            this.tags = new HashMap<String, String>();
        }
        this.tags.put(key, value);
    }
    
    @Nullable
    public String getRelease() {
        return this.release;
    }
    
    public void setRelease(@Nullable final String release) {
        this.release = release;
    }
    
    @Nullable
    public String getEnvironment() {
        return this.environment;
    }
    
    public void setEnvironment(@Nullable final String environment) {
        this.environment = environment;
    }
    
    @Nullable
    public String getPlatform() {
        return this.platform;
    }
    
    public void setPlatform(@Nullable final String platform) {
        this.platform = platform;
    }
    
    @Nullable
    public String getServerName() {
        return this.serverName;
    }
    
    public void setServerName(@Nullable final String serverName) {
        this.serverName = serverName;
    }
    
    @Nullable
    public String getDist() {
        return this.dist;
    }
    
    public void setDist(@Nullable final String dist) {
        this.dist = dist;
    }
    
    @Nullable
    public User getUser() {
        return this.user;
    }
    
    public void setUser(@Nullable final User user) {
        this.user = user;
    }
    
    @Nullable
    public List<Breadcrumb> getBreadcrumbs() {
        return this.breadcrumbs;
    }
    
    public void setBreadcrumbs(@Nullable final List<Breadcrumb> breadcrumbs) {
        this.breadcrumbs = CollectionUtils.newArrayList(breadcrumbs);
    }
    
    public void addBreadcrumb(@NotNull final Breadcrumb breadcrumb) {
        if (this.breadcrumbs == null) {
            this.breadcrumbs = new ArrayList<Breadcrumb>();
        }
        this.breadcrumbs.add(breadcrumb);
    }
    
    @Nullable
    Map<String, Object> getExtras() {
        return this.extra;
    }
    
    public void setExtras(@Nullable final Map<String, Object> extra) {
        this.extra = CollectionUtils.newHashMap(extra);
    }
    
    public void setExtra(@NotNull final String key, @NotNull final Object value) {
        if (this.extra == null) {
            this.extra = new HashMap<String, Object>();
        }
        this.extra.put(key, value);
    }
    
    public void removeExtra(@NotNull final String key) {
        if (this.extra != null) {
            this.extra.remove(key);
        }
    }
    
    @Nullable
    public Object getExtra(@NotNull final String key) {
        if (this.extra != null) {
            return this.extra.get(key);
        }
        return null;
    }
    
    public void addBreadcrumb(@Nullable final String message) {
        this.addBreadcrumb(new Breadcrumb(message));
    }
}
