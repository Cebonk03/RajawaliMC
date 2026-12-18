// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.util;

import io.sentry.hints.ApplyScopeData;
import io.sentry.hints.Cached;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class ApplyScopeUtils
{
    private ApplyScopeUtils() {
    }
    
    public static boolean shouldApplyScopeData(@Nullable final Object hint) {
        return !(hint instanceof Cached) || hint instanceof ApplyScopeData;
    }
}
