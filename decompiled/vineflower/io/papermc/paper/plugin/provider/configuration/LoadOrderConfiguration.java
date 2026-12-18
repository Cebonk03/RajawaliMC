package io.papermc.paper.plugin.provider.configuration;

import io.papermc.paper.plugin.configuration.PluginMeta;
import java.util.List;
import org.jetbrains.annotations.NotNull;

public interface LoadOrderConfiguration {
   @NotNull
   List<String> getLoadBefore();

   @NotNull
   List<String> getLoadAfter();

   @NotNull
   PluginMeta getMeta();
}
