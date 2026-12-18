/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.util;

import org.apache.logging.log4j.core.util.NanoClock;

public final class DummyNanoClock
implements NanoClock {
    private final long fixedNanoTime;
    private static transient /* synthetic */ String TPiLAcJmUM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public DummyNanoClock() {
        this(0L);
    }

    public DummyNanoClock(long fixedNanoTime) {
        this.fixedNanoTime = fixedNanoTime;
    }

    @Override
    public long nanoTime() {
        return this.fixedNanoTime;
    }
}

