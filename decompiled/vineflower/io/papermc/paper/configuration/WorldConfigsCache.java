package io.papermc.paper.configuration;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gamerules.GameRules;
import org.spigotmc.SpigotWorldConfig;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.util.CheckedFunction;
import purpur.PurpurWorldConfig;

public final class WorldConfigsCache {
   private final Map<String, WorldConfigsCache.Entry> map = new HashMap<>();

   private WorldConfigsCache.Entry getOrSupply(String levelName, Supplier<WorldConfigsCache.Entry> supplier) {
      WorldConfigsCache.Entry entry = this.map.get(levelName);
      if (entry == null) {
         entry = supplier.get();
      }

      return entry;
   }

   public void clear() {
      this.map.clear();
   }

   public WorldConfigsCache.Entry load(
      String levelName,
      PaperConfigurations paperConfigs,
      Function<SpigotWorldConfig, Configurations.ContextMap> paperContextMapProducer,
      CheckedFunction<ConfigurationNode, WorldConfiguration, SerializationException> creator
   ) {
      SpigotWorldConfig spigotConfig = SpigotWorldConfig.getOrDefault(levelName);
      PurpurWorldConfig purpurConfig = new PurpurWorldConfig(levelName);

      try {
         Configurations.WorldConfigurationResult<WorldConfiguration> paperConfig = paperConfigs.createWorldConfig(
            paperContextMapProducer.apply(spigotConfig), creator, false
         );
         WorldConfigsCache.Entry entry = new WorldConfigsCache.Entry(paperConfig.config(), spigotConfig, purpurConfig);
         if (SpigotWorldConfig.isLevelConfigured(levelName) || !paperConfig.newFile()) {
            this.map.put(levelName, entry);
         }

         return entry;
      } catch (IOException exception) {
         throw new RuntimeException("Could not create world config for " + levelName, exception);
      }
   }

   public WorldConfigsCache.Entry load(
      ServerLevel level, PaperConfigurations paperConfigs, CheckedFunction<ConfigurationNode, WorldConfiguration, SerializationException> creator
   ) {
      return this.load(level.serverLevelData.getLevelName(), paperConfigs, c -> PaperConfigurations.createWorldContextMap(level), creator);
   }

   public WorldConfigsCache.Entry reload(ServerLevel level, PaperConfigurations paperConfigs) {
      return this.get(level, paperConfigs, PaperConfigurations.reloader(paperConfigs.worldConfigClass, level.paperConfig()));
   }

   public WorldConfigsCache.Entry get(
      ServerLevel level, PaperConfigurations paperConfigs, CheckedFunction<ConfigurationNode, WorldConfiguration, SerializationException> creator
   ) {
      return this.getOrSupply(level.serverLevelData.getLevelName(), () -> this.load(level, paperConfigs, creator));
   }

   public WorldConfigsCache.Entry get(ServerLevel level, PaperConfigurations paperConfigs) {
      return this.get(level, paperConfigs, PaperConfigurations.creator(paperConfigs.worldConfigClass, false));
   }

   public WorldConfigsCache.Entry get(
      Path levelDir,
      String levelName,
      Identifier worldKey,
      RegistryAccess regAccess,
      GameRules gameRules,
      PaperConfigurations paperConfigs,
      CheckedFunction<ConfigurationNode, WorldConfiguration, SerializationException> creator
   ) {
      return this.getOrSupply(
         levelName,
         () -> this.load(
            levelName,
            paperConfigs,
            spigotConfig -> PaperConfigurations.createWorldContextMap(levelDir, levelName, worldKey, spigotConfig, regAccess, gameRules),
            creator
         )
      );
   }

   public WorldConfigsCache.Entry get(
      Path levelDir, String levelName, Identifier worldKey, RegistryAccess regAccess, GameRules gameRules, PaperConfigurations paperConfigs
   ) {
      return this.get(levelDir, levelName, worldKey, regAccess, gameRules, paperConfigs, PaperConfigurations.creator(paperConfigs.worldConfigClass, false));
   }

   public record Entry(WorldConfiguration paper, SpigotWorldConfig spigot, PurpurWorldConfig purpur) {
   }
}
