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
import org.jetbrains.annotations.Nullable;
import io.sentry.IUnknownPropertiesConsumer;

public final class OperatingSystem implements IUnknownPropertiesConsumer
{
    public static final String TYPE = "os";
    @Nullable
    private String name;
    @Nullable
    private String version;
    @Nullable
    private String rawDescription;
    @Nullable
    private String build;
    @Nullable
    private String kernelVersion;
    @Nullable
    private Boolean rooted;
    @Nullable
    private Map<String, Object> unknown;
    
    public OperatingSystem() {
    }
    
    OperatingSystem(@NotNull final OperatingSystem operatingSystem) {
        this.name = operatingSystem.name;
        this.version = operatingSystem.version;
        this.rawDescription = operatingSystem.rawDescription;
        this.build = operatingSystem.build;
        this.kernelVersion = operatingSystem.kernelVersion;
        this.rooted = operatingSystem.rooted;
        this.unknown = CollectionUtils.newConcurrentHashMap(operatingSystem.unknown);
    }
    
    @Nullable
    public String getName() {
        return this.name;
    }
    
    public void setName(@Nullable final String name) {
        this.name = name;
    }
    
    @Nullable
    public String getVersion() {
        return this.version;
    }
    
    public void setVersion(@Nullable final String version) {
        this.version = version;
    }
    
    @Nullable
    public String getRawDescription() {
        return this.rawDescription;
    }
    
    public void setRawDescription(@Nullable final String rawDescription) {
        this.rawDescription = rawDescription;
    }
    
    @Nullable
    public String getBuild() {
        return this.build;
    }
    
    public void setBuild(@Nullable final String build) {
        this.build = build;
    }
    
    @Nullable
    public String getKernelVersion() {
        return this.kernelVersion;
    }
    
    public void setKernelVersion(@Nullable final String kernelVersion) {
        this.kernelVersion = kernelVersion;
    }
    
    @Nullable
    public Boolean isRooted() {
        return this.rooted;
    }
    
    public void setRooted(@Nullable final Boolean rooted) {
        this.rooted = rooted;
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
