// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.manager;

import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredListener;
import java.util.Set;
import org.bukkit.event.Event;
import java.util.Map;
import org.bukkit.event.Listener;
import io.papermc.paper.plugin.configuration.PluginMeta;
import java.io.FileNotFoundException;
import io.papermc.paper.plugin.provider.type.PluginFileType;
import java.util.jar.JarFile;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.UnknownDependencyException;
import org.bukkit.plugin.InvalidDescriptionException;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import java.io.File;
import java.util.regex.Pattern;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.plugin.PluginLoader;

@ApiStatus.Internal
public class DummyBukkitPluginLoader implements PluginLoader
{
    private static final Pattern[] PATTERNS;
    
    @NotNull
    @Override
    public Plugin loadPlugin(@NotNull final File file) throws InvalidPluginException, UnknownDependencyException {
        try {
            return PaperPluginManagerImpl.getInstance().loadPlugin(file);
        }
        catch (final InvalidDescriptionException e) {
            throw new InvalidPluginException(e);
        }
    }
    
    @NotNull
    @Override
    public PluginDescriptionFile getPluginDescription(@NotNull final File file) throws InvalidDescriptionException {
        try {
            final JarFile jar = new JarFile(file);
            try {
                final PluginFileType<?, ?> type = PluginFileType.guessType(jar);
                if (type == null) {
                    throw new InvalidDescriptionException(new FileNotFoundException("Jar does not contain plugin.yml"));
                }
                final PluginMeta meta = (PluginMeta)type.getConfig(jar);
                if (meta instanceof PluginDescriptionFile) {
                    final PluginDescriptionFile pluginDescriptionFile2;
                    final PluginDescriptionFile pluginDescriptionFile = pluginDescriptionFile2 = (PluginDescriptionFile)meta;
                    jar.close();
                    return pluginDescriptionFile2;
                }
                throw new InvalidDescriptionException("Plugin type does not use plugin.yml. Cannot read file description.");
            }
            catch (final Throwable t) {
                try {
                    jar.close();
                }
                catch (final Throwable exception) {
                    t.addSuppressed(exception);
                }
                throw t;
            }
        }
        catch (final Exception e) {
            throw new InvalidDescriptionException(e);
        }
    }
    
    @NotNull
    @Override
    public Pattern[] getPluginFileFilters() {
        return DummyBukkitPluginLoader.PATTERNS;
    }
    
    @NotNull
    @Override
    public Map<Class<? extends Event>, Set<RegisteredListener>> createRegisteredListeners(@NotNull final Listener listener, @NotNull final Plugin plugin) {
        return PaperPluginManagerImpl.getInstance().paperEventManager.createRegisteredListeners(listener, plugin);
    }
    
    @Override
    public void enablePlugin(@NotNull final Plugin plugin) {
        Bukkit.getPluginManager().enablePlugin(plugin);
    }
    
    @Override
    public void disablePlugin(@NotNull final Plugin plugin) {
        Bukkit.getPluginManager().disablePlugin(plugin);
    }
    
    static {
        PATTERNS = new Pattern[0];
    }
}
