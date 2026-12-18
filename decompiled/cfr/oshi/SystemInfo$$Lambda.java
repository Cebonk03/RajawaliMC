/*
 * Decompiled with CFR 0.152.
 */
package oshi;

import java.util.function.Supplier;
import oshi.SystemInfo;

final class SystemInfo$$Lambda
implements Supplier {
    private static transient /* synthetic */ String KtqDhDHeDh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SystemInfo$$Lambda() {
    }

    public Object get() {
        return SystemInfo.createHardware();
    }
}

