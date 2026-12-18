/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.config;

import com.google.common.base.Throwables;
import com.universeprojects.config.Configurable;
import com.universeprojects.simd.SIMDDetection;
import com.universeprojects.util.netty.NettyTransportType;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.AccessibleObject;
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
    public static boolean allowAsynchronousEventCalls;
    public static final int NOT_CONFIGURED_MIN_Y_LEVEL = -65;
    public static final int NOT_CONFIGURED_MAX_Y_LEVEL = 321;
    public static boolean LEYMOOO_BUNDLE_PATCH;
    public static boolean isReload;
    @Configurable(fullPath="asynchronous.tracker", shouldSkip="true", rec="true", label="enabled", comment="Enables Asynchronous Entity Tracker.")
    public static boolean enableAsynchronousTracker;
    @Configurable(fullPath="asynchronous.pathfinding", shouldSkip="true", rec="true", label="enabled", comment="Enables Asynchronous Entity Pathfinder.")
    public static boolean enableAsynchronousPathfinding;
    @Configurable(fullPath="asynchronous.pathfinding", shouldSkip="true", label="threads", comment="Configure the maximum amount of threads for pathfinding.\n0 = available processor / 4.")
    public static int asynchronousPathfindingThreads;
    @Configurable(fullPath="asynchronous.chunks-sending", shouldSkip="true", rec="true", label="enabled", comment="Optimizes chunk packet sending through multiples threads.")
    public static boolean enableAsynchronousChunkSending;
    @Configurable(fullPath="asynchronous.mob-spawning", shouldSkip="true", rec="true", label="enabled", comment="Optimizes mob spawning through multiples threads.")
    public static boolean enableAsynchronousMobSpawning;
    @Configurable(fullPath="asynchronous.world-ticking", shouldSkip="true", label="enabled", comment="Spreads world ticking to multiple threads.")
    public static boolean enableParallelWorldTicking;
    @Configurable(fullPath="asynchronous.world-ticking", shouldSkip="true", label="threads", rec="The amount of worlds in the server", comment="Configure the maximum amount of threads for world-ticking.")
    public static int parallelWorldTickingThreads;
    @Configurable(fullPath="asynchronous.data-saving", shouldSkip="true", rec="true", label="enabled", comment="Optimizes world/player data saving through multiple threads.")
    public static boolean enableAsynchronousDataSaving;
    @Configurable(fullPath="asynchronous.inventory-updates", shouldSkip="true", rec="false", label="enabled", comment="Optimizes inventory updates through multiple threads.")
    public static boolean enableAsynchronousInventoryUpdates;
    @Configurable(fullPath="asynchronous.packet-sending", shouldSkip="true", rec="false", label="enabled", comment="Optimizes packet sending through multiple threads.")
    public static boolean enableAsynchronousPacketSending;
    @Configurable(fullPath="behavior", comment="Disables the usage of books.")
    public static boolean disableBooks;
    @Configurable(fullPath="behavior", comment="Disables block ticking.")
    public static boolean disableBlockTicking;
    @Configurable(fullPath="behavior", comment="Disables block events (i.e piston pushing).")
    public static boolean disableBlockEvents;
    @Configurable(fullPath="behavior", comment="Disables fluid ticking.")
    public static boolean disableFluidTicking;
    @Configurable(fullPath="behavior", comment="Disables chunk ticking.")
    public static boolean disableChunkTicking;
    @Configurable(fullPath="behavior", comment="Disables item enchantment ticking.")
    public static boolean disableEnchantmentTicking;
    @Configurable(fullPath="behavior", comment="Disables block survival checks (i.e cactus wont break by nearby blocks).")
    public static boolean disableBlockSurvivalChecks;
    @Configurable(fullPath="behavior", comment="Prevents cactus flowers from growing.")
    public static boolean disableCactusFlowerGrow;
    @Configurable(fullPath="behavior", comment="Removes players from being listed on tablist by default.")
    public static boolean removePlayersFromTabList;
    @Configurable(fullPath="behavior", comment="Uses an alternative system to Paper KeepAlive that doesn't kick the player by packet order.")
    public static boolean alternativeKeepAlive;
    @Configurable(fullPath="behavior", comment="Disables minecraft locator bar system.")
    public static boolean disableLocatorBar;
    @Configurable(fullPath="behavior", comment="Prevents sensitive mobs to water from getting damage.")
    public static boolean disableMobWaterSensitivity;
    @Configurable(fullPath="behavior", comment="Makes wind charges entities ignore the EXPLOSION_KNOCKBACK_RESISTANCE attribute.")
    public static boolean windChargesIgnoreExplosionKnockbackResistanceAttribute;
    @Configurable(fullPath="behavior", comment="Cancels projectile hits when the hit event is cancelled.")
    public static boolean cancelProjectileHitsWhenEventIsCancelled;
    @Configurable(fullPath="behavior", comment="Retains player motions when a relative teleport happens.")
    public static boolean retainPlayerMotionOnRelativeTeleports;
    @Configurable(fullPath="behavior", comment="Removes the inaccuracy on projectile movement.")
    public static boolean alwaysAccurateProjectiles;
    @Configurable(fullPath="behavior", comment="Disables 1.21.6 projectile margin expansion logic.")
    public static boolean disableProjectileMarginExpansion;
    @Configurable(fullPath="behavior", comment="Allows the Bukkit API to teleport entities with passengers.")
    public static boolean allowTeleportationWithPassengers;
    @Configurable(fullPath="behavior", comment="Prevents worlds from setting the player initial spawn point.")
    public static boolean disableInitialWorldSpawn;
    @Configurable(fullPath="behavior", comment="Disables world data saving.")
    public static boolean disableWorldDataSaving;
    @Configurable(fullPath="behavior", comment="Disables Minecraft Chat Signing to prevent player reporting")
    public static boolean disableChatReporting;
    @Configurable(fullPath="behavior", comment="Disables entity portal tick handling (Affects players).")
    public static boolean disablePortalHandling;
    @Configurable(fullPath="behavior", comment="Disables Spigot Activation Range System.")
    public static boolean disableActivationRange;
    @Configurable(fullPath="behavior", comment="Disables entity AI. Acts like Spigot's nerfSpawnerMobs but for all mobs.")
    public static boolean disableEntityAI;
    @Configurable(fullPath="behavior", comment="Disables entity brain.")
    public static boolean disableEntityBrain;
    @Configurable(fullPath="behavior", comment="Disables entity collisions.")
    public static boolean disableEntityCollisions;
    @Configurable(fullPath="behavior", comment="Disables turtle helmet ticking (Effects won't work).")
    public static boolean disableTurtleHelmetTicking;
    @Configurable(fullPath="behavior", comment="Makes items on death no longer spread far away from the death location.")
    public static boolean oldDeathItemDropBehavior;
    @Configurable(fullPath="behavior", comment="Reverts food regeneration to 1.8 version.")
    public static boolean revertFoodRegeneration;
    @Configurable(fullPath="behavior", comment="Makes the speed of cooking configurable")
    public static double cookSpeedMultiplier;
    @Configurable(fullPath="behavior", comment="Makes entities only pushable by players.")
    public static boolean onlyPlayersPushEntities;
    @Configurable(fullPath="behavior", comment="Disables entity suffocation check.")
    public static boolean disableEntitySuffocationCheck;
    @Configurable(fullPath="behavior", comment="Disables entity world border damage check.")
    public static boolean disableEntityWorldBorderDamageCheck;
    @Configurable(fullPath="behavior", comment="Disables lava from catching others blocks on fire.")
    public static boolean disableLavaCatchesBlocksOnFire;
    @Configurable(fullPath="behavior", comment="Disables leaf decay.")
    public static boolean disableLeafDecay;
    @Configurable(fullPath="behavior", comment="Disables inside checks for big dripleaf block.")
    public static boolean disableDripLeafInsideCheck;
    @Configurable(fullPath="behavior", comment="Allows chests to open when solid block above.")
    public static boolean openChestWithBlockOnTop;
    @Configurable(fullPath="behavior", comment="Disables ender dragon respawning logic by ender crystals.")
    public static boolean disableEndCrystalRespawn;
    @Configurable(fullPath="behavior", comment="Disables ender dragon fight ticking.")
    public static boolean disableDragonFightTicking;
    @Configurable(fullPath="behavior", comment="Prevents warden player tracking.")
    public static boolean disableWardenSpawnTracking;
    @Configurable(fullPath="behavior", comment="Disables player sleep announcing.")
    public static boolean disableSleepAnnounceStatus;
    @Configurable(fullPath="behavior", comment="Disables player statistic updates.")
    public static boolean disablePlayerStats;
    @Configurable(fullPath="behavior", comment="Disables world weather cycle.")
    public static boolean disableWeatherCycle;
    @Configurable(fullPath="behavior", comment="Disables world sky brightness updates.")
    public static boolean disableSkyBrightnessUpdates;
    @Configurable(fullPath="behavior", comment="Disables dolphin treasure search goals.")
    public static boolean disableDolphinTreasureGoal;
    @Configurable(fullPath="behavior", comment="Makes entity tracking use the initial entity range.")
    public static boolean useInitialEntityTrackingRange;
    @Configurable(fullPath="behavior.structures", comment="Disables trial chambers structure generation.")
    public static boolean disableTrialChambersGeneration;
    @Configurable(fullPath="behavior.structures", comment="Disables ancient debris structure generation.")
    public static boolean disableAncientDebrisGeneration;
    @Configurable(fullPath="behavior.structures", comment="Allows controlling the minimum y level for mineshaft structures.")
    public static int mineshaftMinYLevel;
    @Configurable(fullPath="behavior.structures", comment="Allows controlling the minimum y level for stronghold structures.")
    public static int strongholdMinYLevel;
    @Configurable(fullPath="behavior.structures", comment="Allows controlling the maximum y level for stronghold structures.")
    public static int strongholdMaxYLevel;
    @Configurable(fullPath="behavior.effects.strength", comment="Modifies the default strength effect base modifier.")
    public static double strengthBaseModifier;
    @Configurable(fullPath="behavior.effects.speed", comment="Modifies the default speed effect base modifier.")
    public static double speedBaseModifier;
    @Configurable(fullPath="behavior.effects.speed", comment="Modifies the speed incremental modifier (Requires useSwiftnessCurveAlgorithm).")
    public static double speedIncrementalModifier;
    @Configurable(fullPath="behavior.effects.speed", comment="Uses a swiftness curve algorithm to calculate speed effect modifiers.")
    public static boolean useSwiftnessCurveAlgorithm;
    @Configurable(fullPath="behavior.effects.regeneration", comment="Uses a custom regeneration algorithm that allows configuring the regeneration 1 tick rate.")
    public static boolean useCustomRegenerationAlgorithm;
    @Configurable(fullPath="behavior.effects.regeneration", comment="Configures the regeneration effect tick rate when using the custom regeneration algorithm.")
    public static int goldenAppleRegenTicks;
    @Configurable(fullPath="behavior.effects.regeneration", comment="Configures the regeneration amplifier when using the custom regeneration algorithm for enchanted golden apples.")
    public static int goldenAppleRegenAmplifier;
    @Configurable(fullPath="behavior.effects.regeneration", comment="Configures the regeneration effect tick rate when using the custom regeneration algorithm.")
    public static int regenerationHealTicks;
    @Configurable(fullPath="behavior.player", comment="Disables player swimming pose.")
    public static boolean disableSwimmingPose;
    @Configurable(fullPath="behavior.player", comment="Disables pose collision checks and always use the player's desired pose")
    public static boolean disablePlayerPoseCollisionCheck;
    @Configurable(fullPath="behavior.projectile-hit-box", label="entities", comment="Specify which projectile entities should have an alternative hit bounding box.\nSupported Format: `EntityType;X;Y;Z`\n- EntityType: the registry ID of the entity (e.g., minecraft:arrow)\n- X/Y/Z: inflation applied to the bounding box along each axis")
    public static List<String> projectileHitBox;
    @Configurable(fullPath="behavior.disable-goals", label="entities", comment="Specify which entities should have their goals disabled.")
    public static List<String> entityDisabledGoals;
    @Configurable(fullPath="behavior.disable-default-equipment-population", label="entities", comment="Specify which entities should have their default equipment slot population disabled.")
    public static List<String> entityDisabledEquipmentPopulation;
    @Configurable(fullPath="behavior.load-chunks", label="entities", comment="Specify which entities should load chunks when moving.")
    public static List<String> entityLoadChunks;
    @Configurable(fullPath="behavior.water-sensitive", label="entities", comment="Specify which entities should take damage from water.")
    public static List<String> entityWaterSensitive;
    @Configurable(fullPath="behavior", label="entity-update-interval", comment="Specify the entity tracking update interval of entities. Supported format: `EntityType:Number`.")
    public static List<String> entityUpdateInterval;
    @Configurable(fullPath="behavior", label="entity-tracking-range", comment="Specify the entity tracking range of entities. Supported format: `EntityType:Number`.")
    public static List<String> entityTrackingRange;
    @Configurable(fullPath="behavior", comment="How many ticks should pass before a killer is reset after killing an entity.")
    public static int ticksBeforeKillerReset;
    @Configurable(fullPath="behavior", comment="Disables vex entity collisions.")
    public static boolean disableVexCollisions;
    @Configurable(fullPath="behavior", comment="Disables block light updates (Might cause lighting issues).")
    public static boolean disableBlockLightUpdates;
    @Configurable(fullPath="behavior", comment="Disables grass light checks.")
    public static boolean disableGrassLightChecks;
    @Configurable(fullPath="behavior", comment="Disables snow light checks.")
    public static boolean disableSnowLightChecks;
    @Configurable(fullPath="behavior", comment="Disables spawner light checks.")
    public static boolean disableSpawnerLightChecks;
    @Configurable(fullPath="behavior.spawner", label="minSpawnDelay", comment="Configure the spawner minimum spawn delay.")
    public static int spawnerMinSpawnDelay;
    @Configurable(fullPath="behavior.spawner", label="maxSpawnDelay", comment="Configure the spawner maximum spawn delay.")
    public static int spawnerMaxSpawnDelay;
    @Configurable(fullPath="behavior.spawner", label="spawnCount", comment="Configure the amount of spawner spawn count.")
    public static int spawnerSpawnCount;
    @Configurable(fullPath="behavior.spawner", label="maxNearbyEntities", comment="Configure the maximum amount of nearby entities before cancelling spawners ticking.")
    public static int spawnerMaxNearbyEntities;
    @Configurable(fullPath="behavior.spawner", label="requiredPlayerRange", comment="Configure the required player range for spawners to work.")
    public static int spawnerRequiredPlayerRange;
    @Configurable(fullPath="behavior.spawner", label="spawnRange", comment="Configure the maximum position range for spawned entities.")
    public static int spawnerSpawnRange;
    @Configurable(fullPath="behavior.spawner", label="disableMaxNearbyEntitiesCheck", comment="Disables spawner max nearby entities check.")
    public static boolean disableSpawnerMaxNearbyCheck;
    @Configurable(fullPath="behavior.spawner", label="disableNearbyPlayersCheck", comment="Disables spawner checking for nearby players.")
    public static boolean disableSpawnerCheckForNearbyPlayers;
    @Configurable(fullPath="behavior.spawner", label="disableCollisionCheck", comment="Disables spawner collisions checks.")
    public static boolean disableSpawnerCollisionCheck;
    @Configurable(fullPath="behavior.spawner", label="disableRulesCheck", comment="Disables spawner spawn rules checks.")
    public static boolean disableSpawnerRulesCheck;
    @Configurable(fullPath="alternative-farms.raids", label="old-behavior", comment="Reverts raid behaviors to 1.20.")
    public static boolean oldRaidBehavior;
    @Configurable(fullPath="alternative-farms.raids", label="drop-ominous-bottles", comment="Decides whether raiders should drop ominous bottles. Only works when old raid behavior is false.")
    public static boolean raidersDropOminousBottles;
    @Configurable(fullPath="combat.mace", label="limit-fall-distance", comment="Limits mace fall distance calculations to mitigate infinite damage.")
    public static double limitMaceFallDistance;
    @Configurable(fullPath="combat.mace", label="ignore-fall-distance", comment="Skips mace fall distance calculation to disable damage scaling.")
    public static boolean disableMaceFallDistanceDamage;
    @Configurable(fullPath="combat", label="legacy-tracking-order", comment="An alternative entity tracking order to have more consistent entity-tracking updates.")
    public static boolean legacyTrackingOrder;
    @Configurable(fullPath="combat", label="disable-armor-reduction-limit", comment="Disables armor damage reduction limits.")
    public static boolean disableArmorReductionLimit;
    @Configurable(fullPath="combat", comment="Enabling this option makes players always take rising knockback.")
    public static boolean disableKnockbackScaling;
    @Configurable(fullPath="combat", comment="Disables shield effectiveness.")
    public static boolean disableShieldEffectiveness;
    @Configurable(fullPath="combat", comment="Enables 1.8 sword blocking.")
    public static boolean enableSwordBlocking;
    @Configurable(fullPath="combat", comment="Reverts enchanted golden apple effects to 1.8 version.")
    public static boolean oldEnchantedGappleEffects;
    @Configurable(fullPath="combat", comment="Reverts explosion blast protection knockback to 1.20.4 version.")
    public static boolean oldBlastProtection;
    @Configurable(fullPath="combat", comment="Reverts armor protection to 1.8 version.")
    public static boolean revertArmorProtection;
    @Configurable(fullPath="combat", comment="Disables Netherite Armor Knockback Resistance")
    public static boolean disableNetheriteKnockbackResistance;
    @Configurable(fullPath="combat", comment="Reverts sharpness buff to 1.8 version.")
    public static boolean oldSharpnessDamageBuff;
    @Configurable(fullPath="combat", comment="Disables criticals if player is sprinting.")
    public static boolean preventCriticalsIfSprinting;
    @Configurable(fullPath="combat", comment="Disables 1.9+ hit delay.")
    public static boolean disableHitDelay;
    @Configurable(fullPath="combat", comment="Enables 1.8 Bow Boosting.")
    public static boolean enableBowBoosting;
    @Configurable(fullPath="combat", comment="This will cause projectiles to have old collision from 1.8.")
    public static boolean oldCollisionsProjectile;
    @Configurable(fullPath="combat", comment="Fixes projectiles sometimes passing through players.")
    public static boolean accurateProjectileCollisions;
    @Configurable(fullPath="combat", comment="Disables the sweeping edge effect of swords.")
    public static boolean disableSweepingEdge;
    @Configurable(fullPath="combat", comment="This will make fishing hooks knockback entities when struck.")
    public static boolean fishingHooksDoKnockback;
    @Configurable(fullPath="combat", comment="This will make fishing hooks pull entities toward the player when reeling.")
    public static boolean fishingHooksPullEntities;
    @Configurable(fullPath="combat", comment="This will make tools (axes, swords, pickaxes...) damage to be what it was in 1.8.")
    public static boolean oldToolAttackDamage;
    @Configurable(fullPath="combat", comment="Configures the amount of damage modifier per critical hit.")
    public static double criticalModifier;
    @Configurable(fullPath="combat.knockback", comment="This will make knockback to be what it was in 1.8.")
    public static boolean oldKnockback;
    @Configurable(fullPath="combat.knockback", label="vertical", comment="Modifier for vertical knockback.")
    public static double knockbackVertical;
    @Configurable(fullPath="combat.knockback", label="horizontal", comment="Modifier for horizontal knockback.")
    public static double knockbackHorizontal;
    @Configurable(fullPath="combat.knockback", label="friction", comment="Modifier for knockback friction.")
    public static double knockbackFriction;
    @Configurable(fullPath="combat.knockback", label="verticalLimit", comment="Vertical limit of applied knockback.")
    public static double knockbackVerticalLimit;
    @Configurable(fullPath="experimental", rec="true", comment="Optimizes player movement by reducing chunk source updates.")
    public static boolean reducePlayerChunkSourceUpdates;
    @Configurable(fullPath="experimental", comment="Disables the Paper chunk load version check (This allows, for example, to load chunks from 1.20.2 to 1.20.1).")
    public static boolean disableChunkNewerVersionLoadCheck;
    @Configurable(fullPath="experimental", comment="Rewrites the block palette to be more compact which may reduce cache misses")
    public static boolean compactPalettes;
    @Configurable(fullPath="experimental", label="netty-transport-type", rec="EPOLL", comment="Allows changing the transport type used by Netty.\nOptions:\n  - IO_URING: High-performance Linux transport using io_uring for minimal syscalls and low latency (Linux kernel \u2265 5.4).\n  - KQUEUE: Event notification mechanism optimized for BSD/macOS systems.\n  - EPOLL: Scalable Linux transport using epoll for efficient I/O multiplexing.\n  - NIO: Java's built-in non-blocking I/O, works on all platforms but generally slower.\n")
    public static String nettyTransportTypeName;
    public static NettyTransportType nettyTransportType;
    @Configurable(fullPath="developer", comment="Allows the recalculation of out of bounds region files to allow instantaneous region pasting.")
    public static boolean recalculateChunksOutOfBounds;
    @Configurable(fullPath="developer", comment="Skips validation for vanilla enchantment levels.")
    public static boolean allowInvalidEnchantLevels;
    @Configurable(fullPath="developer", comment="The minimum upward movement (in blocks) required to count as a jump.\nVanilla uses > 0.0, meaning any tiny upward movement is treated as a jump.\nRaising this can reduce false positives from very small vertical changes\ncaused by lag, slabs, carpets, or floating-point precision.\nLowering it makes jump detection more sensitive.\n")
    public static double minJumpVerticalDeltaThreshold;
    @Configurable(fullPath="developer", comment="Disables API DataVersion checks.")
    public static boolean disableDataVersionChecks;
    @Configurable(fullPath="developer", comment="Disables Spigot AsyncCatcher to allow operations like world loading to happen async.")
    public static boolean disableAsyncCatcher;
    @Configurable(fullPath="developer", comment="Skips world session.lock file validation")
    public static boolean disableSessionLockFile;
    @Configurable(fullPath="developer", comment="Prevents reuse of world time packets.")
    public static boolean disableWorldTimePacketReuse;
    @Configurable(fullPath="developer", comment="Allows dispatching ItemDamageEvent calls for zero-damage values.")
    public static boolean callItemDamageEventForZeroDamage;
    @Configurable(fullPath="developer", comment="Prevents sending shoot sounds to the player when the shoot event is cancelled.")
    public static boolean cancelArrowShootSoundWhenShootEventIsCancelled;
    @Configurable(fullPath="developer", comment="Prevents passengers from being dismounted from a player when teleporting.")
    public static boolean retainPassengersForAPITeleports;
    @Configurable(fullPath="developer", rec="false (only compatible with custom proxy)", comment="Adds the packet ID before compressing packet data for custom efficient decoding process.")
    public static boolean addPacketIdBeforeCompressedData;
    @Configurable(fullPath="misc", comment="Skips sending particles feedback to sources that aren't a player (i.e server console)")
    public static boolean sendParticleFeedbackToNonPlayers;
    @Configurable(fullPath="misc", comment="Unlocks all recipes for players when joining.")
    public static boolean unlockAllRecipes;
    @Configurable(fullPath="misc", comment="Makes Paper's max-joins-per-tick setting work per second instead of per tick.")
    public static boolean throttleLoginsPerSecond;
    @Configurable(fullPath="misc", comment="Disables the join/quit messages in chat.")
    public static boolean disableJoinQuitMessage;
    @Configurable(fullPath="misc.log-cleaner", label="enabled", comment="Clean old logs inside server's logs folder.")
    public static boolean enableLogCleaner;
    @Configurable(fullPath="misc.log-cleaner", label="older-than", comment="Delete logs older than X days on server startup.")
    public static int maxLogFileAgeInDays;
    @Configurable(fullPath="misc.log-cleaner", label="max-count", rec="-1 (disabled)", comment="Retains only X number of log files on server startup.")
    public static int maxLogFileCount;
    @Configurable(fullPath="misc.sentry", label="dsn", comment="Sentry DSN for improved error logging")
    public static String sentryDSN;
    @Configurable(fullPath="misc.sentry", label="tags", comment="Defines Sentry tags for easier data filter and sorting.")
    public static List<String> sentryTags;
    @Configurable(fullPath="fixes", comment="Disables the unsupported post-processing warning that appears on server startup.")
    public static boolean disableUnsupportedPostProcessingWarning;
    @Configurable(fullPath="fixes", comment="Prevents tracking unacknowledged chat messages to avoid player kicks.")
    public static boolean disableUnacknowledgedChatKick;
    @Configurable(fullPath="fixes", comment="Prevents plugins from parsing placeholders in unintended ways.")
    public static boolean fixPluginPlaceholderExploits;
    @Configurable(fullPath="fixes", comment="Allows tripwire hook duplication to work again.")
    public static boolean allowTripwireDisarmingExploit;
    @Configurable(fullPath="fixes", comment="Fixes ghost blocks caused by offhand placement.")
    public static boolean fixOffHandGhostBlocks;
    @Configurable(fullPath="fixes", comment="Fixes right click actions/offhand swings resetting attack cooldown.")
    public static boolean fixRightClickOffhandCooldown;
    @Configurable(fullPath="fixes", comment="Fixes knockback being sent even when velocity is zero.")
    public static boolean dontSendKnockbackIfZero;
    @Configurable(fullPath="fixes", comment="Enables running secure seed logic.")
    public static boolean useSecureSeedLogic;
    @Configurable(fullPath="fixes", rec="true", comment="Disables saving snowball entities. This patches certain lag machines.")
    public static boolean disableSavingSnowballs;
    @Configurable(fullPath="fixes", rec="true", comment="Disables saving firework entities. This patches certain lag machines.")
    public static boolean disableSavingFireworks;
    @Configurable(fullPath="fixes", comment="Makes hoppers respect potions custom max stack size when hopper-amount > 1.")
    public static boolean respectCustomPotionsMaxStackSizeOnHoppers;
    @Configurable(fullPath="limiters.item", label="max-merge-attempts-per-tick", rec="100-200", comment="Limits the amount of item merging attempts per tick.")
    public static int maxItemMergeAttemptsPerTick;
    @Configurable(fullPath="limiters.projectile", comment="Limits the amount of chunk loads per tick by projectiles.")
    public static int maxProjectileLoadsPerTick;
    @Configurable(fullPath="limiters.projectile", comment="Limits the amount of chunk loads per projectile before getting removed.")
    public static int maxProjectileLoadsPerProjectile;
    @Configurable(fullPath="limiters.remove-excess", comment="Removes excess minecarts vehicles on collision.")
    public static boolean removeExcessMinecarts;
    @Configurable(fullPath="limiters.remove-excess", comment="Removes excess boats vehicles on collision.")
    public static boolean removeExcessBoats;
    @Configurable(fullPath="limiters.remove-excess", comment="Configures the limit of minecart per collision before removing them.")
    public static int excessMinecartsLimit;
    @Configurable(fullPath="limiters.remove-excess", comment="Configures the limit of boat per collision before removing them.")
    public static int excessBoatsLimit;
    @Configurable(fullPath="particles", comment="Disables entity fall particles.")
    public static boolean disableFallParticles;
    @Configurable(fullPath="particles", comment="Disables entity death particles.")
    public static boolean disableDeathParticles;
    @Configurable(fullPath="particles", comment="Disables player block break particles.")
    public static boolean disableBlockBreakParticles;
    @Configurable(fullPath="particles", comment="Disables effect particles.")
    public static boolean disableEffectParticles;
    @Configurable(fullPath="particles", comment="Disables entity water splash particles.")
    public static boolean disableWaterSplashParticles;
    @Configurable(fullPath="particles", comment="Disables bubble columns particles.")
    public static boolean disableBubbleColumnParticles;
    @Configurable(fullPath="particles", comment="Disables mob spawner particles.")
    public static boolean disableSpawnerParticles;
    @Configurable(fullPath="particles", comment="Disables new combat particles.")
    public static boolean disableNewCombatParticles;
    @Configurable(fullPath="sounds", comment="Disables shoulder entity ambient sound.")
    public static boolean disableShoulderEntityAmbientSound;
    @Configurable(fullPath="sounds", comment="Disables piglin angry sound.")
    public static boolean disablePiglinAngerSound;
    @Configurable(fullPath="sounds", comment="Disables entity footstep particle.")
    public static boolean disableFootStepSounds;
    @Configurable(fullPath="sounds", comment="Disables new combat sounds.")
    public static boolean disableNewCombatSounds;
    @Configurable(fullPath="sounds", comment="Disables shield sounds.")
    public static boolean disableShieldSounds;
    @Configurable(fullPath="sounds", comment="Disables piston sounds.")
    public static boolean disablePistonSounds;
    @Configurable(fullPath="performance.packet-reducer", label="enabled", comment="Enables the packet reducer logic.")
    public static boolean enablePacketReducer;
    @Configurable(fullPath="performance.packet-reducer.fire-packets", rec="true", label="enabled", comment="Prevents sending fire packets if entity has fire resistance.")
    public static boolean reduceFirePacketSending;
    @Configurable(fullPath="performance.packet-reducer.fire-packets", label="ignore-invisible", comment="Exempts invisible entities from fire packet reducing.")
    public static boolean reduceFirePacketSendingIgnoreInvisiblePlayers;
    @Configurable(fullPath="performance", rec="true", comment="Throttles AI goal selector in entity inactive ticks.")
    public static boolean throttleInactiveGoalSelector;
    @Configurable(fullPath="performance", rec="true", comment="Optimises datapack operations.")
    public static boolean optimiseDataPacks;
    @Configurable(fullPath="performance", comment="Caches world configurations to reduce I/O operations.")
    public static boolean cacheWorldConfigurations;
    @Configurable(fullPath="performance", rec="true", comment="Disables server debug logging to improve performance.")
    public static boolean disableServerDebug;
    @Configurable(fullPath="performance.biome-seed", label="enabled", rec="true", comment="Optimises biome seed obfuscation by using a faster algorithm.")
    public static boolean fastBiomeSeedObfuscation;
    @Configurable(fullPath="performance.biome-seed", label="obfuscation-key", comment="Defines the obfuscation key used for biome generation.")
    public static long biomeSeedObfuscationKey;
    @Configurable(fullPath="performance.dynamic-brain", comment="Throttles entity brain logic based on the distance of the nearest player.", label="enabled")
    public static boolean enableDAB;
    @Configurable(fullPath="performance.dynamic-brain", comment="Determines how far away an entity has to be from the player to start being throttled.", label="minimum-distance")
    public static int minimumDABDistance;
    @Configurable(fullPath="performance.dynamic-brain", comment="Determines how often in ticks, the furthest entity will get their behavior and pathfinders ticked.", label="maximum-activation-priority")
    public static int maximumDABActivationPriority;
    @Configurable(fullPath="performance.dynamic-brain", comment="Determines how much distance modifies an entity tick frequency. F=(distanceToPlayer^2) / (2^value)", label="activation-distance-modifier")
    public static int activationDistanceDABModifier;
    @Configurable(fullPath="performance.dynamic-brain", comment="Determines which entities wont be affected by Dynamic Brain logic.", label="disabled-entities")
    public static List<String> dabDisabledEntities;
    @Configurable(fullPath="performance", rec="false", comment="Disables the light checks for monsters that are not moving or attacking.")
    public static boolean disableMonsterNoActionTimeLightChecks;
    @Configurable(fullPath="performance", rec="false", shouldSkip="true", comment="Optimizes how container data is loaded to improve performance.")
    public static boolean optimizedContainerLoading;
    @Configurable(fullPath="performance", rec="true (causes lazy recipe suggestion updates)", comment="Disables the criterion trigger for achievements which can be heavier sometimes (Advancements will not work!).")
    public static boolean disableCriterionTrigger;
    @Configurable(fullPath="performance", rec="true", comment="Optimises block entities operations.")
    public static boolean optimiseBlockEntities;
    @Configurable(fullPath="performance.virtual-threads", label="enabled", comment="Enables the use of Java 21+ Virtual Threads.")
    public static boolean enableVirtualThreads;
    @Configurable(fullPath="performance.virtual-threads", label="bukkit-scheduler", comment="Uses virtual threads for the Bukkit scheduler.")
    public static boolean enableBukkitSchedulerVirtualThreads;
    @Configurable(fullPath="performance.virtual-threads", label="chat-scheduler", comment="Uses virtual threads for the Chat scheduler.")
    public static boolean enableChatSchedulerVirtualThreads;
    @Configurable(fullPath="performance.virtual-threads", label="authenticator-scheduler", comment="Uses virtual threads for the Authenticator scheduler.")
    public static boolean enableAuthenticatorSchedulerVirtualThreads;
    @Configurable(fullPath="performance.virtual-threads", label="command-logging", comment="Uses virtual threads for logging commands.")
    public static boolean enableCommandLoggingVirtualThreads;
    @Configurable(fullPath="performance.virtual-threads", label="tab-completing", comment="Uses virtual threads for tab completing.")
    public static boolean enableTabCompletingVirtualThreads;
    @Configurable(fullPath="performance", comment="Disables block entity ticking such as hoppers, campfires, furnaces...")
    public static boolean disableBlockEntityTicking;
    @Configurable(fullPath="performance", comment="Disables moist checks for farmlands. This setting will cause farmland to never dry out")
    public static boolean alwaysMoistFarmland;
    @Configurable(fullPath="performance", comment="Disables moist checks for sugarcane. This setting will cause sugarcane to never dry out")
    public static boolean alwaysMoistSugarcane;
    @Configurable(fullPath="performance", comment="Check if cactus can survive before growing")
    public static boolean checkIfCactusCanSurviveBeforeGrowth;
    @Configurable(fullPath="performance.hoppers", label="enabled", comment="Optimises hoppers by using faster logic.")
    public static boolean optimiseHoppers;
    @Configurable(fullPath="performance.hoppers", rec="8", comment="Throttles the hopper for the specified amount of ticks if target container is full.")
    public static int throttleFullTargetContainer;
    @Configurable(fullPath="performance", comment="Prevents block snapshots from being created.")
    public static boolean disableBlockSnapshotCreation;
    @Configurable(fullPath="performance", comment="Disables spawner chunk tick iteration to drastically improve performance in case this feature is not needed.")
    public static boolean disableSpawnerChunkTickIteration;
    @Configurable(fullPath="performance", rec="false", comment="Optimises player pickup (adds pickup delay).")
    public static boolean optimisePlayerPickup;
    @Configurable(fullPath="performance", rec="true", comment="Optimises rails logic to improve minecart performance.")
    public static boolean optimiseRails;
    @Configurable(fullPath="performance", comment="Disables Bukkit Vanish API.")
    public static boolean disableBukkitVanishAPI;
    @Configurable(fullPath="performance.ticking", rec="true", comment="Enables an efficient tick limiter that acts when the server performance is compromised.")
    public static boolean enableEfficientTickLimiter;
    @Configurable(fullPath="performance.ticking.entity", rec="10", comment="Configure the amount of ticks should pass before updating entity line of sight.")
    public static int ticksBetweenLineOfSightUpdate;
    @Configurable(fullPath="performance.ticking.entity", rec="4-5", comment="Configure the amount of ticks should pass before checking for entities in water.")
    public static int ticksBetweenWaterChecks;
    @Configurable(fullPath="performance.ticking.entity", rec="1", comment="Configure the amount of ticks should pass before checking for entity equipment changes.")
    public static int ticksBetweenEquipmentUpdate;
    @Configurable(fullPath="performance.ticking.entity", rec="2", comment="Configure the amount of ticks should pass before updating fluids on entity eyes.")
    public static int ticksBetweenFluidOnEyes;
    @Configurable(fullPath="performance.ticking.entity", rec="3", comment="Configure the amount of ticks should pass before activating entities.")
    public static int ticksBetweenActivationRangeDelay;
    @Configurable(fullPath="performance.ticking.world", rec="1", comment="Configure the amount of ticks should pass before ticking raids.")
    public static int ticksBetweenRaidTicking;
    @Configurable(fullPath="limiters", label="non-tickable-entities", comment="Specify which entities should not be ticked.")
    public static List<String> nonTickingEntities;
    public static int startDABDistanceSquared;
    public static Map<String, Integer> trackingTickIntervals;
    public static Map<String, Integer> trackingRanges;
    private static transient /* synthetic */ String XzjNuzFnCv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public UniverseConfig(@NotNull String level) {
        this.level = level;
        UniverseConfig.readConfig(UniverseConfig.class, this);
    }

    public static void init(File configFile) {
        CONFIG_FILE = configFile;
        config = new YamlConfiguration();
        oldConfig = new YamlConfiguration();
        try {
            oldConfig.load(CONFIG_FILE);
        }
        catch (IOException iOException) {
        }
        catch (InvalidConfigurationException ex) {
            throw Throwables.propagate(ex);
        }
        config.options().header(HEADER);
        config.options().copyDefaults(true);
        version = 1;
        UniverseConfig.readConfig(UniverseConfig.class, null);
        if (!isReload) {
            isReload = true;
        }
    }

    public static void readConfig(Class<?> clazz, UniverseConfig instance) {
        for (Field field : clazz.getDeclaredFields()) {
            Object value;
            String fqpath;
            String label;
            Configurable annotation;
            if (!Modifier.isPublic(field.getModifiers()) || (annotation = field.getAnnotation(Configurable.class)) == null) continue;
            String fullPath = annotation.fullPath();
            String string = label = annotation.label().equals("_") ? field.getName().replace("_", "-") : annotation.label();
            if (Modifier.isStatic(field.getModifiers())) {
                fqpath = "%s.%s".formatted(fullPath, label);
                value = UniverseConfig.tryRead(field, annotation, fqpath, null, true);
                continue;
            }
            if (Modifier.isStatic(field.getModifiers()) || instance == null || (value = UniverseConfig.tryRead(field, annotation, fqpath = "world-settings.%s.%s.%s".formatted(instance.level, fullPath, label), instance, false)) != null) continue;
            fqpath = "world-settings.default.%s.%s".formatted(fullPath, label);
            value = UniverseConfig.tryRead(field, annotation, fqpath, instance, true);
        }
        for (AccessibleObject accessibleObject : clazz.getDeclaredMethods()) {
            if (!Modifier.isStatic(((Method)accessibleObject).getModifiers()) || !Modifier.isPrivate(((Method)accessibleObject).getModifiers()) || ((Method)accessibleObject).getParameterCount() != 0 || ((Method)accessibleObject).getReturnType() != Void.TYPE || ((Method)accessibleObject).getName().startsWith("lambda")) continue;
            ((Method)accessibleObject).setAccessible(true);
            try {
                ((Method)accessibleObject).invoke(null, new Object[0]);
            }
            catch (IllegalAccessException | InvocationTargetException e) {
                throw new RuntimeException(e);
            }
        }
        UniverseConfig.save();
    }

    private static Object tryRead(Field field, Configurable annotation, String path, Object instance, boolean setIfMissing) {
        boolean skipReload;
        Object value = null;
        boolean contains = config.contains(path);
        boolean bl = skipReload = isReload && Boolean.parseBoolean(annotation.shouldSkip());
        if (!contains && setIfMissing) {
            boolean commentExists;
            Object comment = annotation.comment();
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
            }
            catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
            config.set(path, value);
            boolean bl2 = commentExists = !((String)comment).isBlank();
            if (!recommendation.isBlank()) {
                if (commentExists) {
                    comment = (String)comment + "\n";
                }
                comment = (String)comment + "Recommended value: " + recommendation;
            }
            if (commentExists) {
                config.setComments(path, List.of(((String)comment).split("\n")));
            }
        } else if (contains) {
            try {
                if (!skipReload) {
                    value = config.get(path);
                    field.set(instance, value);
                }
            }
            catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return value;
    }

    public static void save() {
        try {
            config.save(CONFIG_FILE);
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    public void saveState() {
        for (Field field : UniverseConfig.class.getDeclaredFields()) {
            String fqpath;
            Object value;
            Configurable annotation;
            if (!Modifier.isPublic(field.getModifiers()) || (annotation = field.getAnnotation(Configurable.class)) == null) continue;
            String fullPath = annotation.fullPath();
            String label = annotation.label().equals("_") ? field.getName().replace("_", "-") : annotation.label();
            try {
                value = field.get(this);
            }
            catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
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
        UniverseConfig.save();
    }

    private static void ensureDefault(String key, Object defaultValue) {
        if (!config.contains(key)) {
            config.set(key, defaultValue);
        }
    }

    private static boolean getBoolean(String key, boolean defaultValue, String ... comment) {
        return UniverseConfig.getBoolean(key, null, defaultValue);
    }

    private static boolean getBoolean(String key, @Nullable String oldKey, boolean defaultValue) {
        UniverseConfig.ensureDefault(key, defaultValue);
        return config.getBoolean(key, defaultValue);
    }

    private static List<String> getStringList(String key, List<String> defaultValue, String ... comment) {
        return UniverseConfig.getStringList(key, null, defaultValue);
    }

    private static List<String> getStringList(String key, @Nullable String oldKey, List<String> defaultValue) {
        UniverseConfig.ensureDefault(key, defaultValue);
        return config.getStringList(key);
    }

    private static int getInt(String key, int defaultValue, String ... comment) {
        return UniverseConfig.getInt(key, null, defaultValue);
    }

    private static int getInt(String key, @Nullable String oldKey, int defaultValue) {
        UniverseConfig.ensureDefault(key, defaultValue);
        return config.getInt(key, defaultValue);
    }

    private static String getString(String key, String defaultValue, String ... comment) {
        return UniverseConfig.getString(key, null, defaultValue);
    }

    private static String getString(String key, @Nullable String oldKey, String defaultValue) {
        UniverseConfig.ensureDefault(key, defaultValue);
        return config.getString(key, defaultValue);
    }

    private static List<?> getList(String key, List<?> defaultValue) {
        UniverseConfig.ensureDefault(key, defaultValue);
        return config.getList(key, defaultValue);
    }

    private static void nonTickingEntities() {
        nonTickingEntities = UniverseConfig.getList("limiters.non-tickable-entities", Collections.emptyList());
        nonTickingEntities = UniverseConfig.convertListToUppercase(nonTickingEntities);
    }

    private static void entityLoadChunks() {
        entityLoadChunks = UniverseConfig.getList("behavior.load-chunks.entities", Collections.emptyList());
        entityLoadChunks = UniverseConfig.convertListToUppercase(entityLoadChunks);
    }

    private static void entityDisabledGoals() {
        entityDisabledGoals = UniverseConfig.getList("behavior.disable-goals.entities", Collections.emptyList());
        entityDisabledGoals = UniverseConfig.convertListToUppercase(entityDisabledGoals);
    }

    private static void entityDisabledEquipmentPopulation() {
        entityDisabledEquipmentPopulation = UniverseConfig.getList("behavior.disable-default-equipment-population", Collections.emptyList());
        entityDisabledEquipmentPopulation = UniverseConfig.convertListToUppercase(entityDisabledGoals);
    }

    private static void projectileHitBox() {
        projectileHitBox = UniverseConfig.getList("behavior.projectile-hit-box.entities", Collections.emptyList());
        projectileHitBox = UniverseConfig.convertListToUppercase(projectileHitBox);
    }

    private static void entityWaterSensitive() {
        entityWaterSensitive = UniverseConfig.getList("behavior.water-sensitive.entities", Collections.emptyList());
        entityWaterSensitive = UniverseConfig.convertListToUppercase(entityWaterSensitive);
    }

    private static void nettyTransportType() {
        String transportType = UniverseConfig.getString("experimental.netty-transport-type", "EPOLL", new String[0]);
        nettyTransportType = NettyTransportType.fromName(transportType);
    }

    private static void dynamicBrain() {
        dabDisabledEntities = UniverseConfig.getList("performance.dynamic-brain.disabled-entities", Collections.emptyList());
        dabDisabledEntities = UniverseConfig.convertListToLowercase(dabDisabledEntities);
        startDABDistanceSquared = minimumDABDistance * minimumDABDistance;
    }

    private static void trackingUpdateIntervals() {
        entityUpdateInterval = UniverseConfig.getList("behavior.entity-update-interval", Collections.singletonList("PLAYER:2"));
        trackingTickIntervals.clear();
        for (String entry : entityUpdateInterval) {
            if (!entry.contains(":")) continue;
            String[] parsedParts = entry.split(":", 2);
            if (parsedParts.length < 1) {
                return;
            }
            trackingTickIntervals.put(parsedParts[0].toUpperCase(Locale.ROOT), Integer.valueOf(parsedParts[1]));
        }
    }

    private static void trackingRange() {
        entityTrackingRange = UniverseConfig.getList("behavior.entity-tracking-range", Collections.singletonList("EXAMPLE:48"));
        trackingRanges.clear();
        for (String entry : entityTrackingRange) {
            if (!entry.contains(":")) continue;
            String[] parsedParts = entry.split(":", 2);
            if (parsedParts.length < 1) {
                return;
            }
            trackingRanges.put(parsedParts[0].toUpperCase(Locale.ROOT), Integer.valueOf(parsedParts[1]));
        }
    }

    private static void sentryDSN() {
        String sentryEnvironment = System.getenv("SENTRY_DSN");
        String sentryConfig = UniverseConfig.getString("misc.sentry.dsn", "", "Sentry DSN for improved error logging, leave blank to disable", "Obtain from https://sentry.io/");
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

    static {
        allowAsynchronousEventCalls = false;
        LEYMOOO_BUNDLE_PATCH = Boolean.getBoolean("universespigot.leymooo-bundle-patch");
        enableAsynchronousTracker = false;
        enableAsynchronousPathfinding = false;
        asynchronousPathfindingThreads = 2;
        enableAsynchronousChunkSending = false;
        enableAsynchronousMobSpawning = false;
        enableParallelWorldTicking = false;
        parallelWorldTickingThreads = 6;
        enableAsynchronousDataSaving = false;
        enableAsynchronousInventoryUpdates = false;
        enableAsynchronousPacketSending = false;
        disableBooks = false;
        disableBlockTicking = false;
        disableBlockEvents = false;
        disableFluidTicking = false;
        disableChunkTicking = false;
        disableEnchantmentTicking = false;
        disableBlockSurvivalChecks = false;
        disableCactusFlowerGrow = false;
        removePlayersFromTabList = false;
        alternativeKeepAlive = false;
        disableLocatorBar = false;
        disableMobWaterSensitivity = false;
        windChargesIgnoreExplosionKnockbackResistanceAttribute = false;
        cancelProjectileHitsWhenEventIsCancelled = false;
        retainPlayerMotionOnRelativeTeleports = false;
        alwaysAccurateProjectiles = false;
        disableProjectileMarginExpansion = false;
        allowTeleportationWithPassengers = false;
        disableInitialWorldSpawn = false;
        disableWorldDataSaving = false;
        disableChatReporting = false;
        disablePortalHandling = false;
        disableActivationRange = false;
        disableEntityAI = false;
        disableEntityBrain = false;
        disableEntityCollisions = false;
        disableTurtleHelmetTicking = false;
        oldDeathItemDropBehavior = false;
        revertFoodRegeneration = false;
        cookSpeedMultiplier = 1.0;
        onlyPlayersPushEntities = false;
        disableEntitySuffocationCheck = false;
        disableEntityWorldBorderDamageCheck = false;
        disableLavaCatchesBlocksOnFire = false;
        disableLeafDecay = false;
        disableDripLeafInsideCheck = false;
        openChestWithBlockOnTop = false;
        disableEndCrystalRespawn = false;
        disableDragonFightTicking = false;
        disableWardenSpawnTracking = false;
        disableSleepAnnounceStatus = false;
        disablePlayerStats = false;
        disableWeatherCycle = false;
        disableSkyBrightnessUpdates = false;
        disableDolphinTreasureGoal = false;
        useInitialEntityTrackingRange = false;
        disableTrialChambersGeneration = false;
        disableAncientDebrisGeneration = false;
        mineshaftMinYLevel = -65;
        strongholdMinYLevel = -65;
        strongholdMaxYLevel = 321;
        strengthBaseModifier = 3.0;
        speedBaseModifier = 0.2;
        speedIncrementalModifier = 0.1;
        useSwiftnessCurveAlgorithm = false;
        useCustomRegenerationAlgorithm = false;
        goldenAppleRegenTicks = 100;
        goldenAppleRegenAmplifier = 1;
        regenerationHealTicks = 50;
        disableSwimmingPose = false;
        disablePlayerPoseCollisionCheck = false;
        projectileHitBox = Collections.singletonList("EXAMPLE;0.67;0.3;0.67");
        entityDisabledGoals = Collections.singletonList("EXAMPLE");
        entityDisabledEquipmentPopulation = Collections.singletonList("EXAMPLE");
        entityLoadChunks = Collections.singletonList("EXAMPLE");
        entityWaterSensitive = Collections.singletonList("EXAMPLE");
        entityUpdateInterval = Collections.singletonList("PLAYER:2");
        entityTrackingRange = Collections.singletonList("EXAMPLE:48");
        ticksBeforeKillerReset = 100;
        disableVexCollisions = false;
        disableBlockLightUpdates = false;
        disableGrassLightChecks = false;
        disableSnowLightChecks = false;
        disableSpawnerLightChecks = false;
        spawnerMinSpawnDelay = 200;
        spawnerMaxSpawnDelay = 800;
        spawnerSpawnCount = 4;
        spawnerMaxNearbyEntities = 6;
        spawnerRequiredPlayerRange = 16;
        spawnerSpawnRange = 4;
        disableSpawnerMaxNearbyCheck = false;
        disableSpawnerCheckForNearbyPlayers = false;
        disableSpawnerCollisionCheck = false;
        disableSpawnerRulesCheck = false;
        oldRaidBehavior = false;
        raidersDropOminousBottles = false;
        limitMaceFallDistance = -1.0;
        disableMaceFallDistanceDamage = false;
        legacyTrackingOrder = false;
        disableArmorReductionLimit = false;
        disableKnockbackScaling = false;
        disableShieldEffectiveness = false;
        enableSwordBlocking = false;
        oldEnchantedGappleEffects = false;
        oldBlastProtection = false;
        revertArmorProtection = false;
        disableNetheriteKnockbackResistance = false;
        oldSharpnessDamageBuff = false;
        preventCriticalsIfSprinting = true;
        disableHitDelay = false;
        enableBowBoosting = false;
        oldCollisionsProjectile = false;
        accurateProjectileCollisions = false;
        disableSweepingEdge = false;
        fishingHooksDoKnockback = false;
        fishingHooksPullEntities = true;
        oldToolAttackDamage = false;
        criticalModifier = 1.5;
        oldKnockback = false;
        knockbackVertical = 0.4;
        knockbackHorizontal = 0.4;
        knockbackFriction = 2.0;
        knockbackVerticalLimit = 0.4f;
        reducePlayerChunkSourceUpdates = false;
        disableChunkNewerVersionLoadCheck = false;
        compactPalettes = false;
        nettyTransportTypeName = "EPOLL";
        recalculateChunksOutOfBounds = false;
        allowInvalidEnchantLevels = false;
        minJumpVerticalDeltaThreshold = 0.0;
        disableDataVersionChecks = false;
        disableAsyncCatcher = false;
        disableSessionLockFile = false;
        disableWorldTimePacketReuse = false;
        callItemDamageEventForZeroDamage = false;
        cancelArrowShootSoundWhenShootEventIsCancelled = false;
        retainPassengersForAPITeleports = false;
        addPacketIdBeforeCompressedData = false;
        sendParticleFeedbackToNonPlayers = true;
        unlockAllRecipes = false;
        throttleLoginsPerSecond = false;
        disableJoinQuitMessage = false;
        enableLogCleaner = false;
        maxLogFileAgeInDays = 30;
        maxLogFileCount = -1;
        sentryDSN = "";
        sentryTags = Collections.emptyList();
        disableUnsupportedPostProcessingWarning = false;
        disableUnacknowledgedChatKick = false;
        fixPluginPlaceholderExploits = false;
        allowTripwireDisarmingExploit = false;
        fixOffHandGhostBlocks = false;
        fixRightClickOffhandCooldown = false;
        dontSendKnockbackIfZero = false;
        useSecureSeedLogic = false;
        disableSavingSnowballs = false;
        disableSavingFireworks = false;
        respectCustomPotionsMaxStackSizeOnHoppers = false;
        maxItemMergeAttemptsPerTick = -1;
        maxProjectileLoadsPerTick = 10;
        maxProjectileLoadsPerProjectile = 10;
        removeExcessMinecarts = false;
        removeExcessBoats = false;
        excessMinecartsLimit = 10;
        excessBoatsLimit = 10;
        disableFallParticles = false;
        disableDeathParticles = false;
        disableBlockBreakParticles = false;
        disableEffectParticles = false;
        disableWaterSplashParticles = false;
        disableBubbleColumnParticles = false;
        disableSpawnerParticles = false;
        disableNewCombatParticles = false;
        disableShoulderEntityAmbientSound = false;
        disablePiglinAngerSound = false;
        disableFootStepSounds = false;
        disableNewCombatSounds = false;
        disableShieldSounds = false;
        disablePistonSounds = false;
        enablePacketReducer = false;
        reduceFirePacketSending = false;
        reduceFirePacketSendingIgnoreInvisiblePlayers = false;
        throttleInactiveGoalSelector = true;
        optimiseDataPacks = false;
        cacheWorldConfigurations = false;
        disableServerDebug = false;
        fastBiomeSeedObfuscation = false;
        biomeSeedObfuscationKey = ThreadLocalRandom.current().nextLong();
        enableDAB = false;
        minimumDABDistance = 12;
        maximumDABActivationPriority = 20;
        activationDistanceDABModifier = 9;
        dabDisabledEntities = Collections.emptyList();
        disableMonsterNoActionTimeLightChecks = false;
        optimizedContainerLoading = false;
        disableCriterionTrigger = false;
        optimiseBlockEntities = false;
        enableVirtualThreads = false;
        enableBukkitSchedulerVirtualThreads = false;
        enableChatSchedulerVirtualThreads = false;
        enableAuthenticatorSchedulerVirtualThreads = false;
        enableCommandLoggingVirtualThreads = false;
        enableTabCompletingVirtualThreads = false;
        disableBlockEntityTicking = false;
        alwaysMoistFarmland = false;
        alwaysMoistSugarcane = false;
        checkIfCactusCanSurviveBeforeGrowth = false;
        optimiseHoppers = false;
        throttleFullTargetContainer = 8;
        disableBlockSnapshotCreation = false;
        disableSpawnerChunkTickIteration = false;
        optimisePlayerPickup = false;
        optimiseRails = false;
        disableBukkitVanishAPI = false;
        enableEfficientTickLimiter = false;
        ticksBetweenLineOfSightUpdate = 1;
        ticksBetweenWaterChecks = 1;
        ticksBetweenEquipmentUpdate = 1;
        ticksBetweenFluidOnEyes = 1;
        ticksBetweenActivationRangeDelay = 1;
        ticksBetweenRaidTicking = 1;
        nonTickingEntities = Collections.singletonList("EXAMPLE");
        trackingTickIntervals = new HashMap<String, Integer>();
        trackingRanges = new HashMap<String, Integer>();
    }
}

