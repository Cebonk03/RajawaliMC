// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.protocol;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.TestOnly;
import io.sentry.util.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import io.sentry.IUnknownPropertiesConsumer;

public final class Request implements IUnknownPropertiesConsumer
{
    @Nullable
    private String url;
    @Nullable
    private String method;
    @Nullable
    private String queryString;
    @Nullable
    private Object data;
    @Nullable
    private String cookies;
    @Nullable
    private Map<String, String> headers;
    @Nullable
    private Map<String, String> env;
    @Nullable
    private Map<String, String> other;
    @Nullable
    private Map<String, Object> unknown;
    
    public Request() {
    }
    
    public Request(@NotNull final Request request) {
        this.url = request.url;
        this.cookies = request.cookies;
        this.method = request.method;
        this.queryString = request.queryString;
        this.headers = CollectionUtils.newConcurrentHashMap(request.headers);
        this.env = CollectionUtils.newConcurrentHashMap(request.env);
        this.other = CollectionUtils.newConcurrentHashMap(request.other);
        this.unknown = CollectionUtils.newConcurrentHashMap(request.unknown);
        this.data = request.data;
    }
    
    @Nullable
    public String getUrl() {
        return this.url;
    }
    
    public void setUrl(@Nullable final String url) {
        this.url = url;
    }
    
    @Nullable
    public String getMethod() {
        return this.method;
    }
    
    public void setMethod(@Nullable final String method) {
        this.method = method;
    }
    
    @Nullable
    public String getQueryString() {
        return this.queryString;
    }
    
    public void setQueryString(@Nullable final String queryString) {
        this.queryString = queryString;
    }
    
    @Nullable
    public Object getData() {
        return this.data;
    }
    
    public void setData(@Nullable final Object data) {
        this.data = data;
    }
    
    @Nullable
    public String getCookies() {
        return this.cookies;
    }
    
    public void setCookies(@Nullable final String cookies) {
        this.cookies = cookies;
    }
    
    @Nullable
    public Map<String, String> getHeaders() {
        return this.headers;
    }
    
    public void setHeaders(@Nullable final Map<String, String> headers) {
        this.headers = CollectionUtils.newConcurrentHashMap(headers);
    }
    
    @Nullable
    public Map<String, String> getEnvs() {
        return this.env;
    }
    
    public void setEnvs(@Nullable final Map<String, String> env) {
        this.env = CollectionUtils.newConcurrentHashMap(env);
    }
    
    @Nullable
    public Map<String, String> getOthers() {
        return this.other;
    }
    
    public void setOthers(@Nullable final Map<String, String> other) {
        this.other = CollectionUtils.newConcurrentHashMap(other);
    }
    
    @TestOnly
    @Nullable
    Map<String, Object> getUnknown() {
        return this.unknown;
    }
    
    @ApiStatus.Internal
    @Override
    public void acceptUnknownProperties(@NotNull final Map<String, Object> unknown) {
        this.unknown = unknown;
    }
}
