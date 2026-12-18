/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.selector;

import java.util.function.Function;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.selector.ClassLoaderContextSelector;

final class ClassLoaderContextSelector$$Lambda
implements Function {
    private final LoggerContext arg$1;
    private static transient /* synthetic */ String RVZYRkIewY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ClassLoaderContextSelector$$Lambda(LoggerContext loggerContext) {
        this.arg$1 = loggerContext;
    }

    public Object apply(Object object) {
        return ClassLoaderContextSelector.lambda$locateContext$1(this.arg$1, (String)object);
    }
}

