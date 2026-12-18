/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.pattern;

import java.util.function.Function;
import org.apache.logging.log4j.core.pattern.ThrowablePropertyRendererFactory;
import org.apache.logging.log4j.core.pattern.ThrowableRenderer;

final class ThrowablePropertyRendererFactory$$Lambda
implements ThrowableRenderer {
    private final Function arg$1;
    private static transient /* synthetic */ String coOjhJRAhA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ThrowablePropertyRendererFactory$$Lambda(Function function) {
        this.arg$1 = function;
    }

    @Override
    public void renderThrowable(StringBuilder stringBuilder, Throwable throwable, String string) {
        ThrowablePropertyRendererFactory.lambda$createFileNameRenderer$6(this.arg$1, stringBuilder, throwable, string);
    }
}

