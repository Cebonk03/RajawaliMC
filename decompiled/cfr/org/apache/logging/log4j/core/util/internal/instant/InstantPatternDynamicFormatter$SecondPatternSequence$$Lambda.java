/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.util.internal.instant;

import org.apache.logging.log4j.core.time.Instant;
import org.apache.logging.log4j.core.util.internal.instant.InstantPatternDynamicFormatter;
import org.apache.logging.log4j.util.BiConsumer;

final class InstantPatternDynamicFormatter$SecondPatternSequence$$Lambda
implements BiConsumer {
    private final InstantPatternDynamicFormatter.SecondPatternSequence arg$1;
    private static transient /* synthetic */ String XKMjypmmab = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private InstantPatternDynamicFormatter$SecondPatternSequence$$Lambda(InstantPatternDynamicFormatter.SecondPatternSequence secondPatternSequence) {
        this.arg$1 = secondPatternSequence;
    }

    @Override
    public void accept(Object object, Object object2) {
        this.arg$1.formatFractionalDigits((StringBuilder)object, (Instant)object2);
    }
}

