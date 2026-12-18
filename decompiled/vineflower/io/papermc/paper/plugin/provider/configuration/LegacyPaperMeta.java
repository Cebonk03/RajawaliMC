package io.papermc.paper.plugin.provider.configuration;

import com.google.gson.reflect.TypeToken;
import io.papermc.paper.plugin.provider.configuration.type.DependencyConfiguration;
import io.papermc.paper.plugin.provider.configuration.type.PluginDependencyLifeCycle;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.NodePath;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.transformation.ConfigurationTransformation;

class LegacyPaperMeta {
   private static final TypeToken<Map<PluginDependencyLifeCycle, Map<String, DependencyConfiguration>>> TYPE_TOKEN = new TypeToken<Map<PluginDependencyLifeCycle, Map<String, DependencyConfiguration>>>() {};

   public static void migrate(CommentedConfigurationNode node) throws ConfigurateException {
      ConfigurationTransformation.chain(notVersioned()).apply(node);
   }

   private static ConfigurationTransformation notVersioned() {
      return ConfigurationTransformation.builder()
         .addAction(
            NodePath.path(),
            (path, value) -> {
               boolean bootstrapSubSection = value.hasChild("bootstrap");
               boolean serverSubSection = value.hasChild("server");
               if (!bootstrapSubSection && !serverSubSection) {
                  LegacyPaperMeta.LegacyConfiguration legacyConfiguration;
                  try {
                     legacyConfiguration = value.require(LegacyPaperMeta.LegacyConfiguration.class);
                  } catch (SerializationException exception) {
                     return null;
                  }

                  Map<PluginDependencyLifeCycle, Map<String, DependencyConfiguration>> dependencies = new EnumMap<>(PluginDependencyLifeCycle.class);
                  dependencies.put(PluginDependencyLifeCycle.BOOTSTRAP, new HashMap<>());
                  dependencies.put(PluginDependencyLifeCycle.SERVER, new HashMap<>());
                  Map<PluginDependencyLifeCycle, Map<String, Set<LegacyPaperMeta.DependencyFlag>>> dependencyConfigurationMap = new HashMap<>();
                  dependencyConfigurationMap.put(PluginDependencyLifeCycle.BOOTSTRAP, new HashMap<>());
                  dependencyConfigurationMap.put(PluginDependencyLifeCycle.SERVER, new HashMap<>());

                  for (LegacyPaperMeta.LegacyLoadConfiguration legacyConfig : legacyConfiguration.loadAfter) {
                     Set<LegacyPaperMeta.DependencyFlag> dependencyFlags = dependencyConfigurationMap.get(
                           legacyConfig.bootstrap ? PluginDependencyLifeCycle.BOOTSTRAP : PluginDependencyLifeCycle.SERVER
                        )
                        .computeIfAbsent(legacyConfig.name, s -> EnumSet.noneOf(LegacyPaperMeta.DependencyFlag.class));
                     dependencyFlags.add(LegacyPaperMeta.DependencyFlag.LOAD_AFTER);
                  }

                  for (LegacyPaperMeta.LegacyLoadConfiguration legacyConfig : legacyConfiguration.loadBefore) {
                     Set<LegacyPaperMeta.DependencyFlag> dependencyFlags = dependencyConfigurationMap.get(
                           legacyConfig.bootstrap ? PluginDependencyLifeCycle.BOOTSTRAP : PluginDependencyLifeCycle.SERVER
                        )
                        .computeIfAbsent(legacyConfig.name, s -> EnumSet.noneOf(LegacyPaperMeta.DependencyFlag.class));
                     dependencyFlags.add(LegacyPaperMeta.DependencyFlag.LOAD_BEFORE);
                  }

                  for (LegacyPaperMeta.LegacyDependencyConfiguration legacyConfig : legacyConfiguration.dependencies) {
                     Set<LegacyPaperMeta.DependencyFlag> dependencyFlags = dependencyConfigurationMap.get(
                           legacyConfig.bootstrap ? PluginDependencyLifeCycle.BOOTSTRAP : PluginDependencyLifeCycle.SERVER
                        )
                        .computeIfAbsent(legacyConfig.name, s -> EnumSet.noneOf(LegacyPaperMeta.DependencyFlag.class));
                     dependencyFlags.add(LegacyPaperMeta.DependencyFlag.DEPENDENCY);
                     if (legacyConfig.required) {
                        dependencyFlags.add(LegacyPaperMeta.DependencyFlag.REQUIRED);
                     }
                  }

                  for (Entry<PluginDependencyLifeCycle, Map<String, Set<LegacyPaperMeta.DependencyFlag>>> legacyTypes : dependencyConfigurationMap.entrySet()) {
                     Map<String, DependencyConfiguration> flagMap = dependencies.get(legacyTypes.getKey());

                     for (Entry<String, Set<LegacyPaperMeta.DependencyFlag>> entry : legacyTypes.getValue().entrySet()) {
                        Set<LegacyPaperMeta.DependencyFlag> flags = entry.getValue();
                        DependencyConfiguration.LoadOrder loadOrder = DependencyConfiguration.LoadOrder.OMIT;
                        if (flags.contains(LegacyPaperMeta.DependencyFlag.LOAD_BEFORE)) {
                           loadOrder = DependencyConfiguration.LoadOrder.AFTER;
                        } else if (flags.contains(LegacyPaperMeta.DependencyFlag.LOAD_AFTER)) {
                           loadOrder = DependencyConfiguration.LoadOrder.BEFORE;
                        }

                        flagMap.put(
                           entry.getKey(),
                           new DependencyConfiguration(
                              loadOrder, flags.contains(LegacyPaperMeta.DependencyFlag.REQUIRED), flags.contains(LegacyPaperMeta.DependencyFlag.DEPENDENCY)
                           )
                        );
                     }
                  }

                  value.node("dependencies").set(TYPE_TOKEN.getType(), dependencies);
                  return null;
               } else {
                  return null;
               }
            }
         )
         .build();
   }

   enum DependencyFlag {
      LOAD_AFTER,
      LOAD_BEFORE,
      REQUIRED,
      DEPENDENCY;
   }

   @ConfigSerializable
   private static class LegacyConfiguration {
      private List<LegacyPaperMeta.LegacyLoadConfiguration> loadAfter = List.of();
      private List<LegacyPaperMeta.LegacyLoadConfiguration> loadBefore = List.of();
      private List<LegacyPaperMeta.LegacyDependencyConfiguration> dependencies = List.of();
   }

   @ConfigSerializable
   public record LegacyDependencyConfiguration(String name, boolean required, boolean bootstrap) {
   }

   @ConfigSerializable
   record LegacyLoadConfiguration(String name, boolean bootstrap) {
   }
}
