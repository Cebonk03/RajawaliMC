/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.util;

import java.util.ServiceLoader;

final class Services0 {
    private static transient /* synthetic */ String LGPMVZYIwJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Services0() {
    }

    static <S> ServiceLoader<S> loader(Class<S> type) {
        return ServiceLoader.load(type, type.getClassLoader());
    }
}

