package io.papermc.paper.plugin.provider.type.spigot;

import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.provider.PluginProvider;
import io.papermc.paper.plugin.provider.configuration.LoadOrderConfiguration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.bukkit.plugin.PluginDescriptionFile;
import org.jetbrains.annotations.NotNull;

public class SpigotLoadOrderConfiguration implements LoadOrderConfiguration {
   private final PluginDescriptionFile meta;
   private final List<String> loadBefore;
   private final List<String> loadAfter;

   public SpigotLoadOrderConfiguration(SpigotPluginProvider spigotPluginProvider, Map<String, PluginProvider<?>> toLoad) {
      this.meta = spigotPluginProvider.getMeta();
      this.loadBefore = this.meta.getLoadBeforePlugins();
      this.loadAfter = new ArrayList<>();
      this.loadAfter.addAll(this.meta.getDepend());
      this.loadAfter.addAll(this.meta.getSoftDepend());

      for (String loadBefore : this.loadBefore) {
         this.loadAfter.remove(loadBefore);
      }

      Iterator<String> iterators = this.loadAfter.iterator();

      while (iterators.hasNext()) {
         String loadAfter = iterators.next();
         PluginProvider<?> provider = toLoad.get(loadAfter);
         if (provider != null) {
            PluginMeta configuration = provider.getMeta();
            Set<String> dependencies = new HashSet<>();
            dependencies.addAll(configuration.getPluginDependencies());
            dependencies.addAll(configuration.getPluginSoftDependencies());
            if (configuration.getName().equals(this.meta.getName()) || dependencies.contains(this.meta.getName())) {
               iterators.remove();
            }
         }
      }
   }

   @NotNull
   @Override
   public List<String> getLoadBefore() {
      return this.loadBefore;
   }

   @NotNull
   @Override
   public List<String> getLoadAfter() {
      return this.loadAfter;
   }

   @NotNull
   @Override
   public PluginMeta getMeta() {
      return this.meta;
   }
}
