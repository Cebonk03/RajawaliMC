/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.storage;

import io.papermc.paper.plugin.entrypoint.dependency.MetaDependencyTree;
import io.papermc.paper.plugin.provider.PluginProvider;

public interface ProviderStorage<T> {
    public void register(PluginProvider<T> var1);

    public MetaDependencyTree createDependencyTree();

    public void enter();

    public Iterable<PluginProvider<T>> getRegisteredProviders();
}

