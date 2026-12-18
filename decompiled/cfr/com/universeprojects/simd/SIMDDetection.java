/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.simd;

import com.universeprojects.simd.SIMDChecker;

@Deprecated
public class SIMDDetection {
    public static boolean isEnabled = false;
    public static boolean testRun = false;
    private static transient /* synthetic */ String GXvIkKAQGv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated
    public static boolean canEnable() {
        try {
            return SIMDChecker.canEnable();
        }
        catch (Exception | NoClassDefFoundError ignored) {
            return false;
        }
    }
}

