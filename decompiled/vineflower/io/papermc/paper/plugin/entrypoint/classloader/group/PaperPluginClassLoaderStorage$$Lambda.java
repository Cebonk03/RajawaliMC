package io.papermc.paper.plugin.entrypoint.classloader.group;

import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import java.util.function.Predicate;
import org.bukkit.plugin.java.PluginClassLoader;

// $VF: synthetic class
final class PaperPluginClassLoaderStorage$$Lambda implements Predicate {
   private final PluginClassLoader arg$1;

   private PaperPluginClassLoaderStorage$$Lambda(PluginClassLoader var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return PaperPluginClassLoaderStorage.lambda$registerSpigotGroup$0(this.arg$1, (ConfiguredPluginClassLoader)var1);
   }
}
