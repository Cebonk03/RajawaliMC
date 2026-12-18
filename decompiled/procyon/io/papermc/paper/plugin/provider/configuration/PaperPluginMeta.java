// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.configuration;

import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import org.spongepowered.configurate.ConfigurationOptions;
import org.bukkit.permissions.Permission;
import java.util.function.Function;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.TestOnly;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.ConfigurateException;
import com.google.common.collect.ImmutableList;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.objectmapping.meta.NodeResolver;
import io.papermc.paper.configuration.constraint.Constraint;
import org.spongepowered.configurate.objectmapping.ObjectMapper;
import io.papermc.paper.configuration.serializer.ComponentSerializer;
import org.spongepowered.configurate.serialize.TypeSerializer;
import io.papermc.paper.plugin.provider.configuration.serializer.PermissionConfigurationSerializer;
import io.papermc.paper.configuration.serializer.EnumValueSerializer;
import java.util.function.Predicate;
import org.spongepowered.configurate.serialize.SerializationException;
import java.lang.reflect.Type;
import org.spongepowered.configurate.serialize.ScalarSerializer;
import org.spongepowered.configurate.loader.HeaderMode;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import java.io.BufferedReader;
import java.util.EnumMap;
import org.bukkit.permissions.PermissionDefault;
import io.papermc.paper.plugin.provider.configuration.type.DependencyConfiguration;
import io.papermc.paper.plugin.provider.configuration.type.PluginDependencyLifeCycle;
import java.util.Map;
import org.bukkit.craftbukkit.util.ApiVersion;
import io.papermc.paper.plugin.provider.configuration.type.PermissionConfiguration;
import org.bukkit.plugin.PluginLoadOrder;
import java.util.List;
import org.spongepowered.configurate.objectmapping.meta.Required;
import io.papermc.paper.plugin.provider.configuration.serializer.constraints.PluginConfigConstraints;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import io.papermc.paper.plugin.configuration.PluginMeta;

@ConfigSerializable
public class PaperPluginMeta implements PluginMeta
{
    @PluginConfigConstraints.PluginName
    @Required
    private String name;
    @Required
    @PluginConfigConstraints.PluginNameSpace
    private String main;
    @PluginConfigConstraints.PluginNameSpace
    private String bootstrapper;
    @PluginConfigConstraints.PluginNameSpace
    private String loader;
    private List<String> provides;
    private boolean hasOpenClassloader;
    @Required
    private String version;
    private String description;
    private List<String> authors;
    private List<String> contributors;
    private String website;
    private String prefix;
    private PluginLoadOrder load;
    @FlattenedResolver
    private PermissionConfiguration permissionConfiguration;
    @Required
    private ApiVersion apiVersion;
    private Map<PluginDependencyLifeCycle, Map<String, DependencyConfiguration>> dependencies;
    static final ApiVersion MINIMUM;
    
    public PaperPluginMeta() {
        this.provides = List.of();
        this.hasOpenClassloader = false;
        this.authors = List.of();
        this.contributors = List.of();
        this.load = PluginLoadOrder.POSTWORLD;
        this.permissionConfiguration = new PermissionConfiguration(PermissionDefault.OP, List.of());
        this.dependencies = new EnumMap<PluginDependencyLifeCycle, Map<String, DependencyConfiguration>>(PluginDependencyLifeCycle.class);
    }
    
    public static PaperPluginMeta create(final BufferedReader reader) throws ConfigurateException {
        final YamlConfigurationLoader loader = ((YamlConfigurationLoader.Builder)((YamlConfigurationLoader.Builder)((YamlConfigurationLoader.Builder)YamlConfigurationLoader.builder().indent(2).nodeStyle(NodeStyle.BLOCK).headerMode(HeaderMode.NONE)).source(() -> reader)).defaultOptions(options -> options.serializers(serializers -> serializers.register((ScalarSerializer)new ScalarSerializer<ApiVersion>(ApiVersion.class) {
            public ApiVersion deserialize(final Type type, final Object obj) throws SerializationException {
                try {
                    final ApiVersion version = ApiVersion.getOrCreateVersion(obj.toString());
                    if (version.isOlderThan(PaperPluginMeta.MINIMUM)) {
                        throw new SerializationException(String.valueOf(version) + " is too old for a paper plugin!");
                    }
                    return version;
                }
                catch (final IllegalArgumentException e) {
                    throw new SerializationException((Throwable)e);
                }
            }
            
            protected Object serialize(final ApiVersion item, final Predicate<Class<?>> typeSupported) {
                return item.getVersionString();
            }
        }).register((ScalarSerializer)new EnumValueSerializer()).register((Class)PermissionConfiguration.class, (TypeSerializer)PermissionConfigurationSerializer.SERIALIZER).register((ScalarSerializer)new ComponentSerializer()).registerAnnotatedObjects(ObjectMapper.factoryBuilder().addConstraint((Class)Constraint.class, (org.spongepowered.configurate.objectmapping.meta.Constraint.Factory)new Constraint.Factory()).addConstraint((Class)PluginConfigConstraints.PluginName.class, (Class)String.class, (org.spongepowered.configurate.objectmapping.meta.Constraint.Factory)new PluginConfigConstraints.PluginName.Factory()).addConstraint((Class)PluginConfigConstraints.PluginNameSpace.class, (Class)String.class, (org.spongepowered.configurate.objectmapping.meta.Constraint.Factory)new PluginConfigConstraints.PluginNameSpace.Factory()).addNodeResolver((NodeResolver.Factory)new FlattenedResolver.Factory()).build())))).build();
        final CommentedConfigurationNode node = (CommentedConfigurationNode)loader.load();
        LegacyPaperMeta.migrate(node);
        final PaperPluginMeta pluginConfiguration = (PaperPluginMeta)node.require((Class)PaperPluginMeta.class);
        if (!((CommentedConfigurationNode)node.node(new Object[] { "author" })).virtual()) {
            pluginConfiguration.authors = ImmutableList.builder().addAll(pluginConfiguration.authors).add(((CommentedConfigurationNode)node.node(new Object[] { "author" })).getString()).build();
        }
        return pluginConfiguration;
    }
    
    @NotNull
    @Override
    public String getName() {
        return this.name;
    }
    
    @TestOnly
    public void setName(@NotNull final String name) {
        Preconditions.checkNotNull(name, (Object)"name");
        this.name = name;
    }
    
    @NotNull
    @Override
    public String getMainClass() {
        return this.main;
    }
    
    @NotNull
    @Override
    public String getVersion() {
        return this.version;
    }
    
    @TestOnly
    public void setVersion(@NotNull final String version) {
        Preconditions.checkNotNull(version, (Object)"version");
        this.version = version;
    }
    
    @Nullable
    @Override
    public String getLoggerPrefix() {
        return this.prefix;
    }
    
    @NotNull
    @Override
    public List<String> getPluginDependencies() {
        return this.dependencies.getOrDefault(PluginDependencyLifeCycle.SERVER, Map.of()).entrySet().stream().filter(entry -> entry.getValue().required() && entry.getValue().joinClasspath()).map((Function<? super Object, ? extends String>)Map.Entry::getKey).toList();
    }
    
    @NotNull
    @Override
    public List<String> getPluginSoftDependencies() {
        return this.dependencies.getOrDefault(PluginDependencyLifeCycle.SERVER, Map.of()).entrySet().stream().filter(entry -> !entry.getValue().required() && entry.getValue().joinClasspath()).map((Function<? super Object, ? extends String>)Map.Entry::getKey).toList();
    }
    
    @NotNull
    @Override
    public List<String> getLoadBeforePlugins() {
        return this.dependencies.getOrDefault(PluginDependencyLifeCycle.SERVER, Map.of()).entrySet().stream().filter(entry -> entry.getValue().load() == DependencyConfiguration.LoadOrder.AFTER).map((Function<? super Object, ? extends String>)Map.Entry::getKey).toList();
    }
    
    @NotNull
    public List<String> getLoadAfterPlugins() {
        return this.dependencies.getOrDefault(PluginDependencyLifeCycle.SERVER, Map.of()).entrySet().stream().filter(entry -> entry.getValue().load() == DependencyConfiguration.LoadOrder.BEFORE).map((Function<? super Object, ? extends String>)Map.Entry::getKey).toList();
    }
    
    public Map<String, DependencyConfiguration> getServerDependencies() {
        return this.dependencies.getOrDefault(PluginDependencyLifeCycle.SERVER, Map.of());
    }
    
    public Map<String, DependencyConfiguration> getBootstrapDependencies() {
        return this.dependencies.getOrDefault(PluginDependencyLifeCycle.BOOTSTRAP, Map.of());
    }
    
    @NotNull
    @Override
    public PluginLoadOrder getLoadOrder() {
        return this.load;
    }
    
    @NotNull
    @Override
    public String getDescription() {
        return this.description;
    }
    
    @NotNull
    @Override
    public List<String> getAuthors() {
        return this.authors;
    }
    
    @NotNull
    @Override
    public List<String> getContributors() {
        return this.contributors;
    }
    
    @Override
    public String getWebsite() {
        return this.website;
    }
    
    @NotNull
    @Override
    public List<Permission> getPermissions() {
        return this.permissionConfiguration.permissions();
    }
    
    @NotNull
    @Override
    public PermissionDefault getPermissionDefault() {
        return this.permissionConfiguration.defaultPerm();
    }
    
    @NotNull
    @Override
    public String getAPIVersion() {
        return this.apiVersion.getVersionString();
    }
    
    @NotNull
    @Override
    public List<String> getProvidedPlugins() {
        return this.provides;
    }
    
    public String getBootstrapper() {
        return this.bootstrapper;
    }
    
    public String getLoader() {
        return this.loader;
    }
    
    public boolean hasOpenClassloader() {
        return this.hasOpenClassloader;
    }
    
    static {
        MINIMUM = ApiVersion.getOrCreateVersion("1.19");
    }
}
