/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.pattern;

import java.util.function.Function;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.pattern.ThrowablePatternConverter;

final class ThrowablePatternConverter$$Lambda
implements Function {
    private final String arg$1;
    private static transient /* synthetic */ String tSnCTxvTOR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ThrowablePatternConverter$$Lambda(String string) {
        this.arg$1 = string;
    }

    public Object apply(Object object) {
        return ThrowablePatternConverter.lambda$createEffectiveLineSeparator$1(this.arg$1, (LogEvent)object);
    }
}

