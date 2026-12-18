/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.protocol;

import io.sentry.IUnknownPropertiesConsumer;
import io.sentry.protocol.DebugImage;
import io.sentry.protocol.SdkInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DebugMeta
implements IUnknownPropertiesConsumer {
    @Nullable
    private SdkInfo sdkInfo;
    @Nullable
    private List<DebugImage> images;
    @Nullable
    private Map<String, Object> unknown;
    private static transient /* synthetic */ String gKvvLHZNlX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Nullable
    public List<DebugImage> getImages() {
        return this.images;
    }

    public void setImages(@Nullable List<DebugImage> images) {
        this.images = images != null ? new ArrayList<DebugImage>(images) : null;
    }

    @Nullable
    public SdkInfo getSdkInfo() {
        return this.sdkInfo;
    }

    public void setSdkInfo(@Nullable SdkInfo sdkInfo) {
        this.sdkInfo = sdkInfo;
    }

    @Override
    @ApiStatus.Internal
    public void acceptUnknownProperties(@NotNull Map<String, Object> unknown) {
        this.unknown = unknown;
    }
}

