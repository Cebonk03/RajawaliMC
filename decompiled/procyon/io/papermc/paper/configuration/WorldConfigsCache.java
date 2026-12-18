// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration;

import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import java.nio.file.Path;
import net.minecraft.server.level.ServerLevel;
import java.io.IOException;
import purpur.PurpurWorldConfig;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.util.CheckedFunction;
import org.spigotmc.SpigotWorldConfig;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.HashMap;
import java.util.Map;

public final class WorldConfigsCache
{
    private final Map<String, Entry> map;
    
    public WorldConfigsCache() {
        this.map = new HashMap<String, Entry>();
    }
    
    private Entry getOrSupply(final String levelName, final Supplier<Entry> supplier) {
        Entry entry = this.map.get(levelName);
        if (entry == null) {
            entry = supplier.get();
        }
        return entry;
    }
    
    public void clear() {
        this.map.clear();
    }
    
    public Entry load(final String levelName, final PaperConfigurations paperConfigs, final Function<SpigotWorldConfig, Configurations.ContextMap> paperContextMapProducer, final CheckedFunction<ConfigurationNode, WorldConfiguration, SerializationException> creator) {
        final SpigotWorldConfig spigotConfig = SpigotWorldConfig.getOrDefault(levelName);
        final PurpurWorldConfig purpurConfig = new PurpurWorldConfig(levelName);
        try {
            final Configurations.WorldConfigurationResult<WorldConfiguration> paperConfig = ((Configurations<G, WorldConfiguration>)paperConfigs).createWorldConfig(paperContextMapProducer.apply(spigotConfig), creator, false);
            final Entry entry = new Entry(paperConfig.config(), spigotConfig, purpurConfig);
            if (SpigotWorldConfig.isLevelConfigured(levelName) || !paperConfig.newFile()) {
                this.map.put(levelName, entry);
            }
            return entry;
        }
        catch (final IOException exception) {
            throw new RuntimeException("Could not create world config for " + levelName, (Throwable)exception);
        }
    }
    
    public Entry load(final ServerLevel level, final PaperConfigurations paperConfigs, final CheckedFunction<ConfigurationNode, WorldConfiguration, SerializationException> creator) {
        return this.load(level.serverLevelData.getLevelName(), paperConfigs, c -> PaperConfigurations.createWorldContextMap(level), creator);
    }
    
    public Entry reload(final ServerLevel level, final PaperConfigurations paperConfigs) {
        return this.get(level, paperConfigs, Configurations.reloader((Class<WorldConfiguration>)paperConfigs.worldConfigClass, level.paperConfig()));
    }
    
    public Entry get(final ServerLevel level, final PaperConfigurations paperConfigs, final CheckedFunction<ConfigurationNode, WorldConfiguration, SerializationException> creator) {
        return this.getOrSupply(level.serverLevelData.getLevelName(), () -> this.load(level, paperConfigs, (CheckedFunction<ConfigurationNode, WorldConfiguration, SerializationException>)creator));
    }
    
    public Entry get(final ServerLevel level, final PaperConfigurations paperConfigs) {
        return this.get(level, paperConfigs, Configurations.creator((Class<? extends WorldConfiguration>)paperConfigs.worldConfigClass, false));
    }
    
    public Entry get(final Path levelDir, final String levelName, final Identifier worldKey, final RegistryAccess regAccess, final GameRules gameRules, final PaperConfigurations paperConfigs, final CheckedFunction<ConfigurationNode, WorldConfiguration, SerializationException> creator) {
        return this.getOrSupply(levelName, () -> this.load(levelName, paperConfigs, spigotConfig -> PaperConfigurations.createWorldContextMap(levelDir, levelName, worldKey, spigotConfig, regAccess, gameRules), (CheckedFunction<ConfigurationNode, WorldConfiguration, SerializationException>)creator));
    }
    
    public Entry get(final Path levelDir, final String levelName, final Identifier worldKey, final RegistryAccess regAccess, final GameRules gameRules, final PaperConfigurations paperConfigs) {
        return this.get(levelDir, levelName, worldKey, regAccess, gameRules, paperConfigs, Configurations.creator((Class<? extends WorldConfiguration>)paperConfigs.worldConfigClass, false));
    }
    
    record Entry(WorldConfiguration paper, SpigotWorldConfig spigot, PurpurWorldConfig purpur) {}
}
