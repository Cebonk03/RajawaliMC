/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.util;

import org.apache.logging.log4j.util.InternalApi;

@InternalApi
public final class Cast {
    private static transient /* synthetic */ String dMXYZAPDWv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static <T> T cast(Object o) {
        if (o == null) {
            return null;
        }
        Object t = o;
        return (T)t;
    }

    private Cast() {
    }
}

