/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin;

import io.papermc.paper.plugin.PluginInitializerManager;
import io.papermc.paper.plugin.provider.PluginProvider;
import java.util.Set;
import java.util.function.Consumer;

final class PluginInitializerManager$$Lambda
implements Consumer {
    private final Set arg$1;
    private final Set arg$2;
    private static transient /* synthetic */ String qzmePKRlVq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PluginInitializerManager$$Lambda(Set set, Set set2) {
        this.arg$1 = set;
        this.arg$2 = set2;
    }

    public void accept(Object object) {
        PluginInitializerManager.lambda$load$1(this.arg$1, this.arg$2, (PluginProvider)object);
    }
}

