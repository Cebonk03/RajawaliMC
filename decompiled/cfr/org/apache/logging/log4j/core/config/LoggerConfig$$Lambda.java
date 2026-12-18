/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.config;

import java.util.function.Supplier;
import org.apache.logging.log4j.core.config.LoggerConfig;

final class LoggerConfig$$Lambda
implements Supplier {
    private static transient /* synthetic */ String RSQBEsZBNj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LoggerConfig$$Lambda() {
    }

    public Object get() {
        return LoggerConfig.createDefaultLogEventFactory();
    }
}

