// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.bootstrap;

import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import java.nio.file.Path;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface PluginProviderContext
{
    PluginMeta getConfiguration();
    
    Path getDataDirectory();
    
    ComponentLogger getLogger();
    
    Path getPluginSource();
}
