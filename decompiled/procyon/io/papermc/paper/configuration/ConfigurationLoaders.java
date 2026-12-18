// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration;

import org.spongepowered.configurate.ConfigurationOptions;
import java.nio.file.Path;
import org.spongepowered.configurate.util.MapFactories;
import org.spongepowered.configurate.loader.HeaderMode;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

public final class ConfigurationLoaders
{
    private ConfigurationLoaders() {
    }
    
    public static YamlConfigurationLoader.Builder naturallySorted() {
        return (YamlConfigurationLoader.Builder)((YamlConfigurationLoader.Builder)YamlConfigurationLoader.builder().indent(2).nodeStyle(NodeStyle.BLOCK).headerMode(HeaderMode.PRESET)).defaultOptions(options -> options.mapFactory(MapFactories.sortedNatural()));
    }
    
    public static YamlConfigurationLoader naturallySortedWithoutHeader(final Path path) {
        return ((YamlConfigurationLoader.Builder)((YamlConfigurationLoader.Builder)naturallySorted().headerMode(HeaderMode.NONE)).path(path)).build();
    }
}
