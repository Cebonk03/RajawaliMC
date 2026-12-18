/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.entrypoint.strategy;

import io.papermc.paper.plugin.provider.PluginProvider;
import io.papermc.paper.plugin.provider.entrypoint.DependencyContext;

public interface ProviderConfiguration<T> {
    public void applyContext(PluginProvider<T> var1, DependencyContext var2);

    public boolean load(PluginProvider<T> var1, T var2);

    default public boolean preloadProvider(PluginProvider<T> provider) {
        return true;
    }

    default public void onGenericError(PluginProvider<T> provider) {
    }
}

