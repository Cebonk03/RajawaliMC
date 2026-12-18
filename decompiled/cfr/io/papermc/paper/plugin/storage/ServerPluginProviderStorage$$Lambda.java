/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.storage;

import io.papermc.paper.plugin.provider.PluginProvider;
import io.papermc.paper.plugin.storage.ServerPluginProviderStorage;
import java.util.function.Predicate;

final class ServerPluginProviderStorage$$Lambda
implements Predicate {
    private static transient /* synthetic */ String LhuBmQAVXp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ServerPluginProviderStorage$$Lambda() {
    }

    public boolean test(Object object) {
        return ServerPluginProviderStorage.lambda$filterLoadingProviders$0((PluginProvider)object);
    }
}

