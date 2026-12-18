/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.util;

import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class Platform {
    private static boolean isAndroid;
    private static transient /* synthetic */ String mbfmjFQzSa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static boolean isAndroid() {
        return isAndroid;
    }

    public static boolean isJvm() {
        return !isAndroid;
    }

    static {
        try {
            isAndroid = "The Android Project".equals(System.getProperty("java.vendor"));
        }
        catch (Exception e) {
            isAndroid = false;
        }
    }
}

