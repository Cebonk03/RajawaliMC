// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration;

import io.leangen.geantyref.TypeToken;
import java.util.HashMap;
import java.util.NoSuchElementException;
import java.util.Map;
import com.mojang.logging.LogUtils;
import java.util.Objects;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import net.minecraft.server.level.ServerLevel;
import java.util.function.Predicate;
import org.spongepowered.configurate.ConfigurationOptions;
import java.nio.file.attribute.FileAttribute;
import com.google.common.base.Preconditions;
import java.io.IOException;
import org.spongepowered.configurate.CommentedConfigurationNode;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.util.function.UnaryOperator;
import java.nio.file.AccessDeniedException;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.util.CheckedFunction;
import org.jetbrains.annotations.MustBeInvokedByOverriders;
import java.lang.reflect.Type;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import io.papermc.paper.configuration.constraint.Constraints;
import io.papermc.paper.configuration.constraint.Constraint;
import org.spongepowered.configurate.objectmapping.ObjectMapper;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.core.RegistryAccess;
import org.spongepowered.configurate.ConfigurationNode;
import java.nio.file.Path;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

public abstract class Configurations<G, W>
{
    private static final Logger LOGGER;
    public static final String WORLD_DEFAULTS = "__world_defaults__";
    public static final Identifier WORLD_DEFAULTS_KEY;
    protected final Path globalFolder;
    protected final Class<G> globalConfigClass;
    protected final Class<W> worldConfigClass;
    protected final String globalConfigFileName;
    protected final String defaultWorldConfigFileName;
    protected final String worldConfigFileName;
    protected ConfigurationNode defaultsNode;
    protected final WorldConfigsCache worldConfigsCache;
    public static final ContextKey<Path> WORLD_DIRECTORY;
    public static final ContextKey<String> WORLD_NAME;
    public static final ContextKey<Identifier> WORLD_KEY;
    public static final ContextKey<Void> FIRST_DEFAULT;
    public static final ContextKey<RegistryAccess> REGISTRY_ACCESS;
    public static final ContextKey<GameRules> GAME_RULES;
    
    public Configurations(final Path globalFolder, final Class<G> globalConfigType, final Class<W> worldConfigClass, final String globalConfigFileName, final String defaultWorldConfigFileName, final String worldConfigFileName) {
        this.defaultsNode = null;
        this.worldConfigsCache = new WorldConfigsCache();
        this.globalFolder = globalFolder;
        this.globalConfigClass = globalConfigType;
        this.worldConfigClass = worldConfigClass;
        this.globalConfigFileName = globalConfigFileName;
        this.defaultWorldConfigFileName = defaultWorldConfigFileName;
        this.worldConfigFileName = worldConfigFileName;
    }
    
    protected ObjectMapper.Factory.Builder createObjectMapper() {
        return ObjectMapper.factoryBuilder().addConstraint((Class)Constraint.class, (org.spongepowered.configurate.objectmapping.meta.Constraint.Factory)new Constraint.Factory()).addConstraint((Class)Constraints.Min.class, (Class)Number.class, (org.spongepowered.configurate.objectmapping.meta.Constraint.Factory)new Constraints.Min.Factory()).addConstraint((Class)Constraints.Max.class, (Class)Number.class, (org.spongepowered.configurate.objectmapping.meta.Constraint.Factory)new Constraints.Max.Factory());
    }
    
    protected YamlConfigurationLoader.Builder createLoaderBuilder() {
        return ConfigurationLoaders.naturallySorted();
    }
    
    protected abstract boolean isConfigType(final Type p0);
    
    protected abstract int globalConfigVersion();
    
    protected abstract int worldConfigVersion();
    
    protected ObjectMapper.Factory.Builder createGlobalObjectMapperFactoryBuilder() {
        return this.createObjectMapper();
    }
    
    @MustBeInvokedByOverriders
    protected YamlConfigurationLoader.Builder createGlobalLoaderBuilder(final RegistryAccess registryAccess) {
        return this.createLoaderBuilder();
    }
    
    static <T> CheckedFunction<ConfigurationNode, T, SerializationException> creator(final Class<? extends T> type, final boolean refreshNode) {
        return (CheckedFunction<ConfigurationNode, T, SerializationException>)(node -> {
            final Object instance = node.require(type);
            if (refreshNode) {
                node.set((Type)type, instance);
            }
            return instance;
        });
    }
    
    static <T> CheckedFunction<ConfigurationNode, T, SerializationException> reloader(final Class<T> type, final T instance) {
        return (CheckedFunction<ConfigurationNode, T, SerializationException>)(node -> {
            final ObjectMapper.Factory factory = Objects.requireNonNull((ObjectMapper.Factory)node.options().serializers().get(type));
            final ObjectMapper.Mutable<Object> mutable = (ObjectMapper.Mutable<Object>)factory.get(type);
            mutable.load(instance, node);
            return instance;
        });
    }
    
    public G initializeGlobalConfiguration(final RegistryAccess registryAccess) throws ConfigurateException {
        return this.initializeGlobalConfiguration(registryAccess, creator((Class<? extends G>)this.globalConfigClass, true));
    }
    
    private void trySaveFileNode(final YamlConfigurationLoader loader, final ConfigurationNode node, final String filename) throws ConfigurateException {
        try {
            loader.save(node);
        }
        catch (final ConfigurateException ex) {
            if (!(ex.getCause() instanceof AccessDeniedException)) {
                throw ex;
            }
            Configurations.LOGGER.warn("Could not save {}: Paper could not persist the full set of configuration settings in the configuration file. Any setting missing from the configuration file will be set with its default value in memory. Admins should make sure to review the configuration documentation at https://docs.papermc.io/paper/configuration for more details.", filename, ex);
        }
    }
    
    protected G initializeGlobalConfiguration(final RegistryAccess registryAccess, final CheckedFunction<ConfigurationNode, G, SerializationException> creator) throws ConfigurateException {
        final Path configFile = this.globalFolder.resolve(this.globalConfigFileName);
        final YamlConfigurationLoader loader = ((YamlConfigurationLoader.Builder)((YamlConfigurationLoader.Builder)this.createGlobalLoaderBuilder(registryAccess).defaultOptions((UnaryOperator)this.applyObjectMapperFactory(this.createGlobalObjectMapperFactoryBuilder().build()))).path(configFile)).build();
        ConfigurationNode node;
        if (Files.notExists(configFile, new LinkOption[0])) {
            node = (ConfigurationNode)CommentedConfigurationNode.root(loader.defaultOptions());
            node.node(new Object[] { "_version" }).raw((Object)this.globalConfigVersion());
            GlobalConfiguration.isFirstStart = true;
        }
        else {
            node = loader.load();
            this.verifyGlobalConfigVersion(node);
        }
        this.applyGlobalConfigTransformations(node);
        final G instance = (G)creator.apply((Object)node);
        this.trySaveFileNode(loader, node, configFile.toString());
        return instance;
    }
    
    protected void verifyGlobalConfigVersion(final ConfigurationNode globalNode) {
        final ConfigurationNode version = globalNode.node(new Object[] { "_version" });
        if (version.virtual()) {
            Configurations.LOGGER.warn("The global config file didn't have a version set, assuming latest");
            version.raw((Object)this.globalConfigVersion());
        }
        else if (version.getInt() > this.globalConfigVersion()) {
            Configurations.LOGGER.error("Loading a newer configuration than is supported ({} > {})! You may have to backup & delete your global config file to start the server.", (Object)version.getInt(), this.globalConfigVersion());
        }
    }
    
    protected void applyGlobalConfigTransformations(final ConfigurationNode node) throws ConfigurateException {
    }
    
    @MustBeInvokedByOverriders
    protected ContextMap.Builder createDefaultContextMap(final RegistryAccess registryAccess) {
        return ContextMap.builder().put(Configurations.WORLD_NAME, "__world_defaults__").put(Configurations.WORLD_KEY, Configurations.WORLD_DEFAULTS_KEY).put(Configurations.REGISTRY_ACCESS, registryAccess);
    }
    
    public void initializeWorldDefaultsConfiguration(final RegistryAccess registryAccess) throws ConfigurateException {
        final ContextMap contextMap = this.createDefaultContextMap(registryAccess).put(Configurations.FIRST_DEFAULT).build();
        final Path configFile = this.globalFolder.resolve(this.defaultWorldConfigFileName);
        final DefaultWorldLoader result = this.createDefaultWorldLoader(false, contextMap, configFile);
        final YamlConfigurationLoader loader = result.loader();
        final ConfigurationNode node = loader.load();
        this.defaultsNode = node;
        if (result.isNewFile()) {
            node.node(new Object[] { "_version" }).raw((Object)this.worldConfigVersion());
        }
        else {
            this.verifyWorldConfigVersion(contextMap, node);
        }
        this.applyWorldConfigTransformations(contextMap, node, null);
        final W instance = (W)node.require((Class)this.worldConfigClass);
        node.set((Class)this.worldConfigClass, (Object)instance);
        this.trySaveFileNode(loader, node, configFile.toString());
    }
    
    private DefaultWorldLoader createDefaultWorldLoader(final boolean requireFile, final ContextMap contextMap, final Path configFile) {
        final boolean willCreate = Files.notExists(configFile, new LinkOption[0]);
        if (requireFile && willCreate) {
            throw new IllegalStateException("World defaults configuration file '" + String.valueOf(configFile) + "' doesn't exist");
        }
        return new DefaultWorldLoader(((YamlConfigurationLoader.Builder)((YamlConfigurationLoader.Builder)this.createWorldConfigLoaderBuilder(contextMap).defaultOptions((UnaryOperator)this.applyObjectMapperFactory(this.createWorldObjectMapperFactoryBuilder(contextMap).build()))).path(configFile)).build(), willCreate);
    }
    
    protected ObjectMapper.Factory.Builder createWorldObjectMapperFactoryBuilder(final ContextMap contextMap) {
        return this.createObjectMapper();
    }
    
    @MustBeInvokedByOverriders
    protected YamlConfigurationLoader.Builder createWorldConfigLoaderBuilder(final ContextMap contextMap) {
        return this.createLoaderBuilder();
    }
    
    public W createWorldConfig(final ContextMap contextMap) throws IOException {
        return this.createWorldConfig(contextMap, creator((Class<? extends W>)this.worldConfigClass, false));
    }
    
    protected W createWorldConfig(final ContextMap contextMap, final CheckedFunction<ConfigurationNode, W, SerializationException> creator) throws IOException {
        return this.createWorldConfig(contextMap, creator, true).config();
    }
    
    protected WorldConfigurationResult<W> createWorldConfig(final ContextMap contextMap, final CheckedFunction<ConfigurationNode, W, SerializationException> creator, final boolean createIfNotExists) throws IOException {
        Preconditions.checkArgument(!contextMap.isDefaultWorldContext(), (Object)"cannot create world map with default world context");
        Preconditions.checkArgument(this.defaultsNode != null, (Object)"defaults have not been initialized yet");
        boolean newFile = false;
        final Path dir = contextMap.require(Configurations.WORLD_DIRECTORY);
        final Path worldConfigFile = dir.resolve(this.worldConfigFileName);
        if (Files.notExists(worldConfigFile, new LinkOption[0])) {
            if (!createIfNotExists) {
                return new WorldConfigurationResult<W>((W)creator.apply((Object)this.defaultsNode), newFile);
            }
            PaperConfigurations.createDirectoriesSymlinkAware(dir);
            Files.createFile(worldConfigFile, (FileAttribute<?>[])new FileAttribute[0]);
            newFile = true;
        }
        final YamlConfigurationLoader worldLoader = ((YamlConfigurationLoader.Builder)((YamlConfigurationLoader.Builder)this.createWorldConfigLoaderBuilder(contextMap).defaultOptions((UnaryOperator)this.applyObjectMapperFactory(this.createWorldObjectMapperFactoryBuilder(contextMap).build()))).path(worldConfigFile)).build();
        final ConfigurationNode worldNode = worldLoader.load();
        if (newFile) {
            worldNode.node(new Object[] { "_version" }).set((Object)this.worldConfigVersion());
        }
        else {
            this.verifyWorldConfigVersion(contextMap, worldNode);
        }
        this.applyWorldConfigTransformations(contextMap, worldNode, this.defaultsNode);
        this.applyDefaultsAwareWorldConfigTransformations(contextMap, worldNode, this.defaultsNode);
        this.trySaveFileNode(worldLoader, worldNode, worldConfigFile.toString());
        worldNode.mergeFrom(this.defaultsNode);
        return new WorldConfigurationResult<W>((W)creator.apply((Object)worldNode), newFile);
    }
    
    protected void verifyWorldConfigVersion(final ContextMap contextMap, final ConfigurationNode worldNode) {
        final ConfigurationNode version = worldNode.node(new Object[] { "_version" });
        final String worldName = contextMap.require(Configurations.WORLD_NAME);
        if (version.virtual()) {
            if (worldName.equals("__world_defaults__")) {
                Configurations.LOGGER.warn("The world defaults config file didn't have a version set, assuming latest");
            }
            else {
                Configurations.LOGGER.warn("The world config file for " + worldName + " didn't have a version set, assuming latest");
            }
            version.raw((Object)this.worldConfigVersion());
        }
        else if (version.getInt() > this.worldConfigVersion()) {
            String msg = "Loading a newer configuration than is supported ({} > {})! ";
            if (worldName.equals("__world_defaults__")) {
                msg += "You may have to backup & delete the world defaults config file to start the server.";
            }
            else {
                msg = msg + "You may have to backup & delete the " + worldName + " config file to start the server.";
            }
            Configurations.LOGGER.error(msg, (Object)version.getInt(), this.worldConfigVersion());
        }
    }
    
    protected void applyWorldConfigTransformations(final ContextMap contextMap, final ConfigurationNode node, final ConfigurationNode defaultsNode) throws ConfigurateException {
    }
    
    protected void applyDefaultsAwareWorldConfigTransformations(final ContextMap contextMap, final ConfigurationNode worldNode, final ConfigurationNode defaultsNode) throws ConfigurateException {
    }
    
    private UnaryOperator<ConfigurationOptions> applyObjectMapperFactory(final ObjectMapper.Factory factory) {
        return (UnaryOperator<ConfigurationOptions>)(options -> options.serializers(builder -> builder.register((Predicate)this::isConfigType, factory.asTypeSerializer()).registerAnnotatedObjects(factory)));
    }
    
    public Path getWorldConfigFile(final ServerLevel level) {
        return level.levelStorageAccess.levelDirectory.path().resolve(this.worldConfigFileName);
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
        WORLD_DEFAULTS_KEY = Identifier.fromNamespaceAndPath("configurations", "__world_defaults__");
        WORLD_DIRECTORY = new ContextKey<Path>(Path.class, "world directory");
        WORLD_NAME = new ContextKey<String>(String.class, "world name");
        WORLD_KEY = new ContextKey<Identifier>(Identifier.class, "world key");
        FIRST_DEFAULT = new ContextKey<Void>(Void.class, "first default");
        REGISTRY_ACCESS = new ContextKey<RegistryAccess>(RegistryAccess.class, "registry access");
        GAME_RULES = new ContextKey<GameRules>(GameRules.class, "game rules");
    }
    
    record DefaultWorldLoader(YamlConfigurationLoader loader, boolean isNewFile) {}
    
    record WorldConfigurationResult<W>(W config, boolean newFile) {}
    
    public static class ContextMap
    {
        private static final Object VOID;
        private final Map<ContextKey<?>, Object> backingMap;
        
        public static Builder builder() {
            return new Builder();
        }
        
        private ContextMap(final Map<ContextKey<?>, Object> map) {
            this.backingMap = Map.copyOf((Map<? extends ContextKey<?>, ?>)map);
        }
        
        public <T> T require(final ContextKey<T> key) {
            final Object value = this.backingMap.get(key);
            if (value == null) {
                throw new NoSuchElementException("No element found for " + String.valueOf(key) + " with type " + String.valueOf(key.type()));
            }
            if (value == ContextMap.VOID) {
                throw new IllegalArgumentException("Cannot get the value of a Void key");
            }
            return (T)value;
        }
        
        public <T> T get(final ContextKey<T> key) {
            return (T)this.backingMap.get(key);
        }
        
        public boolean has(final ContextKey<?> key) {
            return this.backingMap.containsKey(key);
        }
        
        public boolean isDefaultWorldContext() {
            return this.require(Configurations.WORLD_KEY).equals(Configurations.WORLD_DEFAULTS_KEY);
        }
        
        static {
            VOID = new Object();
        }
        
        public static class Builder
        {
            private final Map<ContextKey<?>, Object> buildingMap;
            
            private Builder() {
                this.buildingMap = new HashMap<ContextKey<?>, Object>();
            }
            
            public <T> Builder put(final ContextKey<T> key, final T value) {
                this.buildingMap.put(key, value);
                return this;
            }
            
            public Builder put(final ContextKey<Void> key) {
                this.buildingMap.put(key, ContextMap.VOID);
                return this;
            }
            
            public ContextMap build() {
                return new ContextMap(this.buildingMap);
            }
        }
    }
    
    record ContextKey<T>(TypeToken<T> type, String name) {
        public ContextKey(final Class<T> type, final String name) {
            this(TypeToken.get((Class)type), name);
        }
        
        @Override
        public String toString() {
            return "ContextKey{" + this.name;
        }
    }
}
