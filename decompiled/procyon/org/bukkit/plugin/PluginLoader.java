// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin;

import java.util.Set;
import org.bukkit.event.Event;
import java.util.Map;
import org.bukkit.event.Listener;
import java.util.regex.Pattern;
import org.jetbrains.annotations.NotNull;
import java.io.File;

@Deprecated(forRemoval = true)
public interface PluginLoader
{
    @NotNull
    Plugin loadPlugin(@NotNull final File p0) throws InvalidPluginException, UnknownDependencyException;
    
    @NotNull
    PluginDescriptionFile getPluginDescription(@NotNull final File p0) throws InvalidDescriptionException;
    
    @NotNull
    Pattern[] getPluginFileFilters();
    
    @NotNull
    Map<Class<? extends Event>, Set<RegisteredListener>> createRegisteredListeners(@NotNull final Listener p0, @NotNull final Plugin p1);
    
    void enablePlugin(@NotNull final Plugin p0);
    
    void disablePlugin(@NotNull final Plugin p0);
}
