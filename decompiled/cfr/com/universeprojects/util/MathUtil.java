/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util;

public final class MathUtil {
    private static transient /* synthetic */ String vcgJIcblQO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MathUtil() {
    }

    public static long getCoordinateKey(int x, int z) {
        return (long)z << 32 | (long)x & 0xFFFFFFFFL;
    }
}

