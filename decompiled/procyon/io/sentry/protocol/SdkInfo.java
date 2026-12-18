// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.protocol;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import io.sentry.IUnknownPropertiesConsumer;

public final class SdkInfo implements IUnknownPropertiesConsumer
{
    @Nullable
    private String sdkName;
    @Nullable
    private Integer versionMajor;
    @Nullable
    private Integer versionMinor;
    @Nullable
    private Integer versionPatchlevel;
    @Nullable
    private Map<String, Object> unknown;
    
    @Nullable
    public String getSdkName() {
        return this.sdkName;
    }
    
    public void setSdkName(@Nullable final String sdkName) {
        this.sdkName = sdkName;
    }
    
    @Nullable
    public Integer getVersionMajor() {
        return this.versionMajor;
    }
    
    public void setVersionMajor(@Nullable final Integer versionMajor) {
        this.versionMajor = versionMajor;
    }
    
    @Nullable
    public Integer getVersionMinor() {
        return this.versionMinor;
    }
    
    public void setVersionMinor(@Nullable final Integer versionMinor) {
        this.versionMinor = versionMinor;
    }
    
    @Nullable
    public Integer getVersionPatchlevel() {
        return this.versionPatchlevel;
    }
    
    public void setVersionPatchlevel(@Nullable final Integer versionPatchlevel) {
        this.versionPatchlevel = versionPatchlevel;
    }
    
    @ApiStatus.Internal
    @Override
    public void acceptUnknownProperties(@NotNull final Map<String, Object> unknown) {
        this.unknown = unknown;
    }
}
