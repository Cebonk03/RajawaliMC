package io.papermc.paper.plugin.provider.type.spigot;

import io.papermc.paper.plugin.entrypoint.classloader.BytecodeModifyingURLClassLoader;
import java.net.URL;
import java.util.function.BiFunction;

// $VF: synthetic class
final class SpigotPluginProviderFactory$$Lambda implements BiFunction {
   private SpigotPluginProviderFactory$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new BytecodeModifyingURLClassLoader((URL[])var1, (ClassLoader)var2);
   }
}
