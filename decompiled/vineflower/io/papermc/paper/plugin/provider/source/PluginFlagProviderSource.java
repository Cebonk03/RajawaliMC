package io.papermc.paper.plugin.provider.source;

import com.mojang.logging.LogUtils;
import io.papermc.paper.plugin.PluginInitializerManager;
import io.papermc.paper.plugin.entrypoint.EntrypointHandler;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;

public class PluginFlagProviderSource implements ProviderSource<List<Path>, List<Path>> {
   public static final PluginFlagProviderSource INSTANCE = new PluginFlagProviderSource();
   private static final FileProviderSource FILE_PROVIDER_SOURCE = new FileProviderSource(
      xva$0 -> "File '%s' specified through 'add-plugin' argument".formatted(xva$0), false
   );
   private static final Logger LOGGER = LogUtils.getClassLogger();

   public List<Path> prepareContext(List<Path> context) {
      List<Path> files = new ArrayList<>();

      for (Path path : context) {
         try {
            files.add(FILE_PROVIDER_SOURCE.prepareContext(path));
         } catch (Exception e) {
            LOGGER.error("Error preparing plugin context: " + e.getMessage(), e);
         }
      }

      return PluginInitializerManager.instance().pluginRemapper != null && !files.isEmpty()
         ? PluginInitializerManager.instance().pluginRemapper.rewriteExtraPlugins(files)
         : files;
   }

   public void registerProviders(EntrypointHandler entrypointHandler, List<Path> context) {
      for (Path path : context) {
         try {
            FILE_PROVIDER_SOURCE.registerProviders(entrypointHandler, path);
         } catch (Exception e) {
            LOGGER.error("Error loading plugin: " + e.getMessage(), e);
         }
      }
   }
}
