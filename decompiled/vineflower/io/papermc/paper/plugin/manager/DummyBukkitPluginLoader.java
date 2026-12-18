package io.papermc.paper.plugin.manager;

import io.papermc.paper.plugin.provider.type.PluginFileType;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarFile;
import java.util.regex.Pattern;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.Listener;
import org.bukkit.plugin.InvalidDescriptionException;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.PluginLoader;
import org.bukkit.plugin.RegisteredListener;
import org.bukkit.plugin.UnknownDependencyException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public class DummyBukkitPluginLoader implements PluginLoader {
   private static final Pattern[] PATTERNS = new Pattern[0];

   @NotNull
   @Override
   public Plugin loadPlugin(@NotNull File file) throws InvalidPluginException, UnknownDependencyException {
      try {
         return PaperPluginManagerImpl.getInstance().loadPlugin(file);
      } catch (InvalidDescriptionException e) {
         throw new InvalidPluginException(e);
      }
   }

   @NotNull
   @Override
   public PluginDescriptionFile getPluginDescription(@NotNull File file) throws InvalidDescriptionException {
      try (JarFile jar = new JarFile(file)) {
         PluginFileType<?, ?> type = PluginFileType.guessType(jar);
         if (type == null) {
            throw new InvalidDescriptionException(new FileNotFoundException("Jar does not contain plugin.yml"));
         } else if (!(type.getConfig(jar) instanceof PluginDescriptionFile pluginDescriptionFile)) {
            throw new InvalidDescriptionException("Plugin type does not use plugin.yml. Cannot read file description.");
         } else {
            return pluginDescriptionFile;
         }
      } catch (Exception e) {
         throw new InvalidDescriptionException(e);
      }
   }

   @NotNull
   @Override
   public Pattern[] getPluginFileFilters() {
      return PATTERNS;
   }

   @NotNull
   @Override
   public Map<Class<? extends Event>, Set<RegisteredListener>> createRegisteredListeners(@NotNull Listener listener, @NotNull Plugin plugin) {
      return PaperPluginManagerImpl.getInstance().paperEventManager.createRegisteredListeners(listener, plugin);
   }

   @Override
   public void enablePlugin(@NotNull Plugin plugin) {
      Bukkit.getPluginManager().enablePlugin(plugin);
   }

   @Override
   public void disablePlugin(@NotNull Plugin plugin) {
      Bukkit.getPluginManager().disablePlugin(plugin);
   }
}
