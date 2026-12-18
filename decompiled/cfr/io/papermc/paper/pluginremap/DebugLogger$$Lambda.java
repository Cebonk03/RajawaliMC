/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.pluginremap;

import java.io.PrintWriter;
import java.util.function.Consumer;

final class DebugLogger$$Lambda
implements Consumer {
    private static transient /* synthetic */ String cDzLoVSRkg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DebugLogger$$Lambda() {
    }

    public void accept(Object object) {
        ((PrintWriter)object).close();
    }
}

