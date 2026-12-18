/*
 * Decompiled with CFR 0.152.
 */
package io.netty.util.internal;

final class NativeLibraryUtil {
    private static transient /* synthetic */ String eFLiDeAeWC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void loadLibrary(String libName, boolean absolute) {
        if (absolute) {
            System.load(libName);
        } else {
            System.loadLibrary(libName);
        }
    }

    private NativeLibraryUtil() {
    }
}

