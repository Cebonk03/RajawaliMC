/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration;

import java.nio.file.Path;
import org.spongepowered.configurate.loader.HeaderMode;
import org.spongepowered.configurate.util.MapFactories;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

public final class ConfigurationLoaders {
    private static transient /* synthetic */ String NhoHbtglzL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ConfigurationLoaders() {
    }

    public static YamlConfigurationLoader.Builder naturallySorted() {
        return (YamlConfigurationLoader.Builder)((YamlConfigurationLoader.Builder)YamlConfigurationLoader.builder().indent(2).nodeStyle(NodeStyle.BLOCK).headerMode(HeaderMode.PRESET)).defaultOptions(options -> options.mapFactory(MapFactories.sortedNatural()));
    }

    public static YamlConfigurationLoader naturallySortedWithoutHeader(Path path) {
        return ((YamlConfigurationLoader.Builder)((YamlConfigurationLoader.Builder)ConfigurationLoaders.naturallySorted().headerMode(HeaderMode.NONE)).path(path)).build();
    }
}

