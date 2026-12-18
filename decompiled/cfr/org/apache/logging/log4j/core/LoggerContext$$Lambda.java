/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core;

import java.util.function.BiFunction;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.message.MessageFactory;

final class LoggerContext$$Lambda
implements BiFunction {
    private final LoggerContext arg$1;
    private static transient /* synthetic */ String qaqLttgyXX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LoggerContext$$Lambda(LoggerContext loggerContext) {
        this.arg$1 = loggerContext;
    }

    public Object apply(Object object, Object object2) {
        return this.arg$1.newInstance((String)object, (MessageFactory)object2);
    }
}

