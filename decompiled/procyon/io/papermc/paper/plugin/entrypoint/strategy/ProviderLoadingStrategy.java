// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.strategy;

import io.papermc.paper.plugin.entrypoint.dependency.MetaDependencyTree;
import io.papermc.paper.plugin.provider.PluginProvider;
import java.util.List;

public interface ProviderLoadingStrategy<P>
{
    List<ProviderPair<P>> loadProviders(final List<PluginProvider<P>> p0, final MetaDependencyTree p1);
    
    record ProviderPair<P>(PluginProvider<P> provider, P provided) {}
}
