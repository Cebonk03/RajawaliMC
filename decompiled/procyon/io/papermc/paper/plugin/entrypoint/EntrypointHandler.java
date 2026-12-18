// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint;

import io.papermc.paper.plugin.provider.PluginProvider;

public interface EntrypointHandler
{
     <T> void register(final Entrypoint<T> p0, final PluginProvider<T> p1);
    
    void enter(final Entrypoint<?> p0);
}
