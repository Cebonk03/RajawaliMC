/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft;

import org.slf4j.Logger;

public class DefaultUncaughtExceptionHandlerWithName
implements Thread.UncaughtExceptionHandler {
    private final Logger logger;
    private static transient /* synthetic */ String fIpdeJYPhr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public DefaultUncaughtExceptionHandlerWithName(Logger logger) {
        this.logger = logger;
    }

    @Override
    public void uncaughtException(Thread thread, Throwable exception) {
        this.logger.error("Caught previously unhandled exception :");
        this.logger.error(thread.getName(), exception);
    }
}

