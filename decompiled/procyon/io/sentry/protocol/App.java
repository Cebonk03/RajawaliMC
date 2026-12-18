// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.protocol;

import org.jetbrains.annotations.ApiStatus;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.TestOnly;
import io.sentry.util.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import java.util.Map;
import java.util.Date;
import org.jetbrains.annotations.Nullable;
import io.sentry.IUnknownPropertiesConsumer;

public final class App implements IUnknownPropertiesConsumer
{
    public static final String TYPE = "app";
    @Nullable
    private String appIdentifier;
    @Nullable
    private Date appStartTime;
    @Nullable
    private String deviceAppHash;
    @Nullable
    private String buildType;
    @Nullable
    private String appName;
    @Nullable
    private String appVersion;
    @Nullable
    private String appBuild;
    @Nullable
    private Map<String, Object> unknown;
    
    public App() {
    }
    
    App(@NotNull final App app) {
        this.appBuild = app.appBuild;
        this.appIdentifier = app.appIdentifier;
        this.appName = app.appName;
        this.appStartTime = app.appStartTime;
        this.appVersion = app.appVersion;
        this.buildType = app.buildType;
        this.deviceAppHash = app.deviceAppHash;
        this.unknown = CollectionUtils.newConcurrentHashMap(app.unknown);
    }
    
    @Nullable
    public String getAppIdentifier() {
        return this.appIdentifier;
    }
    
    public void setAppIdentifier(@Nullable final String appIdentifier) {
        this.appIdentifier = appIdentifier;
    }
    
    @Nullable
    public Date getAppStartTime() {
        final Date appStartTimeRef = this.appStartTime;
        return (appStartTimeRef != null) ? ((Date)appStartTimeRef.clone()) : null;
    }
    
    public void setAppStartTime(@Nullable final Date appStartTime) {
        this.appStartTime = appStartTime;
    }
    
    @Nullable
    public String getDeviceAppHash() {
        return this.deviceAppHash;
    }
    
    public void setDeviceAppHash(@Nullable final String deviceAppHash) {
        this.deviceAppHash = deviceAppHash;
    }
    
    @Nullable
    public String getBuildType() {
        return this.buildType;
    }
    
    public void setBuildType(@Nullable final String buildType) {
        this.buildType = buildType;
    }
    
    @Nullable
    public String getAppName() {
        return this.appName;
    }
    
    public void setAppName(@Nullable final String appName) {
        this.appName = appName;
    }
    
    @Nullable
    public String getAppVersion() {
        return this.appVersion;
    }
    
    public void setAppVersion(@Nullable final String appVersion) {
        this.appVersion = appVersion;
    }
    
    @Nullable
    public String getAppBuild() {
        return this.appBuild;
    }
    
    public void setAppBuild(@Nullable final String appBuild) {
        this.appBuild = appBuild;
    }
    
    @TestOnly
    @Nullable
    Map<String, Object> getUnknown() {
        return this.unknown;
    }
    
    @ApiStatus.Internal
    @Override
    public void acceptUnknownProperties(@NotNull final Map<String, Object> unknown) {
        this.unknown = new ConcurrentHashMap<String, Object>(unknown);
    }
}
