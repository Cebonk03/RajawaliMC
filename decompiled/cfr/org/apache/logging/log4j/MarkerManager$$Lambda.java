/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j;

import java.util.function.Function;
import org.apache.logging.log4j.MarkerManager;

final class MarkerManager$$Lambda
implements Function {
    private static transient /* synthetic */ String mjPnYqKBXY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MarkerManager$$Lambda() {
    }

    public Object apply(Object object) {
        return new MarkerManager.Log4jMarker((String)object);
    }
}

