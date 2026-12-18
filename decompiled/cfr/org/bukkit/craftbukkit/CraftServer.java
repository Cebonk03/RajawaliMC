/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit;

import ca.spottedleaf.moonrise.common.time.TickData;
import ca.spottedleaf.moonrise.common.util.TickThread;
import com.destroystokyo.paper.entity.ai.MobGoals;
import com.destroystokyo.paper.entity.ai.PaperMobGoals;
import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import com.destroystokyo.paper.exception.ServerCommandException;
import com.google.common.base.Function;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.MapMaker;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.Lifecycle;
import com.universeprojects.registry.RegistryManager;
import es.revengenetwork.papenix.BrigadierCommand;
import gg.hoplite.silvera.Silvera;
import gg.hoplite.silvera.SilveraServer;
import gg.hoplite.silvera.localization.PlayerLocale;
import gg.hoplite.silvera.localization.options.LocaleFormatOptions;
import io.papermc.paper.FeatureHooks;
import io.papermc.paper.ServerBuildInfo;
import io.papermc.paper.SparksFly;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.ban.BanListType;
import io.papermc.paper.command.brigadier.PaperCommands;
import io.papermc.paper.commands.FeedbackForwardingSender;
import io.papermc.paper.configuration.GlobalConfiguration;
import io.papermc.paper.configuration.PaperServerConfiguration;
import io.papermc.paper.configuration.ServerConfiguration;
import io.papermc.paper.datapack.PaperDatapackManager;
import io.papermc.paper.logging.SysoutCatcher;
import io.papermc.paper.math.Position;
import io.papermc.paper.plugin.PluginInitializerManager;
import io.papermc.paper.plugin.entrypoint.Entrypoint;
import io.papermc.paper.plugin.entrypoint.LaunchEntryPointHandler;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner;
import io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.plugin.manager.PaperPluginManagerImpl;
import io.papermc.paper.potion.PaperPotionBrewer;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.threadedregions.scheduler.AsyncScheduler;
import io.papermc.paper.threadedregions.scheduler.FallbackRegionScheduler;
import io.papermc.paper.threadedregions.scheduler.FoliaAsyncScheduler;
import io.papermc.paper.threadedregions.scheduler.FoliaGlobalRegionScheduler;
import io.papermc.paper.threadedregions.scheduler.RegionScheduler;
import io.papermc.paper.util.MCUtil;
import io.papermc.paper.util.TraceUtil;
import io.papermc.paper.world.PaperWorldLoader;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.invoke.CallSite;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;
import javax.management.MBeanServer;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.md_5.bungee.api.chat.BaseComponent;
import net.minecraft.Optionull;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.IdMap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ReloadableServerRegistries;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.bossevents.CustomBossEvent;
import net.minecraft.server.bossevents.CustomBossEvents;
import net.minecraft.server.commands.ReloadCommand;
import net.minecraft.server.dedicated.DedicatedPlayerList;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.dedicated.DedicatedServerProperties;
import net.minecraft.server.dedicated.DedicatedServerSettings;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.PlayerList;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.server.players.StoredUserEntry;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.server.players.UserWhiteListEntry;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.ai.village.VillageSiege;
import net.minecraft.world.entity.npc.CatSpawner;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTraderSpawner;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.PatrolSpawner;
import net.minecraft.world.level.levelgen.PhantomSpawner;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.LevelDataAndDimensions;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.PlayerDataStorage;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.validation.ContentValidationException;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.Fluid;
import org.bukkit.GameEvent;
import org.bukkit.GameMode;
import org.bukkit.Keyed;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.Registry;
import org.bukkit.Server;
import org.bukkit.ServerLinks;
import org.bukkit.ServerTickManager;
import org.bukkit.StructureType;
import org.bukkit.Tag;
import org.bukkit.UnsafeValues;
import org.bukkit.Warning;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.WorldCreator;
import org.bukkit.advancement.Advancement;
import org.bukkit.block.BlockType;
import org.bukkit.block.data.BlockData;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarFlag;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.boss.KeyedBossBar;
import org.bukkit.command.BlockCommandSender;
import org.bukkit.command.Command;
import org.bukkit.command.CommandException;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.bukkit.craftbukkit.CraftLootTable;
import org.bukkit.craftbukkit.CraftOfflinePlayer;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.CraftServerLinks;
import org.bukkit.craftbukkit.CraftServerTickManager;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.CraftWorldBorder;
import org.bukkit.craftbukkit.Main;
import org.bukkit.craftbukkit.ban.CraftIpBanList;
import org.bukkit.craftbukkit.ban.CraftProfileBanList;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.boss.CraftBossBar;
import org.bukkit.craftbukkit.boss.CraftKeyedBossbar;
import org.bukkit.craftbukkit.command.CraftCommandMap;
import org.bukkit.craftbukkit.command.VanillaCommandWrapper;
import org.bukkit.craftbukkit.enchantments.CraftEnchantment;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftEntityFactory;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.craftbukkit.generator.CraftWorldInfo;
import org.bukkit.craftbukkit.generator.OldCraftChunkData;
import org.bukkit.craftbukkit.help.SimpleHelpMap;
import org.bukkit.craftbukkit.inventory.CraftBlastingRecipe;
import org.bukkit.craftbukkit.inventory.CraftCampfireRecipe;
import org.bukkit.craftbukkit.inventory.CraftFurnaceRecipe;
import org.bukkit.craftbukkit.inventory.CraftItemCraftResult;
import org.bukkit.craftbukkit.inventory.CraftItemFactory;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.inventory.CraftMerchantCustom;
import org.bukkit.craftbukkit.inventory.CraftRecipe;
import org.bukkit.craftbukkit.inventory.CraftShapedRecipe;
import org.bukkit.craftbukkit.inventory.CraftShapelessRecipe;
import org.bukkit.craftbukkit.inventory.CraftSmithingTransformRecipe;
import org.bukkit.craftbukkit.inventory.CraftSmithingTrimRecipe;
import org.bukkit.craftbukkit.inventory.CraftSmokingRecipe;
import org.bukkit.craftbukkit.inventory.CraftStonecuttingRecipe;
import org.bukkit.craftbukkit.inventory.CraftTransmuteRecipe;
import org.bukkit.craftbukkit.inventory.RecipeIterator;
import org.bukkit.craftbukkit.inventory.util.CraftInventoryCreator;
import org.bukkit.craftbukkit.map.CraftMapColorCache;
import org.bukkit.craftbukkit.map.CraftMapCursor;
import org.bukkit.craftbukkit.map.CraftMapView;
import org.bukkit.craftbukkit.metadata.EntityMetadataStore;
import org.bukkit.craftbukkit.metadata.PlayerMetadataStore;
import org.bukkit.craftbukkit.metadata.WorldMetadataStore;
import org.bukkit.craftbukkit.packs.CraftResourcePack;
import org.bukkit.craftbukkit.profile.CraftPlayerProfile;
import org.bukkit.craftbukkit.scheduler.CraftScheduler;
import org.bukkit.craftbukkit.scoreboard.CraftCriteria;
import org.bukkit.craftbukkit.scoreboard.CraftScoreboardManager;
import org.bukkit.craftbukkit.structure.CraftStructureManager;
import org.bukkit.craftbukkit.tag.CraftBlockTag;
import org.bukkit.craftbukkit.tag.CraftDamageTag;
import org.bukkit.craftbukkit.tag.CraftEntityTag;
import org.bukkit.craftbukkit.tag.CraftFluidTag;
import org.bukkit.craftbukkit.tag.CraftGameEventTag;
import org.bukkit.craftbukkit.tag.CraftItemTag;
import org.bukkit.craftbukkit.util.ApiVersion;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.craftbukkit.util.CraftIconCache;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.craftbukkit.util.CraftSpawnCategory;
import org.bukkit.craftbukkit.util.Versioning;
import org.bukkit.craftbukkit.util.permissions.CraftDefaultPermissions;
import org.bukkit.damage.DamageType;
import org.bukkit.enchantments.EnchantmentOffer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.SpawnCategory;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.server.BroadcastMessageEvent;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.event.world.WorldUnloadEvent;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.help.HelpMap;
import org.bukkit.inventory.BlastingRecipe;
import org.bukkit.inventory.CampfireRecipe;
import org.bukkit.inventory.ComplexRecipe;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemCraftResult;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.SmithingTransformRecipe;
import org.bukkit.inventory.SmithingTrimRecipe;
import org.bukkit.inventory.SmokingRecipe;
import org.bukkit.inventory.StonecuttingRecipe;
import org.bukkit.inventory.TransmuteRecipe;
import org.bukkit.loot.LootTable;
import org.bukkit.map.MapCursor;
import org.bukkit.map.MapPalette;
import org.bukkit.map.MapView;
import org.bukkit.packs.ResourcePack;
import org.bukkit.permissions.Permissible;
import org.bukkit.permissions.Permission;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginLoadOrder;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.ServicesManager;
import org.bukkit.plugin.SimplePluginManager;
import org.bukkit.plugin.SimpleServicesManager;
import org.bukkit.plugin.messaging.Messenger;
import org.bukkit.plugin.messaging.StandardMessenger;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.scheduler.BukkitWorker;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.structure.StructureManager;
import org.bukkit.util.StructureSearchResult;
import org.bukkit.util.permissions.DefaultPermissions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spigotmc.AsyncCatcher;
import org.spigotmc.RestartCommand;
import org.spigotmc.SpigotConfig;
import org.spigotmc.WatchdogThread;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.MarkedYAMLException;
import purpur.PurpurConfig;

public final class CraftServer
implements Server,
SilveraServer {
    private final String serverName = ServerBuildInfo.buildInfo().brandName();
    private final String serverVersion;
    private final String bukkitVersion = Versioning.getBukkitVersion();
    private final Logger logger = Logger.getLogger("Minecraft");
    private final ServicesManager servicesManager = new SimpleServicesManager();
    private final CraftScheduler scheduler = new CraftScheduler();
    private final CraftCommandMap commandMap;
    private final SimpleHelpMap helpMap = new SimpleHelpMap(this);
    private final StandardMessenger messenger = new StandardMessenger();
    private final SimplePluginManager pluginManager;
    public final PaperPluginManagerImpl paperPluginManager;
    private final StructureManager structureManager;
    final DedicatedServer console;
    private final DedicatedPlayerList playerList;
    private final Map<String, World> worlds = new Object2ObjectLinkedOpenHashMap<String, World>();
    private YamlConfiguration configuration;
    private YamlConfiguration commandsConfiguration;
    private final Yaml yaml = new Yaml(new SafeConstructor(new LoaderOptions()));
    private final Map<UUID, OfflinePlayer> offlinePlayers = new MapMaker().weakValues().makeMap();
    private final EntityMetadataStore entityMetadata = new EntityMetadataStore();
    private final PlayerMetadataStore playerMetadata = new PlayerMetadataStore();
    private final WorldMetadataStore worldMetadata = new WorldMetadataStore();
    private final int[] spawnCategoryLimit = new int[SpawnCategory.values().length];
    private File container;
    private Warning.WarningState warningState = Warning.WarningState.DEFAULT;
    public ApiVersion minimumAPI;
    public CraftScoreboardManager scoreboardManager;
    private final CraftServerTickManager serverTickManager;
    private final CraftServerLinks serverLinks;
    private boolean printSaveWarning;
    private CraftIconCache icon;
    private boolean overrideAllCommandBlockCommands = false;
    public boolean ignoreVanillaPermissions = false;
    private final List<CraftPlayer> playerView;
    public int reloadCount;
    public Set<String> activeCompatibilities = Collections.emptySet();
    private final PaperDatapackManager datapackManager;
    public static Exception excessiveVelEx;
    private final SysoutCatcher sysoutCatcher = new SysoutCatcher();
    private final PaperPotionBrewer potionBrewer;
    public final SparksFly spark;
    private final ServerConfiguration serverConfig = new PaperServerConfiguration();
    private final FallbackRegionScheduler regionizedScheduler = new FallbackRegionScheduler();
    private final FoliaAsyncScheduler asyncScheduler = new FoliaAsyncScheduler();
    private final FoliaGlobalRegionScheduler globalRegionScheduler = new FoliaGlobalRegionScheduler();
    private final Server.Spigot spigot = new Server.Spigot(){
        private static transient /* synthetic */ String oXbovTKWot = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        @Deprecated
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
        public void broadcast(BaseComponent component) {
            for (org.bukkit.entity.Player player : CraftServer.this.getOnlinePlayers()) {
                player.spigot().sendMessage(component);
            }
        }

        @Override
        public void broadcast(BaseComponent ... components) {
            for (org.bukkit.entity.Player player : CraftServer.this.getOnlinePlayers()) {
                player.spigot().sendMessage(components);
            }
        }
    };
    private Iterable<? extends Audience> adventure$audiences;
    private MobGoals mobGoals = new PaperMobGoals();
    private BiFunction<CommandSender, LocaleFormatOptions<?>, PlayerLocale<?>> playerLocaleFunction = (arg1, arg2) -> null;
    private static transient /* synthetic */ String BbGIxcOOPV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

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
    public final boolean isOwnedByCurrentRegion(World world, Position position) {
        return TickThread.isTickThreadFor((Level)((CraftWorld)world).getHandle(), position.blockX() >> 4, position.blockZ() >> 4);
    }

    @Override
    public final boolean isOwnedByCurrentRegion(World world, Position position, int squareRadiusChunks) {
        return TickThread.isTickThreadFor((Level)((CraftWorld)world).getHandle(), position.blockX() >> 4, position.blockZ() >> 4, squareRadiusChunks);
    }

    @Override
    public final boolean isOwnedByCurrentRegion(Location location) {
        World world = location.getWorld();
        return TickThread.isTickThreadFor((Level)((CraftWorld)world).getHandle(), location.getBlockX() >> 4, location.getBlockZ() >> 4);
    }

    @Override
    public final boolean isOwnedByCurrentRegion(Location location, int squareRadiusChunks) {
        World world = location.getWorld();
        return TickThread.isTickThreadFor((Level)((CraftWorld)world).getHandle(), location.getBlockX() >> 4, location.getBlockZ() >> 4, squareRadiusChunks);
    }

    @Override
    public final boolean isOwnedByCurrentRegion(World world, int chunkX, int chunkZ) {
        return TickThread.isTickThreadFor((Level)((CraftWorld)world).getHandle(), chunkX, chunkZ);
    }

    @Override
    public final boolean isOwnedByCurrentRegion(World world, int chunkX, int chunkZ, int squareRadiusChunks) {
        return TickThread.isTickThreadFor((Level)((CraftWorld)world).getHandle(), chunkX, chunkZ, squareRadiusChunks);
    }

    @Override
    public final boolean isOwnedByCurrentRegion(World world, int minChunkX, int minChunkZ, int maxChunkX, int maxChunkZ) {
        return TickThread.isTickThreadFor(((CraftWorld)world).getHandle(), minChunkX, minChunkZ, maxChunkX, maxChunkZ);
    }

    @Override
    public final boolean isOwnedByCurrentRegion(Entity entity) {
        return TickThread.isTickThreadFor(((CraftEntity)entity).getHandleRaw());
    }

    @Override
    public final boolean isGlobalTickThread() {
        return TickThread.isTickThread();
    }

    public CraftServer(DedicatedServer console, PlayerList playerList) {
        this.console = console;
        this.playerList = (DedicatedPlayerList)playerList;
        this.playerView = Collections.unmodifiableList(Lists.transform(playerList.players, new Function<ServerPlayer, CraftPlayer>(this){
            private static transient /* synthetic */ String dcUVDINKPh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public CraftPlayer apply(ServerPlayer player) {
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
        YamlConfiguration configurationDefaults = YamlConfiguration.loadConfiguration(new InputStreamReader(this.getClass().getClassLoader().getResourceAsStream("configurations/bukkit.yml"), StandardCharsets.UTF_8));
        this.configuration.setDefaults(configurationDefaults);
        this.configuration.options().setHeader((List)configurationDefaults.options().getHeader());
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
        YamlConfiguration commandsDefaults = YamlConfiguration.loadConfiguration(new InputStreamReader(this.getClass().getClassLoader().getResourceAsStream("configurations/commands.yml"), StandardCharsets.UTF_8));
        if (this.commandsConfiguration.contains("aliases")) {
            commandsDefaults.set("aliases", null);
        }
        this.commandsConfiguration.setDefaults(commandsDefaults);
        this.commandsConfiguration.options().setHeader((List)commandsDefaults.options().getHeader());
        this.saveCommandsConfig();
        if (legacyAlias != null) {
            ConfigurationSection aliases = this.commandsConfiguration.createSection("aliases");
            for (String key : legacyAlias.getKeys(false)) {
                ArrayList<CallSite> commands = new ArrayList<CallSite>();
                if (legacyAlias.isList(key)) {
                    for (String command : legacyAlias.getStringList(key)) {
                        commands.add((CallSite)((Object)(command + " $1-")));
                    }
                } else {
                    commands.add((CallSite)((Object)(legacyAlias.getString(key) + " $1-")));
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
        CraftMagicNumbers.INSTANCE.getCommodore().updateReroute(this.activeCompatibilities::contains);
        if (this.configuration.getBoolean("settings.use-map-color-cache")) {
            MapPalette.setMapColorCache(new CraftMapColorCache(this.logger));
        }
        this.potionBrewer = new PaperPotionBrewer(console);
        this.datapackManager = new PaperDatapackManager(console.getPackRepository());
        this.spark = new SparksFly(this);
    }

    public boolean getCommandBlockOverride(String command) {
        return this.overrideAllCommandBlockCommands || this.commandsConfiguration.getStringList("command-block-overrides").contains(command);
    }

    private File getConfigFile() {
        return (File)this.console.options.valueOf("bukkit-settings");
    }

    private File getCommandsConfigFile() {
        return (File)this.console.options.valueOf("commands-settings");
    }

    private void overrideSpawnLimits() {
        for (SpawnCategory spawnCategory : SpawnCategory.values()) {
            this.spawnCategoryLimit[spawnCategory.ordinal()] = CraftSpawnCategory.isValidForLimits(spawnCategory) ? this.configuration.getInt(CraftSpawnCategory.getConfigNameSpawnLimit(spawnCategory)) : -1;
        }
    }

    private void saveConfig() {
        try {
            this.configuration.save(this.getConfigFile());
        }
        catch (IOException ex) {
            Logger.getLogger(CraftServer.class.getName()).log(java.util.logging.Level.SEVERE, "Could not save " + String.valueOf(this.getConfigFile()), ex);
        }
    }

    private void saveCommandsConfig() {
        try {
            this.commandsConfiguration.save(this.getCommandsConfigFile());
        }
        catch (IOException ex) {
            Logger.getLogger(CraftServer.class.getName()).log(java.util.logging.Level.SEVERE, "Could not save " + String.valueOf(this.getCommandsConfigFile()), ex);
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
    public void registerBrigadierCommands(BrigadierCommand ... commands) {
        for (BrigadierCommand command : commands) {
            this.console.getCommands().getDispatcher().register(command.create());
        }
    }

    private List<File> extraPluginJars() {
        List<?> jars = this.console.options.valuesOf("add-plugin");
        ArrayList<File> list = new ArrayList<File>();
        for (File file : jars) {
            if (!file.exists()) {
                MinecraftServer.LOGGER.warn("File '{}' specified through 'add-plugin' argument does not exist, cannot load a plugin from it!", (Object)file.getAbsolutePath());
                continue;
            }
            if (!file.isFile()) {
                MinecraftServer.LOGGER.warn("File '{}' specified through 'add-plugin' argument is not a file, cannot load a plugin from it!", (Object)file.getAbsolutePath());
                continue;
            }
            if (!file.getName().endsWith(".jar")) {
                MinecraftServer.LOGGER.warn("File '{}' specified through 'add-plugin' argument is not a jar file, cannot load a plugin from it!", (Object)file.getAbsolutePath());
                continue;
            }
            list.add(file);
        }
        return list;
    }

    public void enablePlugins(PluginLoadOrder type) {
        Plugin[] plugins;
        if (type == PluginLoadOrder.STARTUP) {
            this.helpMap.clear();
            this.helpMap.initializeGeneralTopics();
            if (GlobalConfiguration.get().misc.loadPermissionsYmlBeforePlugins) {
                this.loadCustomPermissions();
            }
        }
        for (Plugin plugin : plugins = this.pluginManager.getPlugins()) {
            if (plugin.isEnabled() || plugin.getDescription().getLoad() != type) continue;
            this.enablePlugin(plugin);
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
        Commands dispatcher = this.getHandle().getServer().getCommands();
        for (ServerPlayer player : this.getHandle().players) {
            dispatcher.sendCommands(player);
        }
    }

    private void enablePlugin(Plugin plugin) {
        try {
            List<Permission> perms = plugin.getDescription().getPermissions();
            ArrayList<Permission> permsToLoad = new ArrayList<Permission>();
            for (Permission perm : perms) {
                if (this.paperPluginManager.getPermission(perm.getName()) == null) {
                    permsToLoad.add(perm);
                    continue;
                }
                this.getLogger().log(java.util.logging.Level.WARNING, "Plugin " + plugin.getDescription().getFullName() + " tried to register permission '" + perm.getName() + "' but it's already registered");
            }
            this.paperPluginManager.addPermissions(permsToLoad);
            this.pluginManager.enablePlugin(plugin);
        }
        catch (Throwable ex) {
            Logger.getLogger(CraftServer.class.getName()).log(java.util.logging.Level.SEVERE, ex.getMessage() + " loading " + plugin.getDescription().getFullName() + " (Is it up to date?)", ex);
        }
    }

    @Override
    public String getName() {
        return this.serverName;
    }

    @Override
    public String getVersion() {
        return this.serverVersion + " (MC: " + this.console.getServerVersion() + ")";
    }

    @Override
    public String getBukkitVersion() {
        return this.bukkitVersion;
    }

    @Override
    public String getMinecraftVersion() {
        return this.console.getServerVersion();
    }

    public List<CraftPlayer> getOnlinePlayers() {
        return this.playerView;
    }

    @Override
    @Deprecated
    public org.bukkit.entity.Player getPlayer(String name) {
        Preconditions.checkArgument(name != null, "name cannot be null");
        org.bukkit.entity.Player found = this.getPlayerExact(name);
        if (found != null) {
            return found;
        }
        String lowerName = name.toLowerCase(Locale.ROOT);
        int delta = Integer.MAX_VALUE;
        for (org.bukkit.entity.Player player : this.getOnlinePlayers()) {
            if (!player.getName().toLowerCase(Locale.ROOT).startsWith(lowerName)) continue;
            int curDelta = Math.abs(player.getName().length() - lowerName.length());
            if (curDelta < delta) {
                found = player;
                delta = curDelta;
            }
            if (curDelta != 0) continue;
            break;
        }
        return found;
    }

    @Override
    @Deprecated
    public org.bukkit.entity.Player getPlayerExact(String name) {
        Preconditions.checkArgument(name != null, "name cannot be null");
        ServerPlayer player = this.playerList.getPlayerByName(name);
        return player != null ? player.getBukkitEntity() : null;
    }

    @Override
    public org.bukkit.entity.Player getPlayer(UUID id) {
        Preconditions.checkArgument(id != null, "UUID id cannot be null");
        ServerPlayer player = this.playerList.getPlayer(id);
        if (player != null) {
            return player.getBukkitEntity();
        }
        return null;
    }

    @Override
    @Deprecated
    public List<org.bukkit.entity.Player> matchPlayer(String partialName) {
        Preconditions.checkArgument(partialName != null, "partialName cannot be null");
        ArrayList<org.bukkit.entity.Player> matchedPlayers = new ArrayList<org.bukkit.entity.Player>();
        for (org.bukkit.entity.Player iterPlayer : this.getOnlinePlayers()) {
            String iterPlayerName = iterPlayer.getName();
            if (partialName.equalsIgnoreCase(iterPlayerName)) {
                matchedPlayers.clear();
                matchedPlayers.add(iterPlayer);
                break;
            }
            if (!iterPlayerName.toLowerCase(Locale.ROOT).contains(partialName.toLowerCase(Locale.ROOT))) continue;
            matchedPlayers.add(iterPlayer);
        }
        return matchedPlayers;
    }

    @Override
    public int getMaxPlayers() {
        return this.playerList.getMaxPlayers();
    }

    @Override
    public void setMaxPlayers(int maxPlayers) {
        Preconditions.checkArgument(maxPlayers >= 0, "maxPlayers must be >= 0");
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
        return Collections.unmodifiableList(this.getProperties().initialDataPackConfiguration.getEnabled());
    }

    @Override
    public List<String> getInitialDisabledPacks() {
        return Collections.unmodifiableList(this.getProperties().initialDataPackConfiguration.getDisabled());
    }

    @Override
    public ServerTickManager getServerTickManager() {
        return this.serverTickManager;
    }

    @Override
    public ResourcePack getServerResourcePack() {
        return this.getServer().getServerResourcePack().map(CraftResourcePack::new).orElse(null);
    }

    @Override
    public String getResourcePack() {
        return this.getServer().getServerResourcePack().map(MinecraftServer.ServerResourcePackInfo::url).orElse("");
    }

    @Override
    public String getResourcePackHash() {
        return this.getServer().getServerResourcePack().map(MinecraftServer.ServerResourcePackInfo::hash).orElse("").toUpperCase(Locale.ROOT);
    }

    @Override
    public String getResourcePackPrompt() {
        return this.getServer().getServerResourcePack().map(MinecraftServer.ServerResourcePackInfo::prompt).map(CraftChatMessage::fromComponent).orElse("");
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
    public int getTicksPerSpawns(SpawnCategory spawnCategory) {
        Preconditions.checkArgument(spawnCategory != null, "SpawnCategory cannot be null");
        Preconditions.checkArgument(CraftSpawnCategory.isValidForLimits(spawnCategory), "SpawnCategory.%s are not supported", (Object)spawnCategory);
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
    public boolean dispatchCommand(CommandSender rawSender, String commandLine) {
        Preconditions.checkArgument(rawSender != null, "sender cannot be null");
        Preconditions.checkArgument(commandLine != null, "commandLine cannot be null");
        AsyncCatcher.catchOp("Command Dispatched Async: " + commandLine);
        CommandSourceStack sourceStack = VanillaCommandWrapper.getListener(rawSender);
        String command = StringUtils.normalizeSpace(commandLine.trim());
        Commands commands = this.getHandle().getServer().getCommands();
        CommandDispatcher<CommandSourceStack> dispatcher = commands.getDispatcher();
        ParseResults<CommandSourceStack> results = dispatcher.parse(command, sourceStack);
        CommandSender sender = sourceStack.getBukkitSender();
        String[] args = StringUtils.split(command, ' ');
        Command target = this.commandMap.getCommand(args[0].toLowerCase(Locale.ENGLISH));
        try {
            if (results.getContext().getNodes().isEmpty()) {
                return false;
            }
            Commands.validateParseResults(results);
            commands.performCommand(results, command, true);
            return true;
        }
        catch (CommandException ex) {
            new ServerExceptionEvent(new ServerCommandException(ex, target, sender, args)).callEvent();
            throw ex;
        }
        catch (Throwable ex) {
            String msg = "Unhandled exception executing '" + command + "' in " + String.valueOf(target);
            new ServerExceptionEvent(new ServerCommandException(ex, target, sender, args)).callEvent();
            throw new CommandException(msg, ex);
        }
    }

    /*
     * WARNING - void declaration
     */
    @Override
    public void reload() {
        void var3_8;
        if (LifecycleEventRunner.INSTANCE.blocksPluginReloading()) {
            throw new IllegalStateException("A lifecycle event handler has been registered which makes reloading plugins not possible");
        }
        WatchdogThread.hasStarted = false;
        ++this.reloadCount;
        this.configuration = YamlConfiguration.loadConfiguration(this.getConfigFile());
        this.commandsConfiguration = YamlConfiguration.loadConfiguration(this.getCommandsConfigFile());
        this.console.settings = new DedicatedServerSettings(this.console.options);
        DedicatedServerProperties config = this.console.settings.getProperties();
        this.console.setMotd(config.motd.get());
        this.overrideSpawnLimits();
        this.warningState = Warning.WarningState.value(this.configuration.getString("settings.deprecated-verbose"));
        TicketType.PLUGIN_TYPE_TIMEOUT = this.configuration.getInt("chunk-gc.period-in-ticks");
        this.minimumAPI = ApiVersion.getOrCreateVersion(this.configuration.getString("settings.minimum-api"));
        this.printSaveWarning = false;
        this.console.autosavePeriod = this.configuration.getInt("ticks-per.autosave");
        this.loadIcon();
        this.loadCompatibilities();
        CraftMagicNumbers.INSTANCE.getCommodore().updateReroute(this.activeCompatibilities::contains);
        try {
            this.playerList.getIpBans().load();
        }
        catch (IOException ex) {
            this.logger.log(java.util.logging.Level.WARNING, "Failed to load banned-ips.json, " + ex.getMessage());
        }
        try {
            this.playerList.getBans().load();
        }
        catch (IOException ex) {
            this.logger.log(java.util.logging.Level.WARNING, "Failed to load banned-players.json, " + ex.getMessage());
        }
        SpigotConfig.init((File)this.console.options.valueOf("spigot-settings"));
        this.console.paperConfigurations.reloadConfigs(this.console);
        PurpurConfig.init((File)this.console.options.valueOf("purpur-settings"));
        for (ServerLevel serverLevel : this.console.getAllLevels()) {
            serverLevel.setSpawnSettings(serverLevel.isSpawningMonsters());
            SpawnCategory[] interruptedException = SpawnCategory.values();
            int n = interruptedException.length;
            for (int i = 0; i < n; ++i) {
                SpawnCategory spawnCategory = interruptedException[i];
                if (!CraftSpawnCategory.isValidForLimits(spawnCategory)) continue;
                long ticksPerCategorySpawn = this.getTicksPerSpawns(spawnCategory);
                serverLevel.ticksPerSpawnCategory[spawnCategory.ordinal()] = ticksPerCategorySpawn < 0L ? CraftSpawnCategory.getDefaultTicksPerSpawn(spawnCategory) : ticksPerCategorySpawn;
            }
            serverLevel.spigotConfig.init();
        }
        Plugin[] pluginClone = (Plugin[])this.pluginManager.getPlugins().clone();
        this.commandMap.clearCommands();
        this.pluginManager.clearPlugins();
        for (Plugin plugin : pluginClone) {
            this.entityMetadata.removeAll(plugin);
            this.worldMetadata.removeAll(plugin);
            this.playerMetadata.removeAll(plugin);
        }
        this.reloadData();
        SpigotConfig.registerCommands();
        io.papermc.paper.command.PaperCommands.registerCommands(this.console);
        this.spark.registerCommandBeforePlugins(this);
        this.overrideAllCommandBlockCommands = this.commandsConfiguration.getStringList("command-block-overrides").contains("*");
        this.ignoreVanillaPermissions = this.commandsConfiguration.getBoolean("ignore-vanilla-permissions");
        boolean bl = false;
        while (var3_8 < 50 && this.getScheduler().getActiveWorkers().size() > 0) {
            try {
                Thread.sleep(50L);
            }
            catch (InterruptedException interruptedException) {
                // empty catch block
            }
            ++var3_8;
        }
        List<BukkitWorker> overdueWorkers = this.getScheduler().getActiveWorkers();
        for (BukkitWorker worker : overdueWorkers) {
            Plugin plugin = worker.getOwner();
            this.getLogger().log(java.util.logging.Level.SEVERE, String.format("Nag author(s): '%s' of '%s' about the following: %s", plugin.getDescription().getAuthors(), plugin.getDescription().getFullName(), "This plugin is not properly shutting down its async tasks when it is being reloaded.  This may cause conflicts with the newly loaded version of the plugin"));
            if (!this.console.isDebugging()) continue;
            TraceUtil.dumpTraceForThread(worker.getThread(), "still running");
        }
        PluginInitializerManager.reload(this.console);
        this.loadPlugins();
        this.enablePlugins(PluginLoadOrder.STARTUP);
        this.enablePlugins(PluginLoadOrder.POSTWORLD);
        this.spark.registerCommandAfterPlugins(this);
        if (PluginInitializerManager.instance().pluginRemapper != null) {
            PluginInitializerManager.instance().pluginRemapper.pluginsEnabled();
        }
        PaperCommands.INSTANCE.setValid();
        LifecycleEventRunner.INSTANCE.callReloadableRegistrarEvent(LifecycleEvents.COMMANDS, PaperCommands.INSTANCE, Plugin.class, ReloadableRegistrarEvent.Cause.RELOAD);
        this.helpMap.initializeCommands();
        this.syncCommands();
        new ServerLoadEvent(ServerLoadEvent.LoadType.RELOAD).callEvent();
        WatchdogThread.hasStarted = true;
    }

    public void waitForAsyncTasksShutdown() {
        for (int pollCount = 0; pollCount < 50 && this.getScheduler().getActiveWorkers().size() > 0; ++pollCount) {
            try {
                Thread.sleep(100L);
                continue;
            }
            catch (InterruptedException interruptedException) {
                // empty catch block
            }
        }
        List<BukkitWorker> overdueWorkers = this.getScheduler().getActiveWorkers();
        for (BukkitWorker worker : overdueWorkers) {
            Plugin plugin = worker.getOwner();
            this.getLogger().log(java.util.logging.Level.SEVERE, String.format("Nag author(s): '%s' of '%s' about the following: %s", plugin.getPluginMeta().getAuthors(), plugin.getPluginMeta().getDisplayName(), "This plugin is not properly shutting down its async tasks when it is being shut down. This task may throw errors during the final shutdown logs and might not complete before process dies."));
            if (!this.console.isDebugging()) continue;
            TraceUtil.dumpTraceForThread(worker.getThread(), "still running");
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
            File file = new File(new File("."), "server-icon.png");
            if (file.isFile()) {
                this.icon = CraftServer.loadServerIcon0(file);
            }
        }
        catch (Exception ex) {
            this.getLogger().log(java.util.logging.Level.WARNING, "Couldn't load server icon", ex);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void loadCustomPermissions() {
        Map perms;
        FileInputStream stream;
        File file = new File(this.configuration.getString("settings.permissions-file"));
        try {
            stream = new FileInputStream(file);
        }
        catch (FileNotFoundException ex) {
            try {
                file.createNewFile();
                return;
            }
            catch (Throwable throwable) {
                return;
            }
        }
        try {
            perms = (Map)this.yaml.load(stream);
        }
        catch (MarkedYAMLException ex) {
            this.getLogger().log(java.util.logging.Level.WARNING, "Server permissions file " + String.valueOf(file) + " is not valid YAML: " + ex.toString());
            return;
        }
        catch (Throwable ex) {
            this.getLogger().log(java.util.logging.Level.WARNING, "Server permissions file " + String.valueOf(file) + " is not valid YAML.", ex);
            try {
                stream.close();
            }
            catch (IOException iOException) {
                // empty catch block
            }
            return;
        }
        finally {
            try {
                stream.close();
            }
            catch (IOException iOException) {}
        }
        if (perms == null) {
            this.getLogger().log(java.util.logging.Level.INFO, "Server permissions file " + String.valueOf(file) + " is empty, ignoring it");
            return;
        }
        List<Permission> permsList = Permission.loadPermissions(perms, "Permission node '%s' in " + String.valueOf(file) + " is invalid", Permission.DEFAULT_PERMISSION);
        for (Permission perm : permsList) {
            try {
                this.pluginManager.addPermission(perm);
            }
            catch (IllegalArgumentException ex) {
                this.getLogger().log(java.util.logging.Level.SEVERE, "Permission in " + String.valueOf(file) + " was already defined", ex);
            }
        }
    }

    public String toString() {
        return "CraftServer{serverName=" + this.serverName + ",serverVersion=" + this.serverVersion + ",minecraftVersion=" + this.console.getServerVersion() + "}";
    }

    @Override
    public World createWorld(WorldCreator creator) {
        String levelName;
        PrimaryLevelData primaryLevelData;
        LevelStorageSource.LevelStorageAccess levelStorageAccess;
        Preconditions.checkState(this.console.getAllLevels().iterator().hasNext(), "Cannot create additional worlds on STARTUP");
        Preconditions.checkArgument(creator != null, "WorldCreator cannot be null");
        String name = creator.name();
        ChunkGenerator chunkGenerator = creator.generator();
        BiomeProvider biomeProvider = creator.biomeProvider();
        File folder = new File(this.getWorldContainer(), name);
        World world = this.getWorld(name);
        World worldByKey = this.getWorld(creator.key());
        if (world != null || worldByKey != null) {
            if (world == worldByKey) {
                return world;
            }
            throw new IllegalArgumentException("Cannot create a world with key " + String.valueOf(creator.key()) + " and name " + name + " one (or both) already match a world that exists");
        }
        if (folder.exists()) {
            Preconditions.checkArgument(folder.isDirectory(), "File (%s) exists and isn't a folder", (Object)name);
        }
        if (chunkGenerator == null) {
            chunkGenerator = this.getGenerator(name);
        }
        if (biomeProvider == null) {
            biomeProvider = this.getBiomeProvider(name);
        }
        ResourceKey<LevelStem> actualDimension = switch (creator.environment()) {
            case World.Environment.NORMAL -> LevelStem.OVERWORLD;
            case World.Environment.NETHER -> LevelStem.NETHER;
            case World.Environment.THE_END -> LevelStem.END;
            default -> throw new IllegalArgumentException("Illegal dimension (" + String.valueOf((Object)creator.environment()) + ")");
        };
        try {
            levelStorageAccess = LevelStorageSource.createDefault(this.getWorldContainer().toPath()).validateAndCreateAccess(name, actualDimension);
        }
        catch (IOException | ContentValidationException ex) {
            throw new RuntimeException(ex);
        }
        boolean hardcore = creator.hardcore();
        WorldLoader.DataLoadContext context = this.console.worldLoaderContext;
        RegistryAccess.Frozen registryAccess = context.datapackDimensions();
        HolderLookup.RegistryLookup contextLevelStemRegistry = registryAccess.lookupOrThrow(Registries.LEVEL_STEM);
        Dynamic<?> dataTag = PaperWorldLoader.getLevelData(levelStorageAccess).dataTag();
        if (dataTag != null) {
            LevelDataAndDimensions levelDataAndDimensions = LevelStorageSource.getLevelDataAndDimensions(dataTag, context.dataConfiguration(), (net.minecraft.core.Registry<LevelStem>)contextLevelStemRegistry, context.datapackWorldgen());
            primaryLevelData = (PrimaryLevelData)levelDataAndDimensions.worldData();
            registryAccess = levelDataAndDimensions.dimensions().dimensionsRegistryAccess();
        } else {
            JsonPrimitive prim;
            JsonElement jsonElement;
            WorldOptions worldOptions = new WorldOptions(creator.seed(), creator.generateStructures(), creator.bonusChest());
            JsonObject generatorSettings = GsonHelper.parse(creator.generatorSettings().isEmpty() ? "{}" : creator.generatorSettings());
            String presetName = generatorSettings.has("level-preset") && (jsonElement = generatorSettings.get("level-preset")) instanceof JsonPrimitive && (prim = (JsonPrimitive)jsonElement).isString() ? prim.getAsString() : creator.type().name().toLowerCase(Locale.ROOT);
            DedicatedServerProperties.WorldDimensionData properties = new DedicatedServerProperties.WorldDimensionData(generatorSettings, presetName);
            LevelSettings levelSettings = new LevelSettings(name, GameType.byId(this.getDefaultGameMode().getValue()), hardcore, Difficulty.EASY, false, new GameRules(context.dataConfiguration().enabledFeatures()), context.dataConfiguration());
            WorldDimensions worldDimensions = properties.create(context.datapackWorldgen());
            WorldDimensions.Complete complete = worldDimensions.bake((net.minecraft.core.Registry<LevelStem>)contextLevelStemRegistry);
            Lifecycle lifecycle = complete.lifecycle().add(context.datapackWorldgen().allRegistriesLifecycle());
            primaryLevelData = new PrimaryLevelData(levelSettings, worldOptions, complete.specialWorldProperty(), lifecycle);
            registryAccess = complete.dimensionsRegistryAccess();
        }
        contextLevelStemRegistry = registryAccess.lookupOrThrow(Registries.LEVEL_STEM);
        primaryLevelData.customDimensions = contextLevelStemRegistry;
        primaryLevelData.checkName(name);
        primaryLevelData.setModdedInfo(this.console.getServerModName(), this.console.getModdedStatus().shouldReportAsModified());
        if (this.console.options.has("forceUpgrade")) {
            net.minecraft.server.Main.forceUpgrade(levelStorageAccess, primaryLevelData, DataFixers.getDataFixer(), this.console.options.has("eraseCache"), () -> true, registryAccess, this.console.options.has("recreateRegionFiles"));
        }
        long i = BiomeManager.obfuscateSeed(primaryLevelData.worldGenOptions().seed());
        ImmutableList<WanderingTraderSpawner> list = ImmutableList.of(new PhantomSpawner(), new PatrolSpawner(), new CatSpawner(), new VillageSiege(), new WanderingTraderSpawner(primaryLevelData));
        LevelStem customStem = contextLevelStemRegistry.getValue(actualDimension);
        CraftWorldInfo worldInfo = new CraftWorldInfo(primaryLevelData, levelStorageAccess, creator.environment(), customStem.type().value(), customStem.generator(), this.getHandle().getServer().registryAccess());
        if (biomeProvider == null && chunkGenerator != null) {
            biomeProvider = chunkGenerator.getDefaultBiomeProvider(worldInfo);
        }
        ResourceKey<Level> dimensionKey = name.equals((levelName = this.getServer().getProperties().levelName) + "_nether") ? Level.NETHER : (name.equals(levelName + "_the_end") ? Level.END : ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(creator.key().namespace(), creator.key().value())));
        ServerLevel serverLevel = new ServerLevel(this.console, this.console.executor, levelStorageAccess, primaryLevelData, dimensionKey, customStem, primaryLevelData.isDebugWorld(), i, creator.environment() == World.Environment.NORMAL ? list : ImmutableList.of(), true, this.console.overworld().getRandomSequences(), creator.environment(), chunkGenerator, biomeProvider);
        if (!this.worlds.containsKey(name.toLowerCase(Locale.ROOT))) {
            return null;
        }
        this.console.addLevel(serverLevel);
        this.console.initWorld(serverLevel, primaryLevelData, primaryLevelData.worldGenOptions());
        serverLevel.setSpawnSettings(true);
        this.getServer().prepareLevel(serverLevel);
        return serverLevel.getWorld();
    }

    @Override
    public boolean unloadWorld(String name, boolean save) {
        return this.unloadWorld(this.getWorld(name), save);
    }

    @Override
    public boolean unloadWorld(World world, boolean save) {
        if (!this.tryUnload(world)) {
            return false;
        }
        ServerLevel handle = ((CraftWorld)world).getHandle();
        try {
            if (save) {
                handle.save(null, true, false);
            }
            handle.getChunkSource().close(save);
            FeatureHooks.closeEntityManager(handle, save);
            handle.levelStorageAccess.close();
        }
        catch (Exception ex) {
            this.getLogger().log(java.util.logging.Level.SEVERE, null, ex);
        }
        this.worlds.remove(world.getName().toLowerCase(Locale.ROOT));
        this.console.removeLevel(handle);
        return true;
    }

    @Override
    public CompletableFuture<Boolean> unloadWorldAsync(@NotNull World world, boolean save) {
        return CompletableFuture.supplyAsync(() -> {
            if (!this.getServer().submit(() -> this.tryUnload(world)).join().booleanValue()) {
                return false;
            }
            ServerLevel handle = ((CraftWorld)world).getHandle();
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
                catch (Exception ex) {
                    this.getLogger().log(java.util.logging.Level.SEVERE, null, ex);
                }
                this.worlds.remove(world.getName().toLowerCase(Locale.ENGLISH));
                this.console.removeLevel(handle);
            });
            return true;
        }, MCUtil.ASYNC_EXECUTOR);
    }

    private boolean tryUnload(World world) {
        if (world == null) {
            return false;
        }
        ServerLevel handle = ((CraftWorld)world).getHandle();
        return this.console.getLevel(handle.dimension()) != null && handle.dimension() != Level.OVERWORLD && handle.players().isEmpty() && !handle.inUnloadState && new WorldUnloadEvent(handle.getWorld()).callEvent();
    }

    @Override
    public World getRespawnWorld() {
        return this.console.findRespawnDimension().getWorld();
    }

    @Override
    public void setRespawnWorld(World world) {
        Preconditions.checkArgument(world != null, "world cannot be null");
        this.console.overworld().serverLevelData.respawnDimension = ((CraftWorld)world).getHandle().dimension();
        this.console.updateEffectiveRespawnData();
    }

    public DedicatedServer getServer() {
        return this.console;
    }

    @Override
    public World getWorld(String name) {
        Preconditions.checkArgument(name != null, "name cannot be null");
        return this.worlds.get(name.toLowerCase(Locale.ROOT));
    }

    @Override
    public World getWorld(UUID uid) {
        for (World world : this.worlds.values()) {
            if (!world.getUID().equals(uid)) continue;
            return world;
        }
        return null;
    }

    @Override
    public World getWorld(Key worldKey) {
        ServerLevel level = this.console.getLevel(ResourceKey.create(Registries.DIMENSION, PaperAdventure.asVanilla(worldKey)));
        if (level == null) {
            return null;
        }
        return level.getWorld();
    }

    public void addWorld(World world) {
        if (this.getWorld(world.getUID()) != null) {
            System.out.println("World " + world.getName() + " is a duplicate of another world and has been prevented from loading. Please delete the uid.dat file from " + world.getName() + "'s world directory if you want to be able to load the duplicate world.");
            return;
        }
        this.worlds.put(world.getName().toLowerCase(Locale.ROOT), world);
    }

    @Override
    public WorldBorder createWorldBorder() {
        net.minecraft.world.level.border.WorldBorder border = new net.minecraft.world.level.border.WorldBorder();
        border.setWarningTime(WorldBorder.Settings.DEFAULT.warningTime());
        return new CraftWorldBorder(border);
    }

    @Override
    public Logger getLogger() {
        return this.logger;
    }

    @Override
    public PluginCommand getPluginCommand(String name) {
        Command command = this.commandMap.getCommand(name);
        if (command instanceof PluginCommand) {
            return (PluginCommand)command;
        }
        return null;
    }

    @Override
    public void savePlayers() {
        this.checkSaveState();
        this.playerList.saveAll();
    }

    @Override
    public boolean addRecipe(org.bukkit.inventory.Recipe recipe, boolean resendRecipes) {
        CraftRecipe toAdd;
        if (recipe instanceof CraftRecipe) {
            toAdd = (CraftRecipe)recipe;
        } else if (recipe instanceof ShapedRecipe) {
            toAdd = CraftShapedRecipe.fromBukkitRecipe((ShapedRecipe)recipe);
        } else if (recipe instanceof ShapelessRecipe) {
            toAdd = CraftShapelessRecipe.fromBukkitRecipe((ShapelessRecipe)recipe);
        } else if (recipe instanceof FurnaceRecipe) {
            toAdd = CraftFurnaceRecipe.fromBukkitRecipe((FurnaceRecipe)recipe);
        } else if (recipe instanceof BlastingRecipe) {
            toAdd = CraftBlastingRecipe.fromBukkitRecipe((BlastingRecipe)recipe);
        } else if (recipe instanceof CampfireRecipe) {
            toAdd = CraftCampfireRecipe.fromBukkitRecipe((CampfireRecipe)recipe);
        } else if (recipe instanceof SmokingRecipe) {
            toAdd = CraftSmokingRecipe.fromBukkitRecipe((SmokingRecipe)recipe);
        } else if (recipe instanceof StonecuttingRecipe) {
            toAdd = CraftStonecuttingRecipe.fromBukkitRecipe((StonecuttingRecipe)recipe);
        } else if (recipe instanceof SmithingTransformRecipe) {
            toAdd = CraftSmithingTransformRecipe.fromBukkitRecipe((SmithingTransformRecipe)recipe);
        } else if (recipe instanceof SmithingTrimRecipe) {
            toAdd = CraftSmithingTrimRecipe.fromBukkitRecipe((SmithingTrimRecipe)recipe);
        } else if (recipe instanceof TransmuteRecipe) {
            toAdd = CraftTransmuteRecipe.fromBukkitRecipe((TransmuteRecipe)recipe);
        } else {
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
    public List<org.bukkit.inventory.Recipe> getRecipesFor(ItemStack result) {
        Preconditions.checkArgument(result != null, "ItemStack cannot be null");
        ArrayList<org.bukkit.inventory.Recipe> results = new ArrayList<org.bukkit.inventory.Recipe>();
        Iterator<org.bukkit.inventory.Recipe> iter = this.recipeIterator();
        while (iter.hasNext()) {
            org.bukkit.inventory.Recipe recipe = iter.next();
            ItemStack stack = recipe.getResult();
            if (stack.getType() != result.getType() || result.getDurability() != -1 && result.getDurability() != stack.getDurability()) continue;
            results.add(recipe);
        }
        return results;
    }

    @Override
    public org.bukkit.inventory.Recipe getRecipe(NamespacedKey recipeKey) {
        Preconditions.checkArgument(recipeKey != null, "NamespacedKey recipeKey cannot be null");
        return this.getServer().getRecipeManager().byKey(CraftRecipe.toMinecraft(recipeKey)).map(RecipeHolder::toBukkitRecipe).orElse(null);
    }

    private CraftingContainer createCraftingContainer() {
        AbstractContainerMenu container = new AbstractContainerMenu(this, null, -1){
            private static transient /* synthetic */ String dBotCWegwd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public InventoryView getBukkitView() {
                return null;
            }

            @Override
            public boolean stillValid(Player player) {
                return false;
            }

            @Override
            public net.minecraft.world.item.ItemStack quickMoveStack(Player player, int slot) {
                return net.minecraft.world.item.ItemStack.EMPTY;
            }
        };
        return new TransientCraftingContainer(container, 3, 3);
    }

    @Override
    public org.bukkit.inventory.Recipe getCraftingRecipe(ItemStack[] craftingMatrix, World world) {
        return this.getNMSRecipe(craftingMatrix, this.createCraftingContainer(), (CraftWorld)world).map(RecipeHolder::toBukkitRecipe).orElse(null);
    }

    @Override
    public ItemCraftResult craftItemResult(ItemStack[] craftingMatrix, World world, org.bukkit.entity.Player player) {
        Preconditions.checkArgument(world != null, "world cannot be null");
        Preconditions.checkArgument(player != null, "player cannot be null");
        CraftWorld craftWorld = (CraftWorld)world;
        CraftPlayer craftPlayer = (CraftPlayer)player;
        CraftingMenu container = new CraftingMenu(-1, craftPlayer.getHandle().getInventory());
        TransientCraftingContainer craftingContainer = container.craftSlots;
        ResultContainer craftResult = container.resultSlots;
        Optional<RecipeHolder<CraftingRecipe>> recipe = this.getNMSRecipe(craftingMatrix, craftingContainer, craftWorld);
        net.minecraft.world.item.ItemStack itemstack = net.minecraft.world.item.ItemStack.EMPTY;
        if (recipe.isPresent()) {
            RecipeHolder<CraftingRecipe> recipeCrafting = recipe.get();
            craftingContainer.setCurrentRecipe(recipeCrafting);
            if (craftResult.setRecipeUsed(craftPlayer.getHandle(), recipeCrafting)) {
                itemstack = recipeCrafting.value().assemble(craftingContainer.asCraftInput(), craftWorld.getHandle().registryAccess());
            }
        }
        net.minecraft.world.item.ItemStack result = CraftEventFactory.callPreCraftEvent(craftingContainer, craftResult, itemstack, container.getBukkitView(), recipe.map(RecipeHolder::value).orElse(null) instanceof RepairItemRecipe);
        return this.createItemCraftResult(recipe, CraftItemStack.asBukkitCopy(result), craftingContainer);
    }

    @Override
    public ItemCraftResult craftItemResult(ItemStack[] craftingMatrix, World world) {
        Preconditions.checkArgument(world != null, "world must not be null");
        CraftWorld craftWorld = (CraftWorld)world;
        CraftingContainer craftingContainer = this.createCraftingContainer();
        Optional<RecipeHolder<CraftingRecipe>> recipe = this.getNMSRecipe(craftingMatrix, craftingContainer, craftWorld);
        net.minecraft.world.item.ItemStack itemStack = net.minecraft.world.item.ItemStack.EMPTY;
        if (recipe.isPresent()) {
            itemStack = recipe.get().value().assemble(craftingContainer.asCraftInput(), craftWorld.getHandle().registryAccess());
        }
        return this.createItemCraftResult(recipe, CraftItemStack.asBukkitCopy(itemStack), craftingContainer);
    }

    private CraftItemCraftResult createItemCraftResult(Optional<RecipeHolder<CraftingRecipe>> recipe, ItemStack itemStack, CraftingContainer inventoryCrafting) {
        CraftItemCraftResult craftItemResult = new CraftItemCraftResult(itemStack);
        CraftingInput.Positioned positionedCraftInput = inventoryCrafting.asPositionedCraftInput();
        CraftingInput craftingInput = positionedCraftInput.input();
        recipe.map(holder -> ((CraftingRecipe)holder.value()).getRemainingItems(craftingInput)).ifPresent(remainingItems -> {
            for (int height = 0; height < craftingInput.height(); ++height) {
                for (int width = 0; width < craftingInput.width(); ++width) {
                    int inventorySlot = width + positionedCraftInput.left() + (height + positionedCraftInput.top()) * inventoryCrafting.getWidth();
                    net.minecraft.world.item.ItemStack itemInMenu = inventoryCrafting.getItem(inventorySlot);
                    net.minecraft.world.item.ItemStack remainingItem = (net.minecraft.world.item.ItemStack)remainingItems.get(width + height * craftingInput.width());
                    if (!itemInMenu.isEmpty()) {
                        inventoryCrafting.removeItem(inventorySlot, 1);
                        itemInMenu = inventoryCrafting.getItem(inventorySlot);
                    }
                    if (remainingItem.isEmpty()) continue;
                    if (itemInMenu.isEmpty()) {
                        inventoryCrafting.setItem(inventorySlot, remainingItem);
                        continue;
                    }
                    if (net.minecraft.world.item.ItemStack.isSameItemSameComponents(itemInMenu, remainingItem)) {
                        remainingItem.grow(itemInMenu.getCount());
                        inventoryCrafting.setItem(inventorySlot, remainingItem);
                        continue;
                    }
                    craftItemResult.getOverflowItems().add(CraftItemStack.asBukkitCopy(remainingItem));
                }
            }
        });
        for (int i = 0; i < inventoryCrafting.getContents().size(); ++i) {
            craftItemResult.setResultMatrix(i, CraftItemStack.asBukkitCopy(inventoryCrafting.getItem(i)));
        }
        return craftItemResult;
    }

    private Optional<RecipeHolder<CraftingRecipe>> getNMSRecipe(ItemStack[] craftingMatrix, CraftingContainer inventoryCrafting, CraftWorld world) {
        Preconditions.checkArgument(craftingMatrix != null, "craftingMatrix must not be null");
        Preconditions.checkArgument(craftingMatrix.length == 9, "craftingMatrix must be an array of length 9");
        Preconditions.checkArgument(world != null, "world must not be null");
        for (int i = 0; i < craftingMatrix.length; ++i) {
            inventoryCrafting.setItem(i, CraftItemStack.asNMSCopy(craftingMatrix[i]));
        }
        return this.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, inventoryCrafting.asCraftInput(), world.getHandle());
    }

    @Override
    public Iterator<org.bukkit.inventory.Recipe> recipeIterator() {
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
    public boolean removeRecipe(NamespacedKey recipeKey, boolean resendRecipes) {
        Preconditions.checkArgument(recipeKey != null, "recipeKey == null");
        ResourceKey<Recipe<?>> minecraftKey = CraftRecipe.toMinecraft(recipeKey);
        boolean removed = this.getServer().getRecipeManager().removeRecipe(minecraftKey);
        if (removed) {
            this.playerList.reloadRecipes();
        }
        return removed;
    }

    @Override
    public Map<String, String[]> getCommandAliases() {
        ConfigurationSection section = this.commandsConfiguration.getConfigurationSection("aliases");
        LinkedHashMap<String, String[]> result = new LinkedHashMap<String, String[]>();
        if (section != null) {
            for (String key : section.getKeys(false)) {
                List<String> commands = section.isList(key) ? section.getStringList(key) : ImmutableList.of(section.getString(key));
                result.put(key, commands.toArray(new String[commands.size()]));
            }
        }
        return result;
    }

    @Override
    public Component shutdownMessage() {
        String msg = this.getShutdownMessage();
        return msg != null ? LegacyComponentSerializer.legacySection().deserialize(msg) : null;
    }

    @Override
    @Deprecated
    public String getShutdownMessage() {
        return this.configuration.getString("settings.shutdown-message");
    }

    @Override
    public int getSpawnRadius() {
        return this.getServer().spawnProtectionRadius();
    }

    @Override
    public void setSpawnRadius(int value) {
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

    @Override
    @NotNull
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

    public ChunkGenerator getGenerator(String world) {
        String name;
        ConfigurationSection section = this.configuration.getConfigurationSection("worlds");
        ChunkGenerator result = null;
        if (section != null && (section = section.getConfigurationSection(world)) != null && (name = section.getString("generator")) != null && !name.isEmpty()) {
            String[] split = name.split(":", 2);
            String id = split.length > 1 ? split[1] : null;
            Plugin plugin = this.pluginManager.getPlugin(split[0]);
            if (plugin == null) {
                this.getLogger().severe("Could not set generator for default world '" + world + "': Plugin '" + split[0] + "' does not exist");
            } else if (!plugin.isEnabled()) {
                this.getLogger().severe("Could not set generator for default world '" + world + "': Plugin '" + plugin.getDescription().getFullName() + "' is not enabled yet (is it load:STARTUP?)");
            } else {
                try {
                    result = plugin.getDefaultWorldGenerator(world, id);
                    if (result == null) {
                        this.getLogger().severe("Could not set generator for default world '" + world + "': Plugin '" + plugin.getDescription().getFullName() + "' lacks a default world generator");
                    }
                }
                catch (Throwable t) {
                    plugin.getLogger().log(java.util.logging.Level.SEVERE, "Could not set generator for default world '" + world + "': Plugin '" + plugin.getDescription().getFullName(), t);
                }
            }
        }
        return result;
    }

    public BiomeProvider getBiomeProvider(String world) {
        String name;
        ConfigurationSection section = this.configuration.getConfigurationSection("worlds");
        BiomeProvider result = null;
        if (section != null && (section = section.getConfigurationSection(world)) != null && (name = section.getString("biome-provider")) != null && !name.isEmpty()) {
            String[] split = name.split(":", 2);
            String id = split.length > 1 ? split[1] : null;
            Plugin plugin = this.pluginManager.getPlugin(split[0]);
            if (plugin == null) {
                this.getLogger().severe("Could not set biome provider for default world '" + world + "': Plugin '" + split[0] + "' does not exist");
            } else if (!plugin.isEnabled()) {
                this.getLogger().severe("Could not set biome provider for default world '" + world + "': Plugin '" + plugin.getDescription().getFullName() + "' is not enabled yet (is it load:STARTUP?)");
            } else {
                try {
                    result = plugin.getDefaultBiomeProvider(world, id);
                    if (result == null) {
                        this.getLogger().severe("Could not set biome provider for default world '" + world + "': Plugin '" + plugin.getDescription().getFullName() + "' lacks a default world biome provider");
                    }
                }
                catch (Throwable t) {
                    plugin.getLogger().log(java.util.logging.Level.SEVERE, "Could not set biome provider for default world '" + world + "': Plugin '" + plugin.getDescription().getFullName(), t);
                }
            }
        }
        return result;
    }

    @Override
    public CraftMapView getMap(int id) {
        ServerLevel overworld = this.console.overworld();
        if (overworld == null) {
            return null;
        }
        MapItemSavedData mapData = ((Level)overworld).getMapData(new MapId(id));
        if (mapData == null) {
            return null;
        }
        return mapData.mapView;
    }

    @Override
    public CraftMapView createMap(World world) {
        Preconditions.checkArgument(world != null, "World cannot be null");
        ServerLevel level = ((CraftWorld)world).getHandle();
        BlockPos spawn = level.getLevelData().getRespawnData().pos();
        MapId newId = MapItem.createNewSavedData(level, spawn.getX(), spawn.getZ(), 3, false, false, level.dimension());
        return level.getMapData((MapId)newId).mapView;
    }

    @Override
    public ItemStack createExplorerMap(World world, Location location, StructureType structureType, int radius, boolean findUnexplored) {
        Preconditions.checkArgument(world != null, "World cannot be null");
        Preconditions.checkArgument(structureType != null, "StructureType cannot be null");
        Preconditions.checkArgument(structureType.getMapIcon() != null, "Cannot create explorer maps for StructureType %s", (Object)structureType.getName());
        ServerLevel level = ((CraftWorld)world).getHandle();
        Location structureLocation = world.locateNearestStructure(location, structureType, radius, findUnexplored);
        if (structureLocation == null) {
            throw new IllegalStateException("Could not find a structure for " + String.valueOf(structureType));
        }
        BlockPos structurePos = CraftLocation.toBlockPosition(structureLocation);
        net.minecraft.world.item.ItemStack stack = MapItem.create(level, structurePos.getX(), structurePos.getZ(), MapView.Scale.NORMAL.getValue(), true, true);
        MapItem.renderBiomePreviewMap(level, stack);
        MapItemSavedData.addTargetDecoration(stack, structurePos, "+", CraftMapCursor.CraftType.bukkitToMinecraftHolder(structureType.getMapIcon()));
        return CraftItemStack.asBukkitCopy(stack);
    }

    @Override
    public ItemStack createExplorerMap(World world, Location location, org.bukkit.generator.structure.StructureType structureType, MapCursor.Type mapIcon, int radius, boolean findUnexplored) {
        Preconditions.checkArgument(world != null, "World cannot be null");
        Preconditions.checkArgument(location != null, "Location cannot be null");
        Preconditions.checkArgument(structureType != null, "StructureType cannot be null");
        Preconditions.checkArgument(mapIcon != null, "mapIcon cannot be null");
        ServerLevel level = ((CraftWorld)world).getHandle();
        StructureSearchResult structureSearchResult = world.locateNearestStructure(location, structureType, radius, findUnexplored);
        if (structureSearchResult == null) {
            return null;
        }
        Location structureLocation = structureSearchResult.getLocation();
        BlockPos structurePos = new BlockPos(structureLocation.getBlockX(), structureLocation.getBlockY(), structureLocation.getBlockZ());
        net.minecraft.world.item.ItemStack stack = MapItem.create(level, structurePos.getX(), structurePos.getZ(), MapView.Scale.NORMAL.getValue(), true, true);
        MapItem.renderBiomePreviewMap(level, stack);
        MapItemSavedData.addTargetDecoration(stack, structurePos, "+", CraftMapCursor.CraftType.bukkitToMinecraftHolder(mapIcon));
        return CraftItemStack.asBukkitCopy(stack);
    }

    @Override
    public void shutdown() {
        this.console.halt(false);
    }

    @Override
    public int broadcast(Component message, String permission) {
        HashSet<CommandSender> recipients = new HashSet<CommandSender>();
        for (Permissible permissible : this.getPluginManager().getPermissionSubscriptions(permission)) {
            if (!(permissible instanceof CommandSender) || permissible instanceof BlockCommandSender || !permissible.hasPermission(permission)) continue;
            recipients.add((CommandSender)permissible);
        }
        BroadcastMessageEvent broadcastMessageEvent = new BroadcastMessageEvent(!Bukkit.isPrimaryThread(), message, recipients);
        if (!broadcastMessageEvent.callEvent()) {
            return 0;
        }
        message = broadcastMessageEvent.message();
        for (CommandSender recipient : recipients) {
            recipient.sendMessage(message);
        }
        return recipients.size();
    }

    @Override
    public UUID getPlayerUniqueId(String name) {
        org.bukkit.entity.Player player = Bukkit.getPlayerExact(name);
        if (player != null) {
            return player.getUniqueId();
        }
        NameAndId nameAndId = GlobalConfiguration.get().proxies.isProxyOnlineMode() ? (NameAndId)this.console.services().nameToIdCache().get(name).orElse(null) : NameAndId.createOffline(name);
        return nameAndId != null ? nameAndId.id() : null;
    }

    @Override
    @Deprecated
    public OfflinePlayer getOfflinePlayer(String name) {
        Preconditions.checkArgument(name != null, "name cannot be null");
        Preconditions.checkArgument(!name.isBlank(), "name cannot be empty");
        OfflinePlayer result = this.getPlayerExact(name);
        if (result == null) {
            NameAndId profile = null;
            if (GlobalConfiguration.get().proxies.isProxyOnlineMode()) {
                profile = this.console.services().nameToIdCache().get(name).orElse(null);
            }
            result = profile == null ? this.getOfflinePlayer(NameAndId.createOffline(name)) : this.getOfflinePlayer(profile);
        } else {
            this.offlinePlayers.remove(result.getUniqueId());
        }
        return result;
    }

    @Override
    @Nullable
    public OfflinePlayer getOfflinePlayerIfCached(String name) {
        Preconditions.checkArgument(name != null, "Name cannot be null");
        Preconditions.checkArgument(!name.isEmpty(), "Name cannot be empty");
        OfflinePlayer result = this.getPlayerExact(name);
        if (result == null) {
            NameAndId profile = this.console.services().nameToIdCache().getIfCached(name);
            if (profile != null) {
                result = this.getOfflinePlayer(profile);
            }
        } else {
            this.offlinePlayers.remove(result.getUniqueId());
        }
        return result;
    }

    @Override
    public OfflinePlayer getOfflinePlayer(UUID id) {
        Preconditions.checkArgument(id != null, "UUID id cannot be null");
        OfflinePlayer result = this.getPlayer(id);
        if (result == null) {
            result = this.offlinePlayers.get(id);
            if (result == null) {
                result = new CraftOfflinePlayer(this, new NameAndId(id, ""));
                this.offlinePlayers.put(id, result);
            }
        } else {
            this.offlinePlayers.remove(id);
        }
        return result;
    }

    @Override
    public PlayerProfile createPlayerProfile(UUID uniqueId, String name) {
        return new CraftPlayerProfile(uniqueId, name);
    }

    @Override
    public PlayerProfile createPlayerProfile(UUID uniqueId) {
        return new CraftPlayerProfile(uniqueId, null);
    }

    @Override
    public PlayerProfile createPlayerProfile(String name) {
        return new CraftPlayerProfile(null, name);
    }

    public OfflinePlayer getOfflinePlayer(NameAndId nameAndId) {
        CraftOfflinePlayer player = new CraftOfflinePlayer(this, nameAndId);
        this.offlinePlayers.put(nameAndId.id(), player);
        return player;
    }

    @Override
    public Set<String> getIPBans() {
        return this.playerList.getIpBans().getEntries().stream().map(StoredUserEntry::getUser).collect(Collectors.toSet());
    }

    @Override
    public void banIP(String address) {
        Preconditions.checkArgument(address != null && !address.isBlank(), "Address cannot be null or blank.");
        this.getBanList(BanList.Type.IP).addBan((String)address, (String)null, (Date)null, (String)null);
    }

    @Override
    public void unbanIP(String address) {
        Preconditions.checkArgument(address != null && !address.isBlank(), "Address cannot be null or blank.");
        this.getBanList(BanList.Type.IP).pardon(address);
    }

    @Override
    public void banIP(InetAddress address) {
        Preconditions.checkArgument(address != null, "Address cannot be null.");
        ((CraftIpBanList)this.getBanList(BanList.Type.IP)).addBan(address, (String)null, (Date)null, (String)null);
    }

    @Override
    public void unbanIP(InetAddress address) {
        Preconditions.checkArgument(address != null, "Address cannot be null.");
        ((CraftIpBanList)this.getBanList(BanList.Type.IP)).pardon(address);
    }

    @Override
    public Set<OfflinePlayer> getBannedPlayers() {
        HashSet<OfflinePlayer> result = new HashSet<OfflinePlayer>();
        for (UserBanListEntry entry : this.playerList.getBans().getEntries()) {
            result.add(this.getOfflinePlayer((NameAndId)entry.getUser()));
        }
        return result;
    }

    @Override
    public <T extends BanList<?>> T getBanList(BanList.Type type) {
        Preconditions.checkArgument(type != null, "BanList.Type cannot be null");
        return (T)(switch (type) {
            default -> throw new MatchException(null, null);
            case BanList.Type.IP -> new CraftIpBanList(this.playerList.getIpBans());
            case BanList.Type.PROFILE, BanList.Type.NAME -> new CraftProfileBanList(this.playerList.getBans());
        });
    }

    @Override
    public <B extends BanList<E>, E> B getBanList(BanListType<B> type) {
        Preconditions.checkArgument(type != null, "BanList.BanType cannot be null");
        if (type == BanListType.IP) {
            return (B)new CraftIpBanList(this.playerList.getIpBans());
        }
        if (type == BanListType.PROFILE) {
            return (B)new CraftProfileBanList(this.playerList.getBans());
        }
        throw new IllegalArgumentException("Unknown BanListType: " + String.valueOf(type));
    }

    @Override
    public void setWhitelist(boolean value) {
        this.console.setUsingWhitelist(value);
    }

    @Override
    public boolean isWhitelistEnforced() {
        return this.console.isEnforceWhitelist();
    }

    @Override
    public void setWhitelistEnforced(boolean value) {
        this.console.setEnforceWhitelist(value);
    }

    @Override
    public Set<OfflinePlayer> getWhitelistedPlayers() {
        LinkedHashSet<OfflinePlayer> result = new LinkedHashSet<OfflinePlayer>();
        for (UserWhiteListEntry entry : this.playerList.getWhiteList().getEntries()) {
            result.add(this.getOfflinePlayer((NameAndId)entry.getUser()));
        }
        return result;
    }

    @Override
    public Set<OfflinePlayer> getOperators() {
        HashSet<OfflinePlayer> result = new HashSet<OfflinePlayer>();
        for (ServerOpListEntry entry : this.playerList.getOps().getEntries()) {
            result.add(this.getOfflinePlayer((NameAndId)entry.getUser()));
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
    public void setDefaultGameMode(GameMode mode) {
        Preconditions.checkArgument(mode != null, "GameMode cannot be null");
        for (World world : this.getWorlds()) {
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
    public CommandSender createCommandSender(Consumer<? super Component> feedback) {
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
        PlayerDataStorage storage = this.console.playerDataStorage;
        String[] files = storage.getPlayerDir().list((dir, name) -> name.endsWith(".dat"));
        HashSet<OfflinePlayer> players = new HashSet<OfflinePlayer>();
        for (String file : files) {
            try {
                players.add(this.getOfflinePlayer(UUID.fromString(file.substring(0, file.length() - 4))));
            }
            catch (IllegalArgumentException illegalArgumentException) {
                // empty catch block
            }
        }
        players.addAll(this.getOnlinePlayers());
        return players.toArray(new OfflinePlayer[players.size()]);
    }

    @Override
    public Messenger getMessenger() {
        return this.messenger;
    }

    @Override
    public void sendPluginMessage(Plugin source, String channel, byte[] message) {
        StandardMessenger.validatePluginMessage(this.getMessenger(), source, channel, message);
        for (org.bukkit.entity.Player player : this.getOnlinePlayers()) {
            player.sendPluginMessage(source, channel, message);
        }
    }

    @Override
    public Set<String> getListeningPluginChannels() {
        HashSet<String> result = new HashSet<String>();
        for (org.bukkit.entity.Player player : this.getOnlinePlayers()) {
            result.addAll(player.getListeningPluginChannels());
        }
        return result;
    }

    @Override
    public Inventory createInventory(InventoryHolder owner, InventoryType type) {
        Preconditions.checkArgument(type != null, "InventoryType cannot be null");
        Preconditions.checkArgument(type.isCreatable(), "InventoryType.%s cannot be used to create a inventory", (Object)type);
        return CraftInventoryCreator.INSTANCE.createInventory(owner, type);
    }

    @Override
    public Inventory createInventory(InventoryHolder owner, InventoryType type, Component title) {
        Preconditions.checkArgument(type.isCreatable(), "Cannot open an inventory of type ", (Object)type);
        return CraftInventoryCreator.INSTANCE.createInventory(owner, type, title);
    }

    @Override
    public Inventory createInventory(InventoryHolder owner, InventoryType type, String title) {
        Preconditions.checkArgument(type != null, "InventoryType cannot be null");
        Preconditions.checkArgument(type.isCreatable(), "InventoryType.%s cannot be used to create a inventory", (Object)type);
        Preconditions.checkArgument(title != null, "title cannot be null");
        return CraftInventoryCreator.INSTANCE.createInventory(owner, type, title);
    }

    @Override
    public Inventory createInventory(InventoryHolder owner, int size) throws IllegalArgumentException {
        Preconditions.checkArgument(9 <= size && size <= 54 && size % 9 == 0, "Size for custom inventory must be a multiple of 9 between 9 and 54 slots (got %s)", size);
        return CraftInventoryCreator.INSTANCE.createInventory(owner, size);
    }

    @Override
    public Inventory createInventory(InventoryHolder owner, int size, Component title) throws IllegalArgumentException {
        Preconditions.checkArgument(9 <= size && size <= 54 && size % 9 == 0, "Size for custom inventory must be a multiple of 9 between 9 and 54 slots (got " + size + ")");
        return CraftInventoryCreator.INSTANCE.createInventory(owner, size, title);
    }

    @Override
    public Inventory createInventory(InventoryHolder owner, int size, String title) throws IllegalArgumentException {
        Preconditions.checkArgument(9 <= size && size <= 54 && size % 9 == 0, "Size for custom inventory must be a multiple of 9 between 9 and 54 slots (got %s)", size);
        return CraftInventoryCreator.INSTANCE.createInventory(owner, size, title);
    }

    @Override
    public Merchant createMerchant(Component title) {
        return new CraftMerchantCustom(title == null ? InventoryType.MERCHANT.defaultTitle() : title);
    }

    @Override
    @Deprecated
    public Merchant createMerchant(String title) {
        return new CraftMerchantCustom(title == null ? InventoryType.MERCHANT.getDefaultTitle() : title);
    }

    @Override
    @NotNull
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
    public int getSpawnLimit(SpawnCategory spawnCategory) {
        Preconditions.checkArgument(spawnCategory != null, "SpawnCategory cannot be null");
        Preconditions.checkArgument(CraftSpawnCategory.isValidForLimits(spawnCategory), "SpawnCategory." + String.valueOf((Object)spawnCategory) + " does not have a spawn limit.");
        return this.getSpawnLimitUnsafe(spawnCategory);
    }

    public int getSpawnLimitUnsafe(SpawnCategory spawnCategory) {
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
    public void motd(Component motd) {
        this.console.motd(motd);
    }

    @Override
    public String getMotd() {
        return this.console.getMotd();
    }

    @Override
    public void setMotd(String motd) {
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
    public Criteria getScoreboardCriteria(String name) {
        return CraftCriteria.getFromBukkit(name);
    }

    public void checkSaveState() {
        if (this.printSaveWarning || this.console.autosavePeriod <= 0) {
            return;
        }
        this.printSaveWarning = true;
        this.getLogger().log(java.util.logging.Level.WARNING, "A manual (plugin-induced) save has been detected while server is configured to auto-save. This may affect performance.", this.warningState == Warning.WarningState.ON ? new Throwable() : null);
    }

    @Override
    public CraftIconCache getServerIcon() {
        return this.icon;
    }

    @Override
    public CraftIconCache loadServerIcon(File file) throws Exception {
        Preconditions.checkArgument(file != null, "File cannot be null");
        Preconditions.checkArgument(file.isFile(), "File (%s) is not a valid file", (Object)file);
        return CraftServer.loadServerIcon0(file);
    }

    static CraftIconCache loadServerIcon0(File file) throws Exception {
        return CraftServer.loadServerIcon0(ImageIO.read(file));
    }

    @Override
    public CraftIconCache loadServerIcon(BufferedImage image) throws Exception {
        Preconditions.checkArgument(image != null, "BufferedImage image cannot be null");
        return CraftServer.loadServerIcon0(image);
    }

    static CraftIconCache loadServerIcon0(BufferedImage image) throws Exception {
        Preconditions.checkArgument(image.getWidth() == 64, "BufferedImage must be 64 pixels wide (%s)", image.getWidth());
        Preconditions.checkArgument(image.getHeight() == 64, "BufferedImage must be 64 pixels high (%s)", image.getHeight());
        ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
        ImageIO.write((RenderedImage)image, "PNG", arrayOutputStream);
        return new CraftIconCache(arrayOutputStream.toByteArray());
    }

    @Override
    public void setIdleTimeout(int threshold) {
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
    public void setPauseWhenEmptyTime(int seconds) {
        this.console.setPauseWhenEmptySeconds(seconds);
    }

    @Override
    public ChunkGenerator.ChunkData createChunkData(World world) {
        Preconditions.checkArgument(world != null, "World cannot be null");
        ServerLevel handle = ((CraftWorld)world).getHandle();
        return new OldCraftChunkData(world.getMinHeight(), world.getMaxHeight(), handle.palettedContainerFactory(), world);
    }

    @Override
    public BossBar createBossBar(String title, BarColor color, BarStyle style, BarFlag ... flags) {
        return new CraftBossBar(title, color, style, flags);
    }

    @Override
    public KeyedBossBar createBossBar(NamespacedKey key, String title, BarColor barColor, BarStyle barStyle, BarFlag ... barFlags) {
        Preconditions.checkArgument(key != null, "NamespacedKey key cannot be null");
        Preconditions.checkArgument(barColor != null, "BarColor key cannot be null");
        Preconditions.checkArgument(barStyle != null, "BarStyle key cannot be null");
        CustomBossEvent bossBattleCustom = this.getServer().getCustomBossEvents().create(CraftNamespacedKey.toMinecraft(key), CraftChatMessage.fromString(title, true)[0]);
        CraftKeyedBossbar craftKeyedBossbar = new CraftKeyedBossbar(bossBattleCustom);
        craftKeyedBossbar.setColor(barColor);
        craftKeyedBossbar.setStyle(barStyle);
        for (BarFlag flag : barFlags) {
            if (flag == null) continue;
            craftKeyedBossbar.addFlag(flag);
        }
        return craftKeyedBossbar;
    }

    @Override
    public Iterator<KeyedBossBar> getBossBars() {
        return Iterators.unmodifiableIterator(Iterators.transform(this.getServer().getCustomBossEvents().getEvents().iterator(), CustomBossEvent::getBukkitEntity));
    }

    @Override
    public KeyedBossBar getBossBar(NamespacedKey key) {
        Preconditions.checkArgument(key != null, "key cannot be null");
        CustomBossEvent bossBattleCustom = this.getServer().getCustomBossEvents().get(CraftNamespacedKey.toMinecraft(key));
        return bossBattleCustom == null ? null : bossBattleCustom.getBukkitEntity();
    }

    @Override
    public boolean removeBossBar(NamespacedKey key) {
        Preconditions.checkArgument(key != null, "key cannot be null");
        CustomBossEvents bossBattleCustomData = this.getServer().getCustomBossEvents();
        CustomBossEvent bossBattleCustom = bossBattleCustomData.get(CraftNamespacedKey.toMinecraft(key));
        if (bossBattleCustom != null) {
            bossBattleCustomData.remove(bossBattleCustom);
            return true;
        }
        return false;
    }

    @Override
    public Entity getEntity(UUID uuid) {
        Preconditions.checkArgument(uuid != null, "uuid cannot be null");
        for (ServerLevel world : this.getServer().levelsArray) {
            net.minecraft.world.entity.Entity entity = world.getEntity(uuid);
            if (entity == null) continue;
            return entity.getBukkitEntity();
        }
        return null;
    }

    @Override
    public Advancement getAdvancement(NamespacedKey key) {
        Preconditions.checkArgument(key != null, "key cannot be null");
        AdvancementHolder advancement = this.console.getAdvancements().get(CraftNamespacedKey.toMinecraft(key));
        return advancement == null ? null : advancement.toBukkit();
    }

    @Override
    public Iterator<Advancement> advancementIterator() {
        return Iterators.unmodifiableIterator(Iterators.transform(this.console.getAdvancements().getAllAdvancements().iterator(), AdvancementHolder::toBukkit));
    }

    @Override
    public BlockData createBlockData(Material material) {
        Preconditions.checkArgument(material != null, "Material cannot be null");
        return this.createBlockData(material, (String)null);
    }

    @Override
    public BlockData createBlockData(Material material, Consumer<? super BlockData> consumer) {
        BlockData data = this.createBlockData(material);
        if (consumer != null) {
            consumer.accept(data);
        }
        return data;
    }

    @Override
    public BlockData createBlockData(String data) throws IllegalArgumentException {
        Preconditions.checkArgument(data != null, "data cannot be null");
        return this.createBlockData(null, data);
    }

    @Override
    public BlockData createBlockData(Material material, String data) {
        Preconditions.checkArgument(material != null || data != null, "Must provide one of material or data");
        BlockType type = null;
        if (material != null) {
            type = material.asBlockType();
            Preconditions.checkArgument(type != null, "Provided material must be a block");
        }
        return CraftBlockData.newData(type, data);
    }

    @Override
    public <T extends Keyed> Tag<T> getTag(String registry, NamespacedKey tag, Class<T> clazz) {
        Preconditions.checkArgument(registry != null, "registry cannot be null");
        Preconditions.checkArgument(tag != null, "NamespacedKey tag cannot be null");
        Preconditions.checkArgument(clazz != null, "Class clazz cannot be null");
        Identifier key = CraftNamespacedKey.toMinecraft(tag);
        switch (registry) {
            case "blocks": {
                Preconditions.checkArgument(clazz == Material.class, "Block namespace (%s) must have material type", (Object)clazz.getName());
                TagKey<Block> blockTagKey = TagKey.create(Registries.BLOCK, key);
                if (!BuiltInRegistries.BLOCK.get(blockTagKey).isPresent()) break;
                return new CraftBlockTag((net.minecraft.core.Registry<Block>)BuiltInRegistries.BLOCK, blockTagKey);
            }
            case "items": {
                Preconditions.checkArgument(clazz == Material.class, "Item namespace (%s) must have material type", (Object)clazz.getName());
                TagKey<Item> itemTagKey = TagKey.create(Registries.ITEM, key);
                if (!BuiltInRegistries.ITEM.get(itemTagKey).isPresent()) break;
                return new CraftItemTag((net.minecraft.core.Registry<Item>)BuiltInRegistries.ITEM, itemTagKey);
            }
            case "fluids": {
                Preconditions.checkArgument(clazz == Fluid.class, "Fluid namespace (%s) must have fluid type", (Object)clazz.getName());
                TagKey<net.minecraft.world.level.material.Fluid> fluidTagKey = TagKey.create(Registries.FLUID, key);
                if (!BuiltInRegistries.FLUID.get(fluidTagKey).isPresent()) break;
                return new CraftFluidTag((net.minecraft.core.Registry<net.minecraft.world.level.material.Fluid>)BuiltInRegistries.FLUID, fluidTagKey);
            }
            case "entity_types": {
                Preconditions.checkArgument(clazz == EntityType.class, "Entity type namespace (%s) must have entity type", (Object)clazz.getName());
                TagKey<net.minecraft.world.entity.EntityType<?>> entityTagKey = TagKey.create(Registries.ENTITY_TYPE, key);
                if (!BuiltInRegistries.ENTITY_TYPE.get(entityTagKey).isPresent()) break;
                return new CraftEntityTag((net.minecraft.core.Registry<net.minecraft.world.entity.EntityType<?>>)BuiltInRegistries.ENTITY_TYPE, entityTagKey);
            }
            case "damage_types": {
                Preconditions.checkArgument(clazz == DamageType.class, "Damage type namespace (%s) must have damage type", (Object)clazz.getName());
                TagKey<net.minecraft.world.damagesource.DamageType> damageTagKey = TagKey.create(Registries.DAMAGE_TYPE, key);
                net.minecraft.core.Registry<net.minecraft.world.damagesource.DamageType> damageRegistry = CraftRegistry.getMinecraftRegistry(Registries.DAMAGE_TYPE);
                if (!damageRegistry.get(damageTagKey).isPresent()) break;
                return new CraftDamageTag(damageRegistry, damageTagKey);
            }
            case "game_events": {
                Preconditions.checkArgument(clazz == GameEvent.class, "Game Event namespace must have GameEvent type");
                TagKey<net.minecraft.world.level.gameevent.GameEvent> gameEventTagKey = TagKey.create(Registries.GAME_EVENT, key);
                if (!BuiltInRegistries.GAME_EVENT.get(gameEventTagKey).isPresent()) break;
                return new CraftGameEventTag((net.minecraft.core.Registry<net.minecraft.world.level.gameevent.GameEvent>)BuiltInRegistries.GAME_EVENT, gameEventTagKey);
            }
            default: {
                throw new IllegalArgumentException();
            }
        }
        return null;
    }

    @Override
    public <T extends Keyed> Iterable<Tag<T>> getTags(String registry, Class<T> clazz) {
        Preconditions.checkArgument(registry != null, "registry cannot be null");
        Preconditions.checkArgument(clazz != null, "Class clazz cannot be null");
        switch (registry) {
            case "blocks": {
                Preconditions.checkArgument(clazz == Material.class, "Block namespace (%s) must have material type", (Object)clazz.getName());
                DefaultedRegistry<Block> blockTags = BuiltInRegistries.BLOCK;
                return blockTags.getTags().map(pair -> new CraftBlockTag((net.minecraft.core.Registry<Block>)blockTags, pair.key())).collect(ImmutableList.toImmutableList());
            }
            case "items": {
                Preconditions.checkArgument(clazz == Material.class, "Item namespace (%s) must have material type", (Object)clazz.getName());
                DefaultedRegistry<Item> itemTags = BuiltInRegistries.ITEM;
                return itemTags.getTags().map(pair -> new CraftItemTag((net.minecraft.core.Registry<Item>)itemTags, pair.key())).collect(ImmutableList.toImmutableList());
            }
            case "fluids": {
                Preconditions.checkArgument(clazz == Fluid.class, "Fluid namespace (%s) must have fluid type", (Object)clazz.getName());
                DefaultedRegistry<net.minecraft.world.level.material.Fluid> fluidTags = BuiltInRegistries.FLUID;
                return fluidTags.getTags().map(pair -> new CraftFluidTag((net.minecraft.core.Registry<net.minecraft.world.level.material.Fluid>)fluidTags, pair.key())).collect(ImmutableList.toImmutableList());
            }
            case "entity_types": {
                Preconditions.checkArgument(clazz == EntityType.class, "Entity type namespace (%s) must have entity type", (Object)clazz.getName());
                DefaultedRegistry<net.minecraft.world.entity.EntityType<?>> entityTags = BuiltInRegistries.ENTITY_TYPE;
                return entityTags.getTags().map(pair -> new CraftEntityTag((net.minecraft.core.Registry<net.minecraft.world.entity.EntityType<?>>)entityTags, pair.key())).collect(ImmutableList.toImmutableList());
            }
            case "damage_types": {
                Preconditions.checkArgument(clazz == DamageType.class, "Damage type namespace (%s) must have damage type", (Object)clazz.getName());
                net.minecraft.core.Registry<net.minecraft.world.damagesource.DamageType> damageTags = CraftRegistry.getMinecraftRegistry(Registries.DAMAGE_TYPE);
                return damageTags.getTags().map(pair -> new CraftDamageTag(damageTags, pair.key())).collect(ImmutableList.toImmutableList());
            }
            case "game_events": {
                Preconditions.checkArgument(clazz == GameEvent.class);
                DefaultedRegistry<net.minecraft.world.level.gameevent.GameEvent> gameEvents = BuiltInRegistries.GAME_EVENT;
                return gameEvents.getTags().map(pair -> new CraftGameEventTag((net.minecraft.core.Registry<net.minecraft.world.level.gameevent.GameEvent>)gameEvents, pair.key())).collect(ImmutableList.toImmutableList());
            }
        }
        throw new IllegalArgumentException();
    }

    @Override
    public LootTable getLootTable(NamespacedKey key) {
        Preconditions.checkArgument(key != null, "NamespacedKey key cannot be null");
        ReloadableServerRegistries.Holder registry = this.getServer().reloadableRegistries();
        return registry.lookup().lookup(Registries.LOOT_TABLE).flatMap(lookup -> lookup.get(CraftLootTable.bukkitKeyToMinecraft(key))).map(holder -> new CraftLootTable(key, (net.minecraft.world.level.storage.loot.LootTable)holder.value())).orElse(null);
    }

    @Override
    public List<Entity> selectEntities(CommandSender sender, String selector) {
        List<? extends net.minecraft.world.entity.Entity> entities;
        Preconditions.checkArgument(selector != null, "selector cannot be null");
        Preconditions.checkArgument(sender != null, "CommandSender sender cannot be null");
        EntityArgument arg = EntityArgument.entities();
        try {
            StringReader reader = new StringReader(selector);
            entities = arg.parse(reader, true, true).findEntities(VanillaCommandWrapper.getListener(sender));
            Preconditions.checkArgument(!reader.canRead(), "Spurious trailing data in selector: %s", (Object)selector);
        }
        catch (CommandSyntaxException ex) {
            throw new IllegalArgumentException("Could not parse selector: " + selector, ex);
        }
        return new ArrayList<Entity>(Lists.transform(entities, net.minecraft.world.entity.Entity::getBukkitEntity));
    }

    @Override
    public StructureManager getStructureManager() {
        return this.structureManager;
    }

    @Override
    public <T extends Keyed> Registry<T> getRegistry(Class<T> aClass) {
        return RegistryAccess.registryAccess().getRegistry(aClass);
    }

    @Override
    @Deprecated
    public UnsafeValues getUnsafe() {
        return CraftMagicNumbers.INSTANCE;
    }

    @Override
    public long[] getTickTimes() {
        TickData.MSPTData reportData = this.getServer().getMSPTData5s();
        return reportData == null ? new long[]{} : (long[])reportData.rawData().clone();
    }

    @Override
    public double getAverageTickTime() {
        TickData.MSPTData reportData = this.getServer().getMSPTData5s();
        return reportData == null ? 0.0 : reportData.avg();
    }

    @Override
    public Server.Spigot spigot() {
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
    public void playSound(Sound sound) {
        if (sound.seed().isEmpty()) {
            AsyncCatcher.catchOp("play sound; cannot generate seed with world random");
        }
        long seed = sound.seed().orElseGet(this.console.overworld().getRandom()::nextLong);
        for (ServerPlayer player : this.playerList.getPlayers()) {
            player.connection.send(PaperAdventure.asSoundPacket(sound, player.getX(), player.getY(), player.getZ(), seed, null));
        }
    }

    @Override
    public void playSound(Sound sound, double x, double y, double z) {
        AsyncCatcher.catchOp("play sound");
        PaperAdventure.asSoundPacket(sound, x, y, z, sound.seed().orElseGet(this.console.overworld().getRandom()::nextLong), this.playSound0(x, y, z, this.console.getAllLevels()));
    }

    @Override
    public void playSound(Sound sound, Sound.Emitter emitter) {
        if (sound.seed().isEmpty()) {
            AsyncCatcher.catchOp("play sound; cannot generate seed with world random");
        }
        long seed = sound.seed().orElseGet(this.console.overworld().getRandom()::nextLong);
        if (emitter == Sound.Emitter.self()) {
            for (ServerPlayer player : this.playerList.getPlayers()) {
                player.connection.send(PaperAdventure.asSoundPacket(sound, player, seed, null));
            }
        } else if (emitter instanceof CraftEntity) {
            CraftEntity craftEntity = (CraftEntity)emitter;
            AsyncCatcher.catchOp("play sound; cannot use entity emitter");
            net.minecraft.world.entity.Entity entity = craftEntity.getHandle();
            PaperAdventure.asSoundPacket(sound, entity, seed, this.playSound0(entity.getX(), entity.getY(), entity.getZ(), List.of((ServerLevel)entity.level())));
        } else {
            throw new IllegalArgumentException("Sound emitter must be an Entity or self(), but was: " + String.valueOf(emitter));
        }
    }

    private BiConsumer<Packet<?>, Float> playSound0(double x, double y, double z, Iterable<ServerLevel> levels) {
        return (packet, distance) -> {
            for (ServerLevel level : levels) {
                level.getServer().getPlayerList().broadcast(null, x, y, z, distance.floatValue(), level.dimension(), (Packet<?>)packet);
            }
        };
    }

    public static Path dumpHeap(Path dir, String name) {
        try {
            Path file;
            Files.createDirectories(dir, new FileAttribute[0]);
            MBeanServer server = ManagementFactory.getPlatformMBeanServer();
            try {
                Class<?> clazz = Class.forName("openj9.lang.management.OpenJ9DiagnosticsMXBean");
                Object openj9Mbean = ManagementFactory.newPlatformMXBeanProxy(server, "openj9.lang.management:type=OpenJ9Diagnostics", clazz);
                Method m = clazz.getMethod("triggerDumpToFile", String.class, String.class);
                file = dir.resolve(name + ".phd");
                m.invoke(openj9Mbean, "heap", file.toString());
            }
            catch (ClassNotFoundException e) {
                Class<?> clazz = Class.forName("com.sun.management.HotSpotDiagnosticMXBean");
                Object hotspotMBean = ManagementFactory.newPlatformMXBeanProxy(server, "com.sun.management:type=HotSpotDiagnostic", clazz);
                Method m = clazz.getMethod("dumpHeap", String.class, Boolean.TYPE);
                file = dir.resolve(name + ".hprof");
                m.invoke(hotspotMBean, file.toString(), true);
            }
            return file;
        }
        catch (Throwable t) {
            Bukkit.getLogger().log(java.util.logging.Level.SEVERE, "Could not write heap", t);
            return null;
        }
    }

    @Override
    public Iterable<? extends Audience> audiences() {
        if (this.adventure$audiences == null) {
            this.adventure$audiences = Iterables.concat(Collections.singleton(this.getConsoleSender()), this.getOnlinePlayers());
        }
        return this.adventure$audiences;
    }

    @Override
    public void reloadPermissions() {
        this.pluginManager.clearPermissions();
        if (GlobalConfiguration.get().misc.loadPermissionsYmlBeforePlugins) {
            this.loadCustomPermissions();
        }
        for (Plugin plugin : this.pluginManager.getPlugins()) {
            for (Permission perm : plugin.getDescription().getPermissions()) {
                try {
                    this.pluginManager.addPermission(perm);
                }
                catch (IllegalArgumentException ex) {
                    this.getLogger().log(java.util.logging.Level.WARNING, "Plugin " + plugin.getDescription().getFullName() + " tried to register permission '" + perm.getName() + "' but it's already registered", ex);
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
        Set removals = this.getCommandAliases().keySet().stream().map(key -> key.toLowerCase(Locale.ENGLISH)).collect(Collectors.toSet());
        this.getCommandMap().getKnownCommands().keySet().removeIf(removals::contains);
        File file = this.getCommandsConfigFile();
        try {
            this.commandsConfiguration.load(file);
        }
        catch (FileNotFoundException ex) {
            return false;
        }
        catch (IOException | InvalidConfigurationException ex) {
            Bukkit.getLogger().log(java.util.logging.Level.SEVERE, "Cannot load " + String.valueOf(file), ex);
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
    public com.destroystokyo.paper.profile.PlayerProfile createProfile(@NotNull UUID uuid) {
        return this.createProfile(uuid, null);
    }

    @Override
    public com.destroystokyo.paper.profile.PlayerProfile createProfile(@NotNull String name) {
        return this.createProfile(null, name);
    }

    @Override
    public com.destroystokyo.paper.profile.PlayerProfile createProfile(@Nullable UUID uuid, @Nullable String name) {
        org.bukkit.entity.Player player;
        org.bukkit.entity.Player player2 = uuid != null ? Bukkit.getPlayer(uuid) : (player = name != null ? Bukkit.getPlayerExact(name) : null);
        if (player != null) {
            return new com.destroystokyo.paper.profile.CraftPlayerProfile((CraftPlayer)player);
        }
        return new com.destroystokyo.paper.profile.CraftPlayerProfile(uuid, name);
    }

    @Override
    public com.destroystokyo.paper.profile.PlayerProfile createProfileExact(@Nullable UUID uuid, @Nullable String name) {
        org.bukkit.entity.Player player;
        org.bukkit.entity.Player player2 = uuid != null ? Bukkit.getPlayer(uuid) : (player = name != null ? Bukkit.getPlayerExact(name) : null);
        if (player == null) {
            return new com.destroystokyo.paper.profile.CraftPlayerProfile(uuid, name);
        }
        if (Objects.equals(uuid, player.getUniqueId()) && Objects.equals(name, player.getName())) {
            return new com.destroystokyo.paper.profile.CraftPlayerProfile((CraftPlayer)player);
        }
        com.destroystokyo.paper.profile.CraftPlayerProfile profile = new com.destroystokyo.paper.profile.CraftPlayerProfile(uuid, name);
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
    public void allowPausing(Plugin plugin, boolean value) {
        this.console.addPluginAllowingSleep(plugin.getName(), value);
    }

    @Override
    public void registerPlayerLocaleFunction(BiFunction<CommandSender, LocaleFormatOptions<?>, PlayerLocale<?>> function) {
        this.playerLocaleFunction = function;
    }

    @Override
    public BiFunction<CommandSender, LocaleFormatOptions<?>, PlayerLocale<?>> getPlayerLocaleFunction() {
        return this.playerLocaleFunction;
    }

    @Override
    @NotNull
    public List<EnchantmentOffer> getPredictedEnchantments(@Nullable org.bukkit.entity.Player player, @NotNull ItemStack item, int cost) {
        ServerLevel world = player != null ? ((CraftPlayer)player).getHandle().level() : ((CraftWorld)this.worlds.values().stream().findFirst().orElseThrow()).getHandle();
        net.minecraft.core.RegistryAccess registryManager = world.registryAccess();
        long seed = player != null ? (long)(((CraftPlayer)player).getHandle().getEnchantmentSeed() + 2) : ThreadLocalRandom.current().nextLong();
        RandomSource rand = RandomSource.create(seed);
        net.minecraft.world.item.ItemStack nmsItem = net.minecraft.world.item.ItemStack.fromBukkitCopy(item);
        List<EnchantmentInstance> list = this.getEnchantmentList(rand, registryManager, nmsItem, cost);
        IdMap registry = world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).asHolderIdMap();
        ArrayList<EnchantmentOffer> offers = new ArrayList<EnchantmentOffer>();
        for (EnchantmentInstance ei : list) {
            offers.add(new EnchantmentOffer(CraftEnchantment.minecraftHolderToBukkit(ei.enchantment()), ei.level(), cost));
        }
        return offers;
    }

    private List<EnchantmentInstance> getEnchantmentList(RandomSource rand, net.minecraft.core.RegistryAccess registryManager, net.minecraft.world.item.ItemStack stack, int level) {
        Optional<HolderSet.Named<Enchantment>> optional = registryManager.lookupOrThrow(Registries.ENCHANTMENT).get(EnchantmentTags.IN_ENCHANTING_TABLE);
        if (optional.isEmpty()) {
            return List.of();
        }
        List<EnchantmentInstance> list = EnchantmentHelper.selectEnchantment(rand, stack, level, optional.get().stream());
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

