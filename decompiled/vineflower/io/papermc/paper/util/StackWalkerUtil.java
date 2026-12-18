package io.papermc.paper.util;

import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import java.lang.StackWalker.Option;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;

public class StackWalkerUtil {
   @Nullable
   public static JavaPlugin getFirstPluginCaller() {
      Optional<JavaPlugin> foundFrame = StackWalker.getInstance(Option.RETAIN_CLASS_REFERENCE).walk(stream -> stream.<JavaPlugin>map(frame -> {
         JavaPlugin plugin;
         if (frame.getDeclaringClass().getClassLoader() instanceof ConfiguredPluginClassLoader configuredPluginClassLoader) {
            plugin = configuredPluginClassLoader.getPlugin();
         } else {
            plugin = null;
         }

         return plugin;
      }).filter(Objects::nonNull).findFirst());
      return foundFrame.orElse(null);
   }
}
