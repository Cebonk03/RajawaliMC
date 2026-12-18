// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.protocol;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Map;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import io.sentry.IUnknownPropertiesConsumer;

public final class DebugMeta implements IUnknownPropertiesConsumer
{
    @Nullable
    private SdkInfo sdkInfo;
    @Nullable
    private List<DebugImage> images;
    @Nullable
    private Map<String, Object> unknown;
    
    @Nullable
    public List<DebugImage> getImages() {
        return this.images;
    }
    
    public void setImages(@Nullable final List<DebugImage> images) {
        this.images = ((images != null) ? new ArrayList<DebugImage>(images) : null);
    }
    
    @Nullable
    public SdkInfo getSdkInfo() {
        return this.sdkInfo;
    }
    
    public void setSdkInfo(@Nullable final SdkInfo sdkInfo) {
        this.sdkInfo = sdkInfo;
    }
    
    @ApiStatus.Internal
    @Override
    public void acceptUnknownProperties(@NotNull final Map<String, Object> unknown) {
        this.unknown = unknown;
    }
}
