/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.util;

import java.net.InetAddress;
import java.util.function.Function;

final class NetUtils$$Lambda
implements Function {
    private static transient /* synthetic */ String XcYowQqDHG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NetUtils$$Lambda() {
    }

    public Object apply(Object object) {
        return ((InetAddress)object).getHostName();
    }
}

