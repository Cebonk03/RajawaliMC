// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.bukkit.block.Block;
import io.papermc.paper.math.Position;
import io.papermc.paper.threadedregions.scheduler.GlobalRegionScheduler;
import io.papermc.paper.threadedregions.scheduler.AsyncScheduler;
import io.papermc.paper.threadedregions.scheduler.RegionScheduler;
import org.bukkit.potion.PotionBrewer;
import io.papermc.paper.datapack.DatapackManager;
import com.destroystokyo.paper.entity.ai.MobGoals;
import org.bukkit.structure.StructureManager;
import org.bukkit.loot.LootTable;
import org.bukkit.block.data.BlockData;
import org.bukkit.advancement.Advancement;
import org.bukkit.command.CommandMap;
import org.bukkit.entity.Entity;
import org.bukkit.boss.KeyedBossBar;
import org.bukkit.boss.BossBar;
import org.bukkit.boss.BarFlag;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BarColor;
import org.bukkit.generator.ChunkGenerator;
import java.awt.image.BufferedImage;
import org.bukkit.util.CachedServerIcon;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.entity.EntityFactory;
import org.bukkit.inventory.ItemFactory;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.Inventory;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.help.HelpMap;
import org.bukkit.plugin.messaging.Messenger;
import java.util.function.Consumer;
import org.bukkit.command.ConsoleCommandSender;
import io.papermc.paper.ban.BanListType;
import java.net.InetAddress;
import org.bukkit.profile.PlayerProfile;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import io.papermc.paper.configuration.ServerConfiguration;
import java.util.Map;
import java.util.Iterator;
import org.bukkit.inventory.ItemCraftResult;
import org.jetbrains.annotations.Contract;
import org.bukkit.inventory.Recipe;
import org.bukkit.command.CommandException;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.jetbrains.annotations.ApiStatus;
import java.util.logging.Logger;
import org.bukkit.map.MapCursor;
import org.bukkit.inventory.ItemStack;
import org.bukkit.map.MapView;
import net.kyori.adventure.key.Key;
import org.bukkit.plugin.ServicesManager;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.plugin.PluginManager;
import java.util.UUID;
import org.bukkit.entity.SpawnCategory;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.pointer.Pointered;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.md_5.bungee.api.chat.BaseComponent;
import java.util.Set;
import org.jetbrains.annotations.Nullable;
import org.bukkit.packs.ResourcePack;
import java.util.List;
import org.bukkit.entity.Player;
import java.util.Collection;
import java.io.File;
import java.util.concurrent.CompletableFuture;
import org.jetbrains.annotations.NotNull;
import es.revengenetwork.papenix.BrigadierCommand;
import net.kyori.adventure.audience.ForwardingAudience;
import org.bukkit.plugin.messaging.PluginMessageRecipient;

public interface Server extends PluginMessageRecipient, ForwardingAudience
{
    public static final String BROADCAST_CHANNEL_ADMINISTRATIVE = "bukkit.broadcast.admin";
    public static final String BROADCAST_CHANNEL_USERS = "bukkit.broadcast.user";
    
    void registerBrigadierCommands(@NotNull final BrigadierCommand... p0);
    
    default CompletableFuture<Boolean> unloadWorldAsync(@NotNull final World world) {
        return this.unloadWorldAsync(world, true);
    }
    
    CompletableFuture<Boolean> unloadWorldAsync(@NotNull final World p0, final boolean p1);
    
    @NotNull
    File getPluginsFolder();
    
    @NotNull
    String getName();
    
    @NotNull
    String getVersion();
    
    @NotNull
    String getBukkitVersion();
    
    @NotNull
    String getMinecraftVersion();
    
    @NotNull
    Collection<? extends Player> getOnlinePlayers();
    
    int getMaxPlayers();
    
    void setMaxPlayers(final int p0);
    
    int getPort();
    
    int getViewDistance();
    
    int getSimulationDistance();
    
    @NotNull
    String getIp();
    
    @NotNull
    String getWorldType();
    
    boolean getGenerateStructures();
    
    int getMaxWorldSize();
    
    boolean getAllowEnd();
    
    boolean getAllowNether();
    
    boolean isLoggingIPs();
    
    @NotNull
    List<String> getInitialEnabledPacks();
    
    @NotNull
    List<String> getInitialDisabledPacks();
    
    @NotNull
    ServerTickManager getServerTickManager();
    
    @Nullable
    ResourcePack getServerResourcePack();
    
    @NotNull
    String getResourcePack();
    
    @NotNull
    String getResourcePackHash();
    
    @NotNull
    String getResourcePackPrompt();
    
    boolean isResourcePackRequired();
    
    boolean hasWhitelist();
    
    void setWhitelist(final boolean p0);
    
    boolean isWhitelistEnforced();
    
    void setWhitelistEnforced(final boolean p0);
    
    @NotNull
    Set<OfflinePlayer> getWhitelistedPlayers();
    
    void reloadWhitelist();
    
    @Deprecated
    default int broadcastMessage(@NotNull final String message) {
        return this.broadcast(message, "bukkit.broadcast.user");
    }
    
    @Deprecated
    default void broadcast(@NotNull final BaseComponent component) {
        this.spigot().broadcast(component);
    }
    
    @Deprecated
    default void broadcast(@NotNull final BaseComponent... components) {
        this.spigot().broadcast(components);
    }
    
    default void sendRichMessage(@NotNull final String message) {
        this.sendMessage(MiniMessage.miniMessage().deserialize(message, this));
    }
    
    default void sendRichMessage(@NotNull final String message, @NotNull final TagResolver... resolvers) {
        this.sendMessage(MiniMessage.miniMessage().deserialize(message, this, resolvers));
    }
    
    default void sendPlainMessage(@NotNull final String message) {
        this.sendMessage(Component.text(message));
    }
    
    @NotNull
    String getUpdateFolder();
    
    @NotNull
    File getUpdateFolderFile();
    
    long getConnectionThrottle();
    
    @Deprecated(since = "1.18.1")
    default int getTicksPerAnimalSpawns() {
        return this.getTicksPerSpawns(SpawnCategory.ANIMAL);
    }
    
    @Deprecated(since = "1.18.1")
    default int getTicksPerMonsterSpawns() {
        return this.getTicksPerSpawns(SpawnCategory.MONSTER);
    }
    
    @Deprecated(since = "1.18.1")
    default int getTicksPerWaterSpawns() {
        return this.getTicksPerSpawns(SpawnCategory.WATER_ANIMAL);
    }
    
    @Deprecated(since = "1.18.1")
    default int getTicksPerWaterAmbientSpawns() {
        return this.getTicksPerSpawns(SpawnCategory.WATER_AMBIENT);
    }
    
    @Deprecated(since = "1.18.1")
    default int getTicksPerWaterUndergroundCreatureSpawns() {
        return this.getTicksPerSpawns(SpawnCategory.WATER_UNDERGROUND_CREATURE);
    }
    
    @Deprecated(since = "1.18.1")
    default int getTicksPerAmbientSpawns() {
        return this.getTicksPerSpawns(SpawnCategory.AMBIENT);
    }
    
    int getTicksPerSpawns(@NotNull final SpawnCategory p0);
    
    @Nullable
    Player getPlayer(@NotNull final String p0);
    
    @Nullable
    Player getPlayerExact(@NotNull final String p0);
    
    @NotNull
    List<Player> matchPlayer(@NotNull final String p0);
    
    @Nullable
    Player getPlayer(@NotNull final UUID p0);
    
    @Nullable
    UUID getPlayerUniqueId(@NotNull final String p0);
    
    @NotNull
    PluginManager getPluginManager();
    
    @NotNull
    BukkitScheduler getScheduler();
    
    @NotNull
    ServicesManager getServicesManager();
    
    @NotNull
    List<World> getWorlds();
    
    boolean isTickingWorlds();
    
    @Nullable
    World createWorld(@NotNull final WorldCreator p0);
    
    boolean unloadWorld(@NotNull final String p0, final boolean p1);
    
    boolean unloadWorld(@NotNull final World p0, final boolean p1);
    
    @NotNull
    World getRespawnWorld();
    
    void setRespawnWorld(@NotNull final World p0);
    
    @Nullable
    World getWorld(@NotNull final String p0);
    
    @Nullable
    World getWorld(@NotNull final UUID p0);
    
    @Nullable
    default World getWorld(@NotNull final NamespacedKey worldKey) {
        return this.getWorld((Key)worldKey);
    }
    
    @Nullable
    World getWorld(@NotNull final Key p0);
    
    @NotNull
    WorldBorder createWorldBorder();
    
    @Nullable
    MapView getMap(final int p0);
    
    @NotNull
    MapView createMap(@NotNull final World p0);
    
    @Deprecated
    @NotNull
    default ItemStack createExplorerMap(@NotNull final World world, @NotNull final Location location, @NotNull final StructureType structureType) {
        return this.createExplorerMap(world, location, structureType, 100, true);
    }
    
    @Deprecated
    @NotNull
    ItemStack createExplorerMap(@NotNull final World p0, @NotNull final Location p1, @NotNull final StructureType p2, final int p3, final boolean p4);
    
    @Nullable
    default ItemStack createExplorerMap(@NotNull final World world, @NotNull final Location location, @NotNull final org.bukkit.generator.structure.StructureType structureType, @NotNull final MapCursor.Type mapIcon) {
        return this.createExplorerMap(world, location, structureType, mapIcon, 100, true);
    }
    
    @Nullable
    ItemStack createExplorerMap(@NotNull final World p0, @NotNull final Location p1, @NotNull final org.bukkit.generator.structure.StructureType p2, @NotNull final MapCursor.Type p3, final int p4, final boolean p5);
    
    void reload();
    
    void reloadData();
    
    void updateResources();
    
    void updateRecipes();
    
    @NotNull
    @ApiStatus.Internal
    Logger getLogger();
    
    @Nullable
    PluginCommand getPluginCommand(@NotNull final String p0);
    
    void savePlayers();
    
    boolean dispatchCommand(@NotNull final CommandSender p0, @NotNull final String p1) throws CommandException;
    
    @Contract("null -> false")
    default boolean addRecipe(@Nullable final Recipe recipe) {
        return this.addRecipe(recipe, false);
    }
    
    @Contract("null, _ -> false")
    boolean addRecipe(@Nullable final Recipe p0, final boolean p1);
    
    @NotNull
    List<Recipe> getRecipesFor(@NotNull final ItemStack p0);
    
    @Nullable
    Recipe getRecipe(@NotNull final NamespacedKey p0);
    
    @Nullable
    Recipe getCraftingRecipe(@NotNull final ItemStack[] p0, @NotNull final World p1);
    
    @NotNull
    default ItemStack craftItem(@NotNull final ItemStack[] craftingMatrix, @NotNull final World world, @NotNull final Player player) {
        return this.craftItemResult(craftingMatrix, world, player).getResult();
    }
    
    @NotNull
    default ItemStack craftItem(@NotNull final ItemStack[] craftingMatrix, @NotNull final World world) {
        return this.craftItemResult(craftingMatrix, world).getResult();
    }
    
    @NotNull
    ItemCraftResult craftItemResult(@NotNull final ItemStack[] p0, @NotNull final World p1, @NotNull final Player p2);
    
    @NotNull
    ItemCraftResult craftItemResult(@NotNull final ItemStack[] p0, @NotNull final World p1);
    
    @NotNull
    Iterator<Recipe> recipeIterator();
    
    void clearRecipes();
    
    void resetRecipes();
    
    default boolean removeRecipe(@NotNull final NamespacedKey key) {
        return this.removeRecipe(key, false);
    }
    
    boolean removeRecipe(@NotNull final NamespacedKey p0, final boolean p1);
    
    @NotNull
    Map<String, String[]> getCommandAliases();
    
    int getSpawnRadius();
    
    void setSpawnRadius(final int p0);
    
    @Deprecated(since = "1.19.3", forRemoval = true)
    default boolean shouldSendChatPreviews() {
        return false;
    }
    
    boolean isEnforcingSecureProfiles();
    
    boolean isAcceptingTransfers();
    
    boolean getHideOnlinePlayers();
    
    boolean getOnlineMode();
    
    @NotNull
    ServerConfiguration getServerConfig();
    
    boolean getAllowFlight();
    
    boolean isHardcore();
    
    void shutdown();
    
    @Deprecated
    default int broadcast(@NotNull final String message, @NotNull final String permission) {
        return this.broadcast(LegacyComponentSerializer.legacySection().deserialize(message), permission);
    }
    
    default int broadcast(final Component message) {
        return this.broadcast(message, "bukkit.broadcast.user");
    }
    
    int broadcast(final Component p0, @NotNull final String p1);
    
    @NotNull
    OfflinePlayer getOfflinePlayer(@NotNull final String p0);
    
    @Nullable
    OfflinePlayer getOfflinePlayerIfCached(@NotNull final String p0);
    
    @NotNull
    OfflinePlayer getOfflinePlayer(@NotNull final UUID p0);
    
    @Deprecated(since = "1.18.1")
    @NotNull
    PlayerProfile createPlayerProfile(@Nullable final UUID p0, @Nullable final String p1);
    
    @Deprecated(since = "1.18.1")
    @NotNull
    PlayerProfile createPlayerProfile(@NotNull final UUID p0);
    
    @Deprecated(since = "1.18.1")
    @NotNull
    PlayerProfile createPlayerProfile(@NotNull final String p0);
    
    @NotNull
    Set<String> getIPBans();
    
    @Deprecated(since = "1.20.1")
    void banIP(@NotNull final String p0);
    
    @Deprecated(since = "1.20.1")
    void unbanIP(@NotNull final String p0);
    
    void banIP(@NotNull final InetAddress p0);
    
    void unbanIP(@NotNull final InetAddress p0);
    
    @NotNull
    Set<OfflinePlayer> getBannedPlayers();
    
    @Deprecated
    @NotNull
     <T extends BanList<?>> T getBanList(@NotNull final BanList.Type p0);
    
    @NotNull
     <B extends BanList<E>, E> B getBanList(@NotNull final BanListType<B> p0);
    
    @NotNull
    Set<OfflinePlayer> getOperators();
    
    @NotNull
    GameMode getDefaultGameMode();
    
    void setDefaultGameMode(@NotNull final GameMode p0);
    
    boolean forcesDefaultGameMode();
    
    @NotNull
    ConsoleCommandSender getConsoleSender();
    
    @NotNull
    CommandSender createCommandSender(@NotNull final Consumer<? super Component> p0);
    
    @NotNull
    File getWorldContainer();
    
    @NotNull
    OfflinePlayer[] getOfflinePlayers();
    
    @NotNull
    Messenger getMessenger();
    
    @NotNull
    HelpMap getHelpMap();
    
    @NotNull
    Inventory createInventory(@Nullable final InventoryHolder p0, @NotNull final InventoryType p1);
    
    @NotNull
    Inventory createInventory(@Nullable final InventoryHolder p0, @NotNull final InventoryType p1, final Component p2);
    
    @Deprecated
    @NotNull
    Inventory createInventory(@Nullable final InventoryHolder p0, @NotNull final InventoryType p1, @NotNull final String p2);
    
    @NotNull
    Inventory createInventory(@Nullable final InventoryHolder p0, final int p1) throws IllegalArgumentException;
    
    @NotNull
    Inventory createInventory(@Nullable final InventoryHolder p0, final int p1, final Component p2) throws IllegalArgumentException;
    
    @Deprecated
    @NotNull
    Inventory createInventory(@Nullable final InventoryHolder p0, final int p1, @NotNull final String p2) throws IllegalArgumentException;
    
    @Deprecated(since = "1.21.4")
    @NotNull
    Merchant createMerchant(final Component p0);
    
    @Deprecated
    @NotNull
    Merchant createMerchant(@Nullable final String p0);
    
    int getMaxChainedNeighborUpdates();
    
    @NotNull
    Merchant createMerchant();
    
    @Deprecated(since = "1.18.1")
    default int getMonsterSpawnLimit() {
        return this.getSpawnLimit(SpawnCategory.MONSTER);
    }
    
    @Deprecated(since = "1.18.1")
    default int getAnimalSpawnLimit() {
        return this.getSpawnLimit(SpawnCategory.ANIMAL);
    }
    
    @Deprecated(since = "1.18.1")
    default int getWaterAnimalSpawnLimit() {
        return this.getSpawnLimit(SpawnCategory.WATER_ANIMAL);
    }
    
    @Deprecated(since = "1.18.1")
    default int getWaterAmbientSpawnLimit() {
        return this.getSpawnLimit(SpawnCategory.WATER_AMBIENT);
    }
    
    @Deprecated(since = "1.18.1")
    default int getWaterUndergroundCreatureSpawnLimit() {
        return this.getSpawnLimit(SpawnCategory.WATER_UNDERGROUND_CREATURE);
    }
    
    @Deprecated(since = "1.18.1")
    default int getAmbientSpawnLimit() {
        return this.getSpawnLimit(SpawnCategory.AMBIENT);
    }
    
    int getSpawnLimit(@NotNull final SpawnCategory p0);
    
    boolean isPrimaryThread();
    
    Component motd();
    
    void motd(final Component p0);
    
    Component shutdownMessage();
    
    @Deprecated
    @NotNull
    String getMotd();
    
    @Deprecated
    void setMotd(@NotNull final String p0);
    
    @NotNull
    @ApiStatus.Experimental
    ServerLinks getServerLinks();
    
    @Deprecated
    @Nullable
    String getShutdownMessage();
    
    @NotNull
    Warning.WarningState getWarningState();
    
    @NotNull
    ItemFactory getItemFactory();
    
    @NotNull
    EntityFactory getEntityFactory();
    
    @NotNull
    ScoreboardManager getScoreboardManager();
    
    @NotNull
    Criteria getScoreboardCriteria(@NotNull final String p0);
    
    @Nullable
    CachedServerIcon getServerIcon();
    
    @NotNull
    CachedServerIcon loadServerIcon(@NotNull final File p0) throws IllegalArgumentException, Exception;
    
    @NotNull
    CachedServerIcon loadServerIcon(@NotNull final BufferedImage p0) throws IllegalArgumentException, Exception;
    
    void setIdleTimeout(final int p0);
    
    int getIdleTimeout();
    
    int getPauseWhenEmptyTime();
    
    void setPauseWhenEmptyTime(final int p0);
    
    @NotNull
    ChunkGenerator.ChunkData createChunkData(@NotNull final World p0);
    
    @NotNull
    BossBar createBossBar(@Nullable final String p0, @NotNull final BarColor p1, @NotNull final BarStyle p2, @NotNull final BarFlag... p3);
    
    @NotNull
    KeyedBossBar createBossBar(@NotNull final NamespacedKey p0, @Nullable final String p1, @NotNull final BarColor p2, @NotNull final BarStyle p3, @NotNull final BarFlag... p4);
    
    @NotNull
    Iterator<KeyedBossBar> getBossBars();
    
    @Nullable
    KeyedBossBar getBossBar(@NotNull final NamespacedKey p0);
    
    boolean removeBossBar(@NotNull final NamespacedKey p0);
    
    @Nullable
    Entity getEntity(@NotNull final UUID p0);
    
    double[] getTPS();
    
    long[] getTickTimes();
    
    double getAverageTickTime();
    
    @NotNull
    CommandMap getCommandMap();
    
    @Nullable
    Advancement getAdvancement(@NotNull final NamespacedKey p0);
    
    @NotNull
    Iterator<Advancement> advancementIterator();
    
    @NotNull
    BlockData createBlockData(@NotNull final Material p0);
    
    @NotNull
    BlockData createBlockData(@NotNull final Material p0, @Nullable final Consumer<? super BlockData> p1);
    
    @NotNull
    BlockData createBlockData(@NotNull final String p0) throws IllegalArgumentException;
    
    @NotNull
    @Contract("null, null -> fail")
    BlockData createBlockData(@Nullable final Material p0, @Nullable final String p1) throws IllegalArgumentException;
    
    @Nullable
     <T extends Keyed> Tag<T> getTag(@NotNull final String p0, @NotNull final NamespacedKey p1, @NotNull final Class<T> p2);
    
    @NotNull
     <T extends Keyed> Iterable<Tag<T>> getTags(@NotNull final String p0, @NotNull final Class<T> p1);
    
    @Nullable
    LootTable getLootTable(@NotNull final NamespacedKey p0);
    
    @NotNull
    List<Entity> selectEntities(@NotNull final CommandSender p0, @NotNull final String p1) throws IllegalArgumentException;
    
    @NotNull
    StructureManager getStructureManager();
    
    @Deprecated(since = "1.20.6")
    @Nullable
     <T extends Keyed> Registry<T> getRegistry(@NotNull final Class<T> p0);
    
    @Deprecated(since = "1.7.2")
    @NotNull
    UnsafeValues getUnsafe();
    
    @Deprecated(since = "1.21.4", forRemoval = true)
    @NotNull
    Spigot spigot();
    
    void restart();
    
    void reloadPermissions();
    
    boolean reloadCommandAliases();
    
    boolean suggestPlayerNamesWhenNullTabCompletions();
    
    @Deprecated
    @NotNull
    String getPermissionMessage();
    
    @NotNull
    Component permissionMessage();
    
    @NotNull
    com.destroystokyo.paper.profile.PlayerProfile createProfile(@NotNull final UUID p0);
    
    @NotNull
    com.destroystokyo.paper.profile.PlayerProfile createProfile(@NotNull final String p0);
    
    @NotNull
    com.destroystokyo.paper.profile.PlayerProfile createProfile(@Nullable final UUID p0, @Nullable final String p1);
    
    @NotNull
    com.destroystokyo.paper.profile.PlayerProfile createProfileExact(@Nullable final UUID p0, @Nullable final String p1);
    
    int getCurrentTick();
    
    boolean isStopping();
    
    @NotNull
    MobGoals getMobGoals();
    
    @NotNull
    DatapackManager getDatapackManager();
    
    @NotNull
    PotionBrewer getPotionBrewer();
    
    @NotNull
    RegionScheduler getRegionScheduler();
    
    @NotNull
    AsyncScheduler getAsyncScheduler();
    
    @NotNull
    GlobalRegionScheduler getGlobalRegionScheduler();
    
    boolean isOwnedByCurrentRegion(@NotNull final World p0, @NotNull final Position p1);
    
    boolean isOwnedByCurrentRegion(@NotNull final World p0, @NotNull final Position p1, final int p2);
    
    boolean isOwnedByCurrentRegion(@NotNull final Location p0);
    
    boolean isOwnedByCurrentRegion(@NotNull final Location p0, final int p1);
    
    default boolean isOwnedByCurrentRegion(@NotNull final Block block) {
        return this.isOwnedByCurrentRegion(block.getLocation());
    }
    
    boolean isOwnedByCurrentRegion(@NotNull final World p0, final int p1, final int p2);
    
    boolean isOwnedByCurrentRegion(@NotNull final World p0, final int p1, final int p2, final int p3);
    
    boolean isOwnedByCurrentRegion(@NotNull final World p0, final int p1, final int p2, final int p3, final int p4);
    
    boolean isOwnedByCurrentRegion(@NotNull final Entity p0);
    
    boolean isGlobalTickThread();
    
    boolean isPaused();
    
    void allowPausing(@NotNull final Plugin p0, final boolean p1);
    
    public static class Spigot
    {
        @Deprecated(since = "1.21.4", forRemoval = true)
        @NotNull
        public YamlConfiguration getConfig() {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated(since = "1.21.4", forRemoval = true)
        @NotNull
        public YamlConfiguration getBukkitConfig() {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated(since = "1.21.4", forRemoval = true)
        @NotNull
        public YamlConfiguration getSpigotConfig() {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated(since = "1.21.4", forRemoval = true)
        @NotNull
        public YamlConfiguration getPaperConfig() {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated
        public void broadcast(@NotNull final BaseComponent component) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated
        public void broadcast(@NotNull final BaseComponent... components) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated(since = "1.21.4", forRemoval = true)
        public void restart() {
            throw new UnsupportedOperationException("Not supported yet.");
        }
    }
}
