// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.util;

import java.util.Locale;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class StringUtils
{
    private StringUtils() {
    }
    
    @Nullable
    public static String getStringAfterDot(@Nullable final String str) {
        if (str == null) {
            return null;
        }
        final int lastDotIndex = str.lastIndexOf(".");
        if (lastDotIndex >= 0 && str.length() > lastDotIndex + 1) {
            return str.substring(lastDotIndex + 1);
        }
        return str;
    }
    
    @Nullable
    public static String capitalize(@Nullable final String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase(Locale.ROOT) + str.substring(1).toLowerCase(Locale.ROOT);
    }
    
    @Nullable
    public static String removeSurrounding(@Nullable final String str, @Nullable final String delimiter) {
        if (str != null && delimiter != null && str.startsWith(delimiter) && str.endsWith(delimiter)) {
            return str.substring(delimiter.length(), str.length() - delimiter.length());
        }
        return str;
    }
}
