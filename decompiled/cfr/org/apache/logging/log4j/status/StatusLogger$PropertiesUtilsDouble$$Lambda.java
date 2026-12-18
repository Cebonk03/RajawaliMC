/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.status;

import java.util.Map;
import java.util.function.BiConsumer;
import org.apache.logging.log4j.status.StatusLogger;

final class StatusLogger$PropertiesUtilsDouble$$Lambda
implements BiConsumer {
    private final Map arg$1;
    private static transient /* synthetic */ String SzdtEINVfe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StatusLogger$PropertiesUtilsDouble$$Lambda(Map map) {
        this.arg$1 = map;
    }

    public void accept(Object object, Object object2) {
        StatusLogger.PropertiesUtilsDouble.lambda$normalizeProperties$0(this.arg$1, object, object2);
    }
}

