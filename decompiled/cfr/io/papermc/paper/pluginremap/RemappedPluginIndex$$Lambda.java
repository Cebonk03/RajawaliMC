/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.pluginremap;

import io.papermc.paper.pluginremap.RemappedPluginIndex;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

final class RemappedPluginIndex$$Lambda
implements Predicate {
    private final List arg$1;
    private final Function arg$2;
    private static transient /* synthetic */ String pNbprMgcCv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RemappedPluginIndex$$Lambda(List list, Function function) {
        this.arg$1 = list;
        this.arg$2 = function;
    }

    public boolean test(Object object) {
        return RemappedPluginIndex.lambda$getAllIfPresent$3(this.arg$1, this.arg$2, (String)object);
    }
}

