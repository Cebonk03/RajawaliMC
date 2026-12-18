// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.type;

import java.util.jar.JarEntry;
import java.nio.file.Path;
import java.util.jar.JarFile;
import io.papermc.paper.plugin.configuration.PluginMeta;

public interface PluginTypeFactory<T, C extends PluginMeta>
{
    T build(final JarFile p0, final C p1, final Path p2) throws Exception;
    
    C create(final JarFile p0, final JarEntry p1) throws Exception;
}
