/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.manager;

import io.papermc.paper.plugin.manager.PaperPluginInstanceManager;
import java.nio.file.Path;
import java.util.function.Function;

final class PaperPluginInstanceManager$$Lambda
implements Function {
    private final String arg$1;
    private static transient /* synthetic */ String OfyIRtHPmd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PaperPluginInstanceManager$$Lambda(String string) {
        this.arg$1 = string;
    }

    public Object apply(Object object) {
        return PaperPluginInstanceManager.lambda$static$0(this.arg$1, (Path)object);
    }
}

