/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.util.internal.instant;

import java.util.function.Supplier;
import org.apache.logging.log4j.core.util.internal.instant.InstantPatternThreadLocalCachedFormatter;

final class InstantPatternThreadLocalCachedFormatter$$Lambda
implements Supplier {
    private static transient /* synthetic */ String TOKMJuNofE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private InstantPatternThreadLocalCachedFormatter$$Lambda() {
    }

    public Object get() {
        return InstantPatternThreadLocalCachedFormatter.createEpochInstantAndBuffer();
    }
}

