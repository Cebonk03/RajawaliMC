// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.TestOnly;
import org.jetbrains.annotations.ApiStatus;
import java.util.Locale;
import io.sentry.util.CollectionUtils;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import java.util.Date;

public final class Breadcrumb implements IUnknownPropertiesConsumer
{
    @NotNull
    private final Date timestamp;
    @Nullable
    private String message;
    @Nullable
    private String type;
    @NotNull
    private Map<String, Object> data;
    @Nullable
    private String category;
    @Nullable
    private SentryLevel level;
    @Nullable
    private Map<String, Object> unknown;
    
    public Breadcrumb(@NotNull final Date timestamp) {
        this.data = new ConcurrentHashMap<String, Object>();
        this.timestamp = timestamp;
    }
    
    Breadcrumb(@NotNull final Breadcrumb breadcrumb) {
        this.data = new ConcurrentHashMap<String, Object>();
        this.timestamp = breadcrumb.timestamp;
        this.message = breadcrumb.message;
        this.type = breadcrumb.type;
        this.category = breadcrumb.category;
        final Map<String, Object> dataClone = CollectionUtils.newConcurrentHashMap(breadcrumb.data);
        if (dataClone != null) {
            this.data = dataClone;
        }
        this.unknown = CollectionUtils.newConcurrentHashMap(breadcrumb.unknown);
        this.level = breadcrumb.level;
    }
    
    @NotNull
    public static Breadcrumb http(@NotNull final String url, @NotNull final String method) {
        final Breadcrumb breadcrumb = new Breadcrumb();
        breadcrumb.setType("http");
        breadcrumb.setCategory("http");
        breadcrumb.setData("url", url);
        breadcrumb.setData("method", method.toUpperCase(Locale.ROOT));
        return breadcrumb;
    }
    
    @NotNull
    public static Breadcrumb http(@NotNull final String url, @NotNull final String method, @Nullable final Integer code) {
        final Breadcrumb breadcrumb = http(url, method);
        if (code != null) {
            breadcrumb.setData("status_code", code);
        }
        return breadcrumb;
    }
    
    @NotNull
    public static Breadcrumb navigation(@NotNull final String from, @NotNull final String to) {
        final Breadcrumb breadcrumb = new Breadcrumb();
        breadcrumb.setCategory("navigation");
        breadcrumb.setType("navigation");
        breadcrumb.setData("from", from);
        breadcrumb.setData("to", to);
        return breadcrumb;
    }
    
    @NotNull
    public static Breadcrumb transaction(@NotNull final String message) {
        final Breadcrumb breadcrumb = new Breadcrumb();
        breadcrumb.setType("default");
        breadcrumb.setCategory("sentry.transaction");
        breadcrumb.setMessage(message);
        return breadcrumb;
    }
    
    @NotNull
    public static Breadcrumb debug(@NotNull final String message) {
        final Breadcrumb breadcrumb = new Breadcrumb();
        breadcrumb.setType("debug");
        breadcrumb.setMessage(message);
        breadcrumb.setLevel(SentryLevel.DEBUG);
        return breadcrumb;
    }
    
    @NotNull
    public static Breadcrumb error(@NotNull final String message) {
        final Breadcrumb breadcrumb = new Breadcrumb();
        breadcrumb.setType("error");
        breadcrumb.setMessage(message);
        breadcrumb.setLevel(SentryLevel.ERROR);
        return breadcrumb;
    }
    
    @NotNull
    public static Breadcrumb info(@NotNull final String message) {
        final Breadcrumb breadcrumb = new Breadcrumb();
        breadcrumb.setType("info");
        breadcrumb.setMessage(message);
        breadcrumb.setLevel(SentryLevel.INFO);
        return breadcrumb;
    }
    
    @NotNull
    public static Breadcrumb query(@NotNull final String message) {
        final Breadcrumb breadcrumb = new Breadcrumb();
        breadcrumb.setType("query");
        breadcrumb.setMessage(message);
        return breadcrumb;
    }
    
    @NotNull
    public static Breadcrumb ui(@NotNull final String category, @NotNull final String message) {
        final Breadcrumb breadcrumb = new Breadcrumb();
        breadcrumb.setType("default");
        breadcrumb.setCategory("ui." + category);
        breadcrumb.setMessage(message);
        return breadcrumb;
    }
    
    @NotNull
    public static Breadcrumb user(@NotNull final String category, @NotNull final String message) {
        final Breadcrumb breadcrumb = new Breadcrumb();
        breadcrumb.setType("user");
        breadcrumb.setCategory(category);
        breadcrumb.setMessage(message);
        return breadcrumb;
    }
    
    public Breadcrumb() {
        this(DateUtils.getCurrentDateTime());
    }
    
    public Breadcrumb(@Nullable final String message) {
        this();
        this.message = message;
    }
    
    @NotNull
    public Date getTimestamp() {
        return (Date)this.timestamp.clone();
    }
    
    @Nullable
    public String getMessage() {
        return this.message;
    }
    
    public void setMessage(@Nullable final String message) {
        this.message = message;
    }
    
    @Nullable
    public String getType() {
        return this.type;
    }
    
    public void setType(@Nullable final String type) {
        this.type = type;
    }
    
    @ApiStatus.Internal
    @NotNull
    public Map<String, Object> getData() {
        return this.data;
    }
    
    @Nullable
    public Object getData(@NotNull final String key) {
        return this.data.get(key);
    }
    
    public void setData(@NotNull final String key, @NotNull final Object value) {
        this.data.put(key, value);
    }
    
    public void removeData(@NotNull final String key) {
        this.data.remove(key);
    }
    
    @Nullable
    public String getCategory() {
        return this.category;
    }
    
    public void setCategory(@Nullable final String category) {
        this.category = category;
    }
    
    @Nullable
    public SentryLevel getLevel() {
        return this.level;
    }
    
    public void setLevel(@Nullable final SentryLevel level) {
        this.level = level;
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
