package com.universeprojects.config;

import com.google.common.base.Throwables;
import com.universeprojects.simd.SIMDDetection;
import com.universeprojects.util.netty.NettyTransportType;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class UniverseConfig {
   private static File CONFIG_FILE;
   private static final String HEADER = "The main configuration file for UniverseSpigot.\n";
   public static YamlConfiguration config;
   public static YamlConfiguration oldConfig;
   static int version;
   @NotNull
   private final String level;
   public static boolean isMythicMobsEnabled;
   public static boolean isProtocolLibEnabled;
   public static boolean isFartherViewDistanceEnabled;
   public static boolean isMyPetEnabled;
   public static boolean allowAsynchronousEventCalls = false;
   public static final int NOT_CONFIGURED_MIN_Y_LEVEL = -65;
   public static final int NOT_CONFIGURED_MAX_Y_LEVEL = 321;
   public static boolean LEYMOOO_BUNDLE_PATCH = Boolean.getBoolean("universespigot.leymooo-bundle-patch");
   public static boolean isReload;
   @Configurable(fullPath = "asynchronous.tracker", shouldSkip = "true", rec = "true", label = "enabled", comment = "Enables Asynchronous Entity Tracker.")
   public static boolean enableAsynchronousTracker = false;
   @Configurable(
      fullPath = "asynchronous.pathfinding",
      shouldSkip = "true",
      rec = "true",
      label = "enabled",
      comment = "Enables Asynchronous Entity Pathfinder."
   )
   public static boolean enableAsynchronousPathfinding = false;
   @Configurable(
      fullPath = "asynchronous.pathfinding",
      shouldSkip = "true",
      label = "threads",
      comment = "Configure the maximum amount of threads for pathfinding.\n0 = available processor / 4."
   )
   public static int asynchronousPathfindingThreads = 2;
   @Configurable(
      fullPath = "asynchronous.chunks-sending",
      shouldSkip = "true",
      rec = "true",
      label = "enabled",
      comment = "Optimizes chunk packet sending through multiples threads."
   )
   public static boolean enableAsynchronousChunkSending = false;
   @Configurable(
      fullPath = "asynchronous.mob-spawning",
      shouldSkip = "true",
      rec = "true",
      label = "enabled",
      comment = "Optimizes mob spawning through multiples threads."
   )
   public static boolean enableAsynchronousMobSpawning = false;
   @Configurable(fullPath = "asynchronous.world-ticking", shouldSkip = "true", label = "enabled", comment = "Spreads world ticking to multiple threads.")
   public static boolean enableParallelWorldTicking = false;
   @Configurable(
      fullPath = "asynchronous.world-ticking",
      shouldSkip = "true",
      label = "threads",
      rec = "The amount of worlds in the server",
      comment = "Configure the maximum amount of threads for world-ticking."
   )
   public static int parallelWorldTickingThreads = 6;
   @Configurable(
      fullPath = "asynchronous.data-saving",
      shouldSkip = "true",
      rec = "true",
      label = "enabled",
      comment = "Optimizes world/player data saving through multiple threads."
   )
   public static boolean enableAsynchronousDataSaving = false;
   @Configurable(
      fullPath = "asynchronous.inventory-updates",
      shouldSkip = "true",
      rec = "false",
      label = "enabled",
      comment = "Optimizes inventory updates through multiple threads."
   )
   public static boolean enableAsynchronousInventoryUpdates = false;
   @Configurable(
      fullPath = "asynchronous.packet-sending",
      shouldSkip = "true",
      rec = "false",
      label = "enabled",
      comment = "Optimizes packet sending through multiple threads."
   )
   public static boolean enableAsynchronousPacketSending = false;
   @Configurable(fullPath = "behavior", comment = "Disables the usage of books.")
   public static boolean disableBooks = false;
   @Configurable(fullPath = "behavior", comment = "Disables block ticking.")
   public static boolean disableBlockTicking = false;
   @Configurable(fullPath = "behavior", comment = "Disables block events (i.e piston pushing).")
   public static boolean disableBlockEvents = false;
   @Configurable(fullPath = "behavior", comment = "Disables fluid ticking.")
   public static boolean disableFluidTicking = false;
   @Configurable(fullPath = "behavior", comment = "Disables chunk ticking.")
   public static boolean disableChunkTicking = false;
   @Configurable(fullPath = "behavior", comment = "Disables item enchantment ticking.")
   public static boolean disableEnchantmentTicking = false;
   @Configurable(fullPath = "behavior", comment = "Disables block survival checks (i.e cactus wont break by nearby blocks).")
   public static boolean disableBlockSurvivalChecks = false;
   @Configurable(fullPath = "behavior", comment = "Prevents cactus flowers from growing.")
   public static boolean disableCactusFlowerGrow = false;
   @Configurable(fullPath = "behavior", comment = "Removes players from being listed on tablist by default.")
   public static boolean removePlayersFromTabList = false;
   @Configurable(fullPath = "behavior", comment = "Uses an alternative system to Paper KeepAlive that doesn't kick the player by packet order.")
   public static boolean alternativeKeepAlive = false;
   @Configurable(fullPath = "behavior", comment = "Disables minecraft locator bar system.")
   public static boolean disableLocatorBar = false;
   @Configurable(fullPath = "behavior", comment = "Prevents sensitive mobs to water from getting damage.")
   public static boolean disableMobWaterSensitivity = false;
   @Configurable(fullPath = "behavior", comment = "Makes wind charges entities ignore the EXPLOSION_KNOCKBACK_RESISTANCE attribute.")
   public static boolean windChargesIgnoreExplosionKnockbackResistanceAttribute = false;
   @Configurable(fullPath = "behavior", comment = "Cancels projectile hits when the hit event is cancelled.")
   public static boolean cancelProjectileHitsWhenEventIsCancelled = false;
   @Configurable(fullPath = "behavior", comment = "Retains player motions when a relative teleport happens.")
   public static boolean retainPlayerMotionOnRelativeTeleports = false;
   @Configurable(fullPath = "behavior", comment = "Removes the inaccuracy on projectile movement.")
   public static boolean alwaysAccurateProjectiles = false;
   @Configurable(fullPath = "behavior", comment = "Disables 1.21.6 projectile margin expansion logic.")
   public static boolean disableProjectileMarginExpansion = false;
   @Configurable(fullPath = "behavior", comment = "Allows the Bukkit API to teleport entities with passengers.")
   public static boolean allowTeleportationWithPassengers = false;
   @Configurable(fullPath = "behavior", comment = "Prevents worlds from setting the player initial spawn point.")
   public static boolean disableInitialWorldSpawn = false;
   @Configurable(fullPath = "behavior", comment = "Disables world data saving.")
   public static boolean disableWorldDataSaving = false;
   @Configurable(fullPath = "behavior", comment = "Disables Minecraft Chat Signing to prevent player reporting")
   public static boolean disableChatReporting = false;
   @Configurable(fullPath = "behavior", comment = "Disables entity portal tick handling (Affects players).")
   public static boolean disablePortalHandling = false;
   @Configurable(fullPath = "behavior", comment = "Disables Spigot Activation Range System.")
   public static boolean disableActivationRange = false;
   @Configurable(fullPath = "behavior", comment = "Disables entity AI. Acts like Spigot's nerfSpawnerMobs but for all mobs.")
   public static boolean disableEntityAI = false;
   @Configurable(fullPath = "behavior", comment = "Disables entity brain.")
   public static boolean disableEntityBrain = false;
   @Configurable(fullPath = "behavior", comment = "Disables entity collisions.")
   public static boolean disableEntityCollisions = false;
   @Configurable(fullPath = "behavior", comment = "Disables turtle helmet ticking (Effects won't work).")
   public static boolean disableTurtleHelmetTicking = false;
   @Configurable(fullPath = "behavior", comment = "Makes items on death no longer spread far away from the death location.")
   public static boolean oldDeathItemDropBehavior = false;
   @Configurable(fullPath = "behavior", comment = "Reverts food regeneration to 1.8 version.")
   public static boolean revertFoodRegeneration = false;
   @Configurable(fullPath = "behavior", comment = "Makes the speed of cooking configurable")
   public static double cookSpeedMultiplier = 1.0;
   @Configurable(fullPath = "behavior", comment = "Makes entities only pushable by players.")
   public static boolean onlyPlayersPushEntities = false;
   @Configurable(fullPath = "behavior", comment = "Disables entity suffocation check.")
   public static boolean disableEntitySuffocationCheck = false;
   @Configurable(fullPath = "behavior", comment = "Disables entity world border damage check.")
   public static boolean disableEntityWorldBorderDamageCheck = false;
   @Configurable(fullPath = "behavior", comment = "Disables lava from catching others blocks on fire.")
   public static boolean disableLavaCatchesBlocksOnFire = false;
   @Configurable(fullPath = "behavior", comment = "Disables leaf decay.")
   public static boolean disableLeafDecay = false;
   @Configurable(fullPath = "behavior", comment = "Disables inside checks for big dripleaf block.")
   public static boolean disableDripLeafInsideCheck = false;
   @Configurable(fullPath = "behavior", comment = "Allows chests to open when solid block above.")
   public static boolean openChestWithBlockOnTop = false;
   @Configurable(fullPath = "behavior", comment = "Disables ender dragon respawning logic by ender crystals.")
   public static boolean disableEndCrystalRespawn = false;
   @Configurable(fullPath = "behavior", comment = "Disables ender dragon fight ticking.")
   public static boolean disableDragonFightTicking = false;
   @Configurable(fullPath = "behavior", comment = "Prevents warden player tracking.")
   public static boolean disableWardenSpawnTracking = false;
   @Configurable(fullPath = "behavior", comment = "Disables player sleep announcing.")
   public static boolean disableSleepAnnounceStatus = false;
   @Configurable(fullPath = "behavior", comment = "Disables player statistic updates.")
   public static boolean disablePlayerStats = false;
   @Configurable(fullPath = "behavior", comment = "Disables world weather cycle.")
   public static boolean disableWeatherCycle = false;
   @Configurable(fullPath = "behavior", comment = "Disables world sky brightness updates.")
   public static boolean disableSkyBrightnessUpdates = false;
   @Configurable(fullPath = "behavior", comment = "Disables dolphin treasure search goals.")
   public static boolean disableDolphinTreasureGoal = false;
   @Configurable(fullPath = "behavior", comment = "Makes entity tracking use the initial entity range.")
   public static boolean useInitialEntityTrackingRange = false;
   @Configurable(fullPath = "behavior.structures", comment = "Disables trial chambers structure generation.")
   public static boolean disableTrialChambersGeneration = false;
   @Configurable(fullPath = "behavior.structures", comment = "Disables ancient debris structure generation.")
   public static boolean disableAncientDebrisGeneration = false;
   @Configurable(fullPath = "behavior.structures", comment = "Allows controlling the minimum y level for mineshaft structures.")
   public static int mineshaftMinYLevel = -65;
   @Configurable(fullPath = "behavior.structures", comment = "Allows controlling the minimum y level for stronghold structures.")
   public static int strongholdMinYLevel = -65;
   @Configurable(fullPath = "behavior.structures", comment = "Allows controlling the maximum y level for stronghold structures.")
   public static int strongholdMaxYLevel = 321;
   @Configurable(fullPath = "behavior.effects.strength", comment = "Modifies the default strength effect base modifier.")
   public static double strengthBaseModifier = 3.0;
   @Configurable(fullPath = "behavior.effects.speed", comment = "Modifies the default speed effect base modifier.")
   public static double speedBaseModifier = 0.2;
   @Configurable(fullPath = "behavior.effects.speed", comment = "Modifies the speed incremental modifier (Requires useSwiftnessCurveAlgorithm).")
   public static double speedIncrementalModifier = 0.1;
   @Configurable(fullPath = "behavior.effects.speed", comment = "Uses a swiftness curve algorithm to calculate speed effect modifiers.")
   public static boolean useSwiftnessCurveAlgorithm = false;
   @Configurable(
      fullPath = "behavior.effects.regeneration",
      comment = "Uses a custom regeneration algorithm that allows configuring the regeneration 1 tick rate."
   )
   public static boolean useCustomRegenerationAlgorithm = false;
   @Configurable(
      fullPath = "behavior.effects.regeneration",
      comment = "Configures the regeneration effect tick rate when using the custom regeneration algorithm."
   )
   public static int goldenAppleRegenTicks = 100;
   @Configurable(
      fullPath = "behavior.effects.regeneration",
      comment = "Configures the regeneration amplifier when using the custom regeneration algorithm for enchanted golden apples."
   )
   public static int goldenAppleRegenAmplifier = 1;
   @Configurable(
      fullPath = "behavior.effects.regeneration",
      comment = "Configures the regeneration effect tick rate when using the custom regeneration algorithm."
   )
   public static int regenerationHealTicks = 50;
   @Configurable(fullPath = "behavior.player", comment = "Disables player swimming pose.")
   public static boolean disableSwimmingPose = false;
   @Configurable(fullPath = "behavior.player", comment = "Disables pose collision checks and always use the player's desired pose")
   public static boolean disablePlayerPoseCollisionCheck = false;
   @Configurable(
      fullPath = "behavior.projectile-hit-box",
      label = "entities",
      comment = "Specify which projectile entities should have an alternative hit bounding box.\nSupported Format: `EntityType;X;Y;Z`\n- EntityType: the registry ID of the entity (e.g., minecraft:arrow)\n- X/Y/Z: inflation applied to the bounding box along each axis"
   )
   public static List<String> projectileHitBox = Collections.singletonList("EXAMPLE;0.67;0.3;0.67");
   @Configurable(fullPath = "behavior.disable-goals", label = "entities", comment = "Specify which entities should have their goals disabled.")
   public static List<String> entityDisabledGoals = Collections.singletonList("EXAMPLE");
   @Configurable(
      fullPath = "behavior.disable-default-equipment-population",
      label = "entities",
      comment = "Specify which entities should have their default equipment slot population disabled."
   )
   public static List<String> entityDisabledEquipmentPopulation = Collections.singletonList("EXAMPLE");
   @Configurable(fullPath = "behavior.load-chunks", label = "entities", comment = "Specify which entities should load chunks when moving.")
   public static List<String> entityLoadChunks = Collections.singletonList("EXAMPLE");
   @Configurable(fullPath = "behavior.water-sensitive", label = "entities", comment = "Specify which entities should take damage from water.")
   public static List<String> entityWaterSensitive = Collections.singletonList("EXAMPLE");
   @Configurable(
      fullPath = "behavior",
      label = "entity-update-interval",
      comment = "Specify the entity tracking update interval of entities. Supported format: `EntityType:Number`."
   )
   public static List<String> entityUpdateInterval = Collections.singletonList("PLAYER:2");
   @Configurable(
      fullPath = "behavior",
      label = "entity-tracking-range",
      comment = "Specify the entity tracking range of entities. Supported format: `EntityType:Number`."
   )
   public static List<String> entityTrackingRange = Collections.singletonList("EXAMPLE:48");
   @Configurable(fullPath = "behavior", comment = "How many ticks should pass before a killer is reset after killing an entity.")
   public static int ticksBeforeKillerReset = 100;
   @Configurable(fullPath = "behavior", comment = "Disables vex entity collisions.")
   public static boolean disableVexCollisions = false;
   @Configurable(fullPath = "behavior", comment = "Disables block light updates (Might cause lighting issues).")
   public static boolean disableBlockLightUpdates = false;
   @Configurable(fullPath = "behavior", comment = "Disables grass light checks.")
   public static boolean disableGrassLightChecks = false;
   @Configurable(fullPath = "behavior", comment = "Disables snow light checks.")
   public static boolean disableSnowLightChecks = false;
   @Configurable(fullPath = "behavior", comment = "Disables spawner light checks.")
   public static boolean disableSpawnerLightChecks = false;
   @Configurable(fullPath = "behavior.spawner", label = "minSpawnDelay", comment = "Configure the spawner minimum spawn delay.")
   public static int spawnerMinSpawnDelay = 200;
   @Configurable(fullPath = "behavior.spawner", label = "maxSpawnDelay", comment = "Configure the spawner maximum spawn delay.")
   public static int spawnerMaxSpawnDelay = 800;
   @Configurable(fullPath = "behavior.spawner", label = "spawnCount", comment = "Configure the amount of spawner spawn count.")
   public static int spawnerSpawnCount = 4;
   @Configurable(
      fullPath = "behavior.spawner",
      label = "maxNearbyEntities",
      comment = "Configure the maximum amount of nearby entities before cancelling spawners ticking."
   )
   public static int spawnerMaxNearbyEntities = 6;
   @Configurable(fullPath = "behavior.spawner", label = "requiredPlayerRange", comment = "Configure the required player range for spawners to work.")
   public static int spawnerRequiredPlayerRange = 16;
   @Configurable(fullPath = "behavior.spawner", label = "spawnRange", comment = "Configure the maximum position range for spawned entities.")
   public static int spawnerSpawnRange = 4;
   @Configurable(fullPath = "behavior.spawner", label = "disableMaxNearbyEntitiesCheck", comment = "Disables spawner max nearby entities check.")
   public static boolean disableSpawnerMaxNearbyCheck = false;
   @Configurable(fullPath = "behavior.spawner", label = "disableNearbyPlayersCheck", comment = "Disables spawner checking for nearby players.")
   public static boolean disableSpawnerCheckForNearbyPlayers = false;
   @Configurable(fullPath = "behavior.spawner", label = "disableCollisionCheck", comment = "Disables spawner collisions checks.")
   public static boolean disableSpawnerCollisionCheck = false;
   @Configurable(fullPath = "behavior.spawner", label = "disableRulesCheck", comment = "Disables spawner spawn rules checks.")
   public static boolean disableSpawnerRulesCheck = false;
   @Configurable(fullPath = "alternative-farms.raids", label = "old-behavior", comment = "Reverts raid behaviors to 1.20.")
   public static boolean oldRaidBehavior = false;
   @Configurable(
      fullPath = "alternative-farms.raids",
      label = "drop-ominous-bottles",
      comment = "Decides whether raiders should drop ominous bottles. Only works when old raid behavior is false."
   )
   public static boolean raidersDropOminousBottles = false;
   @Configurable(fullPath = "combat.mace", label = "limit-fall-distance", comment = "Limits mace fall distance calculations to mitigate infinite damage.")
   public static double limitMaceFallDistance = -1.0;
   @Configurable(fullPath = "combat.mace", label = "ignore-fall-distance", comment = "Skips mace fall distance calculation to disable damage scaling.")
   public static boolean disableMaceFallDistanceDamage = false;
   @Configurable(
      fullPath = "combat",
      label = "legacy-tracking-order",
      comment = "An alternative entity tracking order to have more consistent entity-tracking updates."
   )
   public static boolean legacyTrackingOrder = false;
   @Configurable(fullPath = "combat", label = "disable-armor-reduction-limit", comment = "Disables armor damage reduction limits.")
   public static boolean disableArmorReductionLimit = false;
   @Configurable(fullPath = "combat", comment = "Enabling this option makes players always take rising knockback.")
   public static boolean disableKnockbackScaling = false;
   @Configurable(fullPath = "combat", comment = "Disables shield effectiveness.")
   public static boolean disableShieldEffectiveness = false;
   @Configurable(fullPath = "combat", comment = "Enables 1.8 sword blocking.")
   public static boolean enableSwordBlocking = false;
   @Configurable(fullPath = "combat", comment = "Reverts enchanted golden apple effects to 1.8 version.")
   public static boolean oldEnchantedGappleEffects = false;
   @Configurable(fullPath = "combat", comment = "Reverts explosion blast protection knockback to 1.20.4 version.")
   public static boolean oldBlastProtection = false;
   @Configurable(fullPath = "combat", comment = "Reverts armor protection to 1.8 version.")
   public static boolean revertArmorProtection = false;
   @Configurable(fullPath = "combat", comment = "Disables Netherite Armor Knockback Resistance")
   public static boolean disableNetheriteKnockbackResistance = false;
   @Configurable(fullPath = "combat", comment = "Reverts sharpness buff to 1.8 version.")
   public static boolean oldSharpnessDamageBuff = false;
   @Configurable(fullPath = "combat", comment = "Disables criticals if player is sprinting.")
   public static boolean preventCriticalsIfSprinting = true;
   @Configurable(fullPath = "combat", comment = "Disables 1.9+ hit delay.")
   public static boolean disableHitDelay = false;
   @Configurable(fullPath = "combat", comment = "Enables 1.8 Bow Boosting.")
   public static boolean enableBowBoosting = false;
   @Configurable(fullPath = "combat", comment = "This will cause projectiles to have old collision from 1.8.")
   public static boolean oldCollisionsProjectile = false;
   @Configurable(fullPath = "combat", comment = "Fixes projectiles sometimes passing through players.")
   public static boolean accurateProjectileCollisions = false;
   @Configurable(fullPath = "combat", comment = "Disables the sweeping edge effect of swords.")
   public static boolean disableSweepingEdge = false;
   @Configurable(fullPath = "combat", comment = "This will make fishing hooks knockback entities when struck.")
   public static boolean fishingHooksDoKnockback = false;
   @Configurable(fullPath = "combat", comment = "This will make fishing hooks pull entities toward the player when reeling.")
   public static boolean fishingHooksPullEntities = true;
   @Configurable(fullPath = "combat", comment = "This will make tools (axes, swords, pickaxes...) damage to be what it was in 1.8.")
   public static boolean oldToolAttackDamage = false;
   @Configurable(fullPath = "combat", comment = "Configures the amount of damage modifier per critical hit.")
   public static double criticalModifier = 1.5;
   @Configurable(fullPath = "combat.knockback", comment = "This will make knockback to be what it was in 1.8.")
   public static boolean oldKnockback = false;
   @Configurable(fullPath = "combat.knockback", label = "vertical", comment = "Modifier for vertical knockback.")
   public static double knockbackVertical = 0.4;
   @Configurable(fullPath = "combat.knockback", label = "horizontal", comment = "Modifier for horizontal knockback.")
   public static double knockbackHorizontal = 0.4;
   @Configurable(fullPath = "combat.knockback", label = "friction", comment = "Modifier for knockback friction.")
   public static double knockbackFriction = 2.0;
   @Configurable(fullPath = "combat.knockback", label = "verticalLimit", comment = "Vertical limit of applied knockback.")
   public static double knockbackVerticalLimit = 0.4F;
   @Configurable(fullPath = "experimental", rec = "true", comment = "Optimizes player movement by reducing chunk source updates.")
   public static boolean reducePlayerChunkSourceUpdates = false;
   @Configurable(
      fullPath = "experimental",
      comment = "Disables the Paper chunk load version check (This allows, for example, to load chunks from 1.20.2 to 1.20.1)."
   )
   public static boolean disableChunkNewerVersionLoadCheck = false;
   @Configurable(fullPath = "experimental", comment = "Rewrites the block palette to be more compact which may reduce cache misses")
   public static boolean compactPalettes = false;
   @Configurable(
      fullPath = "experimental",
      label = "netty-transport-type",
      rec = "EPOLL",
      comment = "Allows changing the transport type used by Netty.\nOptions:\n  - IO_URING: High-performance Linux transport using io_uring for minimal syscalls and low latency (Linux kernel ≥ 5.4).\n  - KQUEUE: Event notification mechanism optimized for BSD/macOS systems.\n  - EPOLL: Scalable Linux transport using epoll for efficient I/O multiplexing.\n  - NIO: Java's built-in non-blocking I/O, works on all platforms but generally slower.\n"
   )
   public static String nettyTransportTypeName = "EPOLL";
   public static NettyTransportType nettyTransportType;
   @Configurable(fullPath = "developer", comment = "Allows the recalculation of out of bounds region files to allow instantaneous region pasting.")
   public static boolean recalculateChunksOutOfBounds = false;
   @Configurable(fullPath = "developer", comment = "Skips validation for vanilla enchantment levels.")
   public static boolean allowInvalidEnchantLevels = false;
   @Configurable(
      fullPath = "developer",
      comment = "The minimum upward movement (in blocks) required to count as a jump.\nVanilla uses > 0.0, meaning any tiny upward movement is treated as a jump.\nRaising this can reduce false positives from very small vertical changes\ncaused by lag, slabs, carpets, or floating-point precision.\nLowering it makes jump detection more sensitive.\n"
   )
   public static double minJumpVerticalDeltaThreshold = 0.0;
   @Configurable(fullPath = "developer", comment = "Disables API DataVersion checks.")
   public static boolean disableDataVersionChecks = false;
   @Configurable(fullPath = "developer", comment = "Disables Spigot AsyncCatcher to allow operations like world loading to happen async.")
   public static boolean disableAsyncCatcher = false;
   @Configurable(fullPath = "developer", comment = "Skips world session.lock file validation")
   public static boolean disableSessionLockFile = false;
   @Configurable(fullPath = "developer", comment = "Prevents reuse of world time packets.")
   public static boolean disableWorldTimePacketReuse = false;
   @Configurable(fullPath = "developer", comment = "Allows dispatching ItemDamageEvent calls for zero-damage values.")
   public static boolean callItemDamageEventForZeroDamage = false;
   @Configurable(fullPath = "developer", comment = "Prevents sending shoot sounds to the player when the shoot event is cancelled.")
   public static boolean cancelArrowShootSoundWhenShootEventIsCancelled = false;
   @Configurable(fullPath = "developer", comment = "Prevents passengers from being dismounted from a player when teleporting.")
   public static boolean retainPassengersForAPITeleports = false;
   @Configurable(
      fullPath = "developer",
      rec = "false (only compatible with custom proxy)",
      comment = "Adds the packet ID before compressing packet data for custom efficient decoding process."
   )
   public static boolean addPacketIdBeforeCompressedData = false;
   @Configurable(fullPath = "misc", comment = "Skips sending particles feedback to sources that aren't a player (i.e server console)")
   public static boolean sendParticleFeedbackToNonPlayers = true;
   @Configurable(fullPath = "misc", comment = "Unlocks all recipes for players when joining.")
   public static boolean unlockAllRecipes = false;
   @Configurable(fullPath = "misc", comment = "Makes Paper's max-joins-per-tick setting work per second instead of per tick.")
   public static boolean throttleLoginsPerSecond = false;
   @Configurable(fullPath = "misc", comment = "Disables the join/quit messages in chat.")
   public static boolean disableJoinQuitMessage = false;
   @Configurable(fullPath = "misc.log-cleaner", label = "enabled", comment = "Clean old logs inside server's logs folder.")
   public static boolean enableLogCleaner = false;
   @Configurable(fullPath = "misc.log-cleaner", label = "older-than", comment = "Delete logs older than X days on server startup.")
   public static int maxLogFileAgeInDays = 30;
   @Configurable(fullPath = "misc.log-cleaner", label = "max-count", rec = "-1 (disabled)", comment = "Retains only X number of log files on server startup.")
   public static int maxLogFileCount = -1;
   @Configurable(fullPath = "misc.sentry", label = "dsn", comment = "Sentry DSN for improved error logging")
   public static String sentryDSN = "";
   @Configurable(fullPath = "misc.sentry", label = "tags", comment = "Defines Sentry tags for easier data filter and sorting.")
   public static List<String> sentryTags = Collections.emptyList();
   @Configurable(fullPath = "fixes", comment = "Disables the unsupported post-processing warning that appears on server startup.")
   public static boolean disableUnsupportedPostProcessingWarning = false;
   @Configurable(fullPath = "fixes", comment = "Prevents tracking unacknowledged chat messages to avoid player kicks.")
   public static boolean disableUnacknowledgedChatKick = false;
   @Configurable(fullPath = "fixes", comment = "Prevents plugins from parsing placeholders in unintended ways.")
   public static boolean fixPluginPlaceholderExploits = false;
   @Configurable(fullPath = "fixes", comment = "Allows tripwire hook duplication to work again.")
   public static boolean allowTripwireDisarmingExploit = false;
   @Configurable(fullPath = "fixes", comment = "Fixes ghost blocks caused by offhand placement.")
   public static boolean fixOffHandGhostBlocks = false;
   @Configurable(fullPath = "fixes", comment = "Fixes right click actions/offhand swings resetting attack cooldown.")
   public static boolean fixRightClickOffhandCooldown = false;
   @Configurable(fullPath = "fixes", comment = "Fixes knockback being sent even when velocity is zero.")
   public static boolean dontSendKnockbackIfZero = false;
   @Configurable(fullPath = "fixes", comment = "Enables running secure seed logic.")
   public static boolean useSecureSeedLogic = false;
   @Configurable(fullPath = "fixes", rec = "true", comment = "Disables saving snowball entities. This patches certain lag machines.")
   public static boolean disableSavingSnowballs = false;
   @Configurable(fullPath = "fixes", rec = "true", comment = "Disables saving firework entities. This patches certain lag machines.")
   public static boolean disableSavingFireworks = false;
   @Configurable(fullPath = "fixes", comment = "Makes hoppers respect potions custom max stack size when hopper-amount > 1.")
   public static boolean respectCustomPotionsMaxStackSizeOnHoppers = false;
   @Configurable(
      fullPath = "limiters.item",
      label = "max-merge-attempts-per-tick",
      rec = "100-200",
      comment = "Limits the amount of item merging attempts per tick."
   )
   public static int maxItemMergeAttemptsPerTick = -1;
   @Configurable(fullPath = "limiters.projectile", comment = "Limits the amount of chunk loads per tick by projectiles.")
   public static int maxProjectileLoadsPerTick = 10;
   @Configurable(fullPath = "limiters.projectile", comment = "Limits the amount of chunk loads per projectile before getting removed.")
   public static int maxProjectileLoadsPerProjectile = 10;
   @Configurable(fullPath = "limiters.remove-excess", comment = "Removes excess minecarts vehicles on collision.")
   public static boolean removeExcessMinecarts = false;
   @Configurable(fullPath = "limiters.remove-excess", comment = "Removes excess boats vehicles on collision.")
   public static boolean removeExcessBoats = false;
   @Configurable(fullPath = "limiters.remove-excess", comment = "Configures the limit of minecart per collision before removing them.")
   public static int excessMinecartsLimit = 10;
   @Configurable(fullPath = "limiters.remove-excess", comment = "Configures the limit of boat per collision before removing them.")
   public static int excessBoatsLimit = 10;
   @Configurable(fullPath = "particles", comment = "Disables entity fall particles.")
   public static boolean disableFallParticles = false;
   @Configurable(fullPath = "particles", comment = "Disables entity death particles.")
   public static boolean disableDeathParticles = false;
   @Configurable(fullPath = "particles", comment = "Disables player block break particles.")
   public static boolean disableBlockBreakParticles = false;
   @Configurable(fullPath = "particles", comment = "Disables effect particles.")
   public static boolean disableEffectParticles = false;
   @Configurable(fullPath = "particles", comment = "Disables entity water splash particles.")
   public static boolean disableWaterSplashParticles = false;
   @Configurable(fullPath = "particles", comment = "Disables bubble columns particles.")
   public static boolean disableBubbleColumnParticles = false;
   @Configurable(fullPath = "particles", comment = "Disables mob spawner particles.")
   public static boolean disableSpawnerParticles = false;
   @Configurable(fullPath = "particles", comment = "Disables new combat particles.")
   public static boolean disableNewCombatParticles = false;
   @Configurable(fullPath = "sounds", comment = "Disables shoulder entity ambient sound.")
   public static boolean disableShoulderEntityAmbientSound = false;
   @Configurable(fullPath = "sounds", comment = "Disables piglin angry sound.")
   public static boolean disablePiglinAngerSound = false;
   @Configurable(fullPath = "sounds", comment = "Disables entity footstep particle.")
   public static boolean disableFootStepSounds = false;
   @Configurable(fullPath = "sounds", comment = "Disables new combat sounds.")
   public static boolean disableNewCombatSounds = false;
   @Configurable(fullPath = "sounds", comment = "Disables shield sounds.")
   public static boolean disableShieldSounds = false;
   @Configurable(fullPath = "sounds", comment = "Disables piston sounds.")
   public static boolean disablePistonSounds = false;
   @Configurable(fullPath = "performance.packet-reducer", label = "enabled", comment = "Enables the packet reducer logic.")
   public static boolean enablePacketReducer = false;
   @Configurable(
      fullPath = "performance.packet-reducer.fire-packets",
      rec = "true",
      label = "enabled",
      comment = "Prevents sending fire packets if entity has fire resistance."
   )
   public static boolean reduceFirePacketSending = false;
   @Configurable(
      fullPath = "performance.packet-reducer.fire-packets",
      label = "ignore-invisible",
      comment = "Exempts invisible entities from fire packet reducing."
   )
   public static boolean reduceFirePacketSendingIgnoreInvisiblePlayers = false;
   @Configurable(fullPath = "performance", rec = "true", comment = "Throttles AI goal selector in entity inactive ticks.")
   public static boolean throttleInactiveGoalSelector = true;
   @Configurable(fullPath = "performance", rec = "true", comment = "Optimises datapack operations.")
   public static boolean optimiseDataPacks = false;
   @Configurable(fullPath = "performance", comment = "Caches world configurations to reduce I/O operations.")
   public static boolean cacheWorldConfigurations = false;
   @Configurable(fullPath = "performance", rec = "true", comment = "Disables server debug logging to improve performance.")
   public static boolean disableServerDebug = false;
   @Configurable(
      fullPath = "performance.biome-seed",
      label = "enabled",
      rec = "true",
      comment = "Optimises biome seed obfuscation by using a faster algorithm."
   )
   public static boolean fastBiomeSeedObfuscation = false;
   @Configurable(fullPath = "performance.biome-seed", label = "obfuscation-key", comment = "Defines the obfuscation key used for biome generation.")
   public static long biomeSeedObfuscationKey = ThreadLocalRandom.current().nextLong();
   @Configurable(
      fullPath = "performance.dynamic-brain",
      comment = "Throttles entity brain logic based on the distance of the nearest player.",
      label = "enabled"
   )
   public static boolean enableDAB = false;
   @Configurable(
      fullPath = "performance.dynamic-brain",
      comment = "Determines how far away an entity has to be from the player to start being throttled.",
      label = "minimum-distance"
   )
   public static int minimumDABDistance = 12;
   @Configurable(
      fullPath = "performance.dynamic-brain",
      comment = "Determines how often in ticks, the furthest entity will get their behavior and pathfinders ticked.",
      label = "maximum-activation-priority"
   )
   public static int maximumDABActivationPriority = 20;
   @Configurable(
      fullPath = "performance.dynamic-brain",
      comment = "Determines how much distance modifies an entity tick frequency. F=(distanceToPlayer^2) / (2^value)",
      label = "activation-distance-modifier"
   )
   public static int activationDistanceDABModifier = 9;
   @Configurable(
      fullPath = "performance.dynamic-brain",
      comment = "Determines which entities wont be affected by Dynamic Brain logic.",
      label = "disabled-entities"
   )
   public static List<String> dabDisabledEntities = Collections.emptyList();
   @Configurable(fullPath = "performance", rec = "false", comment = "Disables the light checks for monsters that are not moving or attacking.")
   public static boolean disableMonsterNoActionTimeLightChecks = false;
   @Configurable(fullPath = "performance", rec = "false", shouldSkip = "true", comment = "Optimizes how container data is loaded to improve performance.")
   public static boolean optimizedContainerLoading = false;
   @Configurable(
      fullPath = "performance",
      rec = "true (causes lazy recipe suggestion updates)",
      comment = "Disables the criterion trigger for achievements which can be heavier sometimes (Advancements will not work!)."
   )
   public static boolean disableCriterionTrigger = false;
   @Configurable(fullPath = "performance", rec = "true", comment = "Optimises block entities operations.")
   public static boolean optimiseBlockEntities = false;
   @Configurable(fullPath = "performance.virtual-threads", label = "enabled", comment = "Enables the use of Java 21+ Virtual Threads.")
   public static boolean enableVirtualThreads = false;
   @Configurable(fullPath = "performance.virtual-threads", label = "bukkit-scheduler", comment = "Uses virtual threads for the Bukkit scheduler.")
   public static boolean enableBukkitSchedulerVirtualThreads = false;
   @Configurable(fullPath = "performance.virtual-threads", label = "chat-scheduler", comment = "Uses virtual threads for the Chat scheduler.")
   public static boolean enableChatSchedulerVirtualThreads = false;
   @Configurable(
      fullPath = "performance.virtual-threads",
      label = "authenticator-scheduler",
      comment = "Uses virtual threads for the Authenticator scheduler."
   )
   public static boolean enableAuthenticatorSchedulerVirtualThreads = false;
   @Configurable(fullPath = "performance.virtual-threads", label = "command-logging", comment = "Uses virtual threads for logging commands.")
   public static boolean enableCommandLoggingVirtualThreads = false;
   @Configurable(fullPath = "performance.virtual-threads", label = "tab-completing", comment = "Uses virtual threads for tab completing.")
   public static boolean enableTabCompletingVirtualThreads = false;
   @Configurable(fullPath = "performance", comment = "Disables block entity ticking such as hoppers, campfires, furnaces...")
   public static boolean disableBlockEntityTicking = false;
   @Configurable(fullPath = "performance", comment = "Disables moist checks for farmlands. This setting will cause farmland to never dry out")
   public static boolean alwaysMoistFarmland = false;
   @Configurable(fullPath = "performance", comment = "Disables moist checks for sugarcane. This setting will cause sugarcane to never dry out")
   public static boolean alwaysMoistSugarcane = false;
   @Configurable(fullPath = "performance", comment = "Check if cactus can survive before growing")
   public static boolean checkIfCactusCanSurviveBeforeGrowth = false;
   @Configurable(fullPath = "performance.hoppers", label = "enabled", comment = "Optimises hoppers by using faster logic.")
   public static boolean optimiseHoppers = false;
   @Configurable(fullPath = "performance.hoppers", rec = "8", comment = "Throttles the hopper for the specified amount of ticks if target container is full.")
   public static int throttleFullTargetContainer = 8;
   @Configurable(fullPath = "performance", comment = "Prevents block snapshots from being created.")
   public static boolean disableBlockSnapshotCreation = false;
   @Configurable(
      fullPath = "performance",
      comment = "Disables spawner chunk tick iteration to drastically improve performance in case this feature is not needed."
   )
   public static boolean disableSpawnerChunkTickIteration = false;
   @Configurable(fullPath = "performance", rec = "false", comment = "Optimises player pickup (adds pickup delay).")
   public static boolean optimisePlayerPickup = false;
   @Configurable(fullPath = "performance", rec = "true", comment = "Optimises rails logic to improve minecart performance.")
   public static boolean optimiseRails = false;
   @Configurable(fullPath = "performance", comment = "Disables Bukkit Vanish API.")
   public static boolean disableBukkitVanishAPI = false;
   @Configurable(
      fullPath = "performance.ticking",
      rec = "true",
      comment = "Enables an efficient tick limiter that acts when the server performance is compromised."
   )
   public static boolean enableEfficientTickLimiter = false;
   @Configurable(
      fullPath = "performance.ticking.entity",
      rec = "10",
      comment = "Configure the amount of ticks should pass before updating entity line of sight."
   )
   public static int ticksBetweenLineOfSightUpdate = 1;
   @Configurable(
      fullPath = "performance.ticking.entity",
      rec = "4-5",
      comment = "Configure the amount of ticks should pass before checking for entities in water."
   )
   public static int ticksBetweenWaterChecks = 1;
   @Configurable(
      fullPath = "performance.ticking.entity",
      rec = "1",
      comment = "Configure the amount of ticks should pass before checking for entity equipment changes."
   )
   public static int ticksBetweenEquipmentUpdate = 1;
   @Configurable(
      fullPath = "performance.ticking.entity",
      rec = "2",
      comment = "Configure the amount of ticks should pass before updating fluids on entity eyes."
   )
   public static int ticksBetweenFluidOnEyes = 1;
   @Configurable(fullPath = "performance.ticking.entity", rec = "3", comment = "Configure the amount of ticks should pass before activating entities.")
   public static int ticksBetweenActivationRangeDelay = 1;
   @Configurable(fullPath = "performance.ticking.world", rec = "1", comment = "Configure the amount of ticks should pass before ticking raids.")
   public static int ticksBetweenRaidTicking = 1;
   @Configurable(fullPath = "limiters", label = "non-tickable-entities", comment = "Specify which entities should not be ticked.")
   public static List<String> nonTickingEntities = Collections.singletonList("EXAMPLE");
   public static int startDABDistanceSquared;
   public static Map<String, Integer> trackingTickIntervals = new HashMap<>();
   public static Map<String, Integer> trackingRanges = new HashMap<>();

   public UniverseConfig(@NotNull String level) {
      this.level = level;
      readConfig(UniverseConfig.class, this);
   }

   public static void init(File configFile) {
      CONFIG_FILE = configFile;
      config = new YamlConfiguration();
      oldConfig = new YamlConfiguration();

      try {
         oldConfig.load(CONFIG_FILE);
      } catch (IOException var2) {
      } catch (InvalidConfigurationException ex) {
         throw Throwables.propagate(ex);
      }

      config.options().header("The main configuration file for UniverseSpigot.\n");
      config.options().copyDefaults(true);
      version = 1;
      readConfig(UniverseConfig.class, null);
      if (!isReload) {
         isReload = true;
      }
   }

   public static void readConfig(Class<?> clazz, UniverseConfig instance) {
      for (Field field : clazz.getDeclaredFields()) {
         if (Modifier.isPublic(field.getModifiers())) {
            Configurable annotation = field.getAnnotation(Configurable.class);
            if (annotation != null) {
               String fullPath = annotation.fullPath();
               String label = annotation.label().equals("_") ? field.getName().replace("_", "-") : annotation.label();
               if (Modifier.isStatic(field.getModifiers())) {
                  String fqpath = "%s.%s".formatted(fullPath, label);
                  Object value = tryRead(field, annotation, fqpath, null, true);
               } else if (!Modifier.isStatic(field.getModifiers()) && instance != null) {
                  String fqpath = "world-settings.%s.%s.%s".formatted(instance.level, fullPath, label);
                  Object value = tryRead(field, annotation, fqpath, instance, false);
                  if (value == null) {
                     fqpath = "world-settings.default.%s.%s".formatted(fullPath, label);
                     value = tryRead(field, annotation, fqpath, instance, true);
                  }
               }
            }
         }
      }

      for (Method method : clazz.getDeclaredMethods()) {
         if (Modifier.isStatic(method.getModifiers())
            && Modifier.isPrivate(method.getModifiers())
            && method.getParameterCount() == 0
            && method.getReturnType() == void.class
            && !method.getName().startsWith("lambda")) {
            method.setAccessible(true);

            try {
               method.invoke(null);
            } catch (InvocationTargetException | IllegalAccessException e) {
               throw new RuntimeException(e);
            }
         }
      }

      save();
   }

   private static Object tryRead(Field field, Configurable annotation, String path, Object instance, boolean setIfMissing) {
      Object value = null;
      boolean contains = config.contains(path);
      boolean skipReload = isReload && Boolean.parseBoolean(annotation.shouldSkip());
      if (!contains && setIfMissing) {
         String comment = annotation.comment();
         String recommendation = annotation.rec();
         boolean containsInOld = oldConfig.contains(path);

         try {
            if (!containsInOld) {
               value = field.get(instance);
            } else {
               value = oldConfig.get(path);
               if (!skipReload) {
                  field.set(instance, value);
               }
            }
         } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
         }

         config.set(path, value);
         boolean commentExists = !comment.isBlank();
         if (!recommendation.isBlank()) {
            if (commentExists) {
               comment = comment + "\n";
            }

            comment = comment + "Recommended value: " + recommendation;
         }

         if (commentExists) {
            config.setComments(path, List.of(comment.split("\n")));
         }
      } else if (contains) {
         try {
            if (!skipReload) {
               field.set(instance, value = config.get(path));
            }
         } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
         }
      }

      return value;
   }

   public static void save() {
      try {
         config.save(CONFIG_FILE);
      } catch (IOException var1) {
      }
   }

   public void saveState() {
      for (Field field : UniverseConfig.class.getDeclaredFields()) {
         if (Modifier.isPublic(field.getModifiers())) {
            Configurable annotation = field.getAnnotation(Configurable.class);
            if (annotation != null) {
               String fullPath = annotation.fullPath();
               String label = annotation.label().equals("_") ? field.getName().replace("_", "-") : annotation.label();

               Object value;
               try {
                  value = field.get(this);
               } catch (IllegalAccessException e) {
                  throw new RuntimeException(e);
               }

               String fqpath;
               if (Modifier.isStatic(field.getModifiers())) {
                  fqpath = "%s.%s".formatted(fullPath, label);
               } else {
                  fqpath = "world-settings.%s.%s.%s".formatted(this.level, fullPath, label);
                  if (!config.contains(fqpath)) {
                     fqpath = "world-settings.default.%s.%s".formatted(fullPath, label);
                  }
               }

               config.set(fqpath, value);
            }
         }
      }

      save();
   }

   private static void ensureDefault(String key, Object defaultValue) {
      if (!config.contains(key)) {
         config.set(key, defaultValue);
      }
   }

   private static boolean getBoolean(String key, boolean defaultValue, String... comment) {
      return getBoolean(key, null, defaultValue);
   }

   private static boolean getBoolean(String key, @Nullable String oldKey, boolean defaultValue) {
      ensureDefault(key, defaultValue);
      return config.getBoolean(key, defaultValue);
   }

   private static List<String> getStringList(String key, List<String> defaultValue, String... comment) {
      return getStringList(key, null, defaultValue);
   }

   private static List<String> getStringList(String key, @Nullable String oldKey, List<String> defaultValue) {
      ensureDefault(key, defaultValue);
      return config.getStringList(key);
   }

   private static int getInt(String key, int defaultValue, String... comment) {
      return getInt(key, null, defaultValue);
   }

   private static int getInt(String key, @Nullable String oldKey, int defaultValue) {
      ensureDefault(key, defaultValue);
      return config.getInt(key, defaultValue);
   }

   private static String getString(String key, String defaultValue, String... comment) {
      return getString(key, null, defaultValue);
   }

   private static String getString(String key, @Nullable String oldKey, String defaultValue) {
      ensureDefault(key, defaultValue);
      return config.getString(key, defaultValue);
   }

   private static List<?> getList(String key, List<?> defaultValue) {
      ensureDefault(key, defaultValue);
      return config.getList(key, defaultValue);
   }

   private static void nonTickingEntities() {
      nonTickingEntities = (List<String>)getList("limiters.non-tickable-entities", Collections.emptyList());
      nonTickingEntities = convertListToUppercase(nonTickingEntities);
   }

   private static void entityLoadChunks() {
      entityLoadChunks = (List<String>)getList("behavior.load-chunks.entities", Collections.emptyList());
      entityLoadChunks = convertListToUppercase(entityLoadChunks);
   }

   private static void entityDisabledGoals() {
      entityDisabledGoals = (List<String>)getList("behavior.disable-goals.entities", Collections.emptyList());
      entityDisabledGoals = convertListToUppercase(entityDisabledGoals);
   }

   private static void entityDisabledEquipmentPopulation() {
      entityDisabledEquipmentPopulation = (List<String>)getList("behavior.disable-default-equipment-population", Collections.emptyList());
      entityDisabledEquipmentPopulation = convertListToUppercase(entityDisabledGoals);
   }

   private static void projectileHitBox() {
      projectileHitBox = (List<String>)getList("behavior.projectile-hit-box.entities", Collections.emptyList());
      projectileHitBox = convertListToUppercase(projectileHitBox);
   }

   private static void entityWaterSensitive() {
      entityWaterSensitive = (List<String>)getList("behavior.water-sensitive.entities", Collections.emptyList());
      entityWaterSensitive = convertListToUppercase(entityWaterSensitive);
   }

   private static void nettyTransportType() {
      String transportType = getString("experimental.netty-transport-type", "EPOLL");
      nettyTransportType = NettyTransportType.fromName(transportType);
   }

   private static void dynamicBrain() {
      dabDisabledEntities = (List<String>)getList("performance.dynamic-brain.disabled-entities", Collections.emptyList());
      dabDisabledEntities = convertListToLowercase(dabDisabledEntities);
      startDABDistanceSquared = minimumDABDistance * minimumDABDistance;
   }

   private static void trackingUpdateIntervals() {
      entityUpdateInterval = (List<String>)getList("behavior.entity-update-interval", Collections.singletonList("PLAYER:2"));
      trackingTickIntervals.clear();

      for (String entry : entityUpdateInterval) {
         if (entry.contains(":")) {
            String[] parsedParts = entry.split(":", 2);
            if (parsedParts.length < 1) {
               return;
            }

            trackingTickIntervals.put(parsedParts[0].toUpperCase(Locale.ROOT), Integer.valueOf(parsedParts[1]));
         }
      }
   }

   private static void trackingRange() {
      entityTrackingRange = (List<String>)getList("behavior.entity-tracking-range", Collections.singletonList("EXAMPLE:48"));
      trackingRanges.clear();

      for (String entry : entityTrackingRange) {
         if (entry.contains(":")) {
            String[] parsedParts = entry.split(":", 2);
            if (parsedParts.length < 1) {
               return;
            }

            trackingRanges.put(parsedParts[0].toUpperCase(Locale.ROOT), Integer.valueOf(parsedParts[1]));
         }
      }
   }

   private static void sentryDSN() {
      String sentryEnvironment = System.getenv("SENTRY_DSN");
      String sentryConfig = getString("misc.sentry.dsn", "", "Sentry DSN for improved error logging, leave blank to disable", "Obtain from https://sentry.io/");
      sentryDSN = sentryEnvironment == null ? sentryConfig : sentryEnvironment;
   }

   private static List<String> convertListToUppercase(List<String> list) {
      return list.stream().map(s -> s.toUpperCase(Locale.ROOT)).collect(Collectors.toList());
   }

   private static List<String> convertListToLowercase(List<String> list) {
      return list.stream().map(s -> s.toLowerCase(Locale.ROOT)).collect(Collectors.toList());
   }

   private static void packetReducer() {
      if (!enablePacketReducer) {
         reduceFirePacketSending = false;
      }
   }

   private static void threadCalculation() {
      if (asynchronousPathfindingThreads < 0) {
         asynchronousPathfindingThreads = Math.max(Runtime.getRuntime().availableProcessors() + asynchronousPathfindingThreads, 1);
      } else if (asynchronousPathfindingThreads == 0) {
         asynchronousPathfindingThreads = Math.max(Runtime.getRuntime().availableProcessors() / 4, 1);
      }

      if (!enableAsynchronousPathfinding) {
         asynchronousPathfindingThreads = 1;
      }
   }

   private static void ensureSafetyValues() {
   }

   private static void chunkLoadVersionCheck() {
      if (Boolean.getBoolean("Paper.ignoreWorldDataVersion")) {
         disableChunkNewerVersionLoadCheck = true;
      }
   }

   private static void virtualThreads() {
      if (!enableVirtualThreads) {
         enableBukkitSchedulerVirtualThreads = false;
         enableChatSchedulerVirtualThreads = false;
         enableAuthenticatorSchedulerVirtualThreads = false;
         enableCommandLoggingVirtualThreads = false;
         enableTabCompletingVirtualThreads = false;
      }
   }

   private static void hoppers() {
      if (!optimiseHoppers) {
         throttleFullTargetContainer = -1;
      }
   }

   private static void allowAsynchronousEventCalls() {
      allowAsynchronousEventCalls = disableAsyncCatcher || enableAsynchronousTracker || enableAsynchronousMobSpawning || enableAsynchronousInventoryUpdates;
   }

   private static void alternativeFarms() {
      if (!oldRaidBehavior) {
         raidersDropOminousBottles = true;
      }
   }

   private static void simd() {
      SIMDDetection.isEnabled = SIMDDetection.canEnable();
   }
}
