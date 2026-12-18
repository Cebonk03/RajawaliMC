package io.papermc.paper.plugin.entrypoint.classloader.group;

import io.papermc.paper.plugin.provider.classloader.ClassLoaderAccess;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import java.util.ArrayList;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public class DependencyBasedPluginClassLoaderGroup extends SimpleListPluginClassLoaderGroup {
   private final GlobalPluginClassLoaderGroup globalPluginClassLoaderGroup;
   private final ClassLoaderAccess access;

   public DependencyBasedPluginClassLoaderGroup(GlobalPluginClassLoaderGroup globalPluginClassLoaderGroup, ClassLoaderAccess access) {
      super(new ArrayList<>());
      this.access = access;
      this.globalPluginClassLoaderGroup = globalPluginClassLoaderGroup;
   }

   public void populateDependencies() {
      super.classloaders.clear();

      for (ConfiguredPluginClassLoader configuredPluginClassLoader : this.globalPluginClassLoaderGroup.getClassLoaders()) {
         if (this.access.canAccess(configuredPluginClassLoader)) {
            super.classloaders.add(configuredPluginClassLoader);
         }
      }
   }

   @Override
   public ClassLoaderAccess getAccess() {
      return this.access;
   }

   @Override
   public String toString() {
      return "DependencyBasedPluginClassLoaderGroup{globalPluginClassLoaderGroup="
         + this.globalPluginClassLoaderGroup
         + ", access="
         + this.access
         + ", classloaders="
         + super.classloaders
         + "}";
   }
}
