// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import org.bukkit.block.Block;
import io.papermc.paper.math.Position;
import io.papermc.paper.threadedregions.scheduler.GlobalRegionScheduler;
import io.papermc.paper.threadedregions.scheduler.AsyncScheduler;
import io.papermc.paper.threadedregions.scheduler.RegionScheduler;
import org.bukkit.potion.PotionBrewer;
import io.papermc.paper.datapack.DatapackManager;
import com.destroystokyo.paper.entity.ai.MobGoals;
import org.bukkit.command.CommandMap;
import org.bukkit.structure.StructureManager;
import org.bukkit.loot.LootTable;
import org.bukkit.block.data.BlockData;
import org.bukkit.advancement.Advancement;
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
import net.kyori.adventure.text.Component;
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
import net.md_5.bungee.api.chat.BaseComponent;
import java.util.Set;
import org.jetbrains.annotations.Nullable;
import org.bukkit.packs.ResourcePack;
import java.util.List;
import org.bukkit.entity.Player;
import java.util.Collection;
import io.papermc.paper.ServerBuildInfo;
import java.io.File;
import es.revengenetwork.papenix.BrigadierCommand;
import org.jetbrains.annotations.NotNull;

public final class Bukkit
{
    private static Server server;
    
    private Bukkit() {
    }
    
    @NotNull
    public static Server getServer() {
        return Bukkit.server;
    }
    
    public static void registerBrigadierCommands(@NotNull final BrigadierCommand... commands) {
        Bukkit.server.registerBrigadierCommands(commands);
    }
    
    @NotNull
    public static File getPluginsFolder() {
        return Bukkit.server.getPluginsFolder();
    }
    
    public static void setServer(@NotNull final Server server) {
        if (Bukkit.server != null) {
            throw new UnsupportedOperationException("Cannot redefine singleton Server");
        }
        Bukkit.server = server;
        server.getLogger().info(getVersionMessage());
    }
    
    @NotNull
    public static String getVersionMessage() {
        final ServerBuildInfo version = ServerBuildInfo.buildInfo();
        return "This server is running " + getName() + " version " + version.asString(ServerBuildInfo.StringRepresentation.VERSION_FULL) + " (Implementing API version " + getBukkitVersion();
    }
    
    @NotNull
    public static String getName() {
        return Bukkit.server.getName();
    }
    
    @NotNull
    public static String getVersion() {
        return Bukkit.server.getVersion();
    }
    
    @NotNull
    public static String getBukkitVersion() {
        return Bukkit.server.getBukkitVersion();
    }
    
    @NotNull
    public static String getMinecraftVersion() {
        return Bukkit.server.getMinecraftVersion();
    }
    
    @NotNull
    public static Collection<? extends Player> getOnlinePlayers() {
        return Bukkit.server.getOnlinePlayers();
    }
    
    public static int getMaxPlayers() {
        return Bukkit.server.getMaxPlayers();
    }
    
    public static void setMaxPlayers(final int maxPlayers) {
        Bukkit.server.setMaxPlayers(maxPlayers);
    }
    
    public static int getPort() {
        return Bukkit.server.getPort();
    }
    
    public static int getViewDistance() {
        return Bukkit.server.getViewDistance();
    }
    
    public static int getSimulationDistance() {
        return Bukkit.server.getSimulationDistance();
    }
    
    @NotNull
    public static String getIp() {
        return Bukkit.server.getIp();
    }
    
    @NotNull
    public static String getWorldType() {
        return Bukkit.server.getWorldType();
    }
    
    public static boolean getGenerateStructures() {
        return Bukkit.server.getGenerateStructures();
    }
    
    public static int getMaxWorldSize() {
        return Bukkit.server.getMaxWorldSize();
    }
    
    public static boolean getAllowEnd() {
        return Bukkit.server.getAllowEnd();
    }
    
    public static boolean getAllowNether() {
        return Bukkit.server.getAllowNether();
    }
    
    public static boolean isLoggingIPs() {
        return Bukkit.server.isLoggingIPs();
    }
    
    @NotNull
    public static List<String> getInitialEnabledPacks() {
        return Bukkit.server.getInitialEnabledPacks();
    }
    
    @NotNull
    public static List<String> getInitialDisabledPacks() {
        return Bukkit.server.getInitialDisabledPacks();
    }
    
    @Nullable
    public static ResourcePack getServerResourcePack() {
        return Bukkit.server.getServerResourcePack();
    }
    
    @NotNull
    public static ServerTickManager getServerTickManager() {
        return Bukkit.server.getServerTickManager();
    }
    
    @NotNull
    public static String getResourcePack() {
        return Bukkit.server.getResourcePack();
    }
    
    @NotNull
    public static String getResourcePackHash() {
        return Bukkit.server.getResourcePackHash();
    }
    
    @NotNull
    public static String getResourcePackPrompt() {
        return Bukkit.server.getResourcePackPrompt();
    }
    
    public static boolean isResourcePackRequired() {
        return Bukkit.server.isResourcePackRequired();
    }
    
    public static boolean hasWhitelist() {
        return Bukkit.server.hasWhitelist();
    }
    
    public static void setWhitelist(final boolean value) {
        Bukkit.server.setWhitelist(value);
    }
    
    public static boolean isWhitelistEnforced() {
        return Bukkit.server.isWhitelistEnforced();
    }
    
    public static void setWhitelistEnforced(final boolean value) {
        Bukkit.server.setWhitelistEnforced(value);
    }
    
    @NotNull
    public static Set<OfflinePlayer> getWhitelistedPlayers() {
        return Bukkit.server.getWhitelistedPlayers();
    }
    
    public static void reloadWhitelist() {
        Bukkit.server.reloadWhitelist();
    }
    
    @Deprecated
    public static int broadcastMessage(@NotNull final String message) {
        return Bukkit.server.broadcastMessage(message);
    }
    
    @Deprecated
    public static void broadcast(@NotNull final BaseComponent component) {
        Bukkit.server.broadcast(component);
    }
    
    @Deprecated
    public static void broadcast(@NotNull final BaseComponent... components) {
        Bukkit.server.broadcast(components);
    }
    
    @NotNull
    public static String getUpdateFolder() {
        return Bukkit.server.getUpdateFolder();
    }
    
    @NotNull
    public static File getUpdateFolderFile() {
        return Bukkit.server.getUpdateFolderFile();
    }
    
    public static long getConnectionThrottle() {
        return Bukkit.server.getConnectionThrottle();
    }
    
    @Deprecated(since = "1.18.1")
    public static int getTicksPerAnimalSpawns() {
        return Bukkit.server.getTicksPerAnimalSpawns();
    }
    
    @Deprecated(since = "1.18.1")
    public static int getTicksPerMonsterSpawns() {
        return Bukkit.server.getTicksPerMonsterSpawns();
    }
    
    @Deprecated(since = "1.18.1")
    public static int getTicksPerWaterSpawns() {
        return Bukkit.server.getTicksPerWaterSpawns();
    }
    
    @Deprecated(since = "1.18.1")
    public static int getTicksPerAmbientSpawns() {
        return Bukkit.server.getTicksPerAmbientSpawns();
    }
    
    @Deprecated(since = "1.18.1")
    public static int getTicksPerWaterAmbientSpawns() {
        return Bukkit.server.getTicksPerAmbientSpawns();
    }
    
    @Deprecated(since = "1.18.1")
    public static int getTicksPerWaterUndergroundCreatureSpawns() {
        return Bukkit.server.getTicksPerWaterUndergroundCreatureSpawns();
    }
    
    public static int getTicksPerSpawns(@NotNull final SpawnCategory spawnCategory) {
        return Bukkit.server.getTicksPerSpawns(spawnCategory);
    }
    
    @Nullable
    public static Player getPlayer(@NotNull final String name) {
        return Bukkit.server.getPlayer(name);
    }
    
    @Nullable
    public static Player getPlayerExact(@NotNull final String name) {
        return Bukkit.server.getPlayerExact(name);
    }
    
    @NotNull
    public static List<Player> matchPlayer(@NotNull final String name) {
        return Bukkit.server.matchPlayer(name);
    }
    
    @Nullable
    public static Player getPlayer(@NotNull final UUID id) {
        return Bukkit.server.getPlayer(id);
    }
    
    @Nullable
    public static UUID getPlayerUniqueId(@NotNull final String playerName) {
        return Bukkit.server.getPlayerUniqueId(playerName);
    }
    
    @NotNull
    public static PluginManager getPluginManager() {
        return Bukkit.server.getPluginManager();
    }
    
    @NotNull
    public static BukkitScheduler getScheduler() {
        return Bukkit.server.getScheduler();
    }
    
    @NotNull
    public static ServicesManager getServicesManager() {
        return Bukkit.server.getServicesManager();
    }
    
    @NotNull
    public static List<World> getWorlds() {
        return Bukkit.server.getWorlds();
    }
    
    public static boolean isTickingWorlds() {
        return Bukkit.server.isTickingWorlds();
    }
    
    @Nullable
    public static World createWorld(@NotNull final WorldCreator creator) {
        return Bukkit.server.createWorld(creator);
    }
    
    public static boolean unloadWorld(@NotNull final String name, final boolean save) {
        return Bukkit.server.unloadWorld(name, save);
    }
    
    public static boolean unloadWorld(@NotNull final World world, final boolean save) {
        return Bukkit.server.unloadWorld(world, save);
    }
    
    @Nullable
    public static World getWorld(@NotNull final String name) {
        return Bukkit.server.getWorld(name);
    }
    
    @Nullable
    public static World getWorld(@NotNull final UUID uid) {
        return Bukkit.server.getWorld(uid);
    }
    
    @Nullable
    public static World getWorld(@NotNull final NamespacedKey worldKey) {
        return Bukkit.server.getWorld(worldKey);
    }
    
    @Nullable
    public static World getWorld(@NotNull final Key worldKey) {
        return Bukkit.server.getWorld(worldKey);
    }
    
    @NotNull
    public static WorldBorder createWorldBorder() {
        return Bukkit.server.createWorldBorder();
    }
    
    @Nullable
    public static MapView getMap(final int id) {
        return Bukkit.server.getMap(id);
    }
    
    @NotNull
    public static MapView createMap(@NotNull final World world) {
        return Bukkit.server.createMap(world);
    }
    
    @Deprecated
    @NotNull
    public static ItemStack createExplorerMap(@NotNull final World world, @NotNull final Location location, @NotNull final StructureType structureType) {
        return Bukkit.server.createExplorerMap(world, location, structureType);
    }
    
    @Deprecated
    @NotNull
    public static ItemStack createExplorerMap(@NotNull final World world, @NotNull final Location location, @NotNull final StructureType structureType, final int radius, final boolean findUnexplored) {
        return Bukkit.server.createExplorerMap(world, location, structureType, radius, findUnexplored);
    }
    
    @Nullable
    public static ItemStack createExplorerMap(@NotNull final World world, @NotNull final Location location, @NotNull final org.bukkit.generator.structure.StructureType structureType, @NotNull final MapCursor.Type mapIcon) {
        return Bukkit.server.createExplorerMap(world, location, structureType, mapIcon);
    }
    
    @Nullable
    public static ItemStack createExplorerMap(@NotNull final World world, @NotNull final Location location, @NotNull final org.bukkit.generator.structure.StructureType structureType, @NotNull final MapCursor.Type mapIcon, final int radius, final boolean findUnexplored) {
        return Bukkit.server.createExplorerMap(world, location, structureType, mapIcon, radius, findUnexplored);
    }
    
    public static void reload() {
        Bukkit.server.reload();
    }
    
    public static void reloadData() {
        Bukkit.server.reloadData();
    }
    
    public static void updateResources() {
        Bukkit.server.updateResources();
    }
    
    public static void updateRecipes() {
        Bukkit.server.updateRecipes();
    }
    
    @NotNull
    @ApiStatus.Internal
    public static Logger getLogger() {
        return Bukkit.server.getLogger();
    }
    
    @Nullable
    public static PluginCommand getPluginCommand(@NotNull final String name) {
        return Bukkit.server.getPluginCommand(name);
    }
    
    public static void savePlayers() {
        Bukkit.server.savePlayers();
    }
    
    public static boolean dispatchCommand(@NotNull final CommandSender sender, @NotNull final String commandLine) throws CommandException {
        return Bukkit.server.dispatchCommand(sender, commandLine);
    }
    
    @Contract("null -> false")
    public static boolean addRecipe(@Nullable final Recipe recipe) {
        return Bukkit.server.addRecipe(recipe);
    }
    
    @Contract("null, _ -> false")
    public static boolean addRecipe(@Nullable final Recipe recipe, final boolean resendRecipes) {
        return Bukkit.server.addRecipe(recipe, resendRecipes);
    }
    
    @NotNull
    public static List<Recipe> getRecipesFor(@NotNull final ItemStack result) {
        return Bukkit.server.getRecipesFor(result);
    }
    
    @Nullable
    public static Recipe getRecipe(@NotNull final NamespacedKey recipeKey) {
        return Bukkit.server.getRecipe(recipeKey);
    }
    
    @Nullable
    public static Recipe getCraftingRecipe(@NotNull final ItemStack[] craftingMatrix, @NotNull final World world) {
        return Bukkit.server.getCraftingRecipe(craftingMatrix, world);
    }
    
    @NotNull
    public static ItemCraftResult craftItemResult(@NotNull final ItemStack[] craftingMatrix, @NotNull final World world, @NotNull final Player player) {
        return Bukkit.server.craftItemResult(craftingMatrix, world, player);
    }
    
    @NotNull
    public static ItemCraftResult craftItemResult(@NotNull final ItemStack[] craftingMatrix, @NotNull final World world) {
        return Bukkit.server.craftItemResult(craftingMatrix, world);
    }
    
    @NotNull
    public static ItemStack craftItem(@NotNull final ItemStack[] craftingMatrix, @NotNull final World world, @NotNull final Player player) {
        return Bukkit.server.craftItem(craftingMatrix, world, player);
    }
    
    @NotNull
    public static ItemStack craftItem(@NotNull final ItemStack[] craftingMatrix, @NotNull final World world) {
        return Bukkit.server.craftItem(craftingMatrix, world);
    }
    
    @NotNull
    public static Iterator<Recipe> recipeIterator() {
        return Bukkit.server.recipeIterator();
    }
    
    public static void clearRecipes() {
        Bukkit.server.clearRecipes();
    }
    
    public static void resetRecipes() {
        Bukkit.server.resetRecipes();
    }
    
    public static boolean removeRecipe(@NotNull final NamespacedKey key) {
        return Bukkit.server.removeRecipe(key);
    }
    
    public static boolean removeRecipe(@NotNull final NamespacedKey key, final boolean resendRecipes) {
        return Bukkit.server.removeRecipe(key, resendRecipes);
    }
    
    @NotNull
    public static Map<String, String[]> getCommandAliases() {
        return Bukkit.server.getCommandAliases();
    }
    
    public static int getSpawnRadius() {
        return Bukkit.server.getSpawnRadius();
    }
    
    @Deprecated(since = "1.21.4", forRemoval = true)
    public static void setSpawnRadius(final int value) {
        Bukkit.server.setSpawnRadius(value);
    }
    
    @Deprecated(since = "1.19.3", forRemoval = true)
    public static boolean shouldSendChatPreviews() {
        return Bukkit.server.shouldSendChatPreviews();
    }
    
    public static boolean isEnforcingSecureProfiles() {
        return Bukkit.server.isEnforcingSecureProfiles();
    }
    
    public static boolean isAcceptingTransfers() {
        return Bukkit.server.isAcceptingTransfers();
    }
    
    public static boolean getHideOnlinePlayers() {
        return Bukkit.server.getHideOnlinePlayers();
    }
    
    public static boolean getOnlineMode() {
        return Bukkit.server.getOnlineMode();
    }
    
    @NotNull
    public static ServerConfiguration getServerConfig() {
        return Bukkit.server.getServerConfig();
    }
    
    public static boolean getAllowFlight() {
        return Bukkit.server.getAllowFlight();
    }
    
    public static boolean isHardcore() {
        return Bukkit.server.isHardcore();
    }
    
    public static void shutdown() {
        Bukkit.server.shutdown();
    }
    
    public static int broadcast(final Component message) {
        return Bukkit.server.broadcast(message);
    }
    
    public static int broadcast(final Component message, @NotNull final String permission) {
        return Bukkit.server.broadcast(message, permission);
    }
    
    @Deprecated
    public static int broadcast(@NotNull final String message, @NotNull final String permission) {
        return Bukkit.server.broadcast(message, permission);
    }
    
    @NotNull
    public static OfflinePlayer getOfflinePlayer(@NotNull final String name) {
        return Bukkit.server.getOfflinePlayer(name);
    }
    
    @Nullable
    public static OfflinePlayer getOfflinePlayerIfCached(@NotNull final String name) {
        return Bukkit.server.getOfflinePlayerIfCached(name);
    }
    
    @NotNull
    public static OfflinePlayer getOfflinePlayer(@NotNull final UUID id) {
        return Bukkit.server.getOfflinePlayer(id);
    }
    
    @Deprecated(since = "1.18.1")
    @NotNull
    public static PlayerProfile createPlayerProfile(@Nullable final UUID uniqueId, @Nullable final String name) {
        return Bukkit.server.createPlayerProfile(uniqueId, name);
    }
    
    @Deprecated(since = "1.18.1")
    @NotNull
    public static PlayerProfile createPlayerProfile(@NotNull final UUID uniqueId) {
        return Bukkit.server.createPlayerProfile(uniqueId);
    }
    
    @Deprecated(since = "1.18.1")
    @NotNull
    public static PlayerProfile createPlayerProfile(@NotNull final String name) {
        return Bukkit.server.createPlayerProfile(name);
    }
    
    @NotNull
    public static Set<String> getIPBans() {
        return Bukkit.server.getIPBans();
    }
    
    @Deprecated(since = "1.20.1")
    public static void banIP(@NotNull final String address) {
        Bukkit.server.banIP(address);
    }
    
    @Deprecated(since = "1.20.1")
    public static void unbanIP(@NotNull final String address) {
        Bukkit.server.unbanIP(address);
    }
    
    public static void banIP(@NotNull final InetAddress address) {
        Bukkit.server.banIP(address);
    }
    
    public static void unbanIP(@NotNull final InetAddress address) {
        Bukkit.server.unbanIP(address);
    }
    
    @NotNull
    public static Set<OfflinePlayer> getBannedPlayers() {
        return Bukkit.server.getBannedPlayers();
    }
    
    @Deprecated(since = "1.20.4")
    @NotNull
    public static <T extends BanList<?>> T getBanList(@NotNull final BanList.Type type) {
        return Bukkit.server.getBanList(type);
    }
    
    @NotNull
    public static <B extends BanList<E>, E> B getBanList(final BanListType<B> type) {
        return Bukkit.server.getBanList(type);
    }
    
    @NotNull
    public static Set<OfflinePlayer> getOperators() {
        return Bukkit.server.getOperators();
    }
    
    @NotNull
    public static GameMode getDefaultGameMode() {
        return Bukkit.server.getDefaultGameMode();
    }
    
    public static void setDefaultGameMode(@NotNull final GameMode mode) {
        Bukkit.server.setDefaultGameMode(mode);
    }
    
    public static boolean forcesDefaultGameMode() {
        return Bukkit.server.forcesDefaultGameMode();
    }
    
    @NotNull
    public static ConsoleCommandSender getConsoleSender() {
        return Bukkit.server.getConsoleSender();
    }
    
    @NotNull
    public static CommandSender createCommandSender(@NotNull final Consumer<? super Component> feedback) {
        return Bukkit.server.createCommandSender(feedback);
    }
    
    @NotNull
    public static File getWorldContainer() {
        return Bukkit.server.getWorldContainer();
    }
    
    @NotNull
    public static OfflinePlayer[] getOfflinePlayers() {
        return Bukkit.server.getOfflinePlayers();
    }
    
    @NotNull
    public static Messenger getMessenger() {
        return Bukkit.server.getMessenger();
    }
    
    @NotNull
    public static HelpMap getHelpMap() {
        return Bukkit.server.getHelpMap();
    }
    
    @NotNull
    public static Inventory createInventory(@Nullable final InventoryHolder owner, @NotNull final InventoryType type) {
        return Bukkit.server.createInventory(owner, type);
    }
    
    @NotNull
    public static Inventory createInventory(@Nullable final InventoryHolder owner, @NotNull final InventoryType type, final Component title) {
        return Bukkit.server.createInventory(owner, type, title);
    }
    
    @Deprecated
    @NotNull
    public static Inventory createInventory(@Nullable final InventoryHolder owner, @NotNull final InventoryType type, @NotNull final String title) {
        return Bukkit.server.createInventory(owner, type, title);
    }
    
    @NotNull
    public static Inventory createInventory(@Nullable final InventoryHolder owner, final int size) throws IllegalArgumentException {
        return Bukkit.server.createInventory(owner, size);
    }
    
    @NotNull
    public static Inventory createInventory(@Nullable final InventoryHolder owner, final int size, final Component title) throws IllegalArgumentException {
        return Bukkit.server.createInventory(owner, size, title);
    }
    
    @Deprecated
    @NotNull
    public static Inventory createInventory(@Nullable final InventoryHolder owner, final int size, @NotNull final String title) throws IllegalArgumentException {
        return Bukkit.server.createInventory(owner, size, title);
    }
    
    @Deprecated(since = "1.21.4")
    @NotNull
    public static Merchant createMerchant(final Component title) {
        return Bukkit.server.createMerchant(title);
    }
    
    @Deprecated
    @NotNull
    public static Merchant createMerchant(@Nullable final String title) {
        return Bukkit.server.createMerchant(title);
    }
    
    @NotNull
    public static Merchant createMerchant() {
        return Bukkit.server.createMerchant();
    }
    
    public static int getMaxChainedNeighborUpdates() {
        return Bukkit.server.getMaxChainedNeighborUpdates();
    }
    
    @Deprecated(since = "1.18.1")
    public static int getMonsterSpawnLimit() {
        return Bukkit.server.getMonsterSpawnLimit();
    }
    
    @Deprecated(since = "1.18.1")
    public static int getAnimalSpawnLimit() {
        return Bukkit.server.getAnimalSpawnLimit();
    }
    
    @Deprecated(since = "1.18.1")
    public static int getWaterAnimalSpawnLimit() {
        return Bukkit.server.getWaterAnimalSpawnLimit();
    }
    
    @Deprecated(since = "1.18.1")
    public static int getWaterAmbientSpawnLimit() {
        return Bukkit.server.getAmbientSpawnLimit();
    }
    
    @Deprecated(since = "1.18.1")
    public static int getWaterUndergroundCreatureSpawnLimit() {
        return Bukkit.server.getWaterUndergroundCreatureSpawnLimit();
    }
    
    @Deprecated(since = "1.18.1")
    public static int getAmbientSpawnLimit() {
        return Bukkit.server.getAmbientSpawnLimit();
    }
    
    public static int getSpawnLimit(@NotNull final SpawnCategory spawnCategory) {
        return Bukkit.server.getSpawnLimit(spawnCategory);
    }
    
    public static boolean isPrimaryThread() {
        return Bukkit.server.isPrimaryThread();
    }
    
    @NotNull
    public static Component motd() {
        return Bukkit.server.motd();
    }
    
    public static void motd(final Component motd) {
        Bukkit.server.motd(motd);
    }
    
    public static Component shutdownMessage() {
        return Bukkit.server.shutdownMessage();
    }
    
    @Deprecated
    @NotNull
    public static String getMotd() {
        return Bukkit.server.getMotd();
    }
    
    @Deprecated
    public static void setMotd(@NotNull final String motd) {
        Bukkit.server.setMotd(motd);
    }
    
    @NotNull
    @ApiStatus.Experimental
    public static ServerLinks getServerLinks() {
        return Bukkit.server.getServerLinks();
    }
    
    @Deprecated
    @Nullable
    public static String getShutdownMessage() {
        return Bukkit.server.getShutdownMessage();
    }
    
    @NotNull
    public static Warning.WarningState getWarningState() {
        return Bukkit.server.getWarningState();
    }
    
    @NotNull
    public static ItemFactory getItemFactory() {
        return Bukkit.server.getItemFactory();
    }
    
    @NotNull
    public static EntityFactory getEntityFactory() {
        return Bukkit.server.getEntityFactory();
    }
    
    @NotNull
    public static ScoreboardManager getScoreboardManager() {
        return Bukkit.server.getScoreboardManager();
    }
    
    @NotNull
    public static Criteria getScoreboardCriteria(@NotNull final String name) {
        return Bukkit.server.getScoreboardCriteria(name);
    }
    
    @Nullable
    public static CachedServerIcon getServerIcon() {
        return Bukkit.server.getServerIcon();
    }
    
    @NotNull
    public static CachedServerIcon loadServerIcon(@NotNull final File file) throws IllegalArgumentException, Exception {
        return Bukkit.server.loadServerIcon(file);
    }
    
    @NotNull
    public static CachedServerIcon loadServerIcon(@NotNull final BufferedImage image) throws IllegalArgumentException, Exception {
        return Bukkit.server.loadServerIcon(image);
    }
    
    public static void setIdleTimeout(final int threshold) {
        Bukkit.server.setIdleTimeout(threshold);
    }
    
    public static int getIdleTimeout() {
        return Bukkit.server.getIdleTimeout();
    }
    
    public static int getPauseWhenEmptyTime() {
        return Bukkit.server.getPauseWhenEmptyTime();
    }
    
    public static void setPauseWhenEmptyTime(final int seconds) {
        Bukkit.server.setPauseWhenEmptyTime(seconds);
    }
    
    @NotNull
    public static ChunkGenerator.ChunkData createChunkData(@NotNull final World world) {
        return Bukkit.server.createChunkData(world);
    }
    
    @NotNull
    public static BossBar createBossBar(@Nullable final String title, @NotNull final BarColor color, @NotNull final BarStyle style, @NotNull final BarFlag... flags) {
        return Bukkit.server.createBossBar(title, color, style, flags);
    }
    
    @NotNull
    public static KeyedBossBar createBossBar(@NotNull final NamespacedKey key, @Nullable final String title, @NotNull final BarColor color, @NotNull final BarStyle style, @NotNull final BarFlag... flags) {
        return Bukkit.server.createBossBar(key, title, color, style, flags);
    }
    
    @NotNull
    public static Iterator<KeyedBossBar> getBossBars() {
        return Bukkit.server.getBossBars();
    }
    
    @Nullable
    public static KeyedBossBar getBossBar(@NotNull final NamespacedKey key) {
        return Bukkit.server.getBossBar(key);
    }
    
    public static boolean removeBossBar(@NotNull final NamespacedKey key) {
        return Bukkit.server.removeBossBar(key);
    }
    
    @Nullable
    public static Entity getEntity(@NotNull final UUID uuid) {
        return Bukkit.server.getEntity(uuid);
    }
    
    public static double[] getTPS() {
        return Bukkit.server.getTPS();
    }
    
    public static long[] getTickTimes() {
        return Bukkit.server.getTickTimes();
    }
    
    public static double getAverageTickTime() {
        return (Bukkit.server == null) ? 0.0 : Bukkit.server.getAverageTickTime();
    }
    
    @Nullable
    public static Advancement getAdvancement(@NotNull final NamespacedKey key) {
        return Bukkit.server.getAdvancement(key);
    }
    
    @NotNull
    public static Iterator<Advancement> advancementIterator() {
        return Bukkit.server.advancementIterator();
    }
    
    @NotNull
    public static BlockData createBlockData(@NotNull final Material material) {
        return Bukkit.server.createBlockData(material);
    }
    
    @NotNull
    public static BlockData createBlockData(@NotNull final Material material, @Nullable final Consumer<? super BlockData> consumer) {
        return Bukkit.server.createBlockData(material, consumer);
    }
    
    @NotNull
    public static BlockData createBlockData(@NotNull final String data) throws IllegalArgumentException {
        return Bukkit.server.createBlockData(data);
    }
    
    @NotNull
    @Contract("null, null -> fail")
    public static BlockData createBlockData(@Nullable final Material material, @Nullable final String data) throws IllegalArgumentException {
        return Bukkit.server.createBlockData(material, data);
    }
    
    @Nullable
    public static <T extends Keyed> Tag<T> getTag(@NotNull final String registry, @NotNull final NamespacedKey tag, @NotNull final Class<T> clazz) {
        return Bukkit.server.getTag(registry, tag, clazz);
    }
    
    @NotNull
    public static <T extends Keyed> Iterable<Tag<T>> getTags(@NotNull final String registry, @NotNull final Class<T> clazz) {
        return Bukkit.server.getTags(registry, clazz);
    }
    
    @Nullable
    public static LootTable getLootTable(@NotNull final NamespacedKey key) {
        return Bukkit.server.getLootTable(key);
    }
    
    @NotNull
    public static List<Entity> selectEntities(@NotNull final CommandSender sender, @NotNull final String selector) throws IllegalArgumentException {
        return Bukkit.server.selectEntities(sender, selector);
    }
    
    @NotNull
    public static StructureManager getStructureManager() {
        return Bukkit.server.getStructureManager();
    }
    
    @Deprecated(since = "1.20.6")
    @Nullable
    public static <T extends Keyed> Registry<T> getRegistry(@NotNull final Class<T> tClass) {
        return Bukkit.server.getRegistry(tClass);
    }
    
    @Deprecated(since = "1.7.2")
    @NotNull
    public static UnsafeValues getUnsafe() {
        return Bukkit.server.getUnsafe();
    }
    
    @NotNull
    public static CommandMap getCommandMap() {
        return Bukkit.server.getCommandMap();
    }
    
    public static void reloadPermissions() {
        Bukkit.server.reloadPermissions();
    }
    
    public static boolean reloadCommandAliases() {
        return Bukkit.server.reloadCommandAliases();
    }
    
    public static boolean suggestPlayerNamesWhenNullTabCompletions() {
        return Bukkit.server.suggestPlayerNamesWhenNullTabCompletions();
    }
    
    @Deprecated
    @NotNull
    public static String getPermissionMessage() {
        return Bukkit.server.getPermissionMessage();
    }
    
    @NotNull
    public static Component permissionMessage() {
        return Bukkit.server.permissionMessage();
    }
    
    @NotNull
    public static com.destroystokyo.paper.profile.PlayerProfile createProfile(@NotNull final UUID uuid) {
        return Bukkit.server.createProfile(uuid);
    }
    
    @NotNull
    public static com.destroystokyo.paper.profile.PlayerProfile createProfile(@NotNull final String name) {
        return Bukkit.server.createProfile(name);
    }
    
    @NotNull
    public static com.destroystokyo.paper.profile.PlayerProfile createProfile(@Nullable final UUID uuid, @Nullable final String name) {
        return Bukkit.server.createProfile(uuid, name);
    }
    
    @NotNull
    public static com.destroystokyo.paper.profile.PlayerProfile createProfileExact(@Nullable final UUID uuid, @Nullable final String name) {
        return Bukkit.server.createProfileExact(uuid, name);
    }
    
    public static int getCurrentTick() {
        return Bukkit.server.getCurrentTick();
    }
    
    public static boolean isStopping() {
        return Bukkit.server.isStopping();
    }
    
    @NotNull
    public static MobGoals getMobGoals() {
        return Bukkit.server.getMobGoals();
    }
    
    @NotNull
    public static DatapackManager getDatapackManager() {
        return Bukkit.server.getDatapackManager();
    }
    
    @NotNull
    public static PotionBrewer getPotionBrewer() {
        return Bukkit.server.getPotionBrewer();
    }
    
    @NotNull
    public static RegionScheduler getRegionScheduler() {
        return Bukkit.server.getRegionScheduler();
    }
    
    @NotNull
    public static AsyncScheduler getAsyncScheduler() {
        return Bukkit.server.getAsyncScheduler();
    }
    
    @NotNull
    public static GlobalRegionScheduler getGlobalRegionScheduler() {
        return Bukkit.server.getGlobalRegionScheduler();
    }
    
    public static boolean isOwnedByCurrentRegion(@NotNull final World world, @NotNull final Position position) {
        return Bukkit.server.isOwnedByCurrentRegion(world, position);
    }
    
    public static boolean isOwnedByCurrentRegion(@NotNull final World world, @NotNull final Position position, final int squareRadiusChunks) {
        return Bukkit.server.isOwnedByCurrentRegion(world, position, squareRadiusChunks);
    }
    
    public static boolean isOwnedByCurrentRegion(@NotNull final Location location) {
        return Bukkit.server.isOwnedByCurrentRegion(location);
    }
    
    public static boolean isOwnedByCurrentRegion(@NotNull final Location location, final int squareRadiusChunks) {
        return Bukkit.server.isOwnedByCurrentRegion(location, squareRadiusChunks);
    }
    
    public static boolean isOwnedByCurrentRegion(@NotNull final Block block) {
        return Bukkit.server.isOwnedByCurrentRegion(block.getLocation());
    }
    
    public static boolean isOwnedByCurrentRegion(@NotNull final World world, final int chunkX, final int chunkZ) {
        return Bukkit.server.isOwnedByCurrentRegion(world, chunkX, chunkZ);
    }
    
    public static boolean isOwnedByCurrentRegion(@NotNull final World world, final int chunkX, final int chunkZ, final int squareRadiusChunks) {
        return Bukkit.server.isOwnedByCurrentRegion(world, chunkX, chunkZ, squareRadiusChunks);
    }
    
    public static boolean isOwnedByCurrentRegion(@NotNull final World world, final int minChunkX, final int minChunkZ, final int maxChunkX, final int maxChunkZ) {
        return Bukkit.server.isOwnedByCurrentRegion(world, minChunkX, minChunkZ, maxChunkX, maxChunkZ);
    }
    
    public static boolean isOwnedByCurrentRegion(@NotNull final Entity entity) {
        return Bukkit.server.isOwnedByCurrentRegion(entity);
    }
    
    public static boolean isGlobalTickThread() {
        return Bukkit.server.isGlobalTickThread();
    }
    
    @Deprecated(since = "1.21.4", forRemoval = true)
    @NotNull
    public static Server.Spigot spigot() {
        return Bukkit.server.spigot();
    }
    
    public static void restart() {
        Bukkit.server.restart();
    }
}
