package io.papermc.paper.configuration.transformation;

import io.papermc.paper.configuration.Configurations;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.NodePath;
import org.spongepowered.configurate.transformation.ConfigurationTransformation;
import org.spongepowered.configurate.transformation.ConfigurationTransformation.Builder;
import org.spongepowered.configurate.transformation.ConfigurationTransformation.VersionedBuilder;

public final class Transformations {
   private Transformations() {
   }

   public static void moveFromRoot(Builder builder, String key, String... parents) {
      moveFromRootAndRename(builder, key, key, parents);
   }

   public static void moveFromRootAndRename(Builder builder, String oldKey, String newKey, String... parents) {
      moveFromRootAndRename(builder, NodePath.path(oldKey), newKey, parents);
   }

   public static void moveFromRootAndRename(Builder builder, NodePath oldKey, String newKey, String... parents) {
      builder.addAction(oldKey, (path, value) -> {
         Object[] newPath = new Object[parents.length + 1];
         newPath[parents.length] = newKey;
         System.arraycopy(parents, 0, newPath, 0, parents.length);
         return newPath;
      });
   }

   public static VersionedBuilder versionedBuilder() {
      return ConfigurationTransformation.versionedBuilder().versionKey("_version");
   }

   @FunctionalInterface
   public interface DefaultsAware {
      void apply(Builder var1, Configurations.ContextMap var2, ConfigurationNode var3);
   }
}
