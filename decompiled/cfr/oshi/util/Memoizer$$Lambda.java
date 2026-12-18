/*
 * Decompiled with CFR 0.152.
 */
package oshi.util;

import java.util.function.Supplier;
import oshi.util.Memoizer;

final class Memoizer$$Lambda
implements Supplier {
    private static transient /* synthetic */ String ddftGxLdMT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Memoizer$$Lambda() {
    }

    public Object get() {
        return Memoizer.queryExpirationConfig();
    }
}

