// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.util;

import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class Platform
{
    private static boolean isAndroid;
    
    public static boolean isAndroid() {
        return Platform.isAndroid;
    }
    
    public static boolean isJvm() {
        return !Platform.isAndroid;
    }
    
    static {
        try {
            Platform.isAndroid = "The Android Project".equals(System.getProperty("java.vendor"));
        }
        catch (final Exception e) {
            Platform.isAndroid = false;
        }
    }
}
