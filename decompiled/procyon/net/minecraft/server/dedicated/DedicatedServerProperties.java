// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dedicated;

import com.mojang.serialization.DataResult;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import java.util.Objects;
import net.minecraft.resources.Identifier;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.permissions.PermissionLevel;
import java.util.List;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.util.StrictJsonParser;
import com.google.common.base.Strings;
import net.minecraft.network.chat.Component;
import net.minecraft.core.RegistryAccess;
import java.nio.file.Path;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import java.util.Locale;
import net.minecraft.util.GsonHelper;
import com.google.gson.JsonObject;
import com.universeprojects.util.secureseed.Globals;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.util.Mth;
import java.util.concurrent.TimeUnit;
import net.minecraft.server.jsonrpc.security.SecurityConfig;
import java.util.function.Function;
import java.util.function.IntFunction;
import joptsimple.OptionSet;
import java.util.Properties;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.server.MinecraftServer;
import java.util.Optional;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.level.GameType;
import net.minecraft.world.Difficulty;
import com.google.common.base.Splitter;
import java.util.regex.Pattern;
import org.slf4j.Logger;

public class DedicatedServerProperties extends Settings<DedicatedServerProperties>
{
    static final Logger LOGGER;
    private static final Pattern SHA1;
    private static final Splitter COMMA_SPLITTER;
    public final boolean debug;
    public static final String MANAGEMENT_SERVER_TLS_ENABLED_KEY = "management-server-tls-enabled";
    public static final String MANAGEMENT_SERVER_TLS_KEYSTORE_KEY = "management-server-tls-keystore";
    public static final String MANAGEMENT_SERVER_TLS_KEYSTORE_PASSWORD_KEY = "management-server-tls-keystore-password";
    public final boolean onlineMode;
    public final boolean preventProxyConnections;
    public final String serverIp;
    public final MutableValue<Boolean> allowFlight;
    public final MutableValue<String> motd;
    public final boolean codeOfConduct;
    public final String bugReportLink;
    public final MutableValue<Boolean> forceGameMode;
    public final MutableValue<Boolean> enforceWhitelist;
    public final MutableValue<Difficulty> difficulty;
    public final MutableValue<GameType> gameMode;
    public final String levelName;
    public final int serverPort;
    public final boolean managementServerEnabled;
    public final String managementServerHost;
    public final int managementServerPort;
    public final String managementServerSecret;
    public final boolean managementServerTlsEnabled;
    public final String managementServerTlsKeystore;
    public final String managementServerTlsKeystorePassword;
    public final String managementServerAllowedOrigins;
    public final Boolean announcePlayerAchievements;
    public final boolean enableQuery;
    public final int queryPort;
    public final boolean enableRcon;
    public final int rconPort;
    public final String rconPassword;
    public final boolean hardcore;
    public final boolean useNativeTransport;
    public final MutableValue<Integer> spawnProtection;
    public final MutableValue<LevelBasedPermissionSet> opPermissions;
    public final LevelBasedPermissionSet functionPermissions;
    public final long maxTickTime;
    public final int maxChainedNeighborUpdates;
    public final int rateLimitPacketsPerSecond;
    public final MutableValue<Integer> viewDistance;
    public final MutableValue<Integer> simulationDistance;
    public final MutableValue<Integer> maxPlayers;
    public final int networkCompressionThreshold;
    public final boolean broadcastRconToOps;
    public final boolean broadcastConsoleToOps;
    public final int maxWorldSize;
    public final boolean syncChunkWrites;
    public final String regionFileComression;
    public final boolean enableJmxMonitoring;
    public final MutableValue<Boolean> enableStatus;
    public final MutableValue<Boolean> hideOnlinePlayers;
    public final MutableValue<Integer> entityBroadcastRangePercentage;
    public final String textFilteringConfig;
    public final int textFilteringVersion;
    public final Optional<MinecraftServer.ServerResourcePackInfo> serverResourcePackInfo;
    public final DataPackConfig initialDataPackConfiguration;
    public final MutableValue<Integer> playerIdleTimeout;
    public final MutableValue<Integer> statusHeartbeatInterval;
    public final MutableValue<Boolean> whiteList;
    public final boolean enforceSecureProfile;
    public final boolean logIPs;
    public MutableValue<Integer> pauseWhenEmptySeconds;
    private final WorldDimensionData worldDimensionData;
    public final WorldOptions worldOptions;
    public MutableValue<Boolean> acceptsTransfers;
    public final String rconIp;
    
    public DedicatedServerProperties(final Properties properties, final OptionSet optionset) {
        super(properties, optionset);
        this.debug = this.get("debug", false);
        this.onlineMode = this.get("online-mode", true);
        this.preventProxyConnections = this.get("prevent-proxy-connections", false);
        this.serverIp = this.get("server-ip", "");
        this.allowFlight = this.getMutable("allow-flight", false);
        this.motd = this.getMutable("motd", "A Minecraft Server");
        this.codeOfConduct = this.get("enable-code-of-conduct", false);
        this.bugReportLink = this.get("bug-report-link", "");
        this.forceGameMode = this.getMutable("force-gamemode", false);
        this.enforceWhitelist = this.getMutable("enforce-whitelist", false);
        this.difficulty = this.getMutable("difficulty", (Function<String, Difficulty>)Settings.dispatchNumberOrString((IntFunction<V>)Difficulty::byId, (Function<String, V>)Difficulty::byName), Difficulty::getKey, Difficulty.EASY);
        this.gameMode = this.getMutable("gamemode", (Function<String, GameType>)Settings.dispatchNumberOrString((IntFunction<V>)GameType::byId, (Function<String, V>)GameType::byName), GameType::getName, GameType.SURVIVAL);
        this.levelName = this.get("level-name", "world");
        this.serverPort = this.get("server-port", 25565);
        this.managementServerEnabled = this.get("management-server-enabled", false);
        this.managementServerHost = this.get("management-server-host", "localhost");
        this.managementServerPort = this.get("management-server-port", 0);
        this.managementServerSecret = this.get("management-server-secret", SecurityConfig.generateSecretKey());
        this.managementServerTlsEnabled = this.get("management-server-tls-enabled", true);
        this.managementServerTlsKeystore = this.get("management-server-tls-keystore", "");
        this.managementServerTlsKeystorePassword = this.get("management-server-tls-keystore-password", "");
        this.managementServerAllowedOrigins = this.get("management-server-allowed-origins", "");
        this.announcePlayerAchievements = this.getLegacyBoolean("announce-player-achievements");
        this.enableQuery = this.get("enable-query", false);
        this.queryPort = this.get("query.port", 25565);
        this.enableRcon = this.get("enable-rcon", false);
        this.rconPort = this.get("rcon.port", 25575);
        this.rconPassword = this.get("rcon.password", "");
        this.hardcore = this.get("hardcore", false);
        this.useNativeTransport = this.get("use-native-transport", true);
        this.spawnProtection = this.getMutable("spawn-protection", 16);
        this.opPermissions = this.getMutable("op-permission-level", DedicatedServerProperties::deserializePermission, DedicatedServerProperties::serializePermission, LevelBasedPermissionSet.OWNER);
        this.functionPermissions = this.get("function-permission-level", DedicatedServerProperties::deserializePermission, DedicatedServerProperties::serializePermission, LevelBasedPermissionSet.GAMEMASTER);
        this.maxTickTime = this.get("max-tick-time", TimeUnit.MINUTES.toMillis(1L));
        this.maxChainedNeighborUpdates = this.get("max-chained-neighbor-updates", 1000000);
        this.rateLimitPacketsPerSecond = this.get("rate-limit", 0);
        this.viewDistance = this.getMutable("view-distance", 10);
        this.simulationDistance = this.getMutable("simulation-distance", 10);
        this.maxPlayers = this.getMutable("max-players", 20);
        this.networkCompressionThreshold = this.get("network-compression-threshold", 256);
        this.broadcastRconToOps = this.get("broadcast-rcon-to-ops", true);
        this.broadcastConsoleToOps = this.get("broadcast-console-to-ops", true);
        this.maxWorldSize = this.get("max-world-size", property -> Mth.clamp(property, 1, 29999984), 29999984);
        this.syncChunkWrites = (this.get("sync-chunk-writes", true) && Boolean.getBoolean("Paper.enable-sync-chunk-writes"));
        this.regionFileComression = this.get("region-file-compression", "deflate");
        this.enableJmxMonitoring = this.get("enable-jmx-monitoring", false);
        this.enableStatus = this.getMutable("enable-status", true);
        this.hideOnlinePlayers = this.getMutable("hide-online-players", false);
        this.entityBroadcastRangePercentage = this.getMutable("entity-broadcast-range-percentage", string1 -> Mth.clamp(Integer.parseInt(string1), 10, 1000), Integer.valueOf(100));
        this.textFilteringConfig = this.get("text-filtering-config", "");
        this.textFilteringVersion = this.get("text-filtering-version", 0);
        this.playerIdleTimeout = this.getMutable("player-idle-timeout", 0);
        this.statusHeartbeatInterval = this.getMutable("status-heartbeat-interval", 0);
        this.whiteList = this.getMutable("white-list", false);
        this.enforceSecureProfile = this.get("enforce-secure-profile", true);
        this.logIPs = this.get("log-ips", true);
        this.pauseWhenEmptySeconds = this.getMutable("pause-when-empty-seconds", -1);
        this.acceptsTransfers = this.getMutable("accepts-transfers", false);
        final String string = this.get("level-seed", "");
        final boolean flag = this.get("generate-structures", true);
        final long l = WorldOptions.parseSeed(string).orElse(WorldOptions.randomSeed());
        if (UniverseConfig.useSecureSeedLogic) {
            this.worldOptions = new WorldOptions(l, Globals.parseSeed(this.get("feature-level-seed", "")).orElse(Globals.createRandomWorldSeed()), flag, false);
        }
        else {
            this.worldOptions = new WorldOptions(l, flag, false);
        }
        this.worldDimensionData = new WorldDimensionData(this.get("generator-settings", property -> GsonHelper.parse(property.isEmpty() ? "{}" : property), new JsonObject()), this.get("level-type", property -> property.toLowerCase(Locale.ROOT), WorldPresets.NORMAL.identifier().toString()));
        this.serverResourcePackInfo = getServerPackInfo(this.get("resource-pack-id", ""), this.get("resource-pack", ""), this.get("resource-pack-sha1", ""), this.getLegacyString("resource-pack-hash"), this.get("require-resource-pack", false), this.get("resource-pack-prompt", ""));
        this.initialDataPackConfiguration = getDatapackConfig(this.get("initial-enabled-packs", String.join(",", WorldDataConfiguration.DEFAULT.dataPacks().getEnabled())), this.get("initial-disabled-packs", String.join(",", WorldDataConfiguration.DEFAULT.dataPacks().getDisabled())));
        final String rconIp = this.getStringRaw("rcon.ip");
        this.rconIp = ((rconIp == null) ? this.serverIp : rconIp);
    }
    
    public static DedicatedServerProperties fromFile(final Path path, final OptionSet optionset) {
        return new DedicatedServerProperties(Settings.loadFromFile(path), optionset);
    }
    
    public DedicatedServerProperties reload(final RegistryAccess registryAccess, final Properties properties, final OptionSet options) {
        return new DedicatedServerProperties(properties, options);
    }
    
    private static Component parseResourcePackPrompt(final String json) {
        if (!Strings.isNullOrEmpty(json)) {
            try {
                final JsonElement jsonElement = StrictJsonParser.parse(json);
                return ComponentSerialization.CODEC.parse(RegistryAccess.EMPTY.createSerializationContext((DynamicOps<Object>)JsonOps.INSTANCE), jsonElement).resultOrPartial(string -> DedicatedServerProperties.LOGGER.warn("Failed to parse resource pack prompt '{}': {}", json, string)).orElse(null);
            }
            catch (final Exception var2) {
                DedicatedServerProperties.LOGGER.warn("Failed to parse resource pack prompt '{}'", json, var2);
            }
        }
        return null;
    }
    
    private static Optional<MinecraftServer.ServerResourcePackInfo> getServerPackInfo(final String id, final String url, final String sha1, final String hash, final boolean isRequired, final String promptJson) {
        if (url.isEmpty()) {
            return Optional.empty();
        }
        String string;
        if (!sha1.isEmpty()) {
            string = sha1;
            if (!Strings.isNullOrEmpty(hash)) {
                DedicatedServerProperties.LOGGER.warn("resource-pack-hash is deprecated and found along side resource-pack-sha1. resource-pack-hash will be ignored.");
            }
        }
        else if (!Strings.isNullOrEmpty(hash)) {
            DedicatedServerProperties.LOGGER.warn("resource-pack-hash is deprecated. Please use resource-pack-sha1 instead.");
            string = hash;
        }
        else {
            string = "";
        }
        if (string.isEmpty()) {
            DedicatedServerProperties.LOGGER.warn("You specified a resource pack without providing a sha1 hash. Pack will be updated on the client only if you change the name of the pack.");
        }
        else if (!DedicatedServerProperties.SHA1.matcher(string).matches()) {
            DedicatedServerProperties.LOGGER.warn("Invalid sha1 for resource-pack-sha1");
        }
        final Component component = parseResourcePackPrompt(promptJson);
        UUID uuid;
        if (id.isEmpty()) {
            uuid = UUID.nameUUIDFromBytes(url.getBytes(StandardCharsets.UTF_8));
            DedicatedServerProperties.LOGGER.warn("resource-pack-id missing, using default of {}", uuid);
        }
        else {
            try {
                uuid = UUID.fromString(id);
            }
            catch (final IllegalArgumentException var10) {
                DedicatedServerProperties.LOGGER.warn("Failed to parse '{}' into UUID", id);
                return Optional.empty();
            }
        }
        return Optional.of(new MinecraftServer.ServerResourcePackInfo(uuid, url, string, isRequired, component));
    }
    
    private static DataPackConfig getDatapackConfig(final String initialEnabledPacks, final String initialDisabledPacks) {
        final List<String> parts = DedicatedServerProperties.COMMA_SPLITTER.splitToList(initialEnabledPacks);
        final List<String> parts2 = DedicatedServerProperties.COMMA_SPLITTER.splitToList(initialDisabledPacks);
        return new DataPackConfig(parts, parts2);
    }
    
    public static LevelBasedPermissionSet deserializePermission(final String id) {
        try {
            final PermissionLevel permissionLevel = PermissionLevel.byId(Integer.parseInt(id));
            return LevelBasedPermissionSet.forLevel(permissionLevel);
        }
        catch (final NumberFormatException var2) {
            return null;
        }
    }
    
    public static String serializePermission(final LevelBasedPermissionSet permissions) {
        return Integer.toString(permissions.level().id());
    }
    
    public WorldDimensions createDimensions(final HolderLookup.Provider registries) {
        return this.worldDimensionData.create(registries);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        SHA1 = Pattern.compile("^[a-fA-F0-9]{40}$");
        COMMA_SPLITTER = Splitter.on(',').trimResults();
    }
    
    record WorldDimensionData(JsonObject generatorSettings, String levelType) {
        private static final Map<String, ResourceKey<WorldPreset>> LEGACY_PRESET_NAMES;
        
        public WorldDimensions create(final HolderLookup.Provider registries) {
            final HolderLookup<WorldPreset> holderLookup = (HolderLookup<WorldPreset>)registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.WORLD_PRESET);
            final Holder.Reference<WorldPreset> reference = holderLookup.get(WorldPresets.NORMAL).or(() -> holderLookup.listElements().findAny()).orElseThrow(() -> new IllegalStateException("Invalid datapack contents: can't find default preset"));
            final Optional<Object> or = Optional.ofNullable(Identifier.tryParse(this.levelType)).map(presetPath -> ResourceKey.create((ResourceKey<? extends Registry<Object>>)Registries.WORLD_PRESET, presetPath)).or(() -> Optional.ofNullable(WorldDimensionData.LEGACY_PRESET_NAMES.get(this.levelType)));
            final HolderLookup<WorldPreset> obj = holderLookup;
            Objects.requireNonNull((HolderLookup.RegistryLookup)obj);
            final Holder<WorldPreset> holder = or.flatMap((Function<? super Object, ? extends Optional<?>>)obj::get).orElseGet(() -> {
                DedicatedServerProperties.LOGGER.warn("Failed to parse level-type {}, defaulting to {}", this.levelType, reference.key().identifier());
                return reference;
            });
            final WorldDimensions worldDimensions = holder.value().createWorldDimensions();
            if (holder.is(WorldPresets.FLAT)) {
                final RegistryOps<JsonElement> registryOps = registries.createSerializationContext((DynamicOps<JsonElement>)JsonOps.INSTANCE);
                final DataResult<Object> parse = FlatLevelGeneratorSettings.CODEC.parse(new Dynamic<Object>((DynamicOps<Object>)registryOps, this.generatorSettings()));
                final Logger logger = DedicatedServerProperties.LOGGER;
                Objects.requireNonNull(logger);
                final Optional<FlatLevelGeneratorSettings> optional = parse.resultOrPartial(logger::error);
                if (optional.isPresent()) {
                    return worldDimensions.replaceOverworldGenerator(registries, new FlatLevelSource(optional.get()));
                }
            }
            return worldDimensions;
        }
        
        static {
            LEGACY_PRESET_NAMES = Map.of("default", WorldPresets.NORMAL, "largebiomes", WorldPresets.LARGE_BIOMES);
        }
    }
}
