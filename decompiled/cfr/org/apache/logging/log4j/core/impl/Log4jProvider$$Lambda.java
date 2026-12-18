/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.impl;

import java.util.function.Supplier;
import org.apache.logging.log4j.core.impl.Log4jProvider;

final class Log4jProvider$$Lambda
implements Supplier {
    private final Log4jProvider arg$1;
    private static transient /* synthetic */ String afwfGZWLzs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Log4jProvider$$Lambda(Log4jProvider log4jProvider) {
        this.arg$1 = log4jProvider;
    }

    public Object get() {
        return this.arg$1.createThreadContextMap();
    }
}

