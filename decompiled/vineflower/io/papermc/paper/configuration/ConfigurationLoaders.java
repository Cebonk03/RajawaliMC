package io.papermc.paper.configuration;

import java.nio.file.Path;
import org.spongepowered.configurate.loader.HeaderMode;
import org.spongepowered.configurate.util.MapFactories;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader.Builder;

public final class ConfigurationLoaders {
   private ConfigurationLoaders() {
   }

   public static Builder naturallySorted() {
      return YamlConfigurationLoader.builder()
         .indent(2)
         .nodeStyle(NodeStyle.BLOCK)
         .headerMode(HeaderMode.PRESET)
         .defaultOptions(options -> options.mapFactory(MapFactories.sortedNatural()));
   }

   public static YamlConfigurationLoader naturallySortedWithoutHeader(Path path) {
      return naturallySorted().headerMode(HeaderMode.NONE).path(path).build();
   }
}
