/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.pattern;

import org.apache.logging.log4j.core.impl.ThrowableFormatOptions;
import org.apache.logging.log4j.core.pattern.ThrowableStackTraceRenderer;

class ThrowableStackTraceRendererFactory {
    static final ThrowableStackTraceRendererFactory INSTANCE = new ThrowableStackTraceRendererFactory();
    private static transient /* synthetic */ String LbWHrsrySu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    ThrowableStackTraceRendererFactory() {
    }

    ThrowableStackTraceRenderer<?> createStackTraceRenderer(ThrowableFormatOptions options) {
        return new ThrowableStackTraceRenderer(options.getIgnorePackages(), options.getLines());
    }
}

