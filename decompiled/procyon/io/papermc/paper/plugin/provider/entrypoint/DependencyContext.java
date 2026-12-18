// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.entrypoint;

import io.papermc.paper.plugin.configuration.PluginMeta;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
public interface DependencyContext
{
    boolean isTransitiveDependency(final PluginMeta p0, final PluginMeta p1);
    
    boolean hasDependency(final String p0);
}
