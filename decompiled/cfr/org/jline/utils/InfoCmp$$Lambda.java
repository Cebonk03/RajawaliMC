/*
 * Decompiled with CFR 0.152.
 */
package org.jline.utils;

import java.util.Map;
import java.util.function.Consumer;
import org.jline.utils.InfoCmp;

final class InfoCmp$$Lambda
implements Consumer {
    private final Map arg$1;
    private static transient /* synthetic */ String JJupkxXcIp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private InfoCmp$$Lambda(Map map) {
        this.arg$1 = map;
    }

    public void accept(Object object) {
        InfoCmp.lambda$getCapabilitiesByName$2(this.arg$1, (String)object);
    }
}

