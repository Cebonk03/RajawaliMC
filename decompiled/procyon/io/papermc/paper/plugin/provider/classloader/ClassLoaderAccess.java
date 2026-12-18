// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.classloader;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
public interface ClassLoaderAccess
{
    boolean canAccess(final ConfiguredPluginClassLoader p0);
}
