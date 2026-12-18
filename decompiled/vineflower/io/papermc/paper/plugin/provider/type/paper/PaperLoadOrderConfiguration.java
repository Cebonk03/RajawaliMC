package io.papermc.paper.plugin.provider.type.paper;

import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.provider.configuration.LoadOrderConfiguration;
import io.papermc.paper.plugin.provider.configuration.PaperPluginMeta;
import java.util.List;
import org.jetbrains.annotations.NotNull;

public class PaperLoadOrderConfiguration implements LoadOrderConfiguration {
   private final PaperPluginMeta meta;
   private final List<String> loadBefore;
   private final List<String> loadAfter;

   public PaperLoadOrderConfiguration(PaperPluginMeta meta) {
      this.meta = meta;
      this.loadBefore = this.meta.getLoadBeforePlugins();
      this.loadAfter = this.meta.getLoadAfterPlugins();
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
