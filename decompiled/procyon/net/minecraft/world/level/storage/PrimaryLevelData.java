// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage;

import com.mojang.logging.LogUtils;
import java.util.Collection;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.CrashReportCategory;
import java.util.Iterator;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.game.ClientboundChangeDifficultyPacket;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.World;
import org.bukkit.event.Event;
import org.bukkit.event.weather.ThunderChangeEvent;
import java.util.function.Consumer;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.ListTag;
import org.bukkit.Bukkit;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.util.Util;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.SharedConstants;
import net.minecraft.core.RegistryAccess;
import com.mojang.serialization.OptionalDynamic;
import java.util.stream.Stream;
import java.util.stream.Collector;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.core.UUIDUtil;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DataResult;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import java.util.Objects;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.level.timers.TimerCallbacks;
import java.util.HashSet;
import com.google.common.collect.Sets;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.core.Registry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.timers.TimerQueue;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraft.world.level.border.WorldBorder;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import com.mojang.serialization.Lifecycle;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.LevelSettings;
import org.slf4j.Logger;

public class PrimaryLevelData implements ServerLevelData, WorldData
{
    private static final Logger LOGGER;
    public static final String LEVEL_NAME = "LevelName";
    protected static final String PLAYER = "Player";
    protected static final String WORLD_GEN_SETTINGS = "WorldGenSettings";
    public LevelSettings settings;
    private final WorldOptions worldOptions;
    private final SpecialWorldProperty specialWorldProperty;
    private final Lifecycle worldGenSettingsLifecycle;
    private LevelData.RespawnData respawnData;
    private static final String PAPER_RESPAWN_DIMENSION = "paperSpawnDimension";
    public ResourceKey<Level> respawnDimension;
    private long gameTime;
    private long dayTime;
    private final CompoundTag loadedPlayerTag;
    private final int version;
    private int clearWeatherTime;
    private boolean raining;
    private int rainTime;
    private boolean thundering;
    private int thunderTime;
    private boolean initialized;
    private boolean difficultyLocked;
    @Deprecated
    private Optional<WorldBorder.Settings> legacyWorldBorderSettings;
    private EndDragonFight.Data endDragonFightData;
    private CompoundTag customBossEvents;
    private int wanderingTraderSpawnDelay;
    private int wanderingTraderSpawnChance;
    private UUID wanderingTraderId;
    private final Set<String> knownServerBrands;
    private boolean wasModded;
    private final Set<String> removedFeatureFlags;
    private final TimerQueue<MinecraftServer> scheduledEvents;
    public Registry<LevelStem> customDimensions;
    private ServerLevel world;
    protected Tag pdc;
    private int viewDistance;
    private int simulationDistance;
    
    public void setWorld(final ServerLevel world) {
        if (this.world != null) {
            return;
        }
        this.world = world;
        world.getWorld().readBukkitValues(this.pdc);
        this.pdc = null;
    }
    
    private PrimaryLevelData(final CompoundTag loadedPlayerTag, final boolean wasModded, final LevelData.RespawnData respawnData, final long gameTime, final long dayTime, final int version, final int clearWeatherTime, final int rainTime, final boolean raining, final int thunderTime, final boolean thundering, final boolean initialized, final boolean difficultyLocked, final Optional<WorldBorder.Settings> legacyWorldBorderSettings, final int wanderingTraderSpawnDelay, final int wanderingTraderSpawnChance, final UUID wanderingTraderId, final Set<String> knownServerBrands, final Set<String> removedFeatureFlags, final TimerQueue<MinecraftServer> scheduledEvents, final CompoundTag customBossEvents, final EndDragonFight.Data endDragonFightData, final LevelSettings settings, final WorldOptions worldOptions, final SpecialWorldProperty specialWorldProperty, final Lifecycle worldGenSettingsLifecycle) {
        this.respawnDimension = Level.OVERWORLD;
        this.viewDistance = -1;
        this.simulationDistance = -1;
        this.wasModded = wasModded;
        this.respawnData = respawnData;
        this.gameTime = gameTime;
        this.dayTime = dayTime;
        this.version = version;
        this.clearWeatherTime = clearWeatherTime;
        this.rainTime = rainTime;
        this.raining = raining;
        this.thunderTime = thunderTime;
        this.thundering = thundering;
        this.initialized = initialized;
        this.difficultyLocked = difficultyLocked;
        this.legacyWorldBorderSettings = legacyWorldBorderSettings;
        this.wanderingTraderSpawnDelay = wanderingTraderSpawnDelay;
        this.wanderingTraderSpawnChance = wanderingTraderSpawnChance;
        this.wanderingTraderId = wanderingTraderId;
        this.knownServerBrands = knownServerBrands;
        this.removedFeatureFlags = removedFeatureFlags;
        this.loadedPlayerTag = loadedPlayerTag;
        this.scheduledEvents = scheduledEvents;
        this.customBossEvents = customBossEvents;
        this.endDragonFightData = endDragonFightData;
        this.settings = settings;
        this.worldOptions = worldOptions;
        this.specialWorldProperty = specialWorldProperty;
        this.worldGenSettingsLifecycle = worldGenSettingsLifecycle;
    }
    
    public PrimaryLevelData(final LevelSettings settings, final WorldOptions worldOptions, final SpecialWorldProperty specialWorldProperty, final Lifecycle worldGenSettingsLifecycle) {
        this(null, false, LevelData.RespawnData.DEFAULT, 0L, 0L, 19133, 0, 0, false, 0, false, false, false, Optional.empty(), 0, 0, null, (Set<String>)Sets.newLinkedHashSet(), new HashSet<String>(), new TimerQueue<MinecraftServer>(TimerCallbacks.SERVER_CALLBACKS), null, EndDragonFight.Data.DEFAULT, settings.copy(), worldOptions, specialWorldProperty, worldGenSettingsLifecycle);
    }
    
    public int getViewDistance() {
        return this.viewDistance;
    }
    
    public void setViewDistance(final int viewDistance) {
        this.viewDistance = viewDistance;
    }
    
    public int getSimulationDistance() {
        return this.simulationDistance;
    }
    
    public void setSimulationDistance(final int simulationDistance) {
        this.simulationDistance = simulationDistance;
    }
    
    public static <T> PrimaryLevelData parse(final Dynamic<T> tag, final LevelSettings levelSettings, final SpecialWorldProperty specialWorldProperty, final WorldOptions worldOptions, final Lifecycle worldGenSettingsLifecycle) {
        final long _long = tag.get("Time").asLong(0L);
        final OptionalDynamic<T> value = tag.get("Player");
        final Codec<CompoundTag> codec = CompoundTag.CODEC;
        Objects.requireNonNull(codec);
        final CompoundTag loadedPlayerTag = value.flatMap((Function<? super Dynamic<T>, ? extends DataResult<CompoundTag>>)codec::parse).result().orElse(null);
        final boolean boolean1 = tag.get("WasModded").asBoolean(false);
        final LevelData.RespawnData respawnData = tag.get("spawn").read((Decoder<? extends LevelData.RespawnData>)LevelData.RespawnData.CODEC).result().orElse(LevelData.RespawnData.DEFAULT);
        final long gameTime = _long;
        final long long1 = tag.get("DayTime").asLong(_long);
        final int levelDataVersion = LevelVersion.parse(tag).levelDataVersion();
        final int int1 = tag.get("clearWeatherTime").asInt(0);
        final int int2 = tag.get("rainTime").asInt(0);
        final boolean boolean2 = tag.get("raining").asBoolean(false);
        final int int3 = tag.get("thunderTime").asInt(0);
        final boolean boolean3 = tag.get("thundering").asBoolean(false);
        final boolean boolean4 = tag.get("initialized").asBoolean(true);
        final boolean boolean5 = tag.get("DifficultyLocked").asBoolean(false);
        final Optional<WorldBorder.Settings> result = WorldBorder.Settings.CODEC.parse(tag.get("world_border").orElseEmptyMap()).result();
        final int int4 = tag.get("WanderingTraderSpawnDelay").asInt(0);
        final int int5 = tag.get("WanderingTraderSpawnChance").asInt(0);
        final UUID wanderingTraderId = tag.get("WanderingTraderId").read((Decoder<? extends UUID>)UUIDUtil.CODEC).result().orElse(null);
        final Set knownServerBrands = tag.get("ServerBrands").asStream().flatMap(brandsDynamic -> brandsDynamic.asString().result().stream()).collect((Collector<? super Object, ?, Set>)Collectors.toCollection((Supplier<R>)Sets::newLinkedHashSet));
        final Set<? super Object> removedFeatureFlags = tag.get("removed_features").asStream().flatMap(removedFeaturesDynamic -> removedFeaturesDynamic.asString().result().stream()).collect((Collector<? super Object, ?, Set<? super Object>>)Collectors.toSet());
        final TimerQueue<MinecraftServer> scheduledEvents = new TimerQueue<MinecraftServer>(TimerCallbacks.SERVER_CALLBACKS, tag.get("ScheduledEvents").asStream());
        final CompoundTag customBossEvents = (CompoundTag)tag.get("CustomBossEvents").orElseEmptyMap().getValue();
        final DataResult<Object> read = tag.get("DragonFight").read((Decoder<?>)EndDragonFight.Data.CODEC);
        final Logger logger = PrimaryLevelData.LOGGER;
        Objects.requireNonNull(logger);
        final PrimaryLevelData data = new PrimaryLevelData(loadedPlayerTag, boolean1, respawnData, gameTime, long1, levelDataVersion, int1, int2, boolean2, int3, boolean3, boolean4, boolean5, result, int4, int5, wanderingTraderId, knownServerBrands, (Set<String>)removedFeatureFlags, scheduledEvents, customBossEvents, read.resultOrPartial(logger::error).orElse(EndDragonFight.Data.DEFAULT), levelSettings, worldOptions, specialWorldProperty, worldGenSettingsLifecycle);
        data.respawnDimension = tag.get("paperSpawnDimension").read((Decoder<? extends ResourceKey<Level>>)Level.RESOURCE_KEY_CODEC).result().orElse(data.respawnData.dimension());
        final int viewDistance = tag.get("viewDistance").asInt(-1);
        final int simulationDistance = tag.get("simulationDistance").asInt(-1);
        data.viewDistance = ((viewDistance == 0) ? -1 : viewDistance);
        data.simulationDistance = ((simulationDistance == 0) ? -1 : simulationDistance);
        return data;
    }
    
    @Override
    public CompoundTag createTag(final RegistryAccess registries, CompoundTag singlePlayerTag) {
        if (singlePlayerTag == null) {
            singlePlayerTag = this.loadedPlayerTag;
        }
        final CompoundTag compoundTag = new CompoundTag();
        this.setTagData(registries, compoundTag, singlePlayerTag);
        return compoundTag;
    }
    
    private void setTagData(final RegistryAccess registry, final CompoundTag tag, final CompoundTag singlePlayerTag) {
        tag.put("ServerBrands", stringCollectionToTag(this.knownServerBrands));
        tag.putBoolean("WasModded", this.wasModded);
        if (!this.removedFeatureFlags.isEmpty()) {
            tag.put("removed_features", stringCollectionToTag(this.removedFeatureFlags));
        }
        final CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("Name", SharedConstants.getCurrentVersion().name());
        compoundTag.putInt("Id", SharedConstants.getCurrentVersion().dataVersion().version());
        compoundTag.putBoolean("Snapshot", !SharedConstants.getCurrentVersion().stable());
        compoundTag.putString("Series", SharedConstants.getCurrentVersion().dataVersion().series());
        tag.put("Version", compoundTag);
        NbtUtils.addCurrentDataVersion(tag);
        final DynamicOps<Tag> dynamicOps = (DynamicOps<Tag>)registry.createSerializationContext((DynamicOps<Object>)NbtOps.INSTANCE);
        final DataResult<Tag> encode = WorldGenSettings.encode(dynamicOps, this.worldOptions, new WorldDimensions((this.customDimensions != null) ? this.customDimensions : registry.lookupOrThrow((ResourceKey<? extends Registry<? extends LevelStem>>)Registries.LEVEL_STEM)));
        final String prefix = "WorldGenSettings: ";
        final Logger logger = PrimaryLevelData.LOGGER;
        Objects.requireNonNull(logger);
        encode.resultOrPartial(Util.prefix(prefix, logger::error)).ifPresent(worldOptionsTag -> tag.put("WorldGenSettings", worldOptionsTag));
        tag.putInt("GameType", this.settings.gameType().getId());
        tag.store("spawn", LevelData.RespawnData.CODEC, this.respawnData);
        tag.store("paperSpawnDimension", Level.RESOURCE_KEY_CODEC, this.respawnDimension);
        tag.putLong("Time", this.gameTime);
        tag.putLong("DayTime", this.dayTime);
        tag.putLong("LastPlayed", Util.getEpochMillis());
        tag.putString("LevelName", this.settings.levelName());
        tag.putInt("version", 19133);
        tag.putInt("clearWeatherTime", this.clearWeatherTime);
        tag.putInt("rainTime", this.rainTime);
        tag.putBoolean("raining", this.raining);
        tag.putInt("thunderTime", this.thunderTime);
        tag.putBoolean("thundering", this.thundering);
        tag.putBoolean("hardcore", this.settings.hardcore());
        tag.putBoolean("allowCommands", this.settings.allowCommands());
        tag.putBoolean("initialized", this.initialized);
        this.legacyWorldBorderSettings.ifPresent(settings -> tag.store("world_border", WorldBorder.Settings.CODEC, settings));
        tag.putByte("Difficulty", (byte)this.settings.difficulty().getId());
        tag.putBoolean("DifficultyLocked", this.difficultyLocked);
        tag.store("game_rules", GameRules.codec(this.enabledFeatures()), this.settings.gameRules());
        tag.store("DragonFight", EndDragonFight.Data.CODEC, this.endDragonFightData);
        if (singlePlayerTag != null) {
            tag.put("Player", singlePlayerTag);
        }
        tag.store(WorldDataConfiguration.MAP_CODEC, this.settings.getDataConfiguration());
        if (this.customBossEvents != null) {
            tag.put("CustomBossEvents", this.customBossEvents);
        }
        tag.put("ScheduledEvents", this.scheduledEvents.store());
        tag.putInt("WanderingTraderSpawnDelay", this.wanderingTraderSpawnDelay);
        tag.putInt("WanderingTraderSpawnChance", this.wanderingTraderSpawnChance);
        tag.storeNullable("WanderingTraderId", UUIDUtil.CODEC, this.wanderingTraderId);
        tag.putInt("viewDistance", this.viewDistance);
        tag.putInt("simulationDistance", this.simulationDistance);
        tag.putString("Bukkit.Version", Bukkit.getName() + "/" + Bukkit.getVersion() + "/" + Bukkit.getBukkitVersion());
        this.world.getWorld().storeBukkitValues(tag);
    }
    
    private static ListTag stringCollectionToTag(final Set<String> stringCollection) {
        final ListTag listTag = new ListTag();
        final Stream<Object> map = stringCollection.stream().map((Function<? super Object, ?>)StringTag::valueOf);
        final ListTag obj = listTag;
        Objects.requireNonNull(obj);
        map.forEach(obj::add);
        return listTag;
    }
    
    @Override
    public LevelData.RespawnData getRespawnData() {
        return this.respawnData;
    }
    
    @Override
    public long getGameTime() {
        return this.gameTime;
    }
    
    @Override
    public long getDayTime() {
        return this.dayTime;
    }
    
    @Override
    public CompoundTag getLoadedPlayerTag() {
        return this.loadedPlayerTag;
    }
    
    @Override
    public void setGameTime(final long time) {
        this.gameTime = time;
    }
    
    @Override
    public void setDayTime(final long time) {
        this.dayTime = time;
    }
    
    @Override
    public void setSpawn(final LevelData.RespawnData respawnData) {
        this.respawnData = respawnData;
    }
    
    @Override
    public String getLevelName() {
        return this.settings.levelName();
    }
    
    @Override
    public int getVersion() {
        return this.version;
    }
    
    @Override
    public int getClearWeatherTime() {
        return this.clearWeatherTime;
    }
    
    @Override
    public void setClearWeatherTime(final int time) {
        this.clearWeatherTime = time;
    }
    
    @Override
    public boolean isThundering() {
        return this.thundering;
    }
    
    @Override
    public void setThundering(final boolean thundering) {
        this.setThundering(thundering, ThunderChangeEvent.Cause.UNKNOWN);
    }
    
    public void setThundering(final boolean thundering, final ThunderChangeEvent.Cause cause) {
        if (this.thundering == thundering) {
            return;
        }
        final World world = Bukkit.getWorld(this.getLevelName());
        if (world != null) {
            final ThunderChangeEvent thunder = new ThunderChangeEvent(world, thundering, cause);
            Bukkit.getServer().getPluginManager().callEvent(thunder);
            if (thunder.isCancelled()) {
                return;
            }
        }
        this.thundering = thundering;
    }
    
    @Override
    public int getThunderTime() {
        return this.thunderTime;
    }
    
    @Override
    public void setThunderTime(final int time) {
        this.thunderTime = time;
    }
    
    @Override
    public boolean isRaining() {
        return this.raining;
    }
    
    @Override
    public void setRaining(final boolean isRaining) {
        this.setRaining(isRaining, WeatherChangeEvent.Cause.UNKNOWN);
    }
    
    public void setRaining(final boolean isRaining, final WeatherChangeEvent.Cause cause) {
        if (this.raining == isRaining) {
            return;
        }
        final World world = Bukkit.getWorld(this.getLevelName());
        if (world != null) {
            final WeatherChangeEvent weather = new WeatherChangeEvent(world, isRaining, cause);
            Bukkit.getServer().getPluginManager().callEvent(weather);
            if (weather.isCancelled()) {
                return;
            }
        }
        this.raining = isRaining;
    }
    
    @Override
    public int getRainTime() {
        return this.rainTime;
    }
    
    @Override
    public void setRainTime(final int time) {
        this.rainTime = time;
    }
    
    @Override
    public GameType getGameType() {
        return this.settings.gameType();
    }
    
    @Override
    public void setGameType(final GameType type) {
        this.settings = this.settings.withGameType(type);
    }
    
    @Override
    public boolean isHardcore() {
        return this.settings.hardcore();
    }
    
    @Override
    public boolean isAllowCommands() {
        return this.settings.allowCommands();
    }
    
    @Override
    public boolean isInitialized() {
        return this.initialized;
    }
    
    @Override
    public void setInitialized(final boolean initialized) {
        this.initialized = initialized;
    }
    
    @Override
    public GameRules getGameRules() {
        return this.settings.gameRules();
    }
    
    @Override
    public Optional<WorldBorder.Settings> getLegacyWorldBorderSettings() {
        return this.legacyWorldBorderSettings;
    }
    
    @Override
    public void setLegacyWorldBorderSettings(final Optional<WorldBorder.Settings> settings) {
        this.legacyWorldBorderSettings = settings;
    }
    
    @Override
    public Difficulty getDifficulty() {
        return this.settings.difficulty();
    }
    
    @Override
    public void setDifficulty(final Difficulty difficulty) {
        this.settings = this.settings.withDifficulty(difficulty);
        final ClientboundChangeDifficultyPacket packet = new ClientboundChangeDifficultyPacket(this.getDifficulty(), this.isDifficultyLocked());
        for (final ServerPlayer player : this.world.players()) {
            player.connection.send(packet);
        }
        this.world.cachedDifficulty = this.getDifficulty();
    }
    
    @Override
    public boolean isDifficultyLocked() {
        return this.difficultyLocked;
    }
    
    @Override
    public void setDifficultyLocked(final boolean locked) {
        this.difficultyLocked = locked;
    }
    
    @Override
    public TimerQueue<MinecraftServer> getScheduledEvents() {
        return this.scheduledEvents;
    }
    
    @Override
    public void fillCrashReportCategory(final CrashReportCategory category, final LevelHeightAccessor level) {
        super.fillCrashReportCategory(category, level);
        super.fillCrashReportCategory(category);
    }
    
    @Override
    public WorldOptions worldGenOptions() {
        return this.worldOptions;
    }
    
    @Override
    public boolean isFlatWorld() {
        return this.specialWorldProperty == SpecialWorldProperty.FLAT;
    }
    
    @Override
    public boolean isDebugWorld() {
        return this.specialWorldProperty == SpecialWorldProperty.DEBUG;
    }
    
    @Override
    public Lifecycle worldGenSettingsLifecycle() {
        return this.worldGenSettingsLifecycle;
    }
    
    @Override
    public EndDragonFight.Data endDragonFightData() {
        return this.endDragonFightData;
    }
    
    @Override
    public void setEndDragonFightData(final EndDragonFight.Data endDragonFightData) {
        this.endDragonFightData = endDragonFightData;
    }
    
    @Override
    public WorldDataConfiguration getDataConfiguration() {
        return this.settings.getDataConfiguration();
    }
    
    @Override
    public void setDataConfiguration(final WorldDataConfiguration dataConfiguration) {
        this.settings = this.settings.withDataConfiguration(dataConfiguration);
    }
    
    @Override
    public CompoundTag getCustomBossEvents() {
        return this.customBossEvents;
    }
    
    @Override
    public void setCustomBossEvents(final CompoundTag tag) {
        this.customBossEvents = tag;
    }
    
    @Override
    public int getWanderingTraderSpawnDelay() {
        return this.wanderingTraderSpawnDelay;
    }
    
    @Override
    public void setWanderingTraderSpawnDelay(final int delay) {
        this.wanderingTraderSpawnDelay = delay;
    }
    
    @Override
    public int getWanderingTraderSpawnChance() {
        return this.wanderingTraderSpawnChance;
    }
    
    @Override
    public void setWanderingTraderSpawnChance(final int chance) {
        this.wanderingTraderSpawnChance = chance;
    }
    
    @Override
    public UUID getWanderingTraderId() {
        return this.wanderingTraderId;
    }
    
    @Override
    public void setWanderingTraderId(final UUID id) {
        this.wanderingTraderId = id;
    }
    
    @Override
    public void setModdedInfo(final String name, final boolean isModded) {
        this.knownServerBrands.add(name);
        this.wasModded |= isModded;
    }
    
    @Override
    public boolean wasModded() {
        return this.wasModded;
    }
    
    @Override
    public Set<String> getKnownServerBrands() {
        return (Set<String>)ImmutableSet.copyOf((Collection<?>)this.knownServerBrands);
    }
    
    @Override
    public Set<String> getRemovedFeatureFlags() {
        return Set.copyOf((Collection<? extends String>)this.removedFeatureFlags);
    }
    
    @Override
    public ServerLevelData overworldData() {
        return this;
    }
    
    @Override
    public LevelSettings getLevelSettings() {
        return this.settings.copy();
    }
    
    public void checkName(final String name) {
        if (!this.settings.levelName.equals(name)) {
            this.settings.levelName = name;
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    @Deprecated
    public enum SpecialWorldProperty
    {
        NONE, 
        FLAT, 
        DEBUG;
    }
}
