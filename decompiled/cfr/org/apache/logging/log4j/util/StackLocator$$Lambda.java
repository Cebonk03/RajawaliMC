/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.util;

import java.util.function.Function;

final class StackLocator$$Lambda
implements Function {
    private static transient /* synthetic */ String jAZHFsJItd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StackLocator$$Lambda() {
    }

    public Object apply(Object object) {
        return ((StackWalker.StackFrame)object).getDeclaringClass();
    }
}

