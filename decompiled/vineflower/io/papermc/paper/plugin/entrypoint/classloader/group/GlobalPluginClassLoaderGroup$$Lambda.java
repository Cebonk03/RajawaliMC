package io.papermc.paper.plugin.entrypoint.classloader.group;

import io.papermc.paper.plugin.provider.classloader.ClassLoaderAccess;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;

// $VF: synthetic class
final class GlobalPluginClassLoaderGroup$$Lambda implements ClassLoaderAccess {
   private GlobalPluginClassLoaderGroup$$Lambda() {
   }

   @Override
   public boolean canAccess(ConfiguredPluginClassLoader var1) {
      return GlobalPluginClassLoaderGroup.lambda$getAccess$0(var1);
   }
}
