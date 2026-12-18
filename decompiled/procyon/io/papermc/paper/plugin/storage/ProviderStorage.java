// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.storage;

import io.papermc.paper.plugin.entrypoint.dependency.MetaDependencyTree;
import io.papermc.paper.plugin.provider.PluginProvider;

public interface ProviderStorage<T>
{
    void register(final PluginProvider<T> p0);
    
    MetaDependencyTree createDependencyTree();
    
    void enter();
    
    Iterable<PluginProvider<T>> getRegisteredProviders();
}
