/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.status;

import java.util.function.Consumer;
import org.apache.logging.log4j.status.StatusData;
import org.apache.logging.log4j.status.StatusListener;
import org.apache.logging.log4j.status.StatusLogger;

final class StatusLogger$$Lambda
implements Consumer {
    private final StatusLogger arg$1;
    private final StatusData arg$2;
    private static transient /* synthetic */ String qNQaYrznvZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StatusLogger$$Lambda(StatusLogger statusLogger, StatusData statusData) {
        this.arg$1 = statusLogger;
        this.arg$2 = statusData;
    }

    public void accept(Object object) {
        this.arg$1.lambda$notifyListeners$0(this.arg$2, (StatusListener)object);
    }
}

