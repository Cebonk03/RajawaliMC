/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.config.plugins.util;

import org.apache.logging.log4j.core.config.plugins.util.PluginRegistry;
import org.apache.logging.log4j.util.Supplier;

final class PluginRegistry$$Lambda
implements Supplier {
    private final long arg$1;
    private final int arg$2;
    private final ClassLoader arg$3;
    private static transient /* synthetic */ String aeuIMTEZns = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PluginRegistry$$Lambda(long l, int n, ClassLoader classLoader) {
        this.arg$1 = l;
        this.arg$2 = n;
        this.arg$3 = classLoader;
    }

    @Override
    public Object get() {
        return PluginRegistry.lambda$decodeCacheFiles$0(this.arg$1, this.arg$2, this.arg$3);
    }
}

