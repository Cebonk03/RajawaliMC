// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration;

import io.papermc.paper.configuration.transformation.world.FeatureSeedsGeneration;
import com.mojang.logging.LogUtils;
import org.spigotmc.SpigotConfig;
import org.apache.commons.lang3.RandomStringUtils;
import org.spongepowered.configurate.BasicConfigurationNode;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import io.papermc.paper.configuration.transformation.world.LegacyPaperWorldConfig;
import io.papermc.paper.configuration.transformation.global.LegacyPaperConfig;
import com.google.common.base.Preconditions;
import java.nio.file.OpenOption;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.StandardCopyOption;
import java.nio.file.CopyOption;
import java.nio.file.LinkOption;
import java.nio.file.Files;
import java.io.File;
import com.google.common.base.Suppliers;
import net.minecraft.world.level.gamerules.GameRules;
import io.papermc.paper.configuration.mapping.MergeMap;
import java.lang.annotation.Annotation;
import java.util.Iterator;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import com.universeprojects.config.UniverseConfig;
import io.leangen.geantyref.GenericTypeReflector;
import java.io.IOException;
import io.papermc.paper.configuration.transformation.global.versioned.V31_AllowNetherPropertiesToConfig;
import io.papermc.paper.configuration.transformation.global.versioned.V30_PacketIds;
import io.papermc.paper.configuration.transformation.global.versioned.V29_LogIPs;
import org.spongepowered.configurate.NodePath;
import io.papermc.paper.configuration.transformation.world.versioned.V30_RenameFilterNbtFromSpawnEgg;
import io.papermc.paper.configuration.transformation.world.versioned.V29_ZeroWorldHeight;
import org.spongepowered.configurate.transformation.TransformAction;
import org.spongepowered.configurate.transformation.ConfigurationTransformation;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import io.papermc.paper.configuration.serializer.registry.RegistryHolderSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Registry;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.EntityType;
import io.papermc.paper.configuration.type.fallback.FallbackValueSerializer;
import net.minecraft.server.MinecraftServer;
import io.papermc.paper.configuration.type.EngineMode;
import java.util.function.Predicate;
import io.papermc.paper.configuration.serializer.StringRepresentableSerializer;
import io.papermc.paper.configuration.type.DespawnRange;
import io.papermc.paper.configuration.serializer.collection.TableSerializer;
import com.google.common.collect.Table;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2LongMap;
import java.lang.reflect.Type;
import java.util.Map;
import io.papermc.paper.configuration.serializer.collection.map.FastutilMapSerializer;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import net.minecraft.resources.Identifier;
import org.spongepowered.configurate.objectmapping.meta.NodeResolver;
import io.papermc.paper.configuration.legacy.RequiresSpigotInitialization;
import org.spongepowered.configurate.ConfigurateException;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponentType;
import io.papermc.paper.configuration.serializer.registry.RegistryValueSerializer;
import io.papermc.paper.configuration.serializer.ServerboundPacketClassSerializer;
import net.minecraft.core.RegistryAccess;
import org.spongepowered.configurate.objectmapping.FieldDiscoverer;
import io.papermc.paper.configuration.mapping.FieldProcessor;
import io.papermc.paper.configuration.mapping.Definition;
import io.papermc.paper.configuration.mapping.InnerClassFieldDiscoverer;
import org.spongepowered.configurate.objectmapping.ObjectMapper;
import io.papermc.paper.configuration.serializer.IdentifierSerializer;
import io.papermc.paper.configuration.serializer.NbtPathSerializer;
import io.papermc.paper.configuration.type.DurationOrDisabled;
import io.papermc.paper.configuration.type.Duration;
import io.papermc.paper.configuration.type.BooleanOrDefault;
import io.papermc.paper.configuration.type.number.DoubleOr;
import io.papermc.paper.configuration.type.number.IntOr;
import io.papermc.paper.configuration.serializer.ComponentSerializer;
import org.spongepowered.configurate.serialize.ScalarSerializer;
import io.papermc.paper.configuration.serializer.EnumValueSerializer;
import org.spongepowered.configurate.serialize.TypeSerializer;
import io.leangen.geantyref.TypeToken;
import io.papermc.paper.configuration.serializer.collection.map.MapSerializer;
import org.spongepowered.configurate.ConfigurationOptions;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import java.nio.file.Path;
import io.papermc.paper.configuration.transformation.Transformations;
import java.util.List;
import org.jetbrains.annotations.VisibleForTesting;
import org.spigotmc.SpigotWorldConfig;
import java.util.function.Supplier;
import java.util.function.Function;
import org.slf4j.Logger;

public class PaperConfigurations extends Configurations<GlobalConfiguration, WorldConfiguration>
{
    private static final Logger LOGGER;
    static final String GLOBAL_CONFIG_FILE_NAME = "paper-global.yml";
    static final String WORLD_DEFAULTS_CONFIG_FILE_NAME = "paper-world-defaults.yml";
    static final String WORLD_CONFIG_FILE_NAME = "paper-world.yml";
    public static final String CONFIG_DIR = "config";
    private static final String BACKUP_DIR = "legacy-backup";
    private static final String GLOBAL_HEADER;
    private static final String WORLD_DEFAULTS_HEADER = """
                                                        This is the world defaults configuration file for Paper.
                                                        As you can see, there's a lot to configure. Some options may impact gameplay, so use
                                                        with caution, and make sure you know what each option does before configuring.
                                                        
                                                        If you need help with the configuration or have any questions related to Paper,
                                                        join us in our Discord or check the docs page.
                                                        
                                                        Configuration options here apply to all worlds, unless you specify overrides inside
                                                        the world-specific config file inside each world folder.
                                                        
                                                        File Reference: https://docs.papermc.io/paper/reference/world-configuration/
                                                        Docs: https://docs.papermc.io/
                                                        Discord: https://discord.gg/papermc
                                                        Website: https://papermc.io/""";
    private static final Function<ContextMap, String> WORLD_HEADER;
    private static final String MOVED_NOTICE = """
                                               The global and world default configuration files have moved to %s
                                               and the world-specific configuration file has been moved inside
                                               the respective world folder.
                                               
                                               See https://docs.papermc.io/paper/configuration for more information.
                                               """;
    @VisibleForTesting
    public static final Supplier<SpigotWorldConfig> SPIGOT_WORLD_DEFAULTS;
    public static final ContextKey<Supplier<SpigotWorldConfig>> SPIGOT_WORLD_CONFIG_CONTEXT_KEY;
    private static final List<Transformations.DefaultsAware> DEFAULT_AWARE_TRANSFORMATIONS;
    
    public PaperConfigurations(final Path globalFolder) {
        super(globalFolder, GlobalConfiguration.class, WorldConfiguration.class, "paper-global.yml", "paper-world-defaults.yml", "paper-world.yml");
    }
    
    @Override
    protected int globalConfigVersion() {
        return 31;
    }
    
    @Override
    protected int worldConfigVersion() {
        return 31;
    }
    
    @Override
    protected YamlConfigurationLoader.Builder createLoaderBuilder() {
        return (YamlConfigurationLoader.Builder)super.createLoaderBuilder().defaultOptions(PaperConfigurations::defaultOptions);
    }
    
    private static ConfigurationOptions defaultOptions(final ConfigurationOptions options) {
        return options.serializers(builder -> builder.register((TypeToken)MapSerializer.TYPE, (TypeSerializer)new MapSerializer(false)).register((ScalarSerializer)new EnumValueSerializer()).register((ScalarSerializer)new ComponentSerializer()).register((ScalarSerializer)IntOr.Default.SERIALIZER).register((ScalarSerializer)IntOr.Disabled.SERIALIZER).register((ScalarSerializer)DoubleOr.Default.SERIALIZER).register((ScalarSerializer)DoubleOr.Disabled.SERIALIZER).register((ScalarSerializer)BooleanOrDefault.SERIALIZER).register((ScalarSerializer)Duration.SERIALIZER).register((ScalarSerializer)DurationOrDisabled.SERIALIZER).register((ScalarSerializer)NbtPathSerializer.SERIALIZER).register((ScalarSerializer)IdentifierSerializer.INSTANCE));
    }
    
    @Override
    protected ObjectMapper.Factory.Builder createGlobalObjectMapperFactoryBuilder() {
        return defaultGlobalFactoryBuilder(super.createGlobalObjectMapperFactoryBuilder());
    }
    
    private static ObjectMapper.Factory.Builder defaultGlobalFactoryBuilder(final ObjectMapper.Factory.Builder builder) {
        return builder.addDiscoverer((FieldDiscoverer)InnerClassFieldDiscoverer.globalConfig((List<Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>>>)defaultFieldProcessors()));
    }
    
    @Override
    protected YamlConfigurationLoader.Builder createGlobalLoaderBuilder(final RegistryAccess registryAccess) {
        return (YamlConfigurationLoader.Builder)super.createGlobalLoaderBuilder(registryAccess).defaultOptions(options -> defaultGlobalOptions(registryAccess, options));
    }
    
    private static ConfigurationOptions defaultGlobalOptions(final RegistryAccess registryAccess, final ConfigurationOptions options) {
        return options.header(PaperConfigurations.GLOBAL_HEADER).serializers(builder -> {
            builder.register((ScalarSerializer)new ServerboundPacketClassSerializer());
            new RegistryValueSerializer(new TypeToken<DataComponentType<?>>() {}, registryAccess, Registries.DATA_COMPONENT_TYPE, false);
            final RegistryValueSerializer registryValueSerializer;
            final Object o;
            ((TypeSerializerCollection.Builder)o).register((ScalarSerializer)registryValueSerializer);
        });
    }
    
    @Override
    public GlobalConfiguration initializeGlobalConfiguration(final RegistryAccess registryAccess) throws ConfigurateException {
        final GlobalConfiguration configuration = super.initializeGlobalConfiguration(registryAccess);
        GlobalConfiguration.set(configuration);
        return configuration;
    }
    
    @Override
    protected ContextMap.Builder createDefaultContextMap(final RegistryAccess registryAccess) {
        return super.createDefaultContextMap(registryAccess).put(PaperConfigurations.SPIGOT_WORLD_CONFIG_CONTEXT_KEY, PaperConfigurations.SPIGOT_WORLD_DEFAULTS);
    }
    
    @Override
    protected ObjectMapper.Factory.Builder createWorldObjectMapperFactoryBuilder(final ContextMap contextMap) {
        return super.createWorldObjectMapperFactoryBuilder(contextMap).addNodeResolver((NodeResolver.Factory)new RequiresSpigotInitialization.Factory(contextMap.require(PaperConfigurations.SPIGOT_WORLD_CONFIG_CONTEXT_KEY).get())).addNodeResolver((NodeResolver.Factory)new NestedSetting.Factory()).addDiscoverer((FieldDiscoverer)InnerClassFieldDiscoverer.worldConfig(createWorldConfigInstance(contextMap), (List<Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>>>)defaultFieldProcessors()));
    }
    
    private static WorldConfiguration createWorldConfigInstance(final ContextMap contextMap) {
        return new WorldConfiguration(contextMap.require(PaperConfigurations.SPIGOT_WORLD_CONFIG_CONTEXT_KEY).get(), contextMap.require(Configurations.WORLD_KEY));
    }
    
    @Override
    protected YamlConfigurationLoader.Builder createWorldConfigLoaderBuilder(final ContextMap contextMap) {
        final RegistryAccess access = contextMap.require(Configurations.REGISTRY_ACCESS);
        return (YamlConfigurationLoader.Builder)super.createWorldConfigLoaderBuilder(contextMap).defaultOptions(options -> options.header(contextMap.require(Configurations.WORLD_NAME).equals("__world_defaults__") ? """
                                                                                                                                                                                                                       This is the world defaults configuration file for Paper.
                                                                                                                                                                                                                       As you can see, there's a lot to configure. Some options may impact gameplay, so use
                                                                                                                                                                                                                       with caution, and make sure you know what each option does before configuring.
                                                                                                                                                                                                                       
                                                                                                                                                                                                                       If you need help with the configuration or have any questions related to Paper,
                                                                                                                                                                                                                       join us in our Discord or check the docs page.
                                                                                                                                                                                                                       
                                                                                                                                                                                                                       Configuration options here apply to all worlds, unless you specify overrides inside
                                                                                                                                                                                                                       the world-specific config file inside each world folder.
                                                                                                                                                                                                                       
                                                                                                                                                                                                                       File Reference: https://docs.papermc.io/paper/reference/world-configuration/
                                                                                                                                                                                                                       Docs: https://docs.papermc.io/
                                                                                                                                                                                                                       Discord: https://discord.gg/papermc
                                                                                                                                                                                                                       Website: https://papermc.io/""" : PaperConfigurations.WORLD_HEADER.apply(contextMap)).serializers(serializers -> {
            serializers.register((TypeToken)new TypeToken<Reference2IntMap<?>>(this) {}, (TypeSerializer)new FastutilMapSerializer.SomethingToPrimitive(Reference2IntOpenHashMap::new, Integer.TYPE)).register((TypeToken)new TypeToken<Reference2LongMap<?>>(this) {}, (TypeSerializer)new FastutilMapSerializer.SomethingToPrimitive(Reference2LongOpenHashMap::new, Long.TYPE)).register((TypeToken)new TypeToken<Reference2ObjectMap<?, ?>>(this) {}, (TypeSerializer)new FastutilMapSerializer.SomethingToSomething(Reference2ObjectOpenHashMap::new)).register((TypeToken)new TypeToken<Table<?, ?, ?>>(this) {}, (TypeSerializer)new TableSerializer()).register((Class)DespawnRange.class, (TypeSerializer)DespawnRange.SERIALIZER).register((Predicate)StringRepresentableSerializer::isValidFor, (TypeSerializer)new StringRepresentableSerializer()).register((ScalarSerializer)EngineMode.SERIALIZER).register((ScalarSerializer)FallbackValueSerializer.create(contextMap.require(PaperConfigurations.SPIGOT_WORLD_CONFIG_CONTEXT_KEY).get(), MinecraftServer::getServer));
            new RegistryValueSerializer(new TypeToken<EntityType<?>>(this) {}, access, Registries.ENTITY_TYPE, true);
            final RegistryValueSerializer registryValueSerializer;
            final TypeSerializerCollection.Builder builder;
            builder.register((ScalarSerializer)registryValueSerializer).register((ScalarSerializer)new RegistryValueSerializer((Class<Object>)Item.class, access, (ResourceKey<? extends Registry<Object>>)Registries.ITEM, true)).register((ScalarSerializer)new RegistryValueSerializer((Class<Object>)Block.class, access, (ResourceKey<? extends Registry<Object>>)Registries.BLOCK, true));
            new RegistryHolderSerializer(new TypeToken<ConfiguredFeature<?, ?>>(this) {}, access, Registries.CONFIGURED_FEATURE, false);
            final RegistryHolderSerializer registryHolderSerializer;
            final Object o2;
            ((TypeSerializerCollection.Builder)o2).register((ScalarSerializer)registryHolderSerializer);
        }));
    }
    
    @Override
    protected void applyWorldConfigTransformations(final ContextMap contextMap, final ConfigurationNode node, final ConfigurationNode defaultsNode) throws ConfigurateException {
        final ConfigurationTransformation.Builder builder = ConfigurationTransformation.builder();
        for (final NodePath path : RemovedConfigurations.REMOVED_WORLD_PATHS) {
            builder.addAction(path, TransformAction.remove());
        }
        builder.build().apply(node);
        final ConfigurationTransformation.VersionedBuilder versionedBuilder = Transformations.versionedBuilder();
        V29_ZeroWorldHeight.apply(versionedBuilder);
        V30_RenameFilterNbtFromSpawnEgg.apply(versionedBuilder);
        versionedBuilder.build().apply(node);
    }
    
    @Override
    protected void applyGlobalConfigTransformations(final ConfigurationNode node) throws ConfigurateException {
        final ConfigurationTransformation.Builder builder = ConfigurationTransformation.builder();
        for (final NodePath path : RemovedConfigurations.REMOVED_GLOBAL_PATHS) {
            builder.addAction(path, TransformAction.remove());
        }
        builder.build().apply(node);
        final ConfigurationTransformation.VersionedBuilder versionedBuilder = Transformations.versionedBuilder();
        V29_LogIPs.apply(versionedBuilder);
        V30_PacketIds.apply(versionedBuilder);
        V31_AllowNetherPropertiesToConfig.apply(versionedBuilder);
        versionedBuilder.build().apply(node);
    }
    
    @Override
    protected void applyDefaultsAwareWorldConfigTransformations(final ContextMap contextMap, final ConfigurationNode worldNode, final ConfigurationNode defaultsNode) throws ConfigurateException {
        final ConfigurationTransformation.Builder builder = ConfigurationTransformation.builder();
        PaperConfigurations.DEFAULT_AWARE_TRANSFORMATIONS.forEach(transform -> transform.apply(builder, contextMap, defaultsNode));
        builder.build().apply(worldNode);
    }
    
    @Override
    public WorldConfiguration createWorldConfig(final ContextMap contextMap) {
        final String levelName = contextMap.require(Configurations.WORLD_NAME);
        try {
            return super.createWorldConfig(contextMap);
        }
        catch (final IOException exception) {
            throw new RuntimeException("Could not create world config for " + levelName, (Throwable)exception);
        }
    }
    
    @Override
    protected boolean isConfigType(final Type type) {
        return ConfigurationPart.class.isAssignableFrom(GenericTypeReflector.erase(type));
    }
    
    public void reloadConfigs(final MinecraftServer server) {
        try {
            ((Configurations<GlobalConfiguration, W>)this).initializeGlobalConfiguration(server.registryAccess(), Configurations.reloader(super.globalConfigClass, GlobalConfiguration.get()));
            this.initializeWorldDefaultsConfiguration(server.registryAccess());
            if (UniverseConfig.cacheWorldConfigurations) {
                super.worldConfigsCache.clear();
            }
            for (final ServerLevel level : server.getAllLevels()) {
                if (UniverseConfig.cacheWorldConfigurations) {
                    super.worldConfigsCache.reload(level, this);
                }
                else {
                    ((Configurations<G, WorldConfiguration>)this).createWorldConfig(createWorldContextMap(level), Configurations.reloader(super.worldConfigClass, level.paperConfig()));
                }
                level.paperConfig().updateConfigs(level);
            }
        }
        catch (final Exception ex) {
            throw new RuntimeException("Could not reload paper configuration files", ex);
        }
    }
    
    private static List<Definition<? extends Annotation, ?, ? extends FieldProcessor.Factory<?, ?>>> defaultFieldProcessors() {
        return (List<Definition<? extends Annotation, ?, ? extends FieldProcessor.Factory<?, ?>>>)List.of(MergeMap.DEFINITION);
    }
    
    public static ContextMap createWorldContextMap(final ServerLevel level) {
        return createWorldContextMap(level.levelStorageAccess.levelDirectory.path(), level.serverLevelData.getLevelName(), level.dimension().identifier(), level.spigotConfig, level.registryAccess(), level.getGameRules());
    }
    
    public static ContextMap createWorldContextMap(final Path dir, final String levelName, final Identifier worldKey, final SpigotWorldConfig spigotConfig, final RegistryAccess registryAccess, final GameRules gameRules) {
        return ContextMap.builder().put(Configurations.WORLD_DIRECTORY, dir).put(Configurations.WORLD_NAME, levelName).put(Configurations.WORLD_KEY, worldKey).put(PaperConfigurations.SPIGOT_WORLD_CONFIG_CONTEXT_KEY, Suppliers.ofInstance(spigotConfig)).put(Configurations.REGISTRY_ACCESS, registryAccess).put(Configurations.GAME_RULES, gameRules).build();
    }
    
    public static PaperConfigurations setup(final Path legacyConfig, final Path configDir, final Path worldFolder, final File spigotConfig) throws Exception {
        final Path legacy = Files.isSymbolicLink(legacyConfig) ? Files.readSymbolicLink(legacyConfig) : legacyConfig;
        if (needsConverting(legacyConfig)) {
            final String legacyFileName = legacyConfig.getFileName().toString();
            try {
                if (Files.exists(configDir, new LinkOption[0]) && !Files.isDirectory(configDir, new LinkOption[0])) {
                    throw new RuntimeException("Paper needs to create a '" + String.valueOf(configDir.toAbsolutePath()) + "' folder. You already have a non-directory named '" + String.valueOf(configDir.toAbsolutePath()) + "'. Please remove it and restart the server.");
                }
                final Path backupDir = configDir.resolve("legacy-backup");
                if (Files.exists(backupDir, new LinkOption[0]) && !Files.isDirectory(backupDir, new LinkOption[0])) {
                    throw new RuntimeException("Paper needs to create a 'legacy-backup' directory in the '" + String.valueOf(configDir.toAbsolutePath()) + "' folder. You already have a non-directory named 'legacy-backup'. Please remove it and restart the server.");
                }
                createDirectoriesSymlinkAware(backupDir);
                final String backupFileName = legacyFileName + ".old";
                final Path legacyConfigBackup = backupDir.resolve(backupFileName);
                if (Files.exists(legacyConfigBackup, new LinkOption[0]) && !Files.isRegularFile(legacyConfigBackup, new LinkOption[0])) {
                    throw new RuntimeException("Paper needs to create a '" + backupFileName + "' file in the '" + String.valueOf(backupDir.toAbsolutePath()) + "' folder. You already have a non-file named '" + backupFileName + "'. Please remove it and restart the server.");
                }
                Files.move(legacyConfig.toRealPath(new LinkOption[0]), legacyConfigBackup, StandardCopyOption.REPLACE_EXISTING);
                if (Files.isSymbolicLink(legacyConfig)) {
                    Files.delete(legacyConfig);
                }
                final Path replacementFile = legacy.resolveSibling(legacyFileName + "-README.txt");
                if (Files.notExists(replacementFile, new LinkOption[0])) {
                    Files.createFile(replacementFile, (FileAttribute<?>[])new FileAttribute[0]);
                    Files.writeString(replacementFile, String.format("""
                                                                     The global and world default configuration files have moved to %s
                                                                     and the world-specific configuration file has been moved inside
                                                                     the respective world folder.
                                                                     
                                                                     See https://docs.papermc.io/paper/configuration for more information.
                                                                     """, configDir.toAbsolutePath()), new OpenOption[0]);
                }
                convert(legacyConfigBackup, configDir, worldFolder, spigotConfig);
            }
            catch (final IOException ex) {
                throw new RuntimeException("Could not convert '" + legacyFileName + "' to the new configuration format", (Throwable)ex);
            }
        }
        try {
            createDirectoriesSymlinkAware(configDir);
            return new PaperConfigurations(configDir);
        }
        catch (final IOException ex2) {
            throw new RuntimeException("Could not setup PaperConfigurations", ex2);
        }
    }
    
    private static void convert(final Path legacyConfig, final Path configDir, final Path worldFolder, final File spigotConfig) throws Exception {
        createDirectoriesSymlinkAware(configDir);
        final YamlConfigurationLoader legacyLoader = ConfigurationLoaders.naturallySortedWithoutHeader(legacyConfig);
        final YamlConfigurationLoader globalLoader = ConfigurationLoaders.naturallySortedWithoutHeader(configDir.resolve("paper-global.yml"));
        final YamlConfigurationLoader worldDefaultsLoader = ConfigurationLoaders.naturallySortedWithoutHeader(configDir.resolve("paper-world-defaults.yml"));
        final ConfigurationNode legacy = legacyLoader.load();
        Preconditions.checkState(!legacy.virtual(), (Object)"can't be virtual");
        final int version = legacy.node(new Object[] { "config-version" }).getInt();
        final ConfigurationNode legacyWorldSettings = legacy.node(new Object[] { "world-settings" }).copy();
        Preconditions.checkState(!legacyWorldSettings.virtual(), (Object)"can't be virtual");
        legacy.removeChild((Object)"world-settings");
        final YamlConfiguration spigotConfiguration = loadLegacyConfigFile(spigotConfig);
        LegacyPaperConfig.transformation(spigotConfiguration).apply(legacy);
        spigotConfiguration.save(spigotConfig);
        legacy.mergeFrom(legacy.node(new Object[] { "settings" }));
        legacy.removeChild((Object)"settings");
        LegacyPaperConfig.toNewFormat().apply(legacy);
        globalLoader.save(legacy);
        final ConfigurationNode worldDefaults = legacyWorldSettings.node(new Object[] { "default" }).copy();
        Preconditions.checkState(!worldDefaults.virtual());
        worldDefaults.node(new Object[] { "config-version" }).raw((Object)version);
        legacyWorldSettings.removeChild((Object)"default");
        LegacyPaperWorldConfig.transformation().apply(worldDefaults);
        LegacyPaperWorldConfig.toNewFormat().apply(worldDefaults);
        worldDefaultsLoader.save(worldDefaults);
        legacyWorldSettings.childrenMap().forEach((world, legacyWorldNode) -> {
            try {
                legacyWorldNode.node(new Object[] { "config-version" }).raw((Object)version);
                LegacyPaperWorldConfig.transformation().apply(legacyWorldNode);
                LegacyPaperWorldConfig.toNewFormat().apply(legacyWorldNode);
                ConfigurationLoaders.naturallySortedWithoutHeader(worldFolder.resolve(world.toString()).resolve("paper-world.yml")).save(legacyWorldNode);
            }
            catch (final ConfigurateException ex) {
                ex.printStackTrace();
            }
        });
    }
    
    private static boolean needsConverting(final Path legacyConfig) {
        return Files.exists(legacyConfig, new LinkOption[0]) && Files.isRegularFile(legacyConfig, new LinkOption[0]);
    }
    
    @Deprecated
    public YamlConfiguration createLegacyObject(final MinecraftServer server) {
        final YamlConfiguration global = YamlConfiguration.loadConfiguration(super.globalFolder.resolve(super.globalConfigFileName).toFile());
        final ConfigurationSection worlds = global.createSection("__________WORLDS__________");
        worlds.set("__defaults__", YamlConfiguration.loadConfiguration(super.globalFolder.resolve(super.defaultWorldConfigFileName).toFile()));
        for (final ServerLevel level : server.getAllLevels()) {
            worlds.set(level.getWorld().getName(), YamlConfiguration.loadConfiguration(this.getWorldConfigFile(level).toFile()));
        }
        return global;
    }
    
    @Deprecated
    public static YamlConfiguration loadLegacyConfigFile(final File configFile) throws Exception {
        final YamlConfiguration config = new YamlConfiguration();
        if (configFile.exists()) {
            try {
                config.load(configFile);
            }
            catch (final Exception ex) {
                throw new Exception("Failed to load configuration file: " + configFile.getName(), (Throwable)ex);
            }
        }
        return config;
    }
    
    @VisibleForTesting
    static ConfigurationNode createForTesting(final RegistryAccess registryAccess) {
        final ObjectMapper.Factory factory = defaultGlobalFactoryBuilder(ObjectMapper.factoryBuilder()).build();
        final ConfigurationOptions options = defaultGlobalOptions(registryAccess, defaultOptions(ConfigurationOptions.defaults())).serializers(builder -> builder.register(type -> ConfigurationPart.class.isAssignableFrom(GenericTypeReflector.erase(type)), factory.asTypeSerializer()));
        return (ConfigurationNode)BasicConfigurationNode.root(options);
    }
    
    static void createDirectoriesSymlinkAware(final Path path) throws IOException {
        if (!Files.isDirectory(path, new LinkOption[0])) {
            Files.createDirectories(path, (FileAttribute<?>[])new FileAttribute[0]);
        }
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
        GLOBAL_HEADER = String.format("""
                                      This is the global configuration file for Paper.
                                      As you can see, there's a lot to configure. Some options may impact gameplay, so use
                                      with caution, and make sure you know what each option does before configuring.
                                      
                                      If you need help with the configuration or have any questions related to Paper,
                                      join us in our Discord or check the docs page.
                                      
                                      The world configuration options have been moved inside
                                      their respective world folder. The files are named %s
                                      
                                      File Reference: https://docs.papermc.io/paper/reference/global-configuration/
                                      Docs: https://docs.papermc.io/
                                      Discord: https://discord.gg/papermc
                                      Website: https://papermc.io/""", "paper-world.yml");
        WORLD_HEADER = (map -> String.format("""
                                             This is a world configuration file for Paper.
                                             This file may start empty but can be filled with settings to override ones in the %s/%s
                                             
                                             For more information, see https://docs.papermc.io/paper/reference/configuration/#per-world-configuration
                                             
                                             World: %s (%s)""", "config", "paper-world-defaults.yml", map.require(Configurations.WORLD_NAME), map.require(Configurations.WORLD_KEY)));
        SPIGOT_WORLD_DEFAULTS = Suppliers.memoize(() -> new SpigotWorldConfig(RandomStringUtils.randomAlphabetic(255)) {
            @Override
            public void init() {
                SpigotConfig.readConfig(SpigotWorldConfig.class, this);
            }
        });
        SPIGOT_WORLD_CONFIG_CONTEXT_KEY = new ContextKey<Supplier<SpigotWorldConfig>>(new TypeToken<Supplier<SpigotWorldConfig>>() {}, "spigot world config");
        DEFAULT_AWARE_TRANSFORMATIONS = List.of((Transformations.DefaultsAware)FeatureSeedsGeneration::apply);
    }
}
