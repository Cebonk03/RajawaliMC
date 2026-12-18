// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.configuration;

import java.util.List;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import java.util.Iterator;
import java.util.EnumSet;
import java.util.Set;
import java.util.HashMap;
import java.util.EnumMap;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.NodePath;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.transformation.ConfigurationTransformation;
import org.spongepowered.configurate.CommentedConfigurationNode;
import io.papermc.paper.plugin.provider.configuration.type.DependencyConfiguration;
import io.papermc.paper.plugin.provider.configuration.type.PluginDependencyLifeCycle;
import java.util.Map;
import com.google.gson.reflect.TypeToken;

class LegacyPaperMeta
{
    private static final TypeToken<Map<PluginDependencyLifeCycle, Map<String, DependencyConfiguration>>> TYPE_TOKEN;
    
    public static void migrate(final CommentedConfigurationNode node) throws ConfigurateException {
        ConfigurationTransformation.chain(new ConfigurationTransformation[] { notVersioned() }).apply((ConfigurationNode)node);
    }
    
    private static ConfigurationTransformation notVersioned() {
        return ConfigurationTransformation.builder().addAction(NodePath.path(), (path, value) -> {
            final boolean bootstrapSubSection = value.hasChild(new Object[] { "bootstrap" });
            final boolean serverSubSection = value.hasChild(new Object[] { "server" });
            if (bootstrapSubSection || serverSubSection) {
                return null;
            }
            LegacyConfiguration legacyConfiguration;
            try {
                legacyConfiguration = (LegacyConfiguration)value.require((Class)LegacyConfiguration.class);
            }
            catch (final SerializationException exception) {
                return null;
            }
            final Map<PluginDependencyLifeCycle, Map<String, DependencyConfiguration>> dependencies = new EnumMap<PluginDependencyLifeCycle, Map<String, DependencyConfiguration>>(PluginDependencyLifeCycle.class);
            dependencies.put(PluginDependencyLifeCycle.BOOTSTRAP, new HashMap<String, DependencyConfiguration>());
            dependencies.put(PluginDependencyLifeCycle.SERVER, new HashMap<String, DependencyConfiguration>());
            final Map<PluginDependencyLifeCycle, Map<String, Set<DependencyFlag>>> dependencyConfigurationMap = new HashMap<PluginDependencyLifeCycle, Map<String, Set<DependencyFlag>>>();
            dependencyConfigurationMap.put(PluginDependencyLifeCycle.BOOTSTRAP, new HashMap<String, Set<DependencyFlag>>());
            dependencyConfigurationMap.put(PluginDependencyLifeCycle.SERVER, new HashMap<String, Set<DependencyFlag>>());
            for (final LegacyLoadConfiguration legacyConfig : legacyConfiguration.loadAfter) {
                final Set<DependencyFlag> dependencyFlags = dependencyConfigurationMap.get(legacyConfig.bootstrap ? PluginDependencyLifeCycle.BOOTSTRAP : PluginDependencyLifeCycle.SERVER).computeIfAbsent(legacyConfig.name, s -> EnumSet.noneOf(DependencyFlag.class));
                dependencyFlags.add(DependencyFlag.LOAD_AFTER);
            }
            for (final LegacyLoadConfiguration legacyConfig : legacyConfiguration.loadBefore) {
                final Set<DependencyFlag> dependencyFlags = dependencyConfigurationMap.get(legacyConfig.bootstrap ? PluginDependencyLifeCycle.BOOTSTRAP : PluginDependencyLifeCycle.SERVER).computeIfAbsent(legacyConfig.name, s -> EnumSet.noneOf(DependencyFlag.class));
                dependencyFlags.add(DependencyFlag.LOAD_BEFORE);
            }
            for (final LegacyDependencyConfiguration legacyConfig2 : legacyConfiguration.dependencies) {
                final Set<DependencyFlag> dependencyFlags = dependencyConfigurationMap.get(legacyConfig2.bootstrap ? PluginDependencyLifeCycle.BOOTSTRAP : PluginDependencyLifeCycle.SERVER).computeIfAbsent(legacyConfig2.name, s -> EnumSet.noneOf(DependencyFlag.class));
                dependencyFlags.add(DependencyFlag.DEPENDENCY);
                if (legacyConfig2.required) {
                    dependencyFlags.add(DependencyFlag.REQUIRED);
                }
            }
            for (final Map.Entry<PluginDependencyLifeCycle, Map<String, Set<DependencyFlag>>> legacyTypes : dependencyConfigurationMap.entrySet()) {
                final Map<String, DependencyConfiguration> flagMap = dependencies.get(legacyTypes.getKey());
                for (final Map.Entry<String, Set<DependencyFlag>> entry : legacyTypes.getValue().entrySet()) {
                    final Set<DependencyFlag> flags = entry.getValue();
                    DependencyConfiguration.LoadOrder loadOrder = DependencyConfiguration.LoadOrder.OMIT;
                    if (flags.contains(DependencyFlag.LOAD_BEFORE)) {
                        loadOrder = DependencyConfiguration.LoadOrder.AFTER;
                    }
                    else if (flags.contains(DependencyFlag.LOAD_AFTER)) {
                        loadOrder = DependencyConfiguration.LoadOrder.BEFORE;
                    }
                    flagMap.put(entry.getKey(), new DependencyConfiguration(loadOrder, flags.contains(DependencyFlag.REQUIRED), flags.contains(DependencyFlag.DEPENDENCY)));
                }
            }
            value.node(new Object[] { "dependencies" }).set(LegacyPaperMeta.TYPE_TOKEN.getType(), (Object)dependencies);
            return null;
        }).build();
    }
    
    static {
        TYPE_TOKEN = new TypeToken<Map<PluginDependencyLifeCycle, Map<String, DependencyConfiguration>>>() {};
    }
    
    @ConfigSerializable
    record LegacyLoadConfiguration(@Required String name, boolean bootstrap) {}
    
    @ConfigSerializable
    private static class LegacyConfiguration
    {
        private List<LegacyLoadConfiguration> loadAfter;
        private List<LegacyLoadConfiguration> loadBefore;
        private List<LegacyDependencyConfiguration> dependencies;
        
        private LegacyConfiguration() {
            this.loadAfter = List.of();
            this.loadBefore = List.of();
            this.dependencies = List.of();
        }
    }
    
    @ConfigSerializable
    record LegacyDependencyConfiguration(@Required String name, boolean required, boolean bootstrap) {}
    
    enum DependencyFlag
    {
        LOAD_AFTER, 
        LOAD_BEFORE, 
        REQUIRED, 
        DEPENDENCY;
    }
}
