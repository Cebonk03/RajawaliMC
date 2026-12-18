/*
 * Decompiled with CFR 0.152.
 */
package org.jline.utils;

import java.util.function.Supplier;
import java.util.logging.Level;
import org.jline.utils.Log;

final class Log$$Lambda
implements Supplier {
    private final Level arg$1;
    private final Object[] arg$2;
    private static transient /* synthetic */ String AnsfYGWpdG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Log$$Lambda(Level level, Object[] objectArray) {
        this.arg$1 = level;
        this.arg$2 = objectArray;
    }

    public Object get() {
        return Log.lambda$log$1(this.arg$1, this.arg$2);
    }
}

