package io.papermc.paper.plugin.provider.source;

import com.mojang.logging.LogUtils;
import io.papermc.paper.SparksFly;
import io.papermc.paper.plugin.PluginInitializerManager;
import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.entrypoint.EntrypointHandler;
import io.papermc.paper.plugin.provider.type.PluginFileType;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.FileVisitor;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Set;
import java.util.function.Function;
import java.util.jar.JarFile;
import org.bukkit.plugin.InvalidPluginException;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public class FileProviderSource implements ProviderSource<Path, Path> {
   private static final Logger LOGGER = LogUtils.getClassLogger();
   private final Function<Path, String> contextChecker;
   private final boolean applyRemap;

   public FileProviderSource(Function<Path, String> contextChecker, boolean applyRemap) {
      this.contextChecker = contextChecker;
      this.applyRemap = applyRemap;
   }

   public FileProviderSource(Function<Path, String> contextChecker) {
      this(contextChecker, true);
   }

   public Path prepareContext(Path context) throws IOException {
      String source = this.contextChecker.apply(context);
      if (Files.notExists(context)) {
         throw new IllegalArgumentException(source + " does not exist, cannot load a plugin from it!");
      }

      if (!Files.isRegularFile(context)) {
         throw new IllegalArgumentException(source + " is not a file, cannot load a plugin from it!");
      }

      if (!context.getFileName().toString().endsWith(".jar")) {
         throw new IllegalArgumentException(source + " is not a jar file, cannot load a plugin from it!");
      }

      try {
         context = this.checkUpdate(context);
      } catch (Exception exception) {
         throw new RuntimeException(source + " failed to update!", exception);
      }

      if (this.applyRemap && PluginInitializerManager.instance().pluginRemapper != null) {
         context = PluginInitializerManager.instance().pluginRemapper.rewritePlugin(context);
      }

      return context;
   }

   public void registerProviders(EntrypointHandler entrypointHandler, Path context) throws Exception {
      String source = this.contextChecker.apply(context);
      JarFile file = new JarFile(context.toFile(), true, 1, JarFile.runtimeVersion());
      PluginFileType<?, ?> type = PluginFileType.guessType(file);
      if (type == null) {
         if (file.getEntry("META-INF/versions.list") != null) {
            throw new RuntimeException(new IllegalArgumentException(context + " appears to be a server jar! Server jars do not belong in the plugin folder."));
         } else {
            throw new RuntimeException(
               new IllegalArgumentException(
                  source
                     + " does not contain a "
                     + String.join(" or ", PluginFileType.getConfigTypes())
                     + "! Could not determine plugin type, cannot load a plugin from it!"
               )
            );
         }
      } else {
         PluginMeta config = type.getConfig(file);
         if (config.getName().equals("spark") && config.getMainClass().equals("me.lucko.spark.bukkit.BukkitSparkPlugin") && !SparksFly.isPluginPreferred()) {
            LOGGER.info("The spark plugin will not be loaded as this server bundles the spark profiler.");
         } else {
            type.register(entrypointHandler, file, context);
         }
      }
   }

   private Path checkUpdate(Path file) throws InvalidPluginException {
      PluginInitializerManager pluginSystem = PluginInitializerManager.instance();
      Path updateDirectory = pluginSystem.pluginUpdatePath();
      if (updateDirectory != null && Files.isDirectory(updateDirectory)) {
         try {
            String pluginName = this.getPluginName(file);
            FileProviderSource.UpdateFileVisitor visitor = new FileProviderSource.UpdateFileVisitor(pluginName);
            Files.walkFileTree(updateDirectory, Set.of(), 1, visitor);
            if (visitor.getValidPlugin() != null) {
               Path updateLocation = visitor.getValidPlugin();

               try {
                  Files.copy(updateLocation, file, StandardCopyOption.REPLACE_EXISTING);
               } catch (IOException exception) {
                  throw new RuntimeException("Could not copy '" + updateLocation + "' to '" + file + "' in update plugin process", exception);
               }

               Path renamedFile = file.resolveSibling(updateLocation.getFileName());

               try {
                  Files.move(file, renamedFile, StandardCopyOption.REPLACE_EXISTING);
               } catch (IOException exception) {
                  throw new RuntimeException("Could not rename '" + file + "' to '" + renamedFile + "' in update plugin process", exception);
               }

               try {
                  Files.delete(updateLocation);
               } catch (IOException exception) {
                  throw new RuntimeException("Could not delete '" + updateLocation + "' from update folder in update plugin process", exception);
               }

               return renamedFile;
            } else {
               return file;
            }
         } catch (Exception e) {
            throw new InvalidPluginException(e);
         }
      } else {
         return file;
      }
   }

   private String getPluginName(Path path) throws Exception {
      try (JarFile file = new JarFile(path.toFile())) {
         PluginFileType<?, ?> type = PluginFileType.guessType(file);
         if (type == null) {
            throw new IllegalArgumentException(
               path
                  + " does not contain a "
                  + String.join(" or ", PluginFileType.getConfigTypes())
                  + "! Could not determine plugin type, cannot load a plugin from it!"
            );
         } else {
            return type.getConfig(file).getName();
         }
      }
   }

   private class UpdateFileVisitor implements FileVisitor<Path> {
      private final String targetName;
      @Nullable
      private Path validPlugin;

      private UpdateFileVisitor(String targetName) {
         this.targetName = targetName;
      }

      public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
         return FileVisitResult.CONTINUE;
      }

      public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
         try {
            String updatePluginName = FileProviderSource.this.getPluginName(file);
            if (this.targetName.equals(updatePluginName)) {
               this.validPlugin = file;
               return FileVisitResult.TERMINATE;
            }
         } catch (Exception var4) {
         }

         return FileVisitResult.CONTINUE;
      }

      public FileVisitResult visitFileFailed(Path file, IOException exc) throws IOException {
         return FileVisitResult.CONTINUE;
      }

      public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
         return FileVisitResult.CONTINUE;
      }

      @Nullable
      public Path getValidPlugin() {
         return this.validPlugin;
      }
   }
}
