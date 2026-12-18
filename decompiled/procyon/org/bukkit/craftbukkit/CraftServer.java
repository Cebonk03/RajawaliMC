// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import net.minecraft.server.players.StoredUserList;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import net.minecraft.core.NonNullList;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.inventory.ItemFactory;
import org.bukkit.entity.EntityFactory;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.util.CachedServerIcon;
import io.papermc.paper.datapack.DatapackManager;
import org.bukkit.potion.PotionBrewer;
import io.papermc.paper.threadedregions.scheduler.GlobalRegionScheduler;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.core.HolderSet;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import org.bukkit.craftbukkit.enchantments.CraftEnchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantment;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.enchantments.EnchantmentOffer;
import com.mojang.authlib.properties.Property;
import com.google.common.collect.Multimap;
import org.bukkit.configuration.InvalidConfigurationException;
import com.google.common.collect.Iterables;
import java.lang.reflect.Method;
import javax.management.MBeanServer;
import javax.management.MBeanServerConnection;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.Path;
import net.minecraft.util.RandomSource;
import java.util.OptionalLong;
import net.minecraft.network.protocol.Packet;
import java.util.function.BiConsumer;
import net.kyori.adventure.sound.Sound;
import org.spigotmc.RestartCommand;
import ca.spottedleaf.moonrise.common.time.TickData;
import org.bukkit.UnsafeValues;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.ReloadableServerRegistries;
import org.bukkit.loot.LootTable;
import org.bukkit.craftbukkit.tag.CraftGameEventTag;
import org.bukkit.GameEvent;
import org.bukkit.craftbukkit.tag.CraftDamageTag;
import org.bukkit.damage.DamageType;
import org.bukkit.craftbukkit.tag.CraftEntityTag;
import org.bukkit.entity.EntityType;
import org.bukkit.craftbukkit.tag.CraftFluidTag;
import org.bukkit.Fluid;
import org.bukkit.craftbukkit.tag.CraftItemTag;
import net.minecraft.world.item.Item;
import org.bukkit.craftbukkit.tag.CraftBlockTag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.TagKey;
import org.bukkit.Tag;
import org.bukkit.Keyed;
import org.bukkit.block.BlockType;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.block.data.BlockData;
import org.bukkit.Material;
import net.minecraft.advancements.AdvancementHolder;
import org.bukkit.advancement.Advancement;
import net.minecraft.server.bossevents.CustomBossEvents;
import com.google.common.collect.Iterators;
import net.minecraft.server.bossevents.CustomBossEvent;
import org.bukkit.craftbukkit.boss.CraftKeyedBossbar;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.boss.KeyedBossBar;
import org.bukkit.craftbukkit.boss.CraftBossBar;
import org.bukkit.boss.BossBar;
import org.bukkit.boss.BarFlag;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BarColor;
import org.bukkit.craftbukkit.generator.OldCraftChunkData;
import java.io.OutputStream;
import java.awt.image.RenderedImage;
import java.io.ByteArrayOutputStream;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import org.bukkit.craftbukkit.scoreboard.CraftCriteria;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.craftbukkit.entity.CraftEntityFactory;
import org.bukkit.craftbukkit.inventory.CraftItemFactory;
import org.bukkit.ServerLinks;
import org.bukkit.help.HelpMap;
import org.bukkit.craftbukkit.inventory.CraftMerchantCustom;
import org.bukkit.inventory.Merchant;
import org.bukkit.craftbukkit.inventory.util.CraftInventoryCreator;
import org.bukkit.inventory.Inventory;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.plugin.messaging.Messenger;
import net.minecraft.world.level.storage.PlayerDataStorage;
import io.papermc.paper.commands.FeedbackForwardingSender;
import java.util.function.Consumer;
import org.bukkit.command.ConsoleCommandSender;
import net.minecraft.Optionull;
import org.bukkit.GameMode;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.server.players.UserWhiteListEntry;
import java.util.LinkedHashSet;
import io.papermc.paper.ban.BanListType;
import org.bukkit.craftbukkit.ban.CraftProfileBanList;
import net.minecraft.server.players.UserBanListEntry;
import org.bukkit.craftbukkit.ban.CraftIpBanList;
import java.net.InetAddress;
import java.util.Date;
import org.bukkit.BanList;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.server.players.IpBanListEntry;
import net.minecraft.server.players.StoredUserEntry;
import org.bukkit.craftbukkit.profile.CraftPlayerProfile;
import org.bukkit.profile.PlayerProfile;
import org.jetbrains.annotations.Nullable;
import net.minecraft.server.players.NameAndId;
import org.bukkit.event.server.BroadcastMessageEvent;
import org.bukkit.command.BlockCommandSender;
import org.bukkit.permissions.Permissible;
import java.util.HashSet;
import org.bukkit.util.StructureSearchResult;
import org.bukkit.map.MapCursor;
import org.bukkit.craftbukkit.map.CraftMapCursor;
import org.bukkit.map.MapView;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.StructureType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.saveddata.maps.MapId;
import org.bukkit.craftbukkit.map.CraftMapView;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.Component;
import java.util.LinkedHashMap;
import org.bukkit.craftbukkit.inventory.RecipeIterator;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.CraftingInput;
import org.bukkit.craftbukkit.inventory.CraftItemCraftResult;
import java.util.Optional;
import net.minecraft.world.inventory.ResultContainer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.Container;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.inventory.CraftingMenu;
import org.bukkit.inventory.ItemCraftResult;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.inventory.TransientCraftingContainer;
import org.bukkit.inventory.InventoryView;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ComplexRecipe;
import org.bukkit.craftbukkit.inventory.CraftTransmuteRecipe;
import org.bukkit.inventory.TransmuteRecipe;
import org.bukkit.craftbukkit.inventory.CraftSmithingTrimRecipe;
import org.bukkit.inventory.SmithingTrimRecipe;
import org.bukkit.craftbukkit.inventory.CraftSmithingTransformRecipe;
import org.bukkit.inventory.SmithingTransformRecipe;
import org.bukkit.craftbukkit.inventory.CraftStonecuttingRecipe;
import org.bukkit.inventory.StonecuttingRecipe;
import org.bukkit.craftbukkit.inventory.CraftSmokingRecipe;
import org.bukkit.inventory.SmokingRecipe;
import org.bukkit.craftbukkit.inventory.CraftCampfireRecipe;
import org.bukkit.inventory.CampfireRecipe;
import org.bukkit.craftbukkit.inventory.CraftBlastingRecipe;
import org.bukkit.inventory.BlastingRecipe;
import org.bukkit.craftbukkit.inventory.CraftFurnaceRecipe;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.craftbukkit.inventory.CraftShapelessRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.craftbukkit.inventory.CraftShapedRecipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.craftbukkit.inventory.CraftRecipe;
import org.bukkit.inventory.Recipe;
import org.bukkit.command.PluginCommand;
import org.bukkit.WorldBorder;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.key.Key;
import org.bukkit.event.world.WorldUnloadEvent;
import java.util.concurrent.Executor;
import io.papermc.paper.util.MCUtil;
import java.util.concurrent.CompletableFuture;
import io.papermc.paper.FeatureHooks;
import net.minecraft.util.ProgressListener;
import org.bukkit.generator.WorldInfo;
import com.mojang.serialization.Lifecycle;
import net.minecraft.world.level.levelgen.WorldDimensions;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.world.level.storage.LevelDataAndDimensions;
import com.mojang.serialization.Dynamic;
import net.minecraft.server.WorldLoader;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.ChunkGenerator;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.resources.Identifier;
import org.bukkit.craftbukkit.generator.CraftWorldInfo;
import net.minecraft.world.level.dimension.DimensionType;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTraderSpawner;
import net.minecraft.world.entity.ai.village.VillageSiege;
import net.minecraft.world.entity.npc.CatSpawner;
import net.minecraft.world.level.levelgen.PatrolSpawner;
import net.minecraft.world.level.levelgen.PhantomSpawner;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.storage.WorldData;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import com.google.gson.JsonPrimitive;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.storage.PrimaryLevelData;
import io.papermc.paper.world.PaperWorldLoader;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.validation.ContentValidationException;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.dimension.LevelStem;
import org.bukkit.WorldCreator;
import org.yaml.snakeyaml.error.MarkedYAMLException;
import java.io.InputStream;
import java.io.FileNotFoundException;
import java.io.FileInputStream;
import net.minecraft.server.commands.ReloadCommand;
import org.bukkit.event.server.ServerLoadEvent;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEventType;
import io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.plugin.PluginInitializerManager;
import io.papermc.paper.util.TraceUtil;
import org.bukkit.scheduler.BukkitWorker;
import io.papermc.paper.command.PaperCommands;
import net.minecraft.server.level.ServerLevel;
import purpur.PurpurConfig;
import net.minecraft.server.dedicated.DedicatedServerSettings;
import org.spigotmc.WatchdogThread;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner;
import org.bukkit.command.Command;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import org.bukkit.command.CommandException;
import com.destroystokyo.paper.exception.ServerException;
import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import com.destroystokyo.paper.exception.ServerCommandException;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.craftbukkit.command.VanillaCommandWrapper;
import org.spigotmc.AsyncCatcher;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.bukkit.plugin.PluginManager;
import net.minecraft.server.dedicated.DedicatedServerProperties;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.craftbukkit.packs.CraftResourcePack;
import org.bukkit.packs.ResourcePack;
import org.bukkit.ServerTickManager;
import java.util.Locale;
import com.google.common.base.Preconditions;
import org.bukkit.permissions.Permission;
import net.minecraft.commands.Commands;
import org.bukkit.plugin.Plugin;
import com.universeprojects.registry.RegistryManager;
import org.bukkit.craftbukkit.util.permissions.CraftDefaultPermissions;
import org.bukkit.util.permissions.DefaultPermissions;
import io.papermc.paper.configuration.GlobalConfiguration;
import org.bukkit.plugin.PluginLoadOrder;
import org.jetbrains.annotations.NotNull;
import es.revengenetwork.papenix.BrigadierCommand;
import io.papermc.paper.plugin.entrypoint.Entrypoint;
import io.papermc.paper.plugin.entrypoint.LaunchEntryPointHandler;
import java.io.IOException;
import org.bukkit.craftbukkit.util.CraftSpawnCategory;
import org.bukkit.craftbukkit.util.Commodore;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.map.MapPalette;
import org.bukkit.craftbukkit.map.CraftMapColorCache;
import java.util.function.Predicate;
import java.util.Objects;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import net.minecraft.server.level.TicketType;
import java.util.ArrayList;
import org.bukkit.configuration.Configuration;
import java.io.Reader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.bukkit.command.CommandMap;
import org.bukkit.command.SimpleCommandMap;
import gg.hoplite.silvera.Silvera;
import org.bukkit.Bukkit;
import net.minecraft.core.RegistryAccess;
import org.bukkit.craftbukkit.structure.CraftStructureManager;
import com.google.common.collect.Lists;
import net.minecraft.server.level.ServerPlayer;
import com.google.common.base.Function;
import com.destroystokyo.paper.entity.ai.PaperMobGoals;
import java.util.Iterator;
import org.bukkit.entity.Player;
import net.md_5.bungee.api.chat.BaseComponent;
import net.minecraft.server.MinecraftServer;
import org.spigotmc.SpigotConfig;
import io.papermc.paper.configuration.PaperServerConfiguration;
import java.util.Collections;
import org.bukkit.entity.SpawnCategory;
import com.google.common.collect.MapMaker;
import org.yaml.snakeyaml.constructor.BaseConstructor;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.LoaderOptions;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import org.bukkit.plugin.SimpleServicesManager;
import org.bukkit.craftbukkit.util.Versioning;
import io.papermc.paper.ServerBuildInfo;
import net.minecraft.server.players.PlayerList;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.Entity;
import org.bukkit.Location;
import net.minecraft.world.level.Level;
import ca.spottedleaf.moonrise.common.util.TickThread;
import io.papermc.paper.math.Position;
import io.papermc.paper.threadedregions.scheduler.AsyncScheduler;
import io.papermc.paper.threadedregions.scheduler.RegionScheduler;
import gg.hoplite.silvera.localization.PlayerLocale;
import gg.hoplite.silvera.localization.options.LocaleFormatOptions;
import org.bukkit.command.CommandSender;
import java.util.function.BiFunction;
import com.destroystokyo.paper.entity.ai.MobGoals;
import net.kyori.adventure.audience.Audience;
import io.papermc.paper.threadedregions.scheduler.FoliaGlobalRegionScheduler;
import io.papermc.paper.threadedregions.scheduler.FoliaAsyncScheduler;
import io.papermc.paper.threadedregions.scheduler.FallbackRegionScheduler;
import io.papermc.paper.configuration.ServerConfiguration;
import io.papermc.paper.SparksFly;
import io.papermc.paper.potion.PaperPotionBrewer;
import io.papermc.paper.logging.SysoutCatcher;
import io.papermc.paper.datapack.PaperDatapackManager;
import java.util.Set;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import java.util.List;
import org.bukkit.craftbukkit.util.CraftIconCache;
import org.bukkit.craftbukkit.scoreboard.CraftScoreboardManager;
import org.bukkit.craftbukkit.util.ApiVersion;
import org.bukkit.Warning;
import java.io.File;
import org.bukkit.craftbukkit.metadata.WorldMetadataStore;
import org.bukkit.craftbukkit.metadata.PlayerMetadataStore;
import org.bukkit.craftbukkit.metadata.EntityMetadataStore;
import org.bukkit.OfflinePlayer;
import java.util.UUID;
import org.yaml.snakeyaml.Yaml;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.World;
import java.util.Map;
import net.minecraft.server.dedicated.DedicatedPlayerList;
import net.minecraft.server.dedicated.DedicatedServer;
import org.bukkit.structure.StructureManager;
import io.papermc.paper.plugin.manager.PaperPluginManagerImpl;
import org.bukkit.plugin.SimplePluginManager;
import org.bukkit.plugin.messaging.StandardMessenger;
import org.bukkit.craftbukkit.help.SimpleHelpMap;
import org.bukkit.craftbukkit.command.CraftCommandMap;
import org.bukkit.craftbukkit.scheduler.CraftScheduler;
import org.bukkit.plugin.ServicesManager;
import java.util.logging.Logger;
import gg.hoplite.silvera.SilveraServer;
import org.bukkit.Server;

public final class CraftServer implements Server, SilveraServer
{
    private final String serverName;
    private final String serverVersion;
    private final String bukkitVersion;
    private final Logger logger;
    private final ServicesManager servicesManager;
    private final CraftScheduler scheduler;
    private final CraftCommandMap commandMap;
    private final SimpleHelpMap helpMap;
    private final StandardMessenger messenger;
    private final SimplePluginManager pluginManager;
    public final PaperPluginManagerImpl paperPluginManager;
    private final StructureManager structureManager;
    final DedicatedServer console;
    private final DedicatedPlayerList playerList;
    private final Map<String, World> worlds;
    private YamlConfiguration configuration;
    private YamlConfiguration commandsConfiguration;
    private final Yaml yaml;
    private final Map<UUID, OfflinePlayer> offlinePlayers;
    private final EntityMetadataStore entityMetadata;
    private final PlayerMetadataStore playerMetadata;
    private final WorldMetadataStore worldMetadata;
    private final int[] spawnCategoryLimit;
    private File container;
    private Warning.WarningState warningState;
    public ApiVersion minimumAPI;
    public CraftScoreboardManager scoreboardManager;
    private final CraftServerTickManager serverTickManager;
    private final CraftServerLinks serverLinks;
    private boolean printSaveWarning;
    private CraftIconCache icon;
    private boolean overrideAllCommandBlockCommands;
    public boolean ignoreVanillaPermissions;
    private final List<CraftPlayer> playerView;
    public int reloadCount;
    public Set<String> activeCompatibilities;
    private final PaperDatapackManager datapackManager;
    public static Exception excessiveVelEx;
    private final SysoutCatcher sysoutCatcher;
    private final PaperPotionBrewer potionBrewer;
    public final SparksFly spark;
    private final ServerConfiguration serverConfig;
    private final FallbackRegionScheduler regionizedScheduler;
    private final FoliaAsyncScheduler asyncScheduler;
    private final FoliaGlobalRegionScheduler globalRegionScheduler;
    private final Spigot spigot;
    private Iterable<? extends Audience> adventure$audiences;
    private MobGoals mobGoals;
    private BiFunction<CommandSender, LocaleFormatOptions<?>, PlayerLocale<?>> playerLocaleFunction;
    
    @Override
    public final RegionScheduler getRegionScheduler() {
        return this.regionizedScheduler;
    }
    
    @Override
    public final AsyncScheduler getAsyncScheduler() {
        return this.asyncScheduler;
    }
    
    @Override
    public final FoliaGlobalRegionScheduler getGlobalRegionScheduler() {
        return this.globalRegionScheduler;
    }
    
    @Override
    public final boolean isOwnedByCurrentRegion(final World world, final Position position) {
        return TickThread.isTickThreadFor(((CraftWorld)world).getHandle(), position.blockX() >> 4, position.blockZ() >> 4);
    }
    
    @Override
    public final boolean isOwnedByCurrentRegion(final World world, final Position position, final int squareRadiusChunks) {
        return TickThread.isTickThreadFor(((CraftWorld)world).getHandle(), position.blockX() >> 4, position.blockZ() >> 4, squareRadiusChunks);
    }
    
    @Override
    public final boolean isOwnedByCurrentRegion(final Location location) {
        final World world = location.getWorld();
        return TickThread.isTickThreadFor(((CraftWorld)world).getHandle(), location.getBlockX() >> 4, location.getBlockZ() >> 4);
    }
    
    @Override
    public final boolean isOwnedByCurrentRegion(final Location location, final int squareRadiusChunks) {
        final World world = location.getWorld();
        return TickThread.isTickThreadFor(((CraftWorld)world).getHandle(), location.getBlockX() >> 4, location.getBlockZ() >> 4, squareRadiusChunks);
    }
    
    @Override
    public final boolean isOwnedByCurrentRegion(final World world, final int chunkX, final int chunkZ) {
        return TickThread.isTickThreadFor(((CraftWorld)world).getHandle(), chunkX, chunkZ);
    }
    
    @Override
    public final boolean isOwnedByCurrentRegion(final World world, final int chunkX, final int chunkZ, final int squareRadiusChunks) {
        return TickThread.isTickThreadFor(((CraftWorld)world).getHandle(), chunkX, chunkZ, squareRadiusChunks);
    }
    
    @Override
    public final boolean isOwnedByCurrentRegion(final World world, final int minChunkX, final int minChunkZ, final int maxChunkX, final int maxChunkZ) {
        return TickThread.isTickThreadFor(((CraftWorld)world).getHandle(), minChunkX, minChunkZ, maxChunkX, maxChunkZ);
    }
    
    @Override
    public final boolean isOwnedByCurrentRegion(final Entity entity) {
        return TickThread.isTickThreadFor(((CraftEntity)entity).getHandleRaw());
    }
    
    @Override
    public final boolean isGlobalTickThread() {
        return TickThread.isTickThread();
    }
    
    public CraftServer(final DedicatedServer console, final PlayerList playerList) {
        this.serverName = ServerBuildInfo.buildInfo().brandName();
        this.bukkitVersion = Versioning.getBukkitVersion();
        this.logger = Logger.getLogger("Minecraft");
        this.servicesManager = new SimpleServicesManager();
        this.scheduler = new CraftScheduler();
        this.helpMap = new SimpleHelpMap(this);
        this.messenger = new StandardMessenger();
        this.worlds = new Object2ObjectLinkedOpenHashMap<String, World>();
        this.yaml = new Yaml((BaseConstructor)new SafeConstructor(new LoaderOptions()));
        this.offlinePlayers = (Map<UUID, OfflinePlayer>)new MapMaker().weakValues().makeMap();
        this.entityMetadata = new EntityMetadataStore();
        this.playerMetadata = new PlayerMetadataStore();
        this.worldMetadata = new WorldMetadataStore();
        this.spawnCategoryLimit = new int[SpawnCategory.values().length];
        this.warningState = Warning.WarningState.DEFAULT;
        this.overrideAllCommandBlockCommands = false;
        this.ignoreVanillaPermissions = false;
        this.activeCompatibilities = Collections.emptySet();
        this.sysoutCatcher = new SysoutCatcher();
        this.serverConfig = new PaperServerConfiguration();
        this.regionizedScheduler = new FallbackRegionScheduler();
        this.asyncScheduler = new FoliaAsyncScheduler();
        this.globalRegionScheduler = new FoliaGlobalRegionScheduler();
        this.spigot = new Spigot() {
            @Deprecated
            @Override
            public YamlConfiguration getConfig() {
                return SpigotConfig.config;
            }
            
            @Override
            public YamlConfiguration getBukkitConfig() {
                return CraftServer.this.configuration;
            }
            
            @Override
            public YamlConfiguration getSpigotConfig() {
                return SpigotConfig.config;
            }
            
            @Override
            public YamlConfiguration getPaperConfig() {
                return CraftServer.this.console.paperConfigurations.createLegacyObject(CraftServer.this.console);
            }
            
            @Override
            public void restart() {
                CraftServer.this.restart();
            }
            
            @Override
            public void broadcast(final BaseComponent component) {
                for (final Player player : CraftServer.this.getOnlinePlayers()) {
                    player.spigot().sendMessage(component);
                }
            }
            
            @Override
            public void broadcast(final BaseComponent... components) {
                for (final Player player : CraftServer.this.getOnlinePlayers()) {
                    player.spigot().sendMessage(components);
                }
            }
        };
        this.mobGoals = new PaperMobGoals();
        this.playerLocaleFunction = (BiFunction<CommandSender, LocaleFormatOptions<?>, PlayerLocale<?>>)((arg1, arg2) -> null);
        this.console = console;
        this.playerList = (DedicatedPlayerList)playerList;
        this.playerView = Collections.unmodifiableList(Lists.transform(playerList.players, (Function<? super ServerPlayer, ? extends CraftPlayer>)new Function<ServerPlayer, CraftPlayer>(this) {
            @Override
            public CraftPlayer apply(final ServerPlayer player) {
                return player.getBukkitEntity();
            }
        }));
        this.serverVersion = ServerBuildInfo.buildInfo().asString(ServerBuildInfo.StringRepresentation.VERSION_SIMPLE);
        this.structureManager = new CraftStructureManager(console.getStructureManager(), console.registryAccess());
        this.serverTickManager = new CraftServerTickManager(console.tickRateManager());
        this.serverLinks = new CraftServerLinks(console);
        Bukkit.setServer(this);
        Silvera.setServer(this);
        this.commandMap = new CraftCommandMap(this);
        this.pluginManager = new SimplePluginManager(this, this.commandMap);
        this.paperPluginManager = new PaperPluginManagerImpl(this, this.commandMap, this.pluginManager);
        this.pluginManager.paperPluginManager = this.paperPluginManager;
        CraftRegistry.setMinecraftRegistry(console.registryAccess());
        if (!Main.useConsole) {
            this.getLogger().info("Console input is disabled due to --noconsole command argument");
        }
        this.configuration = YamlConfiguration.loadConfiguration(this.getConfigFile());
        this.configuration.options().copyDefaults(true);
        final YamlConfiguration configurationDefaults = YamlConfiguration.loadConfiguration(new InputStreamReader(this.getClass().getClassLoader().getResourceAsStream("configurations/bukkit.yml"), StandardCharsets.UTF_8));
        this.configuration.setDefaults(configurationDefaults);
        this.configuration.options().setHeader(configurationDefaults.options().getHeader());
        ConfigurationSection legacyAlias = null;
        if (!this.configuration.isString("aliases")) {
            legacyAlias = this.configuration.getConfigurationSection("aliases");
            this.configuration.set("aliases", "now-in-commands.yml");
        }
        this.saveConfig();
        if (this.getCommandsConfigFile().isFile()) {
            legacyAlias = null;
        }
        this.commandsConfiguration = YamlConfiguration.loadConfiguration(this.getCommandsConfigFile());
        this.commandsConfiguration.options().copyDefaults(true);
        final YamlConfiguration commandsDefaults = YamlConfiguration.loadConfiguration(new InputStreamReader(this.getClass().getClassLoader().getResourceAsStream("configurations/commands.yml"), StandardCharsets.UTF_8));
        if (this.commandsConfiguration.contains("aliases")) {
            commandsDefaults.set("aliases", null);
        }
        this.commandsConfiguration.setDefaults(commandsDefaults);
        this.commandsConfiguration.options().setHeader(commandsDefaults.options().getHeader());
        this.saveCommandsConfig();
        if (legacyAlias != null) {
            final ConfigurationSection aliases = this.commandsConfiguration.createSection("aliases");
            for (String key : legacyAlias.getKeys(false)) {
                final List<String> commands = new ArrayList<String>();
                if (legacyAlias.isList(key)) {
                    for (String command : legacyAlias.getStringList(key)) {
                        commands.add(command + " $1-");
                    }
                }
                else {
                    commands.add(legacyAlias.getString(key) + " $1-");
                }
                aliases.set(key, commands);
            }
        }
        this.saveCommandsConfig();
        this.overrideAllCommandBlockCommands = this.commandsConfiguration.getStringList("command-block-overrides").contains("*");
        this.ignoreVanillaPermissions = this.commandsConfiguration.getBoolean("ignore-vanilla-permissions");
        this.overrideSpawnLimits();
        console.autosavePeriod = this.configuration.getInt("ticks-per.autosave");
        this.warningState = Warning.WarningState.value(this.configuration.getString("settings.deprecated-verbose"));
        TicketType.PLUGIN_TYPE_TIMEOUT = this.configuration.getInt("chunk-gc.period-in-ticks");
        this.minimumAPI = ApiVersion.getOrCreateVersion(this.configuration.getString("settings.minimum-api"));
        this.loadIcon();
        this.loadCompatibilities();
        final Commodore commodore = CraftMagicNumbers.INSTANCE.getCommodore();
        final Set<String> activeCompatibilities = this.activeCompatibilities;
        Objects.requireNonNull(activeCompatibilities);
        commodore.updateReroute((Predicate<String>)activeCompatibilities::contains);
        if (this.configuration.getBoolean("settings.use-map-color-cache")) {
            MapPalette.setMapColorCache(new CraftMapColorCache(this.logger));
        }
        this.potionBrewer = new PaperPotionBrewer(console);
        this.datapackManager = new PaperDatapackManager(console.getPackRepository());
        this.spark = new SparksFly(this);
    }
    
    public boolean getCommandBlockOverride(final String command) {
        return this.overrideAllCommandBlockCommands || this.commandsConfiguration.getStringList("command-block-overrides").contains(command);
    }
    
    private File getConfigFile() {
        return (File)this.console.options.valueOf("bukkit-settings");
    }
    
    private File getCommandsConfigFile() {
        return (File)this.console.options.valueOf("commands-settings");
    }
    
    private void overrideSpawnLimits() {
        for (final SpawnCategory spawnCategory : SpawnCategory.values()) {
            if (CraftSpawnCategory.isValidForLimits(spawnCategory)) {
                this.spawnCategoryLimit[spawnCategory.ordinal()] = this.configuration.getInt(CraftSpawnCategory.getConfigNameSpawnLimit(spawnCategory));
            }
            else {
                this.spawnCategoryLimit[spawnCategory.ordinal()] = -1;
            }
        }
    }
    
    private void saveConfig() {
        try {
            this.configuration.save(this.getConfigFile());
        }
        catch (final IOException ex) {
            Logger.getLogger(CraftServer.class.getName()).log(java.util.logging.Level.SEVERE, "Could not save " + String.valueOf(this.getConfigFile()), (Throwable)ex);
        }
    }
    
    private void saveCommandsConfig() {
        try {
            this.commandsConfiguration.save(this.getCommandsConfigFile());
        }
        catch (final IOException ex) {
            Logger.getLogger(CraftServer.class.getName()).log(java.util.logging.Level.SEVERE, "Could not save " + String.valueOf(this.getCommandsConfigFile()), (Throwable)ex);
        }
    }
    
    private void loadCompatibilities() {
    }
    
    public void loadPlugins() {
        LaunchEntryPointHandler.INSTANCE.enter(Entrypoint.PLUGIN);
    }
    
    @Override
    public File getPluginsFolder() {
        return this.console.getPluginsFolder();
    }
    
    @Override
    public void registerBrigadierCommands(@NotNull final BrigadierCommand... commands) {
        for (final BrigadierCommand command : commands) {
            this.console.getCommands().getDispatcher().register(command.create());
        }
    }
    
    private List<File> extraPluginJars() {
        final List<File> jars = (List<File>)this.console.options.valuesOf("add-plugin");
        final List<File> list = new ArrayList<File>();
        for (final File file : jars) {
            if (!file.exists()) {
                MinecraftServer.LOGGER.warn("File '{}' specified through 'add-plugin' argument does not exist, cannot load a plugin from it!", file.getAbsolutePath());
            }
            else if (!file.isFile()) {
                MinecraftServer.LOGGER.warn("File '{}' specified through 'add-plugin' argument is not a file, cannot load a plugin from it!", file.getAbsolutePath());
            }
            else if (!file.getName().endsWith(".jar")) {
                MinecraftServer.LOGGER.warn("File '{}' specified through 'add-plugin' argument is not a jar file, cannot load a plugin from it!", file.getAbsolutePath());
            }
            else {
                list.add(file);
            }
        }
        return list;
    }
    
    public void enablePlugins(final PluginLoadOrder type) {
        if (type == PluginLoadOrder.STARTUP) {
            this.helpMap.clear();
            this.helpMap.initializeGeneralTopics();
            if (GlobalConfiguration.get().misc.loadPermissionsYmlBeforePlugins) {
                this.loadCustomPermissions();
            }
        }
        final Plugin[] plugins2;
        final Plugin[] plugins = plugins2 = this.pluginManager.getPlugins();
        for (final Plugin plugin : plugins2) {
            if (!plugin.isEnabled() && plugin.getDescription().getLoad() == type) {
                this.enablePlugin(plugin);
            }
        }
        if (type == PluginLoadOrder.POSTWORLD) {
            this.commandMap.setFallbackCommands();
            DefaultPermissions.registerCorePermissions();
            CraftDefaultPermissions.registerCorePermissions();
            if (!GlobalConfiguration.get().misc.loadPermissionsYmlBeforePlugins) {
                this.loadCustomPermissions();
            }
            this.syncCommands();
        }
        RegistryManager.reload();
    }
    
    public void disablePlugins() {
        this.pluginManager.disablePlugins();
    }
    
    public void syncCommands() {
        final Commands dispatcher = this.getHandle().getServer().getCommands();
        for (final ServerPlayer player : this.getHandle().players) {
            dispatcher.sendCommands(player);
        }
    }
    
    private void enablePlugin(final Plugin plugin) {
        try {
            final List<Permission> perms = plugin.getDescription().getPermissions();
            final List<Permission> permsToLoad = new ArrayList<Permission>();
            for (Permission perm : perms) {
                if (this.paperPluginManager.getPermission(perm.getName()) == null) {
                    permsToLoad.add(perm);
                }
                else {
                    this.getLogger().log(java.util.logging.Level.WARNING, "Plugin " + plugin.getDescription().getFullName() + " tried to register permission '" + perm.getName() + "' but it's already registered");
                }
            }
            this.paperPluginManager.addPermissions(permsToLoad);
            this.pluginManager.enablePlugin(plugin);
        }
        catch (final Throwable ex) {
            Logger.getLogger(CraftServer.class.getName()).log(java.util.logging.Level.SEVERE, ex.getMessage() + " loading " + plugin.getDescription().getFullName() + " (Is it up to date?)", ex);
        }
    }
    
    @Override
    public String getName() {
        return this.serverName;
    }
    
    @Override
    public String getVersion() {
        return this.serverVersion + " (MC: " + this.console.getServerVersion();
    }
    
    @Override
    public String getBukkitVersion() {
        return this.bukkitVersion;
    }
    
    @Override
    public String getMinecraftVersion() {
        return this.console.getServerVersion();
    }
    
    @Override
    public List<CraftPlayer> getOnlinePlayers() {
        return this.playerView;
    }
    
    @Deprecated
    @Override
    public Player getPlayer(final String name) {
        Preconditions.checkArgument(name != null, (Object)"name cannot be null");
        Player found = this.getPlayerExact(name);
        if (found != null) {
            return found;
        }
        final String lowerName = name.toLowerCase(Locale.ROOT);
        int delta = Integer.MAX_VALUE;
        for (final Player player : this.getOnlinePlayers()) {
            if (player.getName().toLowerCase(Locale.ROOT).startsWith(lowerName)) {
                final int curDelta = Math.abs(player.getName().length() - lowerName.length());
                if (curDelta < delta) {
                    found = player;
                    delta = curDelta;
                }
                if (curDelta == 0) {
                    break;
                }
                continue;
            }
        }
        return found;
    }
    
    @Deprecated
    @Override
    public Player getPlayerExact(final String name) {
        Preconditions.checkArgument(name != null, (Object)"name cannot be null");
        final ServerPlayer player = this.playerList.getPlayerByName(name);
        return (player != null) ? player.getBukkitEntity() : null;
    }
    
    @Override
    public Player getPlayer(final UUID id) {
        Preconditions.checkArgument(id != null, (Object)"UUID id cannot be null");
        final ServerPlayer player = this.playerList.getPlayer(id);
        if (player != null) {
            return player.getBukkitEntity();
        }
        return null;
    }
    
    @Deprecated
    @Override
    public List<Player> matchPlayer(final String partialName) {
        Preconditions.checkArgument(partialName != null, (Object)"partialName cannot be null");
        final List<Player> matchedPlayers = new ArrayList<Player>();
        for (final Player iterPlayer : this.getOnlinePlayers()) {
            final String iterPlayerName = iterPlayer.getName();
            if (partialName.equalsIgnoreCase(iterPlayerName)) {
                matchedPlayers.clear();
                matchedPlayers.add(iterPlayer);
                break;
            }
            if (!iterPlayerName.toLowerCase(Locale.ROOT).contains(partialName.toLowerCase(Locale.ROOT))) {
                continue;
            }
            matchedPlayers.add(iterPlayer);
        }
        return matchedPlayers;
    }
    
    @Override
    public int getMaxPlayers() {
        return this.playerList.getMaxPlayers();
    }
    
    @Override
    public void setMaxPlayers(final int maxPlayers) {
        Preconditions.checkArgument(maxPlayers >= 0, (Object)"maxPlayers must be >= 0");
        this.console.setMaxPlayers(maxPlayers);
    }
    
    @Override
    public int getPort() {
        return this.getServer().getPort();
    }
    
    @Override
    public int getViewDistance() {
        return this.console.viewDistance();
    }
    
    @Override
    public int getSimulationDistance() {
        return this.console.simulationDistance();
    }
    
    @Override
    public String getIp() {
        return this.getServer().getLocalIp();
    }
    
    @Override
    public String getWorldType() {
        return this.getProperties().properties.getProperty("level-type");
    }
    
    @Override
    public boolean getGenerateStructures() {
        return this.getServer().getWorldData().worldGenOptions().generateStructures();
    }
    
    @Override
    public int getMaxWorldSize() {
        return this.getProperties().maxWorldSize;
    }
    
    @Override
    public boolean getAllowEnd() {
        return this.configuration.getBoolean("settings.allow-end");
    }
    
    @Override
    public boolean getAllowNether() {
        return GlobalConfiguration.get().misc.enableNether;
    }
    
    @Override
    public boolean isLoggingIPs() {
        return this.getServer().logIPs();
    }
    
    public boolean getWarnOnOverload() {
        return this.configuration.getBoolean("settings.warn-on-overload");
    }
    
    public boolean getQueryPlugins() {
        return this.configuration.getBoolean("settings.query-plugins");
    }
    
    @Override
    public List<String> getInitialEnabledPacks() {
        return Collections.unmodifiableList((List<? extends String>)this.getProperties().initialDataPackConfiguration.getEnabled());
    }
    
    @Override
    public List<String> getInitialDisabledPacks() {
        return Collections.unmodifiableList((List<? extends String>)this.getProperties().initialDataPackConfiguration.getDisabled());
    }
    
    @Override
    public ServerTickManager getServerTickManager() {
        return this.serverTickManager;
    }
    
    @Override
    public ResourcePack getServerResourcePack() {
        return this.getServer().getServerResourcePack().map((java.util.function.Function<? super MinecraftServer.ServerResourcePackInfo, ? extends ResourcePack>)CraftResourcePack::new).orElse(null);
    }
    
    @Override
    public String getResourcePack() {
        return this.getServer().getServerResourcePack().map((java.util.function.Function<? super MinecraftServer.ServerResourcePackInfo, ? extends String>)MinecraftServer.ServerResourcePackInfo::url).orElse("");
    }
    
    @Override
    public String getResourcePackHash() {
        return this.getServer().getServerResourcePack().map((java.util.function.Function<? super MinecraftServer.ServerResourcePackInfo, ? extends String>)MinecraftServer.ServerResourcePackInfo::hash).orElse("").toUpperCase(Locale.ROOT);
    }
    
    @Override
    public String getResourcePackPrompt() {
        return this.getServer().getServerResourcePack().map((java.util.function.Function<? super MinecraftServer.ServerResourcePackInfo, ?>)MinecraftServer.ServerResourcePackInfo::prompt).map((java.util.function.Function<? super Object, ? extends String>)CraftChatMessage::fromComponent).orElse("");
    }
    
    @Override
    public boolean isResourcePackRequired() {
        return this.getServer().isResourcePackRequired();
    }
    
    @Override
    public boolean hasWhitelist() {
        return this.playerList.isUsingWhitelist();
    }
    
    private DedicatedServerProperties getProperties() {
        return this.console.getProperties();
    }
    
    @Override
    public String getUpdateFolder() {
        return this.configuration.getString("settings.update-folder", "update");
    }
    
    @Override
    public File getUpdateFolderFile() {
        return new File((File)this.console.options.valueOf("plugins"), this.configuration.getString("settings.update-folder", "update"));
    }
    
    @Override
    public long getConnectionThrottle() {
        if (SpigotConfig.bungee || GlobalConfiguration.get().proxies.velocity.enabled) {
            return -1L;
        }
        return this.configuration.getInt("settings.connection-throttle");
    }
    
    @Override
    public int getTicksPerSpawns(final SpawnCategory spawnCategory) {
        Preconditions.checkArgument(spawnCategory != null, (Object)"SpawnCategory cannot be null");
        Preconditions.checkArgument(CraftSpawnCategory.isValidForLimits(spawnCategory), "SpawnCategory.%s are not supported", spawnCategory);
        return this.configuration.getInt(CraftSpawnCategory.getConfigNameTicksPerSpawn(spawnCategory));
    }
    
    @Override
    public PluginManager getPluginManager() {
        return this.pluginManager;
    }
    
    @Override
    public CraftScheduler getScheduler() {
        return this.scheduler;
    }
    
    @Override
    public ServicesManager getServicesManager() {
        return this.servicesManager;
    }
    
    @Override
    public List<World> getWorlds() {
        return new ObjectArrayList<World>(this.worlds.values());
    }
    
    @Override
    public boolean isTickingWorlds() {
        return this.console.isIteratingOverLevels;
    }
    
    public DedicatedPlayerList getHandle() {
        return this.playerList;
    }
    
    @Override
    public boolean dispatchCommand(final CommandSender rawSender, final String commandLine) {
        Preconditions.checkArgument(rawSender != null, (Object)"sender cannot be null");
        Preconditions.checkArgument(commandLine != null, (Object)"commandLine cannot be null");
        AsyncCatcher.catchOp("Command Dispatched Async: " + commandLine);
        final CommandSourceStack sourceStack = VanillaCommandWrapper.getListener(rawSender);
        final String command = StringUtils.normalizeSpace(commandLine.trim());
        final Commands commands = this.getHandle().getServer().getCommands();
        final CommandDispatcher<CommandSourceStack> dispatcher = commands.getDispatcher();
        final ParseResults<CommandSourceStack> results = dispatcher.parse(command, sourceStack);
        final CommandSender sender = sourceStack.getBukkitSender();
        final String[] args = StringUtils.split(command, ' ');
        final Command target = this.commandMap.getCommand(args[0].toLowerCase(Locale.ENGLISH));
        try {
            if (results.getContext().getNodes().isEmpty()) {
                return false;
            }
            Commands.validateParseResults(results);
            commands.performCommand(results, command, true);
            return true;
        }
        catch (final CommandException ex) {
            new ServerExceptionEvent(new ServerCommandException(ex, target, sender, args)).callEvent();
            throw ex;
        }
        catch (final Throwable ex2) {
            final String msg = "Unhandled exception executing '" + command + "' in " + String.valueOf(target);
            new ServerExceptionEvent(new ServerCommandException(ex2, target, sender, args)).callEvent();
            throw new CommandException(msg, ex2);
        }
    }
    
    @Override
    public void reload() {
        if (LifecycleEventRunner.INSTANCE.blocksPluginReloading()) {
            throw new IllegalStateException("A lifecycle event handler has been registered which makes reloading plugins not possible");
        }
        WatchdogThread.hasStarted = false;
        ++this.reloadCount;
        this.configuration = YamlConfiguration.loadConfiguration(this.getConfigFile());
        this.commandsConfiguration = YamlConfiguration.loadConfiguration(this.getCommandsConfigFile());
        this.console.settings = new DedicatedServerSettings(this.console.options);
        final DedicatedServerProperties config = this.console.settings.getProperties();
        this.console.setMotd(config.motd.get());
        this.overrideSpawnLimits();
        this.warningState = Warning.WarningState.value(this.configuration.getString("settings.deprecated-verbose"));
        TicketType.PLUGIN_TYPE_TIMEOUT = this.configuration.getInt("chunk-gc.period-in-ticks");
        this.minimumAPI = ApiVersion.getOrCreateVersion(this.configuration.getString("settings.minimum-api"));
        this.printSaveWarning = false;
        this.console.autosavePeriod = this.configuration.getInt("ticks-per.autosave");
        this.loadIcon();
        this.loadCompatibilities();
        final Commodore commodore = CraftMagicNumbers.INSTANCE.getCommodore();
        final Set<String> activeCompatibilities = this.activeCompatibilities;
        Objects.requireNonNull(activeCompatibilities);
        commodore.updateReroute((Predicate<String>)activeCompatibilities::contains);
        try {
            this.playerList.getIpBans().load();
        }
        catch (final IOException ex) {
            this.logger.log(java.util.logging.Level.WARNING, "Failed to load banned-ips.json, " + ex.getMessage());
        }
        try {
            this.playerList.getBans().load();
        }
        catch (final IOException ex) {
            this.logger.log(java.util.logging.Level.WARNING, "Failed to load banned-players.json, " + ex.getMessage());
        }
        SpigotConfig.init((File)this.console.options.valueOf("spigot-settings"));
        this.console.paperConfigurations.reloadConfigs(this.console);
        PurpurConfig.init((File)this.console.options.valueOf("purpur-settings"));
        for (final ServerLevel world : this.console.getAllLevels()) {
            world.setSpawnSettings(world.isSpawningMonsters());
            for (final SpawnCategory spawnCategory : SpawnCategory.values()) {
                if (CraftSpawnCategory.isValidForLimits(spawnCategory)) {
                    final long ticksPerCategorySpawn = this.getTicksPerSpawns(spawnCategory);
                    if (ticksPerCategorySpawn < 0L) {
                        world.ticksPerSpawnCategory[spawnCategory.ordinal()] = CraftSpawnCategory.getDefaultTicksPerSpawn(spawnCategory);
                    }
                    else {
                        world.ticksPerSpawnCategory[spawnCategory.ordinal()] = ticksPerCategorySpawn;
                    }
                }
            }
            world.spigotConfig.init();
        }
        final Plugin[] pluginClone = this.pluginManager.getPlugins().clone();
        this.commandMap.clearCommands();
        this.pluginManager.clearPlugins();
        for (final Plugin plugin : pluginClone) {
            this.entityMetadata.removeAll(plugin);
            this.worldMetadata.removeAll(plugin);
            this.playerMetadata.removeAll(plugin);
        }
        this.reloadData();
        SpigotConfig.registerCommands();
        PaperCommands.registerCommands(this.console);
        this.spark.registerCommandBeforePlugins(this);
        this.overrideAllCommandBlockCommands = this.commandsConfiguration.getStringList("command-block-overrides").contains("*");
        this.ignoreVanillaPermissions = this.commandsConfiguration.getBoolean("ignore-vanilla-permissions");
        for (int pollCount = 0; pollCount < 50 && this.getScheduler().getActiveWorkers().size() > 0; ++pollCount) {
            try {
                Thread.sleep(50L);
            }
            catch (final InterruptedException ex2) {}
        }
        final List<BukkitWorker> overdueWorkers = this.getScheduler().getActiveWorkers();
        for (final BukkitWorker worker : overdueWorkers) {
            final Plugin plugin2 = worker.getOwner();
            this.getLogger().log(java.util.logging.Level.SEVERE, String.format("Nag author(s): '%s' of '%s' about the following: %s", plugin2.getDescription().getAuthors(), plugin2.getDescription().getFullName(), "This plugin is not properly shutting down its async tasks when it is being reloaded.  This may cause conflicts with the newly loaded version of the plugin"));
            if (this.console.isDebugging()) {
                TraceUtil.dumpTraceForThread(worker.getThread(), "still running");
            }
        }
        PluginInitializerManager.reload(this.console);
        this.loadPlugins();
        this.enablePlugins(PluginLoadOrder.STARTUP);
        this.enablePlugins(PluginLoadOrder.POSTWORLD);
        this.spark.registerCommandAfterPlugins(this);
        if (PluginInitializerManager.instance().pluginRemapper != null) {
            PluginInitializerManager.instance().pluginRemapper.pluginsEnabled();
        }
        io.papermc.paper.command.brigadier.PaperCommands.INSTANCE.setValid();
        LifecycleEventRunner.INSTANCE.callReloadableRegistrarEvent((LifecycleEventType<LifecycleEventOwner, ? extends ReloadableRegistrarEvent<? super io.papermc.paper.command.brigadier.PaperCommands>, ?>)LifecycleEvents.COMMANDS, io.papermc.paper.command.brigadier.PaperCommands.INSTANCE, Plugin.class, ReloadableRegistrarEvent.Cause.RELOAD);
        this.helpMap.initializeCommands();
        this.syncCommands();
        new ServerLoadEvent(ServerLoadEvent.LoadType.RELOAD).callEvent();
        WatchdogThread.hasStarted = true;
    }
    
    public void waitForAsyncTasksShutdown() {
        for (int pollCount = 0; pollCount < 50 && this.getScheduler().getActiveWorkers().size() > 0; ++pollCount) {
            try {
                Thread.sleep(100L);
            }
            catch (final InterruptedException ex) {}
        }
        final List<BukkitWorker> overdueWorkers = this.getScheduler().getActiveWorkers();
        for (final BukkitWorker worker : overdueWorkers) {
            final Plugin plugin = worker.getOwner();
            this.getLogger().log(java.util.logging.Level.SEVERE, String.format("Nag author(s): '%s' of '%s' about the following: %s", plugin.getPluginMeta().getAuthors(), plugin.getPluginMeta().getDisplayName(), "This plugin is not properly shutting down its async tasks when it is being shut down. This task may throw errors during the final shutdown logs and might not complete before process dies."));
            if (this.console.isDebugging()) {
                TraceUtil.dumpTraceForThread(worker.getThread(), "still running");
            }
        }
    }
    
    @Override
    public void reloadData() {
        ReloadCommand.reload(this.console);
    }
    
    @Override
    public void updateResources() {
        this.playerList.reloadResources();
    }
    
    @Override
    public void updateRecipes() {
        this.playerList.reloadRecipes();
    }
    
    private void loadIcon() {
        this.icon = new CraftIconCache(null);
        try {
            final File file = new File(new File("."), "server-icon.png");
            if (file.isFile()) {
                this.icon = loadServerIcon0(file);
            }
        }
        catch (final Exception ex) {
            this.getLogger().log(java.util.logging.Level.WARNING, "Couldn't load server icon", ex);
        }
    }
    
    private void loadCustomPermissions() {
        final File file = new File(this.configuration.getString("settings.permissions-file"));
        FileInputStream stream;
        try {
            stream = new FileInputStream(file);
        }
        catch (final FileNotFoundException ex) {
            try {
                file.createNewFile();
                return;
            }
            finally {
                return;
            }
        }
        Map<String, Map<String, Object>> perms;
        try {
            perms = (Map)this.yaml.load((InputStream)stream);
        }
        catch (final MarkedYAMLException ex2) {
            this.getLogger().log(java.util.logging.Level.WARNING, "Server permissions file " + String.valueOf(file) + " is not valid YAML: " + ex2.toString());
            return;
        }
        catch (final Throwable ex3) {
            this.getLogger().log(java.util.logging.Level.WARNING, "Server permissions file " + String.valueOf(file) + " is not valid YAML.", ex3);
            return;
        }
        finally {
            try {
                stream.close();
            }
            catch (final IOException ex5) {}
        }
        if (perms == null) {
            this.getLogger().log(java.util.logging.Level.INFO, "Server permissions file " + String.valueOf(file) + " is empty, ignoring it");
            return;
        }
        final List<Permission> permsList = Permission.loadPermissions((Map<?, ?>)perms, "Permission node '%s' in " + String.valueOf(file) + " is invalid", Permission.DEFAULT_PERMISSION);
        for (Permission perm : permsList) {
            try {
                this.pluginManager.addPermission(perm);
            }
            catch (final IllegalArgumentException ex4) {
                this.getLogger().log(java.util.logging.Level.SEVERE, "Permission in " + String.valueOf(file) + " was already defined", (Throwable)ex4);
            }
        }
    }
    
    @Override
    public String toString() {
        return "CraftServer{serverName=" + this.serverName + ",serverVersion=" + this.serverVersion + ",minecraftVersion=" + this.console.getServerVersion();
    }
    
    @Override
    public World createWorld(final WorldCreator creator) {
        Preconditions.checkState(this.console.getAllLevels().iterator().hasNext(), (Object)"Cannot create additional worlds on STARTUP");
        Preconditions.checkArgument(creator != null, (Object)"WorldCreator cannot be null");
        final String name = creator.name();
        ChunkGenerator chunkGenerator = creator.generator();
        BiomeProvider biomeProvider = creator.biomeProvider();
        final File folder = new File(this.getWorldContainer(), name);
        final World world = this.getWorld(name);
        final World worldByKey = this.getWorld(creator.key());
        if (world != null || worldByKey != null) {
            if (world == worldByKey) {
                return world;
            }
            throw new IllegalArgumentException("Cannot create a world with key " + String.valueOf(creator.key()) + " and name " + name + " one (or both) already match a world that exists");
        }
        else {
            if (folder.exists()) {
                Preconditions.checkArgument(folder.isDirectory(), "File (%s) exists and isn't a folder", name);
            }
            if (chunkGenerator == null) {
                chunkGenerator = this.getGenerator(name);
            }
            if (biomeProvider == null) {
                biomeProvider = this.getBiomeProvider(name);
            }
            final ResourceKey<LevelStem> actualDimension = switch (creator.environment()) {
                case NORMAL -> LevelStem.OVERWORLD;
                case NETHER -> LevelStem.NETHER;
                case THE_END -> LevelStem.END;
                default -> throw new IllegalArgumentException("Illegal dimension (" + String.valueOf(creator.environment()));
            };
            LevelStorageSource.LevelStorageAccess levelStorageAccess = null;
            try {
                levelStorageAccess = LevelStorageSource.createDefault(this.getWorldContainer().toPath()).validateAndCreateAccess(name, actualDimension);
            }
            catch (final IOException | ContentValidationException ex) {
                throw new RuntimeException(ex);
            }
            final boolean hardcore = creator.hardcore();
            final WorldLoader.DataLoadContext context = this.console.worldLoaderContext;
            RegistryAccess.Frozen registryAccess = context.datapackDimensions();
            Registry<LevelStem> contextLevelStemRegistry = registryAccess.lookupOrThrow((ResourceKey<? extends Registry<? extends LevelStem>>)Registries.LEVEL_STEM);
            final Dynamic<?> dataTag = PaperWorldLoader.getLevelData(levelStorageAccess).dataTag();
            PrimaryLevelData primaryLevelData = null;
            if (dataTag != null) {
                final LevelDataAndDimensions levelDataAndDimensions = LevelStorageSource.getLevelDataAndDimensions(dataTag, context.dataConfiguration(), contextLevelStemRegistry, context.datapackWorldgen());
                primaryLevelData = (PrimaryLevelData)levelDataAndDimensions.worldData();
                registryAccess = levelDataAndDimensions.dimensions().dimensionsRegistryAccess();
            }
            else {
                final WorldOptions worldOptions = new WorldOptions(creator.seed(), creator.generateStructures(), creator.bonusChest());
                final JsonObject generatorSettings = GsonHelper.parse(creator.generatorSettings().isEmpty() ? "{}" : creator.generatorSettings());
                String s = null;
                Label_0479: {
                    if (generatorSettings.has("level-preset")) {
                        final JsonElement value = generatorSettings.get("level-preset");
                        if (value instanceof final JsonPrimitive prim) {
                            if (prim.isString()) {
                                s = prim.getAsString();
                                break Label_0479;
                            }
                        }
                    }
                    s = creator.type().name().toLowerCase(Locale.ROOT);
                }
                final String presetName = s;
                final DedicatedServerProperties.WorldDimensionData properties = new DedicatedServerProperties.WorldDimensionData(generatorSettings, presetName);
                final LevelSettings levelSettings = new LevelSettings(name, GameType.byId(this.getDefaultGameMode().getValue()), hardcore, Difficulty.EASY, false, new GameRules(context.dataConfiguration().enabledFeatures()), context.dataConfiguration());
                final WorldDimensions worldDimensions = properties.create(context.datapackWorldgen());
                final WorldDimensions.Complete complete = worldDimensions.bake(contextLevelStemRegistry);
                final Lifecycle lifecycle = complete.lifecycle().add(context.datapackWorldgen().allRegistriesLifecycle());
                primaryLevelData = new PrimaryLevelData(levelSettings, worldOptions, complete.specialWorldProperty(), lifecycle);
                registryAccess = complete.dimensionsRegistryAccess();
            }
            contextLevelStemRegistry = registryAccess.lookupOrThrow((ResourceKey<? extends Registry<? extends LevelStem>>)Registries.LEVEL_STEM);
            primaryLevelData.customDimensions = contextLevelStemRegistry;
            primaryLevelData.checkName(name);
            primaryLevelData.setModdedInfo(this.console.getServerModName(), this.console.getModdedStatus().shouldReportAsModified());
            if (this.console.options.has("forceUpgrade")) {
                net.minecraft.server.Main.forceUpgrade(levelStorageAccess, primaryLevelData, DataFixers.getDataFixer(), this.console.options.has("eraseCache"), () -> true, registryAccess, this.console.options.has("recreateRegionFiles"));
            }
            final long i = BiomeManager.obfuscateSeed(primaryLevelData.worldGenOptions().seed());
            final List<CustomSpawner> list = (List<CustomSpawner>)ImmutableList.of(new PhantomSpawner(), new PatrolSpawner(), new CatSpawner(), new VillageSiege(), new WanderingTraderSpawner(primaryLevelData));
            final LevelStem customStem = contextLevelStemRegistry.getValue(actualDimension);
            final WorldInfo worldInfo = new CraftWorldInfo(primaryLevelData, levelStorageAccess, creator.environment(), customStem.type().value(), customStem.generator(), this.getHandle().getServer().registryAccess());
            if (biomeProvider == null && chunkGenerator != null) {
                biomeProvider = chunkGenerator.getDefaultBiomeProvider(worldInfo);
            }
            final String levelName = this.getServer().getProperties().levelName;
            ResourceKey<Level> dimensionKey;
            if (name.equals(levelName + "_nether")) {
                dimensionKey = Level.NETHER;
            }
            else if (name.equals(levelName + "_the_end")) {
                dimensionKey = Level.END;
            }
            else {
                dimensionKey = ResourceKey.create((ResourceKey<? extends Registry<Level>>)Registries.DIMENSION, Identifier.fromNamespaceAndPath(creator.key().namespace(), creator.key().value()));
            }
            final ServerLevel serverLevel = new ServerLevel(this.console, this.console.executor, levelStorageAccess, primaryLevelData, dimensionKey, customStem, primaryLevelData.isDebugWorld(), i, (List<CustomSpawner>)((creator.environment() == World.Environment.NORMAL) ? list : ImmutableList.of()), true, this.console.overworld().getRandomSequences(), creator.environment(), chunkGenerator, biomeProvider);
            if (!this.worlds.containsKey(name.toLowerCase(Locale.ROOT))) {
                return null;
            }
            this.console.addLevel(serverLevel);
            this.console.initWorld(serverLevel, primaryLevelData, primaryLevelData.worldGenOptions());
            serverLevel.setSpawnSettings(true);
            this.getServer().prepareLevel(serverLevel);
            return serverLevel.getWorld();
        }
    }
    
    @Override
    public boolean unloadWorld(final String name, final boolean save) {
        return this.unloadWorld(this.getWorld(name), save);
    }
    
    @Override
    public boolean unloadWorld(final World world, final boolean save) {
        if (!this.tryUnload(world)) {
            return false;
        }
        final ServerLevel handle = ((CraftWorld)world).getHandle();
        try {
            if (save) {
                handle.save(null, true, false);
            }
            handle.getChunkSource().close(save);
            FeatureHooks.closeEntityManager(handle, save);
            handle.levelStorageAccess.close();
        }
        catch (final Exception ex) {
            this.getLogger().log(java.util.logging.Level.SEVERE, null, ex);
        }
        this.worlds.remove(world.getName().toLowerCase(Locale.ROOT));
        this.console.removeLevel(handle);
        return true;
    }
    
    @Override
    public CompletableFuture<Boolean> unloadWorldAsync(@NotNull final World world, final boolean save) {
        return CompletableFuture.supplyAsync(() -> {
            if (!this.getServer().submit(() -> this.tryUnload(world)).join()) {
                return Boolean.valueOf(false);
            }
            else {
                final ServerLevel handle = ((CraftWorld)world).getHandle();
                handle.inUnloadState = true;
                if (save) {
                    handle.save(null, true, false);
                }
                this.getServer().executeBlocking(() -> {
                    try {
                        handle.getChunkSource().close(save);
                        FeatureHooks.closeEntityManager(handle, save);
                        handle.levelStorageAccess.close();
                    }
                    catch (final Exception ex) {
                        this.getLogger().log(java.util.logging.Level.SEVERE, null, ex);
                    }
                    this.worlds.remove(world.getName().toLowerCase(Locale.ENGLISH));
                    this.console.removeLevel(handle);
                    return;
                });
                return Boolean.valueOf(true);
            }
        }, MCUtil.ASYNC_EXECUTOR);
    }
    
    private boolean tryUnload(final World world) {
        if (world == null) {
            return false;
        }
        final ServerLevel handle = ((CraftWorld)world).getHandle();
        return this.console.getLevel(handle.dimension()) != null && handle.dimension() != Level.OVERWORLD && handle.players().isEmpty() && !handle.inUnloadState && new WorldUnloadEvent(handle.getWorld()).callEvent();
    }
    
    @Override
    public World getRespawnWorld() {
        return this.console.findRespawnDimension().getWorld();
    }
    
    @Override
    public void setRespawnWorld(final World world) {
        Preconditions.checkArgument(world != null, (Object)"world cannot be null");
        this.console.overworld().serverLevelData.respawnDimension = ((CraftWorld)world).getHandle().dimension();
        this.console.updateEffectiveRespawnData();
    }
    
    public DedicatedServer getServer() {
        return this.console;
    }
    
    @Override
    public World getWorld(final String name) {
        Preconditions.checkArgument(name != null, (Object)"name cannot be null");
        return this.worlds.get(name.toLowerCase(Locale.ROOT));
    }
    
    @Override
    public World getWorld(final UUID uid) {
        for (final World world : this.worlds.values()) {
            if (world.getUID().equals(uid)) {
                return world;
            }
        }
        return null;
    }
    
    @Override
    public World getWorld(final Key worldKey) {
        final ServerLevel level = this.console.getLevel(ResourceKey.create((ResourceKey<? extends Registry<Level>>)Registries.DIMENSION, PaperAdventure.asVanilla(worldKey)));
        if (level == null) {
            return null;
        }
        return level.getWorld();
    }
    
    public void addWorld(final World world) {
        if (this.getWorld(world.getUID()) != null) {
            System.out.println("World " + world.getName() + " is a duplicate of another world and has been prevented from loading. Please delete the uid.dat file from " + world.getName() + "'s world directory if you want to be able to load the duplicate world.");
            return;
        }
        this.worlds.put(world.getName().toLowerCase(Locale.ROOT), world);
    }
    
    @Override
    public WorldBorder createWorldBorder() {
        final net.minecraft.world.level.border.WorldBorder border = new net.minecraft.world.level.border.WorldBorder();
        border.setWarningTime(net.minecraft.world.level.border.WorldBorder.Settings.DEFAULT.warningTime());
        return new CraftWorldBorder(border);
    }
    
    @Override
    public Logger getLogger() {
        return this.logger;
    }
    
    @Override
    public PluginCommand getPluginCommand(final String name) {
        final Command command = this.commandMap.getCommand(name);
        if (command instanceof final PluginCommand pluginCommand) {
            return pluginCommand;
        }
        return null;
    }
    
    @Override
    public void savePlayers() {
        this.checkSaveState();
        this.playerList.saveAll();
    }
    
    @Override
    public boolean addRecipe(final Recipe recipe, final boolean resendRecipes) {
        CraftRecipe toAdd;
        if (recipe instanceof final CraftRecipe craftRecipe) {
            toAdd = craftRecipe;
        }
        else if (recipe instanceof final ShapedRecipe shapedRecipe) {
            toAdd = CraftShapedRecipe.fromBukkitRecipe(shapedRecipe);
        }
        else if (recipe instanceof final ShapelessRecipe shapelessRecipe) {
            toAdd = CraftShapelessRecipe.fromBukkitRecipe(shapelessRecipe);
        }
        else if (recipe instanceof final FurnaceRecipe furnaceRecipe) {
            toAdd = CraftFurnaceRecipe.fromBukkitRecipe(furnaceRecipe);
        }
        else if (recipe instanceof final BlastingRecipe blastingRecipe) {
            toAdd = CraftBlastingRecipe.fromBukkitRecipe(blastingRecipe);
        }
        else if (recipe instanceof final CampfireRecipe campfireRecipe) {
            toAdd = CraftCampfireRecipe.fromBukkitRecipe(campfireRecipe);
        }
        else if (recipe instanceof final SmokingRecipe smokingRecipe) {
            toAdd = CraftSmokingRecipe.fromBukkitRecipe(smokingRecipe);
        }
        else if (recipe instanceof final StonecuttingRecipe stonecuttingRecipe) {
            toAdd = CraftStonecuttingRecipe.fromBukkitRecipe(stonecuttingRecipe);
        }
        else if (recipe instanceof final SmithingTransformRecipe smithingTransformRecipe) {
            toAdd = CraftSmithingTransformRecipe.fromBukkitRecipe(smithingTransformRecipe);
        }
        else if (recipe instanceof final SmithingTrimRecipe smithingTrimRecipe) {
            toAdd = CraftSmithingTrimRecipe.fromBukkitRecipe(smithingTrimRecipe);
        }
        else if (recipe instanceof final TransmuteRecipe transmuteRecipe) {
            toAdd = CraftTransmuteRecipe.fromBukkitRecipe(transmuteRecipe);
        }
        else {
            if (recipe instanceof ComplexRecipe) {
                throw new UnsupportedOperationException("Cannot add custom complex recipe");
            }
            return false;
        }
        toAdd.addToCraftingManager();
        this.playerList.reloadRecipes();
        return true;
    }
    
    @Override
    public List<Recipe> getRecipesFor(final ItemStack result) {
        Preconditions.checkArgument(result != null, (Object)"ItemStack cannot be null");
        final List<Recipe> results = new ArrayList<Recipe>();
        final Iterator<Recipe> iter = this.recipeIterator();
        while (iter.hasNext()) {
            final Recipe recipe = iter.next();
            final ItemStack stack = recipe.getResult();
            if (stack.getType() != result.getType()) {
                continue;
            }
            if (result.getDurability() != -1 && result.getDurability() != stack.getDurability()) {
                continue;
            }
            results.add(recipe);
        }
        return results;
    }
    
    @Override
    public Recipe getRecipe(final NamespacedKey recipeKey) {
        Preconditions.checkArgument(recipeKey != null, (Object)"NamespacedKey recipeKey cannot be null");
        return this.getServer().getRecipeManager().byKey(CraftRecipe.toMinecraft(recipeKey)).map((java.util.function.Function<? super RecipeHolder<?>, ? extends Recipe>)RecipeHolder::toBukkitRecipe).orElse(null);
    }
    
    private CraftingContainer createCraftingContainer() {
        final AbstractContainerMenu container = new AbstractContainerMenu(this, null, -1) {
            @Override
            public InventoryView getBukkitView() {
                return null;
            }
            
            @Override
            public boolean stillValid(final net.minecraft.world.entity.player.Player player) {
                return false;
            }
            
            @Override
            public net.minecraft.world.item.ItemStack quickMoveStack(final net.minecraft.world.entity.player.Player player, final int slot) {
                return net.minecraft.world.item.ItemStack.EMPTY;
            }
        };
        return new TransientCraftingContainer(container, 3, 3);
    }
    
    @Override
    public Recipe getCraftingRecipe(final ItemStack[] craftingMatrix, final World world) {
        return this.getNMSRecipe(craftingMatrix, this.createCraftingContainer(), (CraftWorld)world).map((java.util.function.Function<? super RecipeHolder<CraftingRecipe>, ? extends Recipe>)RecipeHolder::toBukkitRecipe).orElse(null);
    }
    
    @Override
    public ItemCraftResult craftItemResult(final ItemStack[] craftingMatrix, final World world, final Player player) {
        Preconditions.checkArgument(world != null, (Object)"world cannot be null");
        Preconditions.checkArgument(player != null, (Object)"player cannot be null");
        final CraftWorld craftWorld = (CraftWorld)world;
        final CraftPlayer craftPlayer = (CraftPlayer)player;
        final CraftingMenu container = new CraftingMenu(-1, craftPlayer.getHandle().getInventory());
        final CraftingContainer craftingContainer = container.craftSlots;
        final ResultContainer craftResult = container.resultSlots;
        final Optional<RecipeHolder<CraftingRecipe>> recipe = this.getNMSRecipe(craftingMatrix, craftingContainer, craftWorld);
        net.minecraft.world.item.ItemStack itemstack = net.minecraft.world.item.ItemStack.EMPTY;
        if (recipe.isPresent()) {
            final RecipeHolder<CraftingRecipe> recipeCrafting = recipe.get();
            craftingContainer.setCurrentRecipe(recipeCrafting);
            if (craftResult.setRecipeUsed(craftPlayer.getHandle(), recipeCrafting)) {
                itemstack = recipeCrafting.value().assemble(craftingContainer.asCraftInput(), craftWorld.getHandle().registryAccess());
            }
        }
        final net.minecraft.world.item.ItemStack result = CraftEventFactory.callPreCraftEvent(craftingContainer, craftResult, itemstack, container.getBukkitView(), recipe.map((java.util.function.Function<? super RecipeHolder<CraftingRecipe>, ?>)RecipeHolder::value).orElse(null) instanceof RepairItemRecipe);
        return this.createItemCraftResult(recipe, CraftItemStack.asBukkitCopy(result), craftingContainer);
    }
    
    @Override
    public ItemCraftResult craftItemResult(final ItemStack[] craftingMatrix, final World world) {
        Preconditions.checkArgument(world != null, (Object)"world must not be null");
        final CraftWorld craftWorld = (CraftWorld)world;
        final CraftingContainer craftingContainer = this.createCraftingContainer();
        final Optional<RecipeHolder<CraftingRecipe>> recipe = this.getNMSRecipe(craftingMatrix, craftingContainer, craftWorld);
        net.minecraft.world.item.ItemStack itemStack = net.minecraft.world.item.ItemStack.EMPTY;
        if (recipe.isPresent()) {
            itemStack = recipe.get().value().assemble(craftingContainer.asCraftInput(), craftWorld.getHandle().registryAccess());
        }
        return this.createItemCraftResult(recipe, CraftItemStack.asBukkitCopy(itemStack), craftingContainer);
    }
    
    private CraftItemCraftResult createItemCraftResult(final Optional<RecipeHolder<CraftingRecipe>> recipe, final ItemStack itemStack, final CraftingContainer inventoryCrafting) {
        final CraftItemCraftResult craftItemResult = new CraftItemCraftResult(itemStack);
        final CraftingInput.Positioned positionedCraftInput = inventoryCrafting.asPositionedCraftInput();
        final CraftingInput craftingInput = positionedCraftInput.input();
        recipe.map(holder -> holder.value().getRemainingItems(craftingInput)).ifPresent(remainingItems -> {
            for (int height = 0; height < craftingInput.height(); ++height) {
                for (int width = 0; width < craftingInput.width(); ++width) {
                    final int inventorySlot = width + positionedCraftInput.left() + (height + positionedCraftInput.top()) * inventoryCrafting.getWidth();
                    net.minecraft.world.item.ItemStack itemInMenu = inventoryCrafting.getItem(inventorySlot);
                    final net.minecraft.world.item.ItemStack remainingItem = remainingItems.get(width + height * craftingInput.width());
                    if (!itemInMenu.isEmpty()) {
                        inventoryCrafting.removeItem(inventorySlot, 1);
                        itemInMenu = inventoryCrafting.getItem(inventorySlot);
                    }
                    if (!remainingItem.isEmpty()) {
                        if (itemInMenu.isEmpty()) {
                            inventoryCrafting.setItem(inventorySlot, remainingItem);
                        }
                        else if (net.minecraft.world.item.ItemStack.isSameItemSameComponents(itemInMenu, remainingItem)) {
                            remainingItem.grow(itemInMenu.getCount());
                            inventoryCrafting.setItem(inventorySlot, remainingItem);
                        }
                        else {
                            craftItemResult.getOverflowItems().add(CraftItemStack.asBukkitCopy(remainingItem));
                        }
                    }
                }
            }
            return;
        });
        for (int i = 0; i < inventoryCrafting.getContents().size(); ++i) {
            craftItemResult.setResultMatrix(i, CraftItemStack.asBukkitCopy(inventoryCrafting.getItem(i)));
        }
        return craftItemResult;
    }
    
    private Optional<RecipeHolder<CraftingRecipe>> getNMSRecipe(final ItemStack[] craftingMatrix, final CraftingContainer inventoryCrafting, final CraftWorld world) {
        Preconditions.checkArgument(craftingMatrix != null, (Object)"craftingMatrix must not be null");
        Preconditions.checkArgument(craftingMatrix.length == 9, (Object)"craftingMatrix must be an array of length 9");
        Preconditions.checkArgument(world != null, (Object)"world must not be null");
        for (int i = 0; i < craftingMatrix.length; ++i) {
            inventoryCrafting.setItem(i, CraftItemStack.asNMSCopy(craftingMatrix[i]));
        }
        return this.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, inventoryCrafting.asCraftInput(), world.getHandle());
    }
    
    @Override
    public Iterator<Recipe> recipeIterator() {
        return new RecipeIterator();
    }
    
    @Override
    public void clearRecipes() {
        this.console.getRecipeManager().clearRecipes();
    }
    
    @Override
    public void resetRecipes() {
        this.reloadData();
    }
    
    @Override
    public boolean removeRecipe(final NamespacedKey recipeKey, final boolean resendRecipes) {
        Preconditions.checkArgument(recipeKey != null, (Object)"recipeKey == null");
        final ResourceKey<net.minecraft.world.item.crafting.Recipe<?>> minecraftKey = CraftRecipe.toMinecraft(recipeKey);
        final boolean removed = this.getServer().getRecipeManager().removeRecipe(minecraftKey);
        if (removed) {
            this.playerList.reloadRecipes();
        }
        return removed;
    }
    
    @Override
    public Map<String, String[]> getCommandAliases() {
        final ConfigurationSection section = this.commandsConfiguration.getConfigurationSection("aliases");
        final Map<String, String[]> result = new LinkedHashMap<String, String[]>();
        if (section != null) {
            for (final String key : section.getKeys(false)) {
                List<String> commands;
                if (section.isList(key)) {
                    commands = section.getStringList(key);
                }
                else {
                    commands = ImmutableList.of(section.getString(key));
                }
                result.put(key, commands.toArray(new String[commands.size()]));
            }
        }
        return result;
    }
    
    @Override
    public Component shutdownMessage() {
        final String msg = this.getShutdownMessage();
        return (msg != null) ? LegacyComponentSerializer.legacySection().deserialize(msg) : null;
    }
    
    @Deprecated
    @Override
    public String getShutdownMessage() {
        return this.configuration.getString("settings.shutdown-message");
    }
    
    @Override
    public int getSpawnRadius() {
        return this.getServer().spawnProtectionRadius();
    }
    
    @Override
    public void setSpawnRadius(final int value) {
        this.getServer().setSpawnProtectionRadius(value);
    }
    
    @Override
    public boolean isEnforcingSecureProfiles() {
        return this.getServer().enforceSecureProfile();
    }
    
    @Override
    public boolean isAcceptingTransfers() {
        return this.getServer().acceptsTransfers();
    }
    
    @Override
    public boolean getHideOnlinePlayers() {
        return this.console.hidesOnlinePlayers();
    }
    
    @Override
    public boolean getOnlineMode() {
        return this.console.usesAuthentication();
    }
    
    @NotNull
    @Override
    public ServerConfiguration getServerConfig() {
        return this.serverConfig;
    }
    
    @Override
    public boolean getAllowFlight() {
        return this.console.allowFlight();
    }
    
    @Override
    public boolean isHardcore() {
        return this.console.isHardcore();
    }
    
    public ChunkGenerator getGenerator(final String world) {
        ConfigurationSection section = this.configuration.getConfigurationSection("worlds");
        ChunkGenerator result = null;
        if (section != null) {
            section = section.getConfigurationSection(world);
            if (section != null) {
                final String name = section.getString("generator");
                if (name != null && !name.isEmpty()) {
                    final String[] split = name.split(":", 2);
                    final String id = (split.length > 1) ? split[1] : null;
                    final Plugin plugin = this.pluginManager.getPlugin(split[0]);
                    if (plugin == null) {
                        this.getLogger().severe("Could not set generator for default world '" + world + "': Plugin '" + split[0] + "' does not exist");
                    }
                    else if (!plugin.isEnabled()) {
                        this.getLogger().severe("Could not set generator for default world '" + world + "': Plugin '" + plugin.getDescription().getFullName() + "' is not enabled yet (is it load:STARTUP?)");
                    }
                    else {
                        try {
                            result = plugin.getDefaultWorldGenerator(world, id);
                            if (result == null) {
                                this.getLogger().severe("Could not set generator for default world '" + world + "': Plugin '" + plugin.getDescription().getFullName() + "' lacks a default world generator");
                            }
                        }
                        catch (final Throwable t) {
                            plugin.getLogger().log(java.util.logging.Level.SEVERE, "Could not set generator for default world '" + world + "': Plugin '" + plugin.getDescription().getFullName(), t);
                        }
                    }
                }
            }
        }
        return result;
    }
    
    public BiomeProvider getBiomeProvider(final String world) {
        ConfigurationSection section = this.configuration.getConfigurationSection("worlds");
        BiomeProvider result = null;
        if (section != null) {
            section = section.getConfigurationSection(world);
            if (section != null) {
                final String name = section.getString("biome-provider");
                if (name != null && !name.isEmpty()) {
                    final String[] split = name.split(":", 2);
                    final String id = (split.length > 1) ? split[1] : null;
                    final Plugin plugin = this.pluginManager.getPlugin(split[0]);
                    if (plugin == null) {
                        this.getLogger().severe("Could not set biome provider for default world '" + world + "': Plugin '" + split[0] + "' does not exist");
                    }
                    else if (!plugin.isEnabled()) {
                        this.getLogger().severe("Could not set biome provider for default world '" + world + "': Plugin '" + plugin.getDescription().getFullName() + "' is not enabled yet (is it load:STARTUP?)");
                    }
                    else {
                        try {
                            result = plugin.getDefaultBiomeProvider(world, id);
                            if (result == null) {
                                this.getLogger().severe("Could not set biome provider for default world '" + world + "': Plugin '" + plugin.getDescription().getFullName() + "' lacks a default world biome provider");
                            }
                        }
                        catch (final Throwable t) {
                            plugin.getLogger().log(java.util.logging.Level.SEVERE, "Could not set biome provider for default world '" + world + "': Plugin '" + plugin.getDescription().getFullName(), t);
                        }
                    }
                }
            }
        }
        return result;
    }
    
    @Override
    public CraftMapView getMap(final int id) {
        final Level overworld = this.console.overworld();
        if (overworld == null) {
            return null;
        }
        final MapItemSavedData mapData = overworld.getMapData(new MapId(id));
        if (mapData == null) {
            return null;
        }
        return mapData.mapView;
    }
    
    @Override
    public CraftMapView createMap(final World world) {
        Preconditions.checkArgument(world != null, (Object)"World cannot be null");
        final ServerLevel level = ((CraftWorld)world).getHandle();
        final BlockPos spawn = level.getLevelData().getRespawnData().pos();
        final MapId newId = MapItem.createNewSavedData(level, spawn.getX(), spawn.getZ(), 3, false, false, level.dimension());
        return level.getMapData(newId).mapView;
    }
    
    @Override
    public ItemStack createExplorerMap(final World world, final Location location, final StructureType structureType, final int radius, final boolean findUnexplored) {
        Preconditions.checkArgument(world != null, (Object)"World cannot be null");
        Preconditions.checkArgument(structureType != null, (Object)"StructureType cannot be null");
        Preconditions.checkArgument(structureType.getMapIcon() != null, "Cannot create explorer maps for StructureType %s", structureType.getName());
        final ServerLevel level = ((CraftWorld)world).getHandle();
        final Location structureLocation = world.locateNearestStructure(location, structureType, radius, findUnexplored);
        if (structureLocation == null) {
            throw new IllegalStateException("Could not find a structure for " + String.valueOf(structureType));
        }
        final BlockPos structurePos = CraftLocation.toBlockPosition(structureLocation);
        final net.minecraft.world.item.ItemStack stack = MapItem.create(level, structurePos.getX(), structurePos.getZ(), MapView.Scale.NORMAL.getValue(), true, true);
        MapItem.renderBiomePreviewMap(level, stack);
        MapItemSavedData.addTargetDecoration(stack, structurePos, "+", CraftMapCursor.CraftType.bukkitToMinecraftHolder(structureType.getMapIcon()));
        return CraftItemStack.asBukkitCopy(stack);
    }
    
    @Override
    public ItemStack createExplorerMap(final World world, final Location location, final org.bukkit.generator.structure.StructureType structureType, final MapCursor.Type mapIcon, final int radius, final boolean findUnexplored) {
        Preconditions.checkArgument(world != null, (Object)"World cannot be null");
        Preconditions.checkArgument(location != null, (Object)"Location cannot be null");
        Preconditions.checkArgument(structureType != null, (Object)"StructureType cannot be null");
        Preconditions.checkArgument(mapIcon != null, (Object)"mapIcon cannot be null");
        final ServerLevel level = ((CraftWorld)world).getHandle();
        final StructureSearchResult structureSearchResult = world.locateNearestStructure(location, structureType, radius, findUnexplored);
        if (structureSearchResult == null) {
            return null;
        }
        final Location structureLocation = structureSearchResult.getLocation();
        final BlockPos structurePos = new BlockPos(structureLocation.getBlockX(), structureLocation.getBlockY(), structureLocation.getBlockZ());
        final net.minecraft.world.item.ItemStack stack = MapItem.create(level, structurePos.getX(), structurePos.getZ(), MapView.Scale.NORMAL.getValue(), true, true);
        MapItem.renderBiomePreviewMap(level, stack);
        MapItemSavedData.addTargetDecoration(stack, structurePos, "+", CraftMapCursor.CraftType.bukkitToMinecraftHolder(mapIcon));
        return CraftItemStack.asBukkitCopy(stack);
    }
    
    @Override
    public void shutdown() {
        this.console.halt(false);
    }
    
    @Override
    public int broadcast(Component message, final String permission) {
        final Set<CommandSender> recipients = new HashSet<CommandSender>();
        for (final Permissible permissible : this.getPluginManager().getPermissionSubscriptions(permission)) {
            if (permissible instanceof CommandSender && !(permissible instanceof BlockCommandSender) && permissible.hasPermission(permission)) {
                recipients.add((CommandSender)permissible);
            }
        }
        final BroadcastMessageEvent broadcastMessageEvent = new BroadcastMessageEvent(!Bukkit.isPrimaryThread(), message, recipients);
        if (!broadcastMessageEvent.callEvent()) {
            return 0;
        }
        message = broadcastMessageEvent.message();
        for (final CommandSender recipient : recipients) {
            recipient.sendMessage(message);
        }
        return recipients.size();
    }
    
    @Override
    public UUID getPlayerUniqueId(final String name) {
        final Player player = Bukkit.getPlayerExact(name);
        if (player != null) {
            return player.getUniqueId();
        }
        NameAndId nameAndId;
        if (GlobalConfiguration.get().proxies.isProxyOnlineMode()) {
            nameAndId = this.console.services().nameToIdCache().get(name).orElse(null);
        }
        else {
            nameAndId = NameAndId.createOffline(name);
        }
        return (nameAndId != null) ? nameAndId.id() : null;
    }
    
    @Deprecated
    @Override
    public OfflinePlayer getOfflinePlayer(final String name) {
        Preconditions.checkArgument(name != null, (Object)"name cannot be null");
        Preconditions.checkArgument(!name.isBlank(), (Object)"name cannot be empty");
        OfflinePlayer result = this.getPlayerExact(name);
        if (result == null) {
            NameAndId profile = null;
            if (GlobalConfiguration.get().proxies.isProxyOnlineMode()) {
                profile = this.console.services().nameToIdCache().get(name).orElse(null);
            }
            if (profile == null) {
                result = this.getOfflinePlayer(NameAndId.createOffline(name));
            }
            else {
                result = this.getOfflinePlayer(profile);
            }
        }
        else {
            this.offlinePlayers.remove(result.getUniqueId());
        }
        return result;
    }
    
    @Nullable
    @Override
    public OfflinePlayer getOfflinePlayerIfCached(final String name) {
        Preconditions.checkArgument(name != null, (Object)"Name cannot be null");
        Preconditions.checkArgument(!name.isEmpty(), (Object)"Name cannot be empty");
        OfflinePlayer result = this.getPlayerExact(name);
        if (result == null) {
            final NameAndId profile = this.console.services().nameToIdCache().getIfCached(name);
            if (profile != null) {
                result = this.getOfflinePlayer(profile);
            }
        }
        else {
            this.offlinePlayers.remove(result.getUniqueId());
        }
        return result;
    }
    
    @Override
    public OfflinePlayer getOfflinePlayer(final UUID id) {
        Preconditions.checkArgument(id != null, (Object)"UUID id cannot be null");
        OfflinePlayer result = this.getPlayer(id);
        if (result == null) {
            result = this.offlinePlayers.get(id);
            if (result == null) {
                result = new CraftOfflinePlayer(this, new NameAndId(id, ""));
                this.offlinePlayers.put(id, result);
            }
        }
        else {
            this.offlinePlayers.remove(id);
        }
        return result;
    }
    
    @Override
    public PlayerProfile createPlayerProfile(final UUID uniqueId, final String name) {
        return new CraftPlayerProfile(uniqueId, name);
    }
    
    @Override
    public PlayerProfile createPlayerProfile(final UUID uniqueId) {
        return new CraftPlayerProfile(uniqueId, null);
    }
    
    @Override
    public PlayerProfile createPlayerProfile(final String name) {
        return new CraftPlayerProfile(null, name);
    }
    
    public OfflinePlayer getOfflinePlayer(final NameAndId nameAndId) {
        final OfflinePlayer player = new CraftOfflinePlayer(this, nameAndId);
        this.offlinePlayers.put(nameAndId.id(), player);
        return player;
    }
    
    @Override
    public Set<String> getIPBans() {
        return ((StoredUserList<K, IpBanListEntry>)this.playerList.getIpBans()).getEntries().stream().map((java.util.function.Function<? super IpBanListEntry, ?>)StoredUserEntry::getUser).collect((Collector<? super Object, ?, Set<String>>)Collectors.toSet());
    }
    
    @Override
    public void banIP(final String address) {
        Preconditions.checkArgument(address != null && !address.isBlank(), (Object)"Address cannot be null or blank.");
        this.getBanList(BanList.Type.IP).addBan(address, null, null, null);
    }
    
    @Override
    public void unbanIP(final String address) {
        Preconditions.checkArgument(address != null && !address.isBlank(), (Object)"Address cannot be null or blank.");
        this.getBanList(BanList.Type.IP).pardon(address);
    }
    
    @Override
    public void banIP(final InetAddress address) {
        Preconditions.checkArgument(address != null, (Object)"Address cannot be null.");
        this.getBanList(BanList.Type.IP).addBan(address, (String)null, (Date)null, (String)null);
    }
    
    @Override
    public void unbanIP(final InetAddress address) {
        Preconditions.checkArgument(address != null, (Object)"Address cannot be null.");
        this.getBanList(BanList.Type.IP).pardon(address);
    }
    
    @Override
    public Set<OfflinePlayer> getBannedPlayers() {
        final Set<OfflinePlayer> result = new HashSet<OfflinePlayer>();
        for (final UserBanListEntry entry : ((StoredUserList<K, UserBanListEntry>)this.playerList.getBans()).getEntries()) {
            result.add(this.getOfflinePlayer(entry.getUser()));
        }
        return result;
    }
    
    @Override
    public <T extends BanList<?>> T getBanList(final BanList.Type type) {
        Preconditions.checkArgument(type != null, (Object)"BanList.Type cannot be null");
        return switch (type) {
            default -> throw new MatchException(null, null);
            case IP -> new CraftIpBanList(this.playerList.getIpBans());
            case PROFILE,  NAME -> new CraftProfileBanList(this.playerList.getBans());
        };
    }
    
    @Override
    public <B extends BanList<E>, E> B getBanList(final BanListType<B> type) {
        Preconditions.checkArgument(type != null, (Object)"BanList.BanType cannot be null");
        if (type == BanListType.IP) {
            return (B)new CraftIpBanList(this.playerList.getIpBans());
        }
        if (type == BanListType.PROFILE) {
            return (B)new CraftProfileBanList(this.playerList.getBans());
        }
        throw new IllegalArgumentException("Unknown BanListType: " + String.valueOf(type));
    }
    
    @Override
    public void setWhitelist(final boolean value) {
        this.console.setUsingWhitelist(value);
    }
    
    @Override
    public boolean isWhitelistEnforced() {
        return this.console.isEnforceWhitelist();
    }
    
    @Override
    public void setWhitelistEnforced(final boolean value) {
        this.console.setEnforceWhitelist(value);
    }
    
    @Override
    public Set<OfflinePlayer> getWhitelistedPlayers() {
        final Set<OfflinePlayer> result = new LinkedHashSet<OfflinePlayer>();
        for (final UserWhiteListEntry entry : ((StoredUserList<K, UserWhiteListEntry>)this.playerList.getWhiteList()).getEntries()) {
            result.add(this.getOfflinePlayer(entry.getUser()));
        }
        return result;
    }
    
    @Override
    public Set<OfflinePlayer> getOperators() {
        final Set<OfflinePlayer> result = new HashSet<OfflinePlayer>();
        for (final ServerOpListEntry entry : ((StoredUserList<K, ServerOpListEntry>)this.playerList.getOps()).getEntries()) {
            result.add(this.getOfflinePlayer(entry.getUser()));
        }
        return result;
    }
    
    @Override
    public void reloadWhitelist() {
        this.playerList.reloadWhiteList();
    }
    
    @Override
    public GameMode getDefaultGameMode() {
        return GameMode.getByValue(Optionull.mapOrDefault(this.console.getLevel(Level.OVERWORLD), l -> l.serverLevelData.getGameType(), this.console.getProperties().gameMode.get()).getId());
    }
    
    @Override
    public void setDefaultGameMode(final GameMode mode) {
        Preconditions.checkArgument(mode != null, (Object)"GameMode cannot be null");
        for (final World world : this.getWorlds()) {
            ((CraftWorld)world).getHandle().serverLevelData.setGameType(GameType.byId(mode.getValue()));
        }
    }
    
    @Override
    public boolean forcesDefaultGameMode() {
        return this.console.getProperties().forceGameMode.get();
    }
    
    @Override
    public ConsoleCommandSender getConsoleSender() {
        return this.console.console;
    }
    
    @Override
    public CommandSender createCommandSender(final Consumer<? super Component> feedback) {
        return new FeedbackForwardingSender(feedback, this);
    }
    
    public EntityMetadataStore getEntityMetadata() {
        return this.entityMetadata;
    }
    
    public PlayerMetadataStore getPlayerMetadata() {
        return this.playerMetadata;
    }
    
    public WorldMetadataStore getWorldMetadata() {
        return this.worldMetadata;
    }
    
    @Override
    public File getWorldContainer() {
        return this.getServer().storageSource.getDimensionPath(Level.OVERWORLD).getParent().toFile();
    }
    
    @Override
    public OfflinePlayer[] getOfflinePlayers() {
        final PlayerDataStorage storage = this.console.playerDataStorage;
        final String[] files = storage.getPlayerDir().list((dir, name) -> name.endsWith(".dat"));
        final Set<OfflinePlayer> players = new HashSet<OfflinePlayer>();
        for (final String file : files) {
            try {
                players.add(this.getOfflinePlayer(UUID.fromString(file.substring(0, file.length() - 4))));
            }
            catch (final IllegalArgumentException ex) {}
        }
        players.addAll(this.getOnlinePlayers());
        return players.toArray(new OfflinePlayer[players.size()]);
    }
    
    @Override
    public Messenger getMessenger() {
        return this.messenger;
    }
    
    @Override
    public void sendPluginMessage(final Plugin source, final String channel, final byte[] message) {
        StandardMessenger.validatePluginMessage(this.getMessenger(), source, channel, message);
        for (final Player player : this.getOnlinePlayers()) {
            player.sendPluginMessage(source, channel, message);
        }
    }
    
    @Override
    public Set<String> getListeningPluginChannels() {
        final Set<String> result = new HashSet<String>();
        for (final Player player : this.getOnlinePlayers()) {
            result.addAll(player.getListeningPluginChannels());
        }
        return result;
    }
    
    @Override
    public Inventory createInventory(final InventoryHolder owner, final InventoryType type) {
        Preconditions.checkArgument(type != null, (Object)"InventoryType cannot be null");
        Preconditions.checkArgument(type.isCreatable(), "InventoryType.%s cannot be used to create a inventory", type);
        return CraftInventoryCreator.INSTANCE.createInventory(owner, type);
    }
    
    @Override
    public Inventory createInventory(final InventoryHolder owner, final InventoryType type, final Component title) {
        Preconditions.checkArgument(type.isCreatable(), "Cannot open an inventory of type ", type);
        return CraftInventoryCreator.INSTANCE.createInventory(owner, type, title);
    }
    
    @Override
    public Inventory createInventory(final InventoryHolder owner, final InventoryType type, final String title) {
        Preconditions.checkArgument(type != null, (Object)"InventoryType cannot be null");
        Preconditions.checkArgument(type.isCreatable(), "InventoryType.%s cannot be used to create a inventory", type);
        Preconditions.checkArgument(title != null, (Object)"title cannot be null");
        return CraftInventoryCreator.INSTANCE.createInventory(owner, type, title);
    }
    
    @Override
    public Inventory createInventory(final InventoryHolder owner, final int size) throws IllegalArgumentException {
        Preconditions.checkArgument(9 <= size && size <= 54 && size % 9 == 0, "Size for custom inventory must be a multiple of 9 between 9 and 54 slots (got %s)", size);
        return CraftInventoryCreator.INSTANCE.createInventory(owner, size);
    }
    
    @Override
    public Inventory createInventory(final InventoryHolder owner, final int size, final Component title) throws IllegalArgumentException {
        Preconditions.checkArgument(9 <= size && size <= 54 && size % 9 == 0, "Size for custom inventory must be a multiple of 9 between 9 and 54 slots (got " + size);
        return CraftInventoryCreator.INSTANCE.createInventory(owner, size, title);
    }
    
    @Override
    public Inventory createInventory(final InventoryHolder owner, final int size, final String title) throws IllegalArgumentException {
        Preconditions.checkArgument(9 <= size && size <= 54 && size % 9 == 0, "Size for custom inventory must be a multiple of 9 between 9 and 54 slots (got %s)", size);
        return CraftInventoryCreator.INSTANCE.createInventory(owner, size, title);
    }
    
    @Override
    public Merchant createMerchant(final Component title) {
        return new CraftMerchantCustom((title == null) ? InventoryType.MERCHANT.defaultTitle() : title);
    }
    
    @Deprecated
    @Override
    public Merchant createMerchant(final String title) {
        return new CraftMerchantCustom((title == null) ? InventoryType.MERCHANT.getDefaultTitle() : title);
    }
    
    @NotNull
    @Override
    public Merchant createMerchant() {
        return new CraftMerchantCustom();
    }
    
    @Override
    public int getMaxChainedNeighborUpdates() {
        return this.getServer().getMaxChainedNeighborUpdates();
    }
    
    @Override
    public HelpMap getHelpMap() {
        return this.helpMap;
    }
    
    @Override
    public SimpleCommandMap getCommandMap() {
        return this.commandMap;
    }
    
    @Override
    public int getSpawnLimit(final SpawnCategory spawnCategory) {
        Preconditions.checkArgument(spawnCategory != null, (Object)"SpawnCategory cannot be null");
        Preconditions.checkArgument(CraftSpawnCategory.isValidForLimits(spawnCategory), "SpawnCategory." + String.valueOf(spawnCategory) + " does not have a spawn limit.");
        return this.getSpawnLimitUnsafe(spawnCategory);
    }
    
    public int getSpawnLimitUnsafe(final SpawnCategory spawnCategory) {
        return this.spawnCategoryLimit[spawnCategory.ordinal()];
    }
    
    @Override
    public boolean isPrimaryThread() {
        return TickThread.isTickThread();
    }
    
    @Override
    public Component motd() {
        return this.console.motd();
    }
    
    @Override
    public void motd(final Component motd) {
        this.console.motd(motd);
    }
    
    @Override
    public String getMotd() {
        return this.console.getMotd();
    }
    
    @Override
    public void setMotd(final String motd) {
        this.console.setMotd(motd);
    }
    
    @Override
    public ServerLinks getServerLinks() {
        return this.serverLinks;
    }
    
    @Override
    public Warning.WarningState getWarningState() {
        return this.warningState;
    }
    
    @Override
    public CraftItemFactory getItemFactory() {
        return CraftItemFactory.instance();
    }
    
    @Override
    public CraftEntityFactory getEntityFactory() {
        return CraftEntityFactory.instance();
    }
    
    @Override
    public CraftScoreboardManager getScoreboardManager() {
        return this.scoreboardManager;
    }
    
    @Override
    public Criteria getScoreboardCriteria(final String name) {
        return CraftCriteria.getFromBukkit(name);
    }
    
    public void checkSaveState() {
        if (this.printSaveWarning || this.console.autosavePeriod <= 0) {
            return;
        }
        this.printSaveWarning = true;
        this.getLogger().log(java.util.logging.Level.WARNING, "A manual (plugin-induced) save has been detected while server is configured to auto-save. This may affect performance.", (this.warningState == Warning.WarningState.ON) ? new Throwable() : null);
    }
    
    @Override
    public CraftIconCache getServerIcon() {
        return this.icon;
    }
    
    @Override
    public CraftIconCache loadServerIcon(final File file) throws Exception {
        Preconditions.checkArgument(file != null, (Object)"File cannot be null");
        Preconditions.checkArgument(file.isFile(), "File (%s) is not a valid file", file);
        return loadServerIcon0(file);
    }
    
    static CraftIconCache loadServerIcon0(final File file) throws Exception {
        return loadServerIcon0(ImageIO.read(file));
    }
    
    @Override
    public CraftIconCache loadServerIcon(final BufferedImage image) throws Exception {
        Preconditions.checkArgument(image != null, (Object)"BufferedImage image cannot be null");
        return loadServerIcon0(image);
    }
    
    static CraftIconCache loadServerIcon0(final BufferedImage image) throws Exception {
        Preconditions.checkArgument(image.getWidth() == 64, "BufferedImage must be 64 pixels wide (%s)", image.getWidth());
        Preconditions.checkArgument(image.getHeight() == 64, "BufferedImage must be 64 pixels high (%s)", image.getHeight());
        final ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", arrayOutputStream);
        return new CraftIconCache(arrayOutputStream.toByteArray());
    }
    
    @Override
    public void setIdleTimeout(final int threshold) {
        this.console.setPlayerIdleTimeout(threshold);
    }
    
    @Override
    public int getIdleTimeout() {
        return this.console.playerIdleTimeout();
    }
    
    @Override
    public int getPauseWhenEmptyTime() {
        return this.console.pauseWhenEmptySeconds();
    }
    
    @Override
    public void setPauseWhenEmptyTime(final int seconds) {
        this.console.setPauseWhenEmptySeconds(seconds);
    }
    
    @Override
    public ChunkGenerator.ChunkData createChunkData(final World world) {
        Preconditions.checkArgument(world != null, (Object)"World cannot be null");
        final ServerLevel handle = ((CraftWorld)world).getHandle();
        return new OldCraftChunkData(world.getMinHeight(), world.getMaxHeight(), handle.palettedContainerFactory(), world);
    }
    
    @Override
    public BossBar createBossBar(final String title, final BarColor color, final BarStyle style, final BarFlag... flags) {
        return new CraftBossBar(title, color, style, flags);
    }
    
    @Override
    public KeyedBossBar createBossBar(final NamespacedKey key, final String title, final BarColor barColor, final BarStyle barStyle, final BarFlag... barFlags) {
        Preconditions.checkArgument(key != null, (Object)"NamespacedKey key cannot be null");
        Preconditions.checkArgument(barColor != null, (Object)"BarColor key cannot be null");
        Preconditions.checkArgument(barStyle != null, (Object)"BarStyle key cannot be null");
        final CustomBossEvent bossBattleCustom = this.getServer().getCustomBossEvents().create(CraftNamespacedKey.toMinecraft(key), CraftChatMessage.fromString(title, true)[0]);
        final CraftKeyedBossbar craftKeyedBossbar = new CraftKeyedBossbar(bossBattleCustom);
        craftKeyedBossbar.setColor(barColor);
        craftKeyedBossbar.setStyle(barStyle);
        for (final BarFlag flag : barFlags) {
            if (flag != null) {
                craftKeyedBossbar.addFlag(flag);
            }
        }
        return craftKeyedBossbar;
    }
    
    @Override
    public Iterator<KeyedBossBar> getBossBars() {
        return (Iterator<KeyedBossBar>)Iterators.unmodifiableIterator(Iterators.transform(this.getServer().getCustomBossEvents().getEvents().iterator(), (Function<? super CustomBossEvent, ?>)CustomBossEvent::getBukkitEntity));
    }
    
    @Override
    public KeyedBossBar getBossBar(final NamespacedKey key) {
        Preconditions.checkArgument(key != null, (Object)"key cannot be null");
        final CustomBossEvent bossBattleCustom = this.getServer().getCustomBossEvents().get(CraftNamespacedKey.toMinecraft(key));
        return (bossBattleCustom == null) ? null : bossBattleCustom.getBukkitEntity();
    }
    
    @Override
    public boolean removeBossBar(final NamespacedKey key) {
        Preconditions.checkArgument(key != null, (Object)"key cannot be null");
        final CustomBossEvents bossBattleCustomData = this.getServer().getCustomBossEvents();
        final CustomBossEvent bossBattleCustom = bossBattleCustomData.get(CraftNamespacedKey.toMinecraft(key));
        if (bossBattleCustom != null) {
            bossBattleCustomData.remove(bossBattleCustom);
            return true;
        }
        return false;
    }
    
    @Override
    public Entity getEntity(final UUID uuid) {
        Preconditions.checkArgument(uuid != null, (Object)"uuid cannot be null");
        for (final ServerLevel world : this.getServer().levelsArray) {
            final net.minecraft.world.entity.Entity entity = world.getEntity(uuid);
            if (entity != null) {
                return entity.getBukkitEntity();
            }
        }
        return null;
    }
    
    @Override
    public Advancement getAdvancement(final NamespacedKey key) {
        Preconditions.checkArgument(key != null, (Object)"key cannot be null");
        final AdvancementHolder advancement = this.console.getAdvancements().get(CraftNamespacedKey.toMinecraft(key));
        return (advancement == null) ? null : advancement.toBukkit();
    }
    
    @Override
    public Iterator<Advancement> advancementIterator() {
        return (Iterator<Advancement>)Iterators.unmodifiableIterator(Iterators.transform(this.console.getAdvancements().getAllAdvancements().iterator(), (Function<? super AdvancementHolder, ?>)AdvancementHolder::toBukkit));
    }
    
    @Override
    public BlockData createBlockData(final Material material) {
        Preconditions.checkArgument(material != null, (Object)"Material cannot be null");
        return this.createBlockData(material, (String)null);
    }
    
    @Override
    public BlockData createBlockData(final Material material, final Consumer<? super BlockData> consumer) {
        final BlockData data = this.createBlockData(material);
        if (consumer != null) {
            consumer.accept(data);
        }
        return data;
    }
    
    @Override
    public BlockData createBlockData(final String data) throws IllegalArgumentException {
        Preconditions.checkArgument(data != null, (Object)"data cannot be null");
        return this.createBlockData(null, data);
    }
    
    @Override
    public BlockData createBlockData(final Material material, final String data) {
        Preconditions.checkArgument(material != null || data != null, (Object)"Must provide one of material or data");
        BlockType type = null;
        if (material != null) {
            type = material.asBlockType();
            Preconditions.checkArgument(type != null, (Object)"Provided material must be a block");
        }
        return CraftBlockData.newData(type, data);
    }
    
    @Override
    public <T extends Keyed> Tag<T> getTag(final String registry, final NamespacedKey tag, final Class<T> clazz) {
        Preconditions.checkArgument(registry != null, (Object)"registry cannot be null");
        Preconditions.checkArgument(tag != null, (Object)"NamespacedKey tag cannot be null");
        Preconditions.checkArgument(clazz != null, (Object)"Class clazz cannot be null");
        final Identifier key = CraftNamespacedKey.toMinecraft(tag);
        switch (registry) {
            case "blocks": {
                Preconditions.checkArgument(clazz == Material.class, "Block namespace (%s) must have material type", clazz.getName());
                final TagKey<Block> blockTagKey = TagKey.create((ResourceKey<? extends Registry<Block>>)Registries.BLOCK, key);
                if (BuiltInRegistries.BLOCK.get(blockTagKey).isPresent()) {
                    return (Tag<T>)new CraftBlockTag(BuiltInRegistries.BLOCK, blockTagKey);
                }
                break;
            }
            case "items": {
                Preconditions.checkArgument(clazz == Material.class, "Item namespace (%s) must have material type", clazz.getName());
                final TagKey<Item> itemTagKey = TagKey.create((ResourceKey<? extends Registry<Item>>)Registries.ITEM, key);
                if (BuiltInRegistries.ITEM.get(itemTagKey).isPresent()) {
                    return (Tag<T>)new CraftItemTag(BuiltInRegistries.ITEM, itemTagKey);
                }
                break;
            }
            case "fluids": {
                Preconditions.checkArgument(clazz == Fluid.class, "Fluid namespace (%s) must have fluid type", clazz.getName());
                final TagKey<net.minecraft.world.level.material.Fluid> fluidTagKey = TagKey.create((ResourceKey<? extends Registry<net.minecraft.world.level.material.Fluid>>)Registries.FLUID, key);
                if (BuiltInRegistries.FLUID.get(fluidTagKey).isPresent()) {
                    return (Tag<T>)new CraftFluidTag(BuiltInRegistries.FLUID, fluidTagKey);
                }
                break;
            }
            case "entity_types": {
                Preconditions.checkArgument(clazz == EntityType.class, "Entity type namespace (%s) must have entity type", clazz.getName());
                final TagKey<net.minecraft.world.entity.EntityType<?>> entityTagKey = TagKey.create((ResourceKey<? extends Registry<net.minecraft.world.entity.EntityType<?>>>)Registries.ENTITY_TYPE, key);
                if (BuiltInRegistries.ENTITY_TYPE.get(entityTagKey).isPresent()) {
                    return (Tag<T>)new CraftEntityTag(BuiltInRegistries.ENTITY_TYPE, entityTagKey);
                }
                break;
            }
            case "damage_types": {
                Preconditions.checkArgument(clazz == DamageType.class, "Damage type namespace (%s) must have damage type", clazz.getName());
                final TagKey<net.minecraft.world.damagesource.DamageType> damageTagKey = TagKey.create((ResourceKey<? extends Registry<net.minecraft.world.damagesource.DamageType>>)Registries.DAMAGE_TYPE, key);
                final Registry<net.minecraft.world.damagesource.DamageType> damageRegistry = CraftRegistry.getMinecraftRegistry((ResourceKey<? extends Registry<net.minecraft.world.damagesource.DamageType>>)Registries.DAMAGE_TYPE);
                if (damageRegistry.get(damageTagKey).isPresent()) {
                    return (Tag<T>)new CraftDamageTag(damageRegistry, damageTagKey);
                }
                break;
            }
            case "game_events": {
                Preconditions.checkArgument(clazz == GameEvent.class, (Object)"Game Event namespace must have GameEvent type");
                final TagKey<net.minecraft.world.level.gameevent.GameEvent> gameEventTagKey = TagKey.create((ResourceKey<? extends Registry<net.minecraft.world.level.gameevent.GameEvent>>)Registries.GAME_EVENT, key);
                if (BuiltInRegistries.GAME_EVENT.get(gameEventTagKey).isPresent()) {
                    return (Tag<T>)new CraftGameEventTag(BuiltInRegistries.GAME_EVENT, gameEventTagKey);
                }
                break;
            }
            default: {
                throw new IllegalArgumentException();
            }
        }
        return null;
    }
    
    @Override
    public <T extends Keyed> Iterable<Tag<T>> getTags(final String registry, final Class<T> clazz) {
        Preconditions.checkArgument(registry != null, (Object)"registry cannot be null");
        Preconditions.checkArgument(clazz != null, (Object)"Class clazz cannot be null");
        switch (registry) {
            case "blocks": {
                Preconditions.checkArgument(clazz == Material.class, "Block namespace (%s) must have material type", clazz.getName());
                final Registry<Block> blockTags = BuiltInRegistries.BLOCK;
                return blockTags.getTags().map(pair -> new CraftBlockTag(blockTags, pair.key())).collect((Collector<? super Object, ?, Iterable<Tag<T>>>)ImmutableList.toImmutableList());
            }
            case "items": {
                Preconditions.checkArgument(clazz == Material.class, "Item namespace (%s) must have material type", clazz.getName());
                final Registry<Item> itemTags = BuiltInRegistries.ITEM;
                return itemTags.getTags().map(pair -> new CraftItemTag(itemTags, pair.key())).collect((Collector<? super Object, ?, Iterable<Tag<T>>>)ImmutableList.toImmutableList());
            }
            case "fluids": {
                Preconditions.checkArgument(clazz == Fluid.class, "Fluid namespace (%s) must have fluid type", clazz.getName());
                final Registry<net.minecraft.world.level.material.Fluid> fluidTags = BuiltInRegistries.FLUID;
                return fluidTags.getTags().map(pair -> new CraftFluidTag(fluidTags, pair.key())).collect((Collector<? super Object, ?, Iterable<Tag<T>>>)ImmutableList.toImmutableList());
            }
            case "entity_types": {
                Preconditions.checkArgument(clazz == EntityType.class, "Entity type namespace (%s) must have entity type", clazz.getName());
                final Registry<net.minecraft.world.entity.EntityType<?>> entityTags = BuiltInRegistries.ENTITY_TYPE;
                return entityTags.getTags().map(pair -> new CraftEntityTag(entityTags, pair.key())).collect((Collector<? super Object, ?, Iterable<Tag<T>>>)ImmutableList.toImmutableList());
            }
            case "damage_types": {
                Preconditions.checkArgument(clazz == DamageType.class, "Damage type namespace (%s) must have damage type", clazz.getName());
                final Registry<net.minecraft.world.damagesource.DamageType> damageTags = CraftRegistry.getMinecraftRegistry((ResourceKey<? extends Registry<net.minecraft.world.damagesource.DamageType>>)Registries.DAMAGE_TYPE);
                return damageTags.getTags().map(pair -> new CraftDamageTag(damageTags, pair.key())).collect((Collector<? super Object, ?, Iterable<Tag<T>>>)ImmutableList.toImmutableList());
            }
            case "game_events": {
                Preconditions.checkArgument(clazz == GameEvent.class);
                final Registry<net.minecraft.world.level.gameevent.GameEvent> gameEvents = BuiltInRegistries.GAME_EVENT;
                return gameEvents.getTags().map(pair -> new CraftGameEventTag(gameEvents, pair.key())).collect((Collector<? super Object, ?, Iterable<Tag<T>>>)ImmutableList.toImmutableList());
            }
            default: {
                throw new IllegalArgumentException();
            }
        }
    }
    
    @Override
    public LootTable getLootTable(final NamespacedKey key) {
        Preconditions.checkArgument(key != null, (Object)"NamespacedKey key cannot be null");
        final ReloadableServerRegistries.Holder registry = this.getServer().reloadableRegistries();
        return registry.lookup().lookup((ResourceKey<? extends Registry<?>>)Registries.LOOT_TABLE).flatMap(lookup -> lookup.get(CraftLootTable.bukkitKeyToMinecraft(key))).map(holder -> new CraftLootTable(key, holder.value())).orElse(null);
    }
    
    @Override
    public List<Entity> selectEntities(final CommandSender sender, final String selector) {
        Preconditions.checkArgument(selector != null, (Object)"selector cannot be null");
        Preconditions.checkArgument(sender != null, (Object)"CommandSender sender cannot be null");
        final EntityArgument arg = EntityArgument.entities();
        List<? extends net.minecraft.world.entity.Entity> entities;
        try {
            final StringReader reader = new StringReader(selector);
            entities = arg.parse(reader, true, true).findEntities(VanillaCommandWrapper.getListener(sender));
            Preconditions.checkArgument(!reader.canRead(), "Spurious trailing data in selector: %s", selector);
        }
        catch (final CommandSyntaxException ex) {
            throw new IllegalArgumentException("Could not parse selector: " + selector, (Throwable)ex);
        }
        return new ArrayList<Entity>((Collection<? extends Entity>)Lists.transform(entities, (Function<? super net.minecraft.world.entity.Entity, ?>)net.minecraft.world.entity.Entity::getBukkitEntity));
    }
    
    @Override
    public StructureManager getStructureManager() {
        return this.structureManager;
    }
    
    @Override
    public <T extends Keyed> org.bukkit.Registry<T> getRegistry(final Class<T> aClass) {
        return io.papermc.paper.registry.RegistryAccess.registryAccess().getRegistry(aClass);
    }
    
    @Deprecated
    @Override
    public UnsafeValues getUnsafe() {
        return CraftMagicNumbers.INSTANCE;
    }
    
    @Override
    public long[] getTickTimes() {
        final TickData.MSPTData reportData = this.getServer().getMSPTData5s();
        return (reportData == null) ? new long[0] : reportData.rawData().clone();
    }
    
    @Override
    public double getAverageTickTime() {
        final TickData.MSPTData reportData = this.getServer().getMSPTData5s();
        return (reportData == null) ? 0.0 : reportData.avg();
    }
    
    @Override
    public Spigot spigot() {
        return this.spigot;
    }
    
    @Override
    public void restart() {
        RestartCommand.restart();
    }
    
    @Override
    public double[] getTPS() {
        return this.getServer().getTPS();
    }
    
    @Override
    public void playSound(final Sound sound) {
        if (sound.seed().isEmpty()) {
            AsyncCatcher.catchOp("play sound; cannot generate seed with world random");
        }
        final OptionalLong seed2 = sound.seed();
        final RandomSource random = this.console.overworld().getRandom();
        Objects.requireNonNull(random);
        final long seed = seed2.orElseGet(random::nextLong);
        for (final ServerPlayer player : this.playerList.getPlayers()) {
            player.connection.send(PaperAdventure.asSoundPacket(sound, player.getX(), player.getY(), player.getZ(), seed, null));
        }
    }
    
    @Override
    public void playSound(final Sound sound, final double x, final double y, final double z) {
        AsyncCatcher.catchOp("play sound");
        final OptionalLong seed = sound.seed();
        final RandomSource random = this.console.overworld().getRandom();
        Objects.requireNonNull(random);
        PaperAdventure.asSoundPacket(sound, x, y, z, seed.orElseGet(random::nextLong), this.playSound0(x, y, z, this.console.getAllLevels()));
    }
    
    @Override
    public void playSound(final Sound sound, final Sound.Emitter emitter) {
        if (sound.seed().isEmpty()) {
            AsyncCatcher.catchOp("play sound; cannot generate seed with world random");
        }
        final OptionalLong seed2 = sound.seed();
        final RandomSource random = this.console.overworld().getRandom();
        Objects.requireNonNull(random);
        final long seed = seed2.orElseGet(random::nextLong);
        if (emitter == Sound.Emitter.self()) {
            for (final ServerPlayer player : this.playerList.getPlayers()) {
                player.connection.send(PaperAdventure.asSoundPacket(sound, player, seed, null));
            }
        }
        else {
            if (!(emitter instanceof CraftEntity)) {
                throw new IllegalArgumentException("Sound emitter must be an Entity or self(), but was: " + String.valueOf(emitter));
            }
            final CraftEntity craftEntity = (CraftEntity)emitter;
            AsyncCatcher.catchOp("play sound; cannot use entity emitter");
            final net.minecraft.world.entity.Entity entity = craftEntity.getHandle();
            PaperAdventure.asSoundPacket(sound, entity, seed, this.playSound0(entity.getX(), entity.getY(), entity.getZ(), List.of(entity.level())));
        }
    }
    
    private BiConsumer<Packet<?>, Float> playSound0(final double x, final double y, final double z, final Iterable<ServerLevel> levels) {
        return (packet, distance) -> {
            levels.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final ServerLevel level = iterator.next();
                level.getServer().getPlayerList().broadcast(null, x, y, z, distance, level.dimension(), packet);
            }
        };
    }
    
    public static Path dumpHeap(final Path dir, final String name) {
        try {
            Files.createDirectories(dir, (FileAttribute<?>[])new FileAttribute[0]);
            final MBeanServer server = ManagementFactory.getPlatformMBeanServer();
            Path file;
            try {
                final Class clazz = Class.forName("openj9.lang.management.OpenJ9DiagnosticsMXBean");
                final Object openj9Mbean = ManagementFactory.newPlatformMXBeanProxy(server, "openj9.lang.management:type=OpenJ9Diagnostics", (Class<Object>)clazz);
                final Method m = clazz.getMethod("triggerDumpToFile", String.class, String.class);
                file = dir.resolve(name + ".phd");
                m.invoke(openj9Mbean, "heap", file.toString());
            }
            catch (final ClassNotFoundException e) {
                final Class clazz2 = Class.forName("com.sun.management.HotSpotDiagnosticMXBean");
                final Object hotspotMBean = ManagementFactory.newPlatformMXBeanProxy(server, "com.sun.management:type=HotSpotDiagnostic", (Class<Object>)clazz2);
                final Method i = clazz2.getMethod("dumpHeap", String.class, Boolean.TYPE);
                file = dir.resolve(name + ".hprof");
                i.invoke(hotspotMBean, file.toString(), true);
            }
            return file;
        }
        catch (final Throwable t) {
            Bukkit.getLogger().log(java.util.logging.Level.SEVERE, "Could not write heap", t);
            return null;
        }
    }
    
    @Override
    public Iterable<? extends Audience> audiences() {
        if (this.adventure$audiences == null) {
            this.adventure$audiences = Iterables.concat((Iterable<? extends Audience>)Collections.singleton(this.getConsoleSender()), (Iterable<? extends Audience>)this.getOnlinePlayers());
        }
        return this.adventure$audiences;
    }
    
    @Override
    public void reloadPermissions() {
        this.pluginManager.clearPermissions();
        if (GlobalConfiguration.get().misc.loadPermissionsYmlBeforePlugins) {
            this.loadCustomPermissions();
        }
        final Plugin[] plugins = this.pluginManager.getPlugins();
        for (int length = plugins.length, i = 0; i < length; ++i) {
            final Plugin plugin = plugins[i];
            for (Permission perm : plugin.getDescription().getPermissions()) {
                try {
                    this.pluginManager.addPermission(perm);
                }
                catch (final IllegalArgumentException ex) {
                    this.getLogger().log(java.util.logging.Level.WARNING, "Plugin " + plugin.getDescription().getFullName() + " tried to register permission '" + perm.getName() + "' but it's already registered", (Throwable)ex);
                }
            }
        }
        if (!GlobalConfiguration.get().misc.loadPermissionsYmlBeforePlugins) {
            this.loadCustomPermissions();
        }
        DefaultPermissions.registerCorePermissions();
        CraftDefaultPermissions.registerCorePermissions();
    }
    
    @Override
    public boolean reloadCommandAliases() {
        final Set<String> removals = this.getCommandAliases().keySet().stream().map(key -> key.toLowerCase(Locale.ENGLISH)).collect((Collector<? super Object, ?, Set<String>>)Collectors.toSet());
        final Set<String> keySet = this.getCommandMap().getKnownCommands().keySet();
        final Set<String> obj = removals;
        Objects.requireNonNull(obj);
        keySet.removeIf(obj::contains);
        final File file = this.getCommandsConfigFile();
        try {
            this.commandsConfiguration.load(file);
        }
        catch (final FileNotFoundException ex) {
            return false;
        }
        catch (final IOException | InvalidConfigurationException ex2) {
            Bukkit.getLogger().log(java.util.logging.Level.SEVERE, "Cannot load " + String.valueOf(file), (Throwable)ex2);
            return false;
        }
        this.commandMap.registerServerAliases();
        return true;
    }
    
    @Override
    public boolean suggestPlayerNamesWhenNullTabCompletions() {
        return GlobalConfiguration.get().commands.suggestPlayerNamesWhenNullTabCompletions;
    }
    
    @Override
    public String getPermissionMessage() {
        return LegacyComponentSerializer.legacyAmpersand().serialize(GlobalConfiguration.get().messages.noPermission);
    }
    
    @Override
    public Component permissionMessage() {
        return GlobalConfiguration.get().messages.noPermission;
    }
    
    @Override
    public com.destroystokyo.paper.profile.PlayerProfile createProfile(@NotNull final UUID uuid) {
        return this.createProfile(uuid, null);
    }
    
    @Override
    public com.destroystokyo.paper.profile.PlayerProfile createProfile(@NotNull final String name) {
        return this.createProfile(null, name);
    }
    
    @Override
    public com.destroystokyo.paper.profile.PlayerProfile createProfile(@Nullable final UUID uuid, @Nullable final String name) {
        final Player player = (uuid != null) ? Bukkit.getPlayer(uuid) : ((name != null) ? Bukkit.getPlayerExact(name) : null);
        if (player != null) {
            return new com.destroystokyo.paper.profile.CraftPlayerProfile((CraftPlayer)player);
        }
        return new com.destroystokyo.paper.profile.CraftPlayerProfile(uuid, name);
    }
    
    @Override
    public com.destroystokyo.paper.profile.PlayerProfile createProfileExact(@Nullable final UUID uuid, @Nullable final String name) {
        final Player player = (uuid != null) ? Bukkit.getPlayer(uuid) : ((name != null) ? Bukkit.getPlayerExact(name) : null);
        if (player == null) {
            return new com.destroystokyo.paper.profile.CraftPlayerProfile(uuid, name);
        }
        if (Objects.equals(uuid, player.getUniqueId()) && Objects.equals(name, player.getName())) {
            return new com.destroystokyo.paper.profile.CraftPlayerProfile((CraftPlayer)player);
        }
        final com.destroystokyo.paper.profile.CraftPlayerProfile profile = new com.destroystokyo.paper.profile.CraftPlayerProfile(uuid, name);
        profile.getGameProfileUnsafe().properties().putAll(((CraftPlayer)player).getHandle().getGameProfile().properties());
        return profile;
    }
    
    @Override
    public int getCurrentTick() {
        return MinecraftServer.currentTick;
    }
    
    @Override
    public boolean isStopping() {
        return MinecraftServer.getServer().hasStopped();
    }
    
    @Override
    public MobGoals getMobGoals() {
        return this.mobGoals;
    }
    
    @Override
    public PaperDatapackManager getDatapackManager() {
        return this.datapackManager;
    }
    
    @Override
    public PaperPotionBrewer getPotionBrewer() {
        return this.potionBrewer;
    }
    
    @Override
    public boolean isPaused() {
        return this.console.isTickPaused();
    }
    
    @Override
    public void allowPausing(final Plugin plugin, final boolean value) {
        this.console.addPluginAllowingSleep(plugin.getName(), value);
    }
    
    @Override
    public void registerPlayerLocaleFunction(final BiFunction<CommandSender, LocaleFormatOptions<?>, PlayerLocale<?>> function) {
        this.playerLocaleFunction = function;
    }
    
    @Override
    public BiFunction<CommandSender, LocaleFormatOptions<?>, PlayerLocale<?>> getPlayerLocaleFunction() {
        return this.playerLocaleFunction;
    }
    
    @NotNull
    @Override
    public List<EnchantmentOffer> getPredictedEnchantments(@Nullable final Player player, @NotNull final ItemStack item, final int cost) {
        final Level world = (player != null) ? ((CraftPlayer)player).getHandle().level() : this.worlds.values().stream().findFirst().orElseThrow().getHandle();
        final RegistryAccess registryManager = world.registryAccess();
        final long seed = (player != null) ? (((CraftPlayer)player).getHandle().getEnchantmentSeed() + 2) : ThreadLocalRandom.current().nextLong();
        final RandomSource rand = RandomSource.create(seed);
        final net.minecraft.world.item.ItemStack nmsItem = net.minecraft.world.item.ItemStack.fromBukkitCopy(item);
        final List<EnchantmentInstance> list = this.getEnchantmentList(rand, registryManager, nmsItem, cost);
        final IdMap<Holder<Enchantment>> registry = world.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends Enchantment>>)Registries.ENCHANTMENT).asHolderIdMap();
        final List<EnchantmentOffer> offers = new ArrayList<EnchantmentOffer>();
        for (final EnchantmentInstance ei : list) {
            offers.add(new EnchantmentOffer(CraftEnchantment.minecraftHolderToBukkit(ei.enchantment()), ei.level(), cost));
        }
        return offers;
    }
    
    private List<EnchantmentInstance> getEnchantmentList(final RandomSource rand, final RegistryAccess registryManager, final net.minecraft.world.item.ItemStack stack, final int level) {
        final Optional<HolderSet.Named<Enchantment>> optional = registryManager.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ENCHANTMENT).get(EnchantmentTags.IN_ENCHANTING_TABLE);
        if (optional.isEmpty()) {
            return List.of();
        }
        final List<EnchantmentInstance> list = EnchantmentHelper.selectEnchantment(rand, stack, level, optional.get().stream());
        if (stack.is(Items.BOOK) && list.size() > 1) {
            list.remove(rand.nextInt(list.size()));
        }
        return list;
    }
    
    static {
        ConfigurationSerialization.registerClass(CraftOfflinePlayer.class);
        ConfigurationSerialization.registerClass(CraftPlayerProfile.class);
        ConfigurationSerialization.registerClass(com.destroystokyo.paper.profile.CraftPlayerProfile.class);
        CraftItemFactory.instance();
        CraftEntityFactory.instance();
    }
}
