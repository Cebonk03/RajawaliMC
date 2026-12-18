package io.papermc.paper.configuration;

import com.google.common.base.Preconditions;
import com.mojang.logging.LogUtils;
import io.leangen.geantyref.TypeToken;
import io.papermc.paper.configuration.constraint.Constraint;
import io.papermc.paper.configuration.constraint.Constraints;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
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
import org.spongepowered.configurate.objectmapping.ObjectMapper.Factory;
import org.spongepowered.configurate.objectmapping.ObjectMapper.Mutable;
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
   public static final Configurations.ContextKey<Path> WORLD_DIRECTORY = new Configurations.ContextKey<>(Path.class, "world directory");
   public static final Configurations.ContextKey<String> WORLD_NAME = new Configurations.ContextKey<>(String.class, "world name");
   public static final Configurations.ContextKey<Identifier> WORLD_KEY = new Configurations.ContextKey<>(Identifier.class, "world key");
   public static final Configurations.ContextKey<Void> FIRST_DEFAULT = new Configurations.ContextKey<>(Void.class, "first default");
   public static final Configurations.ContextKey<RegistryAccess> REGISTRY_ACCESS = new Configurations.ContextKey<>(RegistryAccess.class, "registry access");
   public static final Configurations.ContextKey<GameRules> GAME_RULES = new Configurations.ContextKey<>(GameRules.class, "game rules");

   public Configurations(
      Path globalFolder,
      Class<G> globalConfigType,
      Class<W> worldConfigClass,
      String globalConfigFileName,
      String defaultWorldConfigFileName,
      String worldConfigFileName
   ) {
      this.globalFolder = globalFolder;
      this.globalConfigClass = globalConfigType;
      this.worldConfigClass = worldConfigClass;
      this.globalConfigFileName = globalConfigFileName;
      this.defaultWorldConfigFileName = defaultWorldConfigFileName;
      this.worldConfigFileName = worldConfigFileName;
   }

   protected org.spongepowered.configurate.objectmapping.ObjectMapper.Factory.Builder createObjectMapper() {
      return ObjectMapper.factoryBuilder()
         .addConstraint(Constraint.class, new Constraint.Factory())
         .addConstraint(Constraints.Min.class, Number.class, new Constraints.Min.Factory())
         .addConstraint(Constraints.Max.class, Number.class, new Constraints.Max.Factory());
   }

   protected org.spongepowered.configurate.yaml.YamlConfigurationLoader.Builder createLoaderBuilder() {
      return ConfigurationLoaders.naturallySorted();
   }

   protected abstract boolean isConfigType(Type var1);

   protected abstract int globalConfigVersion();

   protected abstract int worldConfigVersion();

   protected org.spongepowered.configurate.objectmapping.ObjectMapper.Factory.Builder createGlobalObjectMapperFactoryBuilder() {
      return this.createObjectMapper();
   }

   @MustBeInvokedByOverriders
   protected org.spongepowered.configurate.yaml.YamlConfigurationLoader.Builder createGlobalLoaderBuilder(RegistryAccess registryAccess) {
      return this.createLoaderBuilder();
   }

   static <T> CheckedFunction<ConfigurationNode, T, SerializationException> creator(Class<? extends T> type, boolean refreshNode) {
      return node -> {
         T instance = node.require((Class<T>)type);
         if (refreshNode) {
            node.set((Type)type, instance);
         }

         return instance;
      };
   }

   static <T> CheckedFunction<ConfigurationNode, T, SerializationException> reloader(Class<T> type, T instance) {
      return node -> {
         Factory factory = Objects.requireNonNull(node.options().serializers().<T>get(type));
         Mutable<T> mutable = (Mutable<T>)factory.<T>get(type);
         mutable.load(instance, node);
         return instance;
      };
   }

   public G initializeGlobalConfiguration(RegistryAccess registryAccess) throws ConfigurateException {
      return this.initializeGlobalConfiguration(registryAccess, creator(this.globalConfigClass, true));
   }

   private void trySaveFileNode(YamlConfigurationLoader loader, ConfigurationNode node, String filename) throws ConfigurateException {
      try {
         loader.save(node);
      } catch (ConfigurateException ex) {
         if (!(ex.getCause() instanceof AccessDeniedException)) {
            throw ex;
         }

         LOGGER.warn(
            "Could not save {}: Paper could not persist the full set of configuration settings in the configuration file. Any setting missing from the configuration file will be set with its default value in memory. Admins should make sure to review the configuration documentation at https://docs.papermc.io/paper/configuration for more details.",
            filename,
            ex
         );
      }
   }

   protected G initializeGlobalConfiguration(RegistryAccess registryAccess, CheckedFunction<ConfigurationNode, G, SerializationException> creator) throws ConfigurateException {
      Path configFile = this.globalFolder.resolve(this.globalConfigFileName);
      YamlConfigurationLoader loader = this.createGlobalLoaderBuilder(registryAccess)
         .defaultOptions(this.applyObjectMapperFactory(this.createGlobalObjectMapperFactoryBuilder().build()))
         .path(configFile)
         .build();
      ConfigurationNode node;
      if (Files.notExists(configFile)) {
         node = CommentedConfigurationNode.root(loader.defaultOptions());
         node.node("_version").raw(this.globalConfigVersion());
         GlobalConfiguration.isFirstStart = true;
      } else {
         node = loader.load();
         this.verifyGlobalConfigVersion(node);
      }

      this.applyGlobalConfigTransformations(node);
      G instance = creator.apply(node);
      this.trySaveFileNode(loader, node, configFile.toString());
      return instance;
   }

   protected void verifyGlobalConfigVersion(ConfigurationNode globalNode) {
      ConfigurationNode version = globalNode.node("_version");
      if (version.virtual()) {
         LOGGER.warn("The global config file didn't have a version set, assuming latest");
         version.raw(this.globalConfigVersion());
      } else if (version.getInt() > this.globalConfigVersion()) {
         LOGGER.error(
            "Loading a newer configuration than is supported ({} > {})! You may have to backup & delete your global config file to start the server.",
            version.getInt(),
            this.globalConfigVersion()
         );
      }
   }

   protected void applyGlobalConfigTransformations(ConfigurationNode node) throws ConfigurateException {
   }

   @MustBeInvokedByOverriders
   protected Configurations.ContextMap.Builder createDefaultContextMap(RegistryAccess registryAccess) {
      return Configurations.ContextMap.builder().put(WORLD_NAME, "__world_defaults__").put(WORLD_KEY, WORLD_DEFAULTS_KEY).put(REGISTRY_ACCESS, registryAccess);
   }

   public void initializeWorldDefaultsConfiguration(RegistryAccess registryAccess) throws ConfigurateException {
      Configurations.ContextMap contextMap = this.createDefaultContextMap(registryAccess).put(FIRST_DEFAULT).build();
      Path configFile = this.globalFolder.resolve(this.defaultWorldConfigFileName);
      Configurations.DefaultWorldLoader result = this.createDefaultWorldLoader(false, contextMap, configFile);
      YamlConfigurationLoader loader = result.loader();
      ConfigurationNode node = loader.load();
      this.defaultsNode = node;
      if (result.isNewFile()) {
         node.node("_version").raw(this.worldConfigVersion());
      } else {
         this.verifyWorldConfigVersion(contextMap, node);
      }

      this.applyWorldConfigTransformations(contextMap, node, null);
      W instance = node.require(this.worldConfigClass);
      node.set(this.worldConfigClass, instance);
      this.trySaveFileNode(loader, node, configFile.toString());
   }

   private Configurations.DefaultWorldLoader createDefaultWorldLoader(boolean requireFile, Configurations.ContextMap contextMap, Path configFile) {
      boolean willCreate = Files.notExists(configFile);
      if (requireFile && willCreate) {
         throw new IllegalStateException("World defaults configuration file '" + configFile + "' doesn't exist");
      } else {
         return new Configurations.DefaultWorldLoader(
            this.createWorldConfigLoaderBuilder(contextMap)
               .defaultOptions(this.applyObjectMapperFactory(this.createWorldObjectMapperFactoryBuilder(contextMap).build()))
               .path(configFile)
               .build(),
            willCreate
         );
      }
   }

   protected org.spongepowered.configurate.objectmapping.ObjectMapper.Factory.Builder createWorldObjectMapperFactoryBuilder(
      Configurations.ContextMap contextMap
   ) {
      return this.createObjectMapper();
   }

   @MustBeInvokedByOverriders
   protected org.spongepowered.configurate.yaml.YamlConfigurationLoader.Builder createWorldConfigLoaderBuilder(Configurations.ContextMap contextMap) {
      return this.createLoaderBuilder();
   }

   public W createWorldConfig(Configurations.ContextMap contextMap) throws IOException {
      return this.createWorldConfig(contextMap, creator(this.worldConfigClass, false));
   }

   protected W createWorldConfig(Configurations.ContextMap contextMap, CheckedFunction<ConfigurationNode, W, SerializationException> creator) throws IOException {
      return this.createWorldConfig(contextMap, creator, true).config();
   }

   protected Configurations.WorldConfigurationResult<W> createWorldConfig(
      Configurations.ContextMap contextMap, CheckedFunction<ConfigurationNode, W, SerializationException> creator, boolean createIfNotExists
   ) throws IOException {
      Preconditions.checkArgument(!contextMap.isDefaultWorldContext(), "cannot create world map with default world context");
      Preconditions.checkArgument(this.defaultsNode != null, "defaults have not been initialized yet");
      boolean newFile = false;
      Path dir = contextMap.require(WORLD_DIRECTORY);
      Path worldConfigFile = dir.resolve(this.worldConfigFileName);
      if (Files.notExists(worldConfigFile)) {
         if (!createIfNotExists) {
            return new Configurations.WorldConfigurationResult<>(creator.apply(this.defaultsNode), newFile);
         }

         PaperConfigurations.createDirectoriesSymlinkAware(dir);
         Files.createFile(worldConfigFile);
         newFile = true;
      }

      YamlConfigurationLoader worldLoader = this.createWorldConfigLoaderBuilder(contextMap)
         .defaultOptions(this.applyObjectMapperFactory(this.createWorldObjectMapperFactoryBuilder(contextMap).build()))
         .path(worldConfigFile)
         .build();
      ConfigurationNode worldNode = worldLoader.load();
      if (newFile) {
         worldNode.node("_version").set(this.worldConfigVersion());
      } else {
         this.verifyWorldConfigVersion(contextMap, worldNode);
      }

      this.applyWorldConfigTransformations(contextMap, worldNode, this.defaultsNode);
      this.applyDefaultsAwareWorldConfigTransformations(contextMap, worldNode, this.defaultsNode);
      this.trySaveFileNode(worldLoader, worldNode, worldConfigFile.toString());
      worldNode.mergeFrom(this.defaultsNode);
      return new Configurations.WorldConfigurationResult<>(creator.apply(worldNode), newFile);
   }

   protected void verifyWorldConfigVersion(Configurations.ContextMap contextMap, ConfigurationNode worldNode) {
      ConfigurationNode version = worldNode.node("_version");
      String worldName = contextMap.require(WORLD_NAME);
      if (version.virtual()) {
         if (worldName.equals("__world_defaults__")) {
            LOGGER.warn("The world defaults config file didn't have a version set, assuming latest");
         } else {
            LOGGER.warn("The world config file for " + worldName + " didn't have a version set, assuming latest");
         }

         version.raw(this.worldConfigVersion());
      } else if (version.getInt() > this.worldConfigVersion()) {
         String msg = "Loading a newer configuration than is supported ({} > {})! ";
         if (worldName.equals("__world_defaults__")) {
            msg = msg + "You may have to backup & delete the world defaults config file to start the server.";
         } else {
            msg = msg + "You may have to backup & delete the " + worldName + " config file to start the server.";
         }

         LOGGER.error(msg, version.getInt(), this.worldConfigVersion());
      }
   }

   protected void applyWorldConfigTransformations(Configurations.ContextMap contextMap, ConfigurationNode node, @Nullable ConfigurationNode defaultsNode) throws ConfigurateException {
   }

   protected void applyDefaultsAwareWorldConfigTransformations(
      Configurations.ContextMap contextMap, ConfigurationNode worldNode, ConfigurationNode defaultsNode
   ) throws ConfigurateException {
   }

   private UnaryOperator<ConfigurationOptions> applyObjectMapperFactory(Factory factory) {
      return options -> options.serializers(builder -> builder.register(this::isConfigType, factory.asTypeSerializer()).registerAnnotatedObjects(factory));
   }

   public Path getWorldConfigFile(ServerLevel level) {
      return level.levelStorageAccess.levelDirectory.path().resolve(this.worldConfigFileName);
   }

   public record ContextKey<T>(TypeToken<T> type, String name) {
      public ContextKey(Class<T> type, String name) {
         this(TypeToken.get(type), name);
      }

      @Override
      public String toString() {
         return "ContextKey{" + this.name + "}";
      }
   }

   public static class ContextMap {
      private static final Object VOID = new Object();
      private final Map<Configurations.ContextKey<?>, Object> backingMap;

      public static Configurations.ContextMap.Builder builder() {
         return new Configurations.ContextMap.Builder();
      }

      private ContextMap(Map<Configurations.ContextKey<?>, Object> map) {
         this.backingMap = Map.copyOf(map);
      }

      public <T> T require(Configurations.ContextKey<T> key) {
         Object value = this.backingMap.get(key);
         if (value == null) {
            throw new NoSuchElementException("No element found for " + key + " with type " + key.type());
         } else if (value == VOID) {
            throw new IllegalArgumentException("Cannot get the value of a Void key");
         } else {
            return (T)value;
         }
      }

      public <T> @Nullable T get(Configurations.ContextKey<T> key) {
         return (T)this.backingMap.get(key);
      }

      public boolean has(Configurations.ContextKey<?> key) {
         return this.backingMap.containsKey(key);
      }

      public boolean isDefaultWorldContext() {
         return this.require(Configurations.WORLD_KEY).equals(Configurations.WORLD_DEFAULTS_KEY);
      }

      public static class Builder {
         private final Map<Configurations.ContextKey<?>, Object> buildingMap = new HashMap<>();

         private Builder() {
         }

         public <T> Configurations.ContextMap.Builder put(Configurations.ContextKey<T> key, T value) {
            this.buildingMap.put(key, value);
            return this;
         }

         public Configurations.ContextMap.Builder put(Configurations.ContextKey<Void> key) {
            this.buildingMap.put(key, Configurations.ContextMap.VOID);
            return this;
         }

         public Configurations.ContextMap build() {
            return new Configurations.ContextMap(this.buildingMap);
         }
      }
   }

   private record DefaultWorldLoader(YamlConfigurationLoader loader, boolean isNewFile) {
   }

   public record WorldConfigurationResult<W>(W config, boolean newFile) {
   }
}
