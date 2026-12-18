// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider;

import java.util.List;
import io.papermc.paper.plugin.provider.entrypoint.DependencyContext;
import io.papermc.paper.plugin.provider.configuration.LoadOrderConfiguration;
import java.util.Map;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import io.papermc.paper.plugin.configuration.PluginMeta;
import java.util.jar.JarFile;
import org.jetbrains.annotations.NotNull;
import java.nio.file.Path;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public interface PluginProvider<T>
{
    @NotNull
    Path getSource();
    
    default Path getFileName() {
        return this.getSource().getFileName();
    }
    
    default Path getParentSource() {
        return this.getSource().getParent();
    }
    
    JarFile file();
    
    T createInstance();
    
    PluginMeta getMeta();
    
    ComponentLogger getLogger();
    
    LoadOrderConfiguration createConfiguration(@NotNull final Map<String, PluginProvider<?>> p0);
    
    List<String> validateDependencies(@NotNull final DependencyContext p0);
}
