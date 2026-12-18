// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.strategy;

import io.papermc.paper.plugin.provider.entrypoint.DependencyContext;
import io.papermc.paper.plugin.provider.PluginProvider;

public interface ProviderConfiguration<T>
{
    void applyContext(final PluginProvider<T> p0, final DependencyContext p1);
    
    boolean load(final PluginProvider<T> p0, final T p1);
    
    default boolean preloadProvider(final PluginProvider<T> provider) {
        return true;
    }
    
    default void onGenericError(final PluginProvider<T> provider) {
    }
}
