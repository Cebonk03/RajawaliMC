package io.papermc.paper.plugin.entrypoint.classloader.group;

import io.papermc.paper.plugin.provider.classloader.ClassLoaderAccess;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import io.papermc.paper.plugin.provider.classloader.PluginClassLoaderGroup;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public class SingletonPluginClassLoaderGroup implements PluginClassLoaderGroup {
   private final ConfiguredPluginClassLoader configuredPluginClassLoader;
   private final SingletonPluginClassLoaderGroup.Access access;

   public SingletonPluginClassLoaderGroup(ConfiguredPluginClassLoader configuredPluginClassLoader) {
      this.configuredPluginClassLoader = configuredPluginClassLoader;
      this.access = new SingletonPluginClassLoaderGroup.Access();
   }

   @Nullable
   @Override
   public Class<?> getClassByName(String name, boolean resolve, ConfiguredPluginClassLoader requester) {
      try {
         return this.configuredPluginClassLoader.loadClass(name, resolve, false, true);
      } catch (ClassNotFoundException var5) {
         return null;
      }
   }

   @Override
   public void remove(ConfiguredPluginClassLoader configuredPluginClassLoader) {
   }

   @Override
   public void add(ConfiguredPluginClassLoader configuredPluginClassLoader) {
   }

   @Override
   public ClassLoaderAccess getAccess() {
      return this.access;
   }

   @Override
   public String toString() {
      return "SingletonPluginClassLoaderGroup{configuredPluginClassLoader=" + this.configuredPluginClassLoader + ", access=" + this.access + "}";
   }

   @Internal
   private class Access implements ClassLoaderAccess {
      @Override
      public boolean canAccess(ConfiguredPluginClassLoader classLoader) {
         return SingletonPluginClassLoaderGroup.this.configuredPluginClassLoader == classLoader;
      }
   }
}
