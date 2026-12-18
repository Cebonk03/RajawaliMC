/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration;

import com.google.common.base.Preconditions;
import com.mojang.logging.LogUtils;
import io.leangen.geantyref.TypeToken;
import io.papermc.paper.configuration.ConfigurationLoaders;
import io.papermc.paper.configuration.GlobalConfiguration;
import io.papermc.paper.configuration.PaperConfigurations;
import io.papermc.paper.configuration.WorldConfigsCache;
import io.papermc.paper.configuration.constraint.Constraint;
import io.papermc.paper.configuration.constraint.Constraints;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.UnaryOperator;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gamerules.GameRules;
import org.jetbrains.annotations.MustBeInvokedByOverriders;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.ConfigurationOptions;
import org.spongepowered.configurate.objectmapping.ObjectMapper;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.util.CheckedFunction;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

public abstract class Configurations<G, W> {
    private static final Logger LOGGER = LogUtils.getClassLogger();
    public static final String WORLD_DEFAULTS = "__world_defaults__";
    public static final Identifier WORLD_DEFAULTS_KEY = Identifier.fromNamespaceAndPath("configurations", "__world_defaults__");
    protected final Path globalFolder;
    protected final Class<G> globalConfigClass;
    protected final Class<W> worldConfigClass;
    protected final String globalConfigFileName;
    protected final String defaultWorldConfigFileName;
    protected final String worldConfigFileName;
    protected @Nullable ConfigurationNode defaultsNode = null;
    protected final WorldConfigsCache worldConfigsCache = new WorldConfigsCache();
    public static final ContextKey<Path> WORLD_DIRECTORY = new ContextKey<Path>(Path.class, "world directory");
    public static final ContextKey<String> WORLD_NAME = new ContextKey<String>(String.class, "world name");
    public static final ContextKey<Identifier> WORLD_KEY = new ContextKey<Identifier>(Identifier.class, "world key");
    public static final ContextKey<Void> FIRST_DEFAULT = new ContextKey<Void>(Void.class, "first default");
    public static final ContextKey<RegistryAccess> REGISTRY_ACCESS = new ContextKey<RegistryAccess>(RegistryAccess.class, "registry access");
    public static final ContextKey<GameRules> GAME_RULES = new ContextKey<GameRules>(GameRules.class, "game rules");

    public Configurations(Path globalFolder, Class<G> globalConfigType, Class<W> worldConfigClass, String globalConfigFileName, String defaultWorldConfigFileName, String worldConfigFileName) {
        this.globalFolder = globalFolder;
        this.globalConfigClass = globalConfigType;
        this.worldConfigClass = worldConfigClass;
        this.globalConfigFileName = globalConfigFileName;
        this.defaultWorldConfigFileName = defaultWorldConfigFileName;
        this.worldConfigFileName = worldConfigFileName;
    }

    protected ObjectMapper.Factory.Builder createObjectMapper() {
        return ObjectMapper.factoryBuilder().addConstraint(Constraint.class, new Constraint.Factory()).addConstraint(Constraints.Min.class, Number.class, new Constraints.Min.Factory()).addConstraint(Constraints.Max.class, Number.class, new Constraints.Max.Factory());
    }

    protected YamlConfigurationLoader.Builder createLoaderBuilder() {
        return ConfigurationLoaders.naturallySorted();
    }

    protected abstract boolean isConfigType(Type var1);

    protected abstract int globalConfigVersion();

    protected abstract int worldConfigVersion();

    protected ObjectMapper.Factory.Builder createGlobalObjectMapperFactoryBuilder() {
        return this.createObjectMapper();
    }

    @MustBeInvokedByOverriders
    protected YamlConfigurationLoader.Builder createGlobalLoaderBuilder(RegistryAccess registryAccess) {
        return this.createLoaderBuilder();
    }

    static <T> CheckedFunction<ConfigurationNode, T, SerializationException> creator(Class<? extends T> type, boolean refreshNode) {
        return node -> {
            Object instance = node.require(type);
            if (refreshNode) {
                node.set((Type)type, instance);
            }
            return instance;
        };
    }

    static <T> CheckedFunction<ConfigurationNode, T, SerializationException> reloader(Class<T> type, T instance) {
        return node -> {
            ObjectMapper.Factory factory = (ObjectMapper.Factory)((Object)Objects.requireNonNull(node.options().serializers().get(type)));
            ObjectMapper.Mutable mutable = (ObjectMapper.Mutable)factory.get(type);
            mutable.load(instance, (ConfigurationNode)node);
            return instance;
        };
    }

    public G initializeGlobalConfiguration(RegistryAccess registryAccess) throws ConfigurateException {
        return this.initializeGlobalConfiguration(registryAccess, Configurations.creator(this.globalConfigClass, true));
    }

    private void trySaveFileNode(YamlConfigurationLoader loader, ConfigurationNode node, String filename) throws ConfigurateException {
        try {
            loader.save(node);
        }
        catch (ConfigurateException ex) {
            if (ex.getCause() instanceof AccessDeniedException) {
                LOGGER.warn("Could not save {}: Paper could not persist the full set of configuration settings in the configuration file. Any setting missing from the configuration file will be set with its default value in memory. Admins should make sure to review the configuration documentation at https://docs.papermc.io/paper/configuration for more details.", (Object)filename, (Object)ex);
            }
            throw ex;
        }
    }

    protected G initializeGlobalConfiguration(RegistryAccess registryAccess, CheckedFunction<ConfigurationNode, G, SerializationException> creator) throws ConfigurateException {
        Object node;
        Path configFile = this.globalFolder.resolve(this.globalConfigFileName);
        YamlConfigurationLoader loader = ((YamlConfigurationLoader.Builder)((YamlConfigurationLoader.Builder)this.createGlobalLoaderBuilder(registryAccess).defaultOptions(this.applyObjectMapperFactory(this.createGlobalObjectMapperFactoryBuilder().build()))).path(configFile)).build();
        if (Files.notExists(configFile, new LinkOption[0])) {
            node = CommentedConfigurationNode.root(loader.defaultOptions());
            node.node("_version").raw(this.globalConfigVersion());
            GlobalConfiguration.isFirstStart = true;
        } else {
            node = loader.load();
            this.verifyGlobalConfigVersion((ConfigurationNode)node);
        }
        this.applyGlobalConfigTransformations((ConfigurationNode)node);
        G instance = creator.apply((ConfigurationNode)node);
        this.trySaveFileNode(loader, (ConfigurationNode)node, configFile.toString());
        return instance;
    }

    protected void verifyGlobalConfigVersion(ConfigurationNode globalNode) {
        ConfigurationNode version = globalNode.node("_version");
        if (version.virtual()) {
            LOGGER.warn("The global config file didn't have a version set, assuming latest");
            version.raw(this.globalConfigVersion());
        } else if (version.getInt() > this.globalConfigVersion()) {
            LOGGER.error("Loading a newer configuration than is supported ({} > {})! You may have to backup & delete your global config file to start the server.", (Object)version.getInt(), (Object)this.globalConfigVersion());
        }
    }

    protected void applyGlobalConfigTransformations(ConfigurationNode node) throws ConfigurateException {
    }

    @MustBeInvokedByOverriders
    protected ContextMap.Builder createDefaultContextMap(RegistryAccess registryAccess) {
        return ContextMap.builder().put(WORLD_NAME, WORLD_DEFAULTS).put(WORLD_KEY, WORLD_DEFAULTS_KEY).put(REGISTRY_ACCESS, registryAccess);
    }

    public void initializeWorldDefaultsConfiguration(RegistryAccess registryAccess) throws ConfigurateException {
        ContextMap contextMap = this.createDefaultContextMap(registryAccess).put(FIRST_DEFAULT).build();
        Path configFile = this.globalFolder.resolve(this.defaultWorldConfigFileName);
        DefaultWorldLoader result = this.createDefaultWorldLoader(false, contextMap, configFile);
        YamlConfigurationLoader loader = result.loader();
        Object node = loader.load();
        this.defaultsNode = node;
        if (result.isNewFile()) {
            node.node("_version").raw(this.worldConfigVersion());
        } else {
            this.verifyWorldConfigVersion(contextMap, (ConfigurationNode)node);
        }
        this.applyWorldConfigTransformations(contextMap, (ConfigurationNode)node, null);
        W instance = node.require(this.worldConfigClass);
        node.set(this.worldConfigClass, instance);
        this.trySaveFileNode(loader, (ConfigurationNode)node, configFile.toString());
    }

    private DefaultWorldLoader createDefaultWorldLoader(boolean requireFile, ContextMap contextMap, Path configFile) {
        boolean willCreate = Files.notExists(configFile, new LinkOption[0]);
        if (requireFile && willCreate) {
            throw new IllegalStateException("World defaults configuration file '" + String.valueOf(configFile) + "' doesn't exist");
        }
        return new DefaultWorldLoader(((YamlConfigurationLoader.Builder)((YamlConfigurationLoader.Builder)this.createWorldConfigLoaderBuilder(contextMap).defaultOptions(this.applyObjectMapperFactory(this.createWorldObjectMapperFactoryBuilder(contextMap).build()))).path(configFile)).build(), willCreate);
    }

    protected ObjectMapper.Factory.Builder createWorldObjectMapperFactoryBuilder(ContextMap contextMap) {
        return this.createObjectMapper();
    }

    @MustBeInvokedByOverriders
    protected YamlConfigurationLoader.Builder createWorldConfigLoaderBuilder(ContextMap contextMap) {
        return this.createLoaderBuilder();
    }

    public W createWorldConfig(ContextMap contextMap) throws IOException {
        return this.createWorldConfig(contextMap, Configurations.creator(this.worldConfigClass, false));
    }

    protected W createWorldConfig(ContextMap contextMap, CheckedFunction<ConfigurationNode, W, SerializationException> creator) throws IOException {
        return this.createWorldConfig(contextMap, creator, true).config();
    }

    protected WorldConfigurationResult<W> createWorldConfig(ContextMap contextMap, CheckedFunction<ConfigurationNode, W, SerializationException> creator, boolean createIfNotExists) throws IOException {
        Preconditions.checkArgument(!contextMap.isDefaultWorldContext(), "cannot create world map with default world context");
        Preconditions.checkArgument(this.defaultsNode != null, "defaults have not been initialized yet");
        boolean newFile = false;
        Path dir = contextMap.require(WORLD_DIRECTORY);
        Path worldConfigFile = dir.resolve(this.worldConfigFileName);
        if (Files.notExists(worldConfigFile, new LinkOption[0])) {
            if (!createIfNotExists) {
                return new WorldConfigurationResult<W>(creator.apply(this.defaultsNode), newFile);
            }
            PaperConfigurations.createDirectoriesSymlinkAware(dir);
            Files.createFile(worldConfigFile, new FileAttribute[0]);
            newFile = true;
        }
        YamlConfigurationLoader worldLoader = ((YamlConfigurationLoader.Builder)((YamlConfigurationLoader.Builder)this.createWorldConfigLoaderBuilder(contextMap).defaultOptions(this.applyObjectMapperFactory(this.createWorldObjectMapperFactoryBuilder(contextMap).build()))).path(worldConfigFile)).build();
        Object worldNode = worldLoader.load();
        if (newFile) {
            worldNode.node("_version").set(this.worldConfigVersion());
        } else {
            this.verifyWorldConfigVersion(contextMap, (ConfigurationNode)worldNode);
        }
        this.applyWorldConfigTransformations(contextMap, (ConfigurationNode)worldNode, this.defaultsNode);
        this.applyDefaultsAwareWorldConfigTransformations(contextMap, (ConfigurationNode)worldNode, this.defaultsNode);
        this.trySaveFileNode(worldLoader, (ConfigurationNode)worldNode, worldConfigFile.toString());
        worldNode.mergeFrom(this.defaultsNode);
        return new WorldConfigurationResult<W>(creator.apply((ConfigurationNode)worldNode), newFile);
    }

    protected void verifyWorldConfigVersion(ContextMap contextMap, ConfigurationNode worldNode) {
        ConfigurationNode version = worldNode.node("_version");
        String worldName = contextMap.require(WORLD_NAME);
        if (version.virtual()) {
            if (worldName.equals(WORLD_DEFAULTS)) {
                LOGGER.warn("The world defaults config file didn't have a version set, assuming latest");
            } else {
                LOGGER.warn("The world config file for " + worldName + " didn't have a version set, assuming latest");
            }
            version.raw(this.worldConfigVersion());
        } else if (version.getInt() > this.worldConfigVersion()) {
            Object msg = "Loading a newer configuration than is supported ({} > {})! ";
            msg = worldName.equals(WORLD_DEFAULTS) ? (String)msg + "You may have to backup & delete the world defaults config file to start the server." : (String)msg + "You may have to backup & delete the " + worldName + " config file to start the server.";
            LOGGER.error((String)msg, (Object)version.getInt(), (Object)this.worldConfigVersion());
        }
    }

    protected void applyWorldConfigTransformations(ContextMap contextMap, ConfigurationNode node, @Nullable ConfigurationNode defaultsNode) throws ConfigurateException {
    }

    protected void applyDefaultsAwareWorldConfigTransformations(ContextMap contextMap, ConfigurationNode worldNode, ConfigurationNode defaultsNode) throws ConfigurateException {
    }

    private UnaryOperator<ConfigurationOptions> applyObjectMapperFactory(ObjectMapper.Factory factory) {
        return options -> options.serializers(builder -> builder.register(this::isConfigType, factory.asTypeSerializer()).registerAnnotatedObjects(factory));
    }

    public Path getWorldConfigFile(ServerLevel level) {
        return level.levelStorageAccess.levelDirectory.path().resolve(this.worldConfigFileName);
    }

    public static class ContextMap {
        private static final Object VOID = new Object();
        private final Map<ContextKey<?>, Object> backingMap;
        private static transient /* synthetic */ String PbpHnFRgHN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public static Builder builder() {
            return new Builder();
        }

        private ContextMap(Map<ContextKey<?>, Object> map) {
            this.backingMap = Map.copyOf(map);
        }

        public <T> T require(ContextKey<T> key) {
            @Nullable Object value = this.backingMap.get(key);
            if (value == null) {
                throw new NoSuchElementException("No element found for " + String.valueOf(key) + " with type " + String.valueOf(key.type()));
            }
            if (value == VOID) {
                throw new IllegalArgumentException("Cannot get the value of a Void key");
            }
            return (T)value;
        }

        public <T> @Nullable T get(ContextKey<T> key) {
            return (T)this.backingMap.get(key);
        }

        public boolean has(ContextKey<?> key) {
            return this.backingMap.containsKey(key);
        }

        public boolean isDefaultWorldContext() {
            return this.require(WORLD_KEY).equals(WORLD_DEFAULTS_KEY);
        }

        public static class Builder {
            private final Map<ContextKey<?>, Object> buildingMap = new HashMap();
            private static transient /* synthetic */ String SogpOoHpzw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            private Builder() {
            }

            public <T> Builder put(ContextKey<T> key, T value) {
                this.buildingMap.put(key, value);
                return this;
            }

            public Builder put(ContextKey<Void> key) {
                this.buildingMap.put(key, VOID);
                return this;
            }

            public ContextMap build() {
                return new ContextMap(this.buildingMap);
            }
        }
    }

    public record ContextKey<T>(TypeToken<T> type, String name) {
        private static transient /* synthetic */ String PCNTezHllz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public ContextKey(Class<T> type, String name) {
            this(TypeToken.get(type), name);
        }

        @Override
        public String toString() {
            return "ContextKey{" + this.name + "}";
        }
    }

    private record DefaultWorldLoader(YamlConfigurationLoader loader, boolean isNewFile) {
        private static transient /* synthetic */ String pvvFCNHTFD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    public record WorldConfigurationResult<W>(W config, boolean newFile) {
        private static transient /* synthetic */ String BxhsTKShOT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

