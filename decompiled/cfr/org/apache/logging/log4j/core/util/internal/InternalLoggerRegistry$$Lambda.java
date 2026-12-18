/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.util.internal;

import java.lang.ref.WeakReference;
import java.util.function.Function;
import org.apache.logging.log4j.core.util.internal.InternalLoggerRegistry;

final class InternalLoggerRegistry$$Lambda
implements Function {
    private static transient /* synthetic */ String lAIlHYFNJK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private InternalLoggerRegistry$$Lambda() {
    }

    public Object apply(Object object) {
        return InternalLoggerRegistry.lambda$getLoggers$2((WeakReference)object);
    }
}

