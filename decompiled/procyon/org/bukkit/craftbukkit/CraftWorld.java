// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import org.bukkit.metadata.MetadataStoreBase;
import net.kyori.adventure.identity.Identity;
import com.mojang.serialization.DataResult;
import io.papermc.paper.persistence.PersistentDataContainerView;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.MonsterRoomFeature;
import net.minecraft.world.level.levelgen.feature.configurations.GeodeConfiguration;
import net.minecraft.world.level.levelgen.feature.GeodeFeature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import java.util.Optional;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.data.worldgen.features.CaveFeatures;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import gg.hoplite.silvera.structure.StructureBounds;
import net.kyori.adventure.pointer.Pointers;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.craftbukkit.generator.structure.CraftGeneratedStructure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import org.bukkit.generator.structure.GeneratedStructure;
import org.bukkit.craftbukkit.boss.CraftDragonBattle;
import org.bukkit.boss.DragonBattle;
import net.minecraft.world.entity.raid.Raids;
import org.bukkit.Raid;
import org.bukkit.craftbukkit.util.CraftBiomeSearchResult;
import net.minecraft.world.level.LevelReader;
import org.bukkit.util.BiomeSearchResult;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.GameEvent;
import com.google.common.collect.Sets;
import com.google.common.collect.Iterators;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.util.Pair;
import org.bukkit.craftbukkit.util.CraftStructureSearchResult;
import net.minecraft.core.HolderSet;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.RegistryAccess;
import org.bukkit.util.StructureSearchResult;
import org.bukkit.StructureType;
import com.google.common.collect.Lists;
import org.bukkit.Particle;
import com.mojang.serialization.DynamicOps;
import net.minecraft.util.NullOps;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.GameRule;
import net.minecraft.util.RandomSource;
import java.util.OptionalLong;
import java.util.function.BiConsumer;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import org.bukkit.SoundCategory;
import org.bukkit.Sound;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.WorldType;
import org.bukkit.plugin.messaging.StandardMessenger;
import net.minecraft.world.level.storage.LevelResource;
import java.nio.file.Path;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.BedRule;
import org.bukkit.ChunkSnapshot;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.block.data.BlockData;
import net.minecraft.world.entity.item.FallingBlockEntity;
import org.bukkit.craftbukkit.block.CraftBlockType;
import org.bukkit.Material;
import org.bukkit.entity.FallingBlock;
import org.bukkit.material.MaterialData;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import org.bukkit.Effect;
import org.bukkit.event.weather.ThunderChangeEvent;
import org.bukkit.event.weather.WeatherChangeEvent;
import net.minecraft.commands.CommandSourceStack;
import org.bukkit.craftbukkit.util.CraftDifficulty;
import org.bukkit.Difficulty;
import net.minecraft.util.ProgressListener;
import org.bukkit.entity.HumanEntity;
import io.papermc.paper.raytracing.RayTraceTarget;
import io.papermc.paper.raytracing.PositionedRayTraceConfigurationBuilderImpl;
import io.papermc.paper.raytracing.PositionedRayTraceConfigurationBuilder;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.util.CraftRayTraceResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.ClipContext;
import io.papermc.paper.raytracing.BlockCollisionMode;
import org.bukkit.FluidCollisionMode;
import org.bukkit.util.RayTraceResult;
import com.google.common.base.Predicates;
import net.minecraft.world.phys.AABB;
import org.bukkit.HeightMap;
import org.bukkit.entity.LivingEntity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Explosion;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.minecart.ExplosiveMinecart;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.world.level.gamerules.GameRules;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.event.Event;
import org.bukkit.event.world.TimeSkipEvent;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.NamespacedKey;
import java.util.UUID;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.block.BlockState;
import org.bukkit.BlockChangeDelegate;
import org.bukkit.TreeType;
import org.bukkit.event.weather.LightningStrikeEvent;
import net.minecraft.world.entity.LightningBolt;
import org.bukkit.entity.Trident;
import org.bukkit.entity.SpectralArrow;
import org.bukkit.potion.PotionType;
import org.bukkit.entity.Arrow;
import net.minecraft.world.entity.EntitySpawnReason;
import org.bukkit.entity.TippedArrow;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.util.Vector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.item.ItemEntity;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import it.unimi.dsi.fastutil.longs.LongIterator;
import java.util.Set;
import java.util.HashSet;
import org.bukkit.util.NumberConversions;
import org.bukkit.util.BoundingBox;
import java.util.Map;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.DistanceManager;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Predicate;
import java.util.Collections;
import org.bukkit.entity.Player;
import java.util.Collection;
import net.minecraft.server.level.ServerPlayer;
import io.papermc.paper.FeatureHooks;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.Level;
import ca.spottedleaf.moonrise.common.util.TickThread;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.TicketType;
import org.spigotmc.AsyncCatcher;
import java.util.PrimitiveIterator;
import java.util.Arrays;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import ca.spottedleaf.moonrise.common.list.ReferenceList;
import java.util.function.Consumer;
import java.util.Objects;
import ca.spottedleaf.concurrentutil.util.Priority;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import java.util.concurrent.Executor;
import java.util.concurrent.CompletableFuture;
import org.jetbrains.annotations.NotNull;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.bukkit.Chunk;
import org.bukkit.plugin.Plugin;
import io.papermc.paper.util.TraceUtil;
import net.minecraft.server.MinecraftServer;
import io.papermc.paper.util.StackWalkerUtil;
import org.bukkit.event.world.SpawnChangeEvent;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.core.BlockPos;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.util.CraftSpawnCategory;
import org.bukkit.entity.LightningStrike;
import org.bukkit.Location;
import org.bukkit.entity.SpawnCategory;
import java.util.ArrayList;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.generator.structure.CraftStructure;
import io.papermc.paper.util.MCUtil;
import org.bukkit.generator.structure.Structure;
import io.papermc.paper.math.Position;
import net.minecraft.server.level.ServerChunkCache;
import org.bukkit.generator.WorldInfo;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.BiomeSource;
import org.bukkit.block.Biome;
import java.util.function.Function;
import org.bukkit.craftbukkit.block.CraftBiome;
import org.bukkit.craftbukkit.generator.CustomWorldChunkManager;
import org.bukkit.craftbukkit.generator.CustomChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import java.util.Iterator;
import net.minecraft.server.level.ChunkHolder;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import java.util.Random;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer;
import org.bukkit.craftbukkit.metadata.BlockMetadataStore;
import org.bukkit.generator.BlockPopulator;
import java.util.List;
import org.bukkit.generator.BiomeProvider;
import org.jetbrains.annotations.Nullable;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.WorldBorder;
import net.minecraft.server.level.ServerLevel;
import net.kyori.adventure.pointer.PointersSupplier;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry;
import org.bukkit.World;

public class CraftWorld extends CraftRegionAccessor implements World
{
    private static final CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY;
    private static final PointersSupplier<World> POINTERS_SUPPLIER;
    private final ServerLevel world;
    private WorldBorder worldBorder;
    private Environment environment;
    private final CraftServer server;
    @Nullable
    private final ChunkGenerator generator;
    @Nullable
    private final BiomeProvider biomeProvider;
    private final List<BlockPopulator> populators;
    private final BlockMetadataStore blockMetadata;
    private final int[] spawnCategoryLimit;
    private final CraftPersistentDataContainer persistentDataContainer;
    private boolean voidDamageEnabled;
    private float voidDamageAmount;
    private double voidDamageMinBuildHeightOffset;
    private static final Random rand;
    private final Spigot spigot;
    
    @Override
    public boolean isVoidDamageEnabled() {
        return this.voidDamageEnabled;
    }
    
    @Override
    public void setVoidDamageEnabled(final boolean enabled) {
        this.voidDamageEnabled = enabled;
    }
    
    @Override
    public float getVoidDamageAmount() {
        return this.voidDamageAmount;
    }
    
    @Override
    public void setVoidDamageAmount(final float voidDamageAmount) {
        this.voidDamageAmount = voidDamageAmount;
    }
    
    @Override
    public double getVoidDamageMinBuildHeightOffset() {
        return this.voidDamageMinBuildHeightOffset;
    }
    
    @Override
    public void setVoidDamageMinBuildHeightOffset(final double minBuildHeightOffset) {
        this.voidDamageMinBuildHeightOffset = minBuildHeightOffset;
    }
    
    @Override
    public int getEntityCount() {
        return this.world.getEntityCount();
    }
    
    @Override
    public int getTileEntityCount() {
        int size = 0;
        for (final ChunkHolder playerchunk : PlatformHooks.get().getVisibleChunkHolders(this.world)) {
            final LevelChunk chunk = playerchunk.getTickingChunk();
            if (chunk == null) {
                continue;
            }
            size += chunk.blockEntities.size();
        }
        return size;
    }
    
    @Override
    public int getTickableTileEntityCount() {
        return this.world.blockEntityTickers.size();
    }
    
    @Override
    public int getChunkCount() {
        return this.world.getChunkSource().getFullChunksCount();
    }
    
    @Override
    public int getPlayerCount() {
        return this.world.players().size();
    }
    
    @Override
    public BiomeProvider vanillaBiomeProvider() {
        final ServerChunkCache serverCache = this.getHandle().chunkSource;
        final net.minecraft.world.level.chunk.ChunkGenerator gen = serverCache.getGenerator();
        BiomeSource biomeSource;
        if (gen instanceof final CustomChunkGenerator custom) {
            biomeSource = custom.getDelegate().getBiomeSource();
        }
        else {
            biomeSource = gen.getBiomeSource();
        }
        if (biomeSource instanceof final CustomWorldChunkManager customBiomeSource) {
            biomeSource = customBiomeSource.vanillaBiomeSource;
        }
        final BiomeSource finalBiomeSource = biomeSource;
        final Climate.Sampler sampler = serverCache.randomState().sampler();
        final List<Biome> possibleBiomes = finalBiomeSource.possibleBiomes().stream().map((Function<? super Object, ? extends Biome>)CraftBiome::minecraftHolderToBukkit).toList();
        return new BiomeProvider(this) {
            @Override
            public Biome getBiome(final WorldInfo worldInfo, final int x, final int y, final int z) {
                return CraftBiome.minecraftHolderToBukkit(finalBiomeSource.getNoiseBiome(x >> 2, y >> 2, z >> 2, sampler));
            }
            
            @Override
            public List<Biome> getBiomes(final WorldInfo worldInfo) {
                return possibleBiomes;
            }
        };
    }
    
    @Override
    public boolean hasStructureAt(final Position position, final Structure structure) {
        return this.world.structureManager().getStructureWithPieceAt(MCUtil.toBlockPos(position), CraftStructure.bukkitToMinecraft(structure)).isValid();
    }
    
    public CraftWorld(final ServerLevel world, @Nullable final ChunkGenerator generator, @Nullable final BiomeProvider biomeProvider, final Environment environment) {
        this.server = (CraftServer)Bukkit.getServer();
        this.populators = new ArrayList<BlockPopulator>();
        this.blockMetadata = new BlockMetadataStore(this);
        this.spawnCategoryLimit = new int[SpawnCategory.values().length];
        this.persistentDataContainer = new CraftPersistentDataContainer(CraftWorld.DATA_TYPE_REGISTRY);
        this.spigot = new Spigot() {
            @Override
            public LightningStrike strikeLightning(final Location loc, final boolean isSilent) {
                return CraftWorld.this.strikeLightning(loc);
            }
            
            @Override
            public LightningStrike strikeLightningEffect(final Location loc, final boolean isSilent) {
                return CraftWorld.this.strikeLightningEffect(loc);
            }
        };
        this.world = world;
        this.generator = generator;
        this.biomeProvider = biomeProvider;
        this.environment = environment;
        for (final SpawnCategory spawnCategory : SpawnCategory.values()) {
            if (CraftSpawnCategory.isValidForLimits(spawnCategory)) {
                this.setSpawnLimit(spawnCategory, this.world.paperConfig().entities.spawning.spawnLimits.getInt(CraftSpawnCategory.toNMS(spawnCategory)));
            }
            else {
                this.spawnCategoryLimit[spawnCategory.ordinal()] = -1;
            }
        }
        this.voidDamageEnabled = this.world.paperConfig().environment.voidDamageAmount.enabled();
        this.voidDamageMinBuildHeightOffset = this.world.paperConfig().environment.voidDamageMinBuildHeightOffset;
        this.voidDamageAmount = (float)this.world.paperConfig().environment.voidDamageAmount.or(0.0);
    }
    
    @Override
    public Block getBlockAt(final int x, final int y, final int z) {
        return CraftBlock.at(this.world, new BlockPos(x, y, z));
    }
    
    @Override
    public Location getSpawnLocation() {
        final LevelData.RespawnData respawnData = this.world.serverLevelData.getRespawnData();
        return CraftLocation.toBukkit(respawnData.pos(), this, respawnData.yaw(), respawnData.pitch());
    }
    
    @Override
    public boolean setSpawnLocation(final Location location) {
        Preconditions.checkArgument(location != null, (Object)"location");
        return this.equals(location.getWorld()) && this.setSpawnLocation(location.getBlockX(), location.getBlockY(), location.getBlockZ(), location.getYaw(), location.getPitch());
    }
    
    private boolean setSpawnLocation(final int x, final int y, final int z, final float yaw, final float pitch) {
        try {
            final Location previousLocation = this.getSpawnLocation();
            this.world.serverLevelData.setSpawn(LevelData.RespawnData.of(this.world.dimension(), new BlockPos(x, y, z), yaw, pitch));
            this.server.getServer().updateEffectiveRespawnData();
            new SpawnChangeEvent(this, previousLocation).callEvent();
            return true;
        }
        catch (final Exception e) {
            return false;
        }
    }
    
    @Override
    public boolean setSpawnLocation(final int x, final int y, final int z, final float yaw) {
        return this.setSpawnLocation(x, y, z, yaw, 0.0f);
    }
    
    private static void warnUnsafeChunk(final String reason, final int x, final int z) {
        final int max = 1875625;
        if (x > max || z > max || x < -max || z < -max) {
            final Plugin plugin = StackWalkerUtil.getFirstPluginCaller();
            if (plugin != null) {
                plugin.getLogger().warning("Plugin is %s at (%s, %s), this might cause issues.".formatted(reason, x, z));
            }
            if (MinecraftServer.getServer().isDebugging()) {
                TraceUtil.dumpTraceForThread("Dangerous chunk retrieval");
            }
        }
    }
    
    @Override
    public Chunk getChunkAt(final int x, final int z) {
        warnUnsafeChunk("getting a faraway chunk", x, z);
        final LevelChunk chunk = (LevelChunk)this.world.getChunk(x, z, ChunkStatus.FULL, true);
        return new CraftChunk(chunk);
    }
    
    @NotNull
    @Override
    public Chunk getChunkAt(final int x, final int z, final boolean generate) {
        if (generate) {
            return this.getChunkAt(x, z);
        }
        return new CraftChunk(this.getHandle(), x, z);
    }
    
    @Override
    public Chunk getChunkAt(final Block block) {
        Preconditions.checkArgument(block != null, (Object)"null block");
        return this.getChunkAt(block.getX() >> 4, block.getZ() >> 4);
    }
    
    @Override
    public boolean isChunkLoaded(final int x, final int z) {
        return this.world.getChunkSource().isChunkLoaded(x, z);
    }
    
    @Override
    public boolean isChunkGenerated(final int x, final int z) {
        if (!Bukkit.isPrimaryThread()) {
            return CompletableFuture.supplyAsync(() -> this.isChunkGenerated(x, z), this.world.getChunkSource().mainThreadProcessor).join();
        }
        final ChunkAccess chunk = this.world.getChunkSource().getChunkAtImmediately(x, z);
        if (chunk != null) {
            return chunk instanceof ImposterProtoChunk || chunk instanceof LevelChunk;
        }
        final CompletableFuture<ChunkAccess> future = new CompletableFuture<ChunkAccess>();
        final PlatformHooks value = PlatformHooks.get();
        final ServerLevel world = this.world;
        final boolean b = false;
        final ChunkStatus empty = ChunkStatus.EMPTY;
        final boolean b2 = true;
        final Priority normal = Priority.NORMAL;
        final CompletableFuture<ChunkAccess> obj = future;
        Objects.requireNonNull(obj);
        value.scheduleChunkLoad(world, x, z, b, empty, b2, normal, (Consumer<ChunkAccess>)obj::complete);
        final ServerChunkCache.MainThreadExecutor mainThreadProcessor = this.world.getChunkSource().mainThreadProcessor;
        final CompletableFuture<ChunkAccess> obj2 = future;
        Objects.requireNonNull(obj2);
        mainThreadProcessor.managedBlock(obj2::isDone);
        return future.thenApply(c -> {
            if (c != null) {
                return c.getPersistedStatus() == ChunkStatus.FULL;
            }
            else {
                return false;
            }
        }).join();
    }
    
    @Override
    public Chunk[] getLoadedChunks() {
        final ServerChunkCache serverChunkCache = this.getHandle().chunkSource;
        final ReferenceList<Chunk> chunks = new ReferenceList<Chunk>(new Chunk[serverChunkCache.fullChunks.size()]);
        final PrimitiveIterator.OfLong iterator = serverChunkCache.fullChunks.keyIterator();
        while (iterator.hasNext()) {
            final long chunk = iterator.nextLong();
            chunks.add(new CraftChunk(this.world, CoordinateUtils.getChunkX(chunk), CoordinateUtils.getChunkZ(chunk)));
        }
        final Chunk[] raw = chunks.getRawDataUnchecked();
        final int size = chunks.size();
        if (raw.length == size) {
            return raw;
        }
        return Arrays.copyOf(raw, size);
    }
    
    @Override
    public boolean unloadChunk(final int x, final int z, final boolean save) {
        return this.unloadChunk0(x, z, save);
    }
    
    @Override
    public boolean unloadChunkRequest(final int x, final int z) {
        AsyncCatcher.catchOp("chunk unload");
        if (this.isChunkLoaded(x, z)) {
            this.world.getChunkSource().removeTicketWithRadius(TicketType.PLUGIN, new ChunkPos(x, z), 1);
        }
        return true;
    }
    
    private boolean unloadChunk0(final int x, final int z, final boolean save) {
        TickThread.ensureTickThread(this.world, x, z, "Cannot unload chunk asynchronously");
        if (!this.isChunkLoaded(x, z)) {
            return true;
        }
        final LevelChunk chunk = this.world.getChunk(x, z);
        if (!save) {
            chunk.tryMarkSaved();
        }
        this.unloadChunkRequest(x, z);
        this.world.getChunkSource().purgeUnload();
        return !this.isChunkLoaded(x, z);
    }
    
    @Override
    public boolean refreshChunk(final int x, final int z) {
        if (UniverseConfig.enableParallelWorldTicking) {
            TickThread.ensureTickThread(this.world, x, z, "Cannot refresh chunk asynchronously");
        }
        final ChunkHolder playerChunk = this.world.getChunkSource().chunkMap.getVisibleChunkIfPresent(ChunkPos.asLong(x, z));
        if (playerChunk == null) {
            return false;
        }
        final LevelChunk chunk = playerChunk.getChunkToSend();
        if (chunk == null) {
            return false;
        }
        final List<ServerPlayer> playersInRange = playerChunk.playerProvider.getPlayers(playerChunk.getPos(), false);
        if (playersInRange.isEmpty()) {
            return true;
        }
        FeatureHooks.sendChunkRefreshPackets(playersInRange, chunk);
        return true;
    }
    
    @Override
    public Collection<Player> getPlayersSeeingChunk(final Chunk chunk) {
        Preconditions.checkArgument(chunk != null, (Object)"chunk cannot be null");
        return this.getPlayersSeeingChunk(chunk.getX(), chunk.getZ());
    }
    
    @Override
    public Collection<Player> getPlayersSeeingChunk(final int x, final int z) {
        if (!this.isChunkLoaded(x, z)) {
            return (Collection<Player>)Collections.emptySet();
        }
        final List<ServerPlayer> players = this.world.getChunkSource().chunkMap.getPlayers(new ChunkPos(x, z), false);
        if (players.isEmpty()) {
            return (Collection<Player>)Collections.emptySet();
        }
        return players.stream().filter(Objects::nonNull).map((Function<? super Object, ?>)ServerPlayer::getBukkitEntity).collect((Collector<? super Object, ?, Collection<Player>>)Collectors.toUnmodifiableSet());
    }
    
    @Override
    public boolean isChunkInUse(final int x, final int z) {
        return this.isChunkLoaded(x, z);
    }
    
    @Override
    public boolean loadChunk(final int x, final int z, final boolean generate) {
        TickThread.ensureTickThread(this.getHandle(), x, z, "May not sync load chunks asynchronously");
        warnUnsafeChunk("loading a faraway chunk", x, z);
        ChunkAccess chunk = this.world.getChunkSource().getChunk(x, z, (generate || this.isChunkGenerated(x, z)) ? ChunkStatus.FULL : ChunkStatus.EMPTY, true);
        if (chunk instanceof ImposterProtoChunk) {
            chunk = this.world.getChunkSource().getChunk(x, z, ChunkStatus.FULL, true);
        }
        if (chunk instanceof LevelChunk) {
            this.world.getChunkSource().addTicketWithRadius(TicketType.PLUGIN, new ChunkPos(x, z), 1);
            return true;
        }
        return false;
    }
    
    @Override
    public boolean isChunkLoaded(final Chunk chunk) {
        Preconditions.checkArgument(chunk != null, (Object)"null chunk");
        return this.isChunkLoaded(chunk.getX(), chunk.getZ());
    }
    
    @Override
    public void loadChunk(final Chunk chunk) {
        Preconditions.checkArgument(chunk != null, (Object)"null chunk");
        this.loadChunk(chunk.getX(), chunk.getZ());
    }
    
    @Override
    public boolean addPluginChunkTicket(final int x, final int z, final Plugin plugin) {
        warnUnsafeChunk("adding a faraway chunk ticket", x, z);
        Preconditions.checkArgument(plugin != null, (Object)"null plugin");
        Preconditions.checkArgument(plugin.isEnabled(), (Object)"plugin is not enabled");
        final DistanceManager distanceManager = this.world.getChunkSource().chunkMap.distanceManager;
        if (distanceManager.ticketStorage.addPluginRegionTicket(new ChunkPos(x, z), plugin)) {
            this.getChunkAt(x, z);
            return true;
        }
        return false;
    }
    
    @Override
    public boolean removePluginChunkTicket(final int x, final int z, final Plugin plugin) {
        Preconditions.checkNotNull(plugin, (Object)"null plugin");
        final DistanceManager distanceManager = this.world.getChunkSource().chunkMap.distanceManager;
        return distanceManager.ticketStorage.removePluginRegionTicket(new ChunkPos(x, z), plugin);
    }
    
    @Override
    public void removePluginChunkTickets(final Plugin plugin) {
        Preconditions.checkNotNull(plugin, (Object)"null plugin");
        final DistanceManager chunkDistanceManager = this.world.getChunkSource().chunkMap.distanceManager;
        chunkDistanceManager.ticketStorage.removeAllPluginRegionTickets(TicketType.PLUGIN_TICKET, ChunkMap.FORCED_TICKET_LEVEL, plugin);
    }
    
    @Override
    public Collection<Plugin> getPluginChunkTickets(final int x, final int z) {
        return FeatureHooks.getPluginChunkTickets(this.world, x, z);
    }
    
    @Override
    public Map<Plugin, Collection<Chunk>> getPluginChunkTickets() {
        return FeatureHooks.getPluginChunkTickets(this.world);
    }
    
    @NotNull
    @Override
    public Collection<Chunk> getIntersectingChunks(@NotNull final BoundingBox boundingBox) {
        final List<Chunk> chunks = new ArrayList<Chunk>();
        final int minX = NumberConversions.floor(boundingBox.getMinX()) >> 4;
        final int maxX = NumberConversions.floor(boundingBox.getMaxX()) >> 4;
        final int minZ = NumberConversions.floor(boundingBox.getMinZ()) >> 4;
        final int maxZ = NumberConversions.floor(boundingBox.getMaxZ()) >> 4;
        for (int x = minX; x <= maxX; ++x) {
            for (int z = minZ; z <= maxZ; ++z) {
                chunks.add(this.getChunkAt(x, z, false));
            }
        }
        return chunks;
    }
    
    @Override
    public boolean isChunkForceLoaded(final int x, final int z) {
        return this.getHandle().getForceLoadedChunks().contains(ChunkPos.asLong(x, z));
    }
    
    @Override
    public void setChunkForceLoaded(final int x, final int z, final boolean forced) {
        warnUnsafeChunk("forceloading a faraway chunk", x, z);
        this.getHandle().setChunkForced(x, z, forced);
    }
    
    @Override
    public Collection<Chunk> getForceLoadedChunks() {
        final Set<Chunk> chunks = new HashSet<Chunk>();
        for (final long coord : this.getHandle().getForceLoadedChunks()) {
            chunks.add(new CraftChunk(this.getHandle(), ChunkPos.getX(coord), ChunkPos.getZ(coord)));
        }
        return Collections.unmodifiableCollection((Collection<? extends Chunk>)chunks);
    }
    
    @Override
    public ServerLevel getHandle() {
        return this.world;
    }
    
    @Override
    public Item dropItemWithoutDispersion(final Location loc, final ItemStack item) {
        return this.dropItemWithoutDispersion(loc, item, null);
    }
    
    @Override
    public Item dropItemWithoutDispersion(final Location loc, final ItemStack item, final Consumer<Item> function) {
        Preconditions.checkArgument(loc != null, (Object)"Location cannot be null");
        Preconditions.checkArgument(item != null, (Object)"ItemStack cannot be null");
        final ItemEntity entity = new ItemEntity(this.world, loc.getX(), loc.getY(), loc.getZ(), CraftItemStack.asNMSCopy(item), false);
        final Item itemEntity = (Item)entity.getBukkitEntity();
        entity.pickupDelay = 10;
        if (function != null) {
            function.accept(itemEntity);
        }
        this.world.addFreshEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);
        return itemEntity;
    }
    
    @Override
    public Item dropItem(final Location location, final ItemStack item, final Consumer<? super Item> function) {
        Preconditions.checkArgument(location != null, (Object)"Location cannot be null");
        Preconditions.checkArgument(item != null, (Object)"ItemStack cannot be null");
        final ItemEntity entity = new ItemEntity(this.world, location.getX(), location.getY(), location.getZ(), CraftItemStack.asNMSCopy(item));
        final Item itemEntity = (Item)entity.getBukkitEntity();
        entity.pickupDelay = 10;
        if (function != null) {
            function.accept(itemEntity);
        }
        this.world.addFreshEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);
        return itemEntity;
    }
    
    @Override
    public Item dropItemNaturally(Location location, final ItemStack item, final Consumer<? super Item> function) {
        Preconditions.checkArgument(location != null, (Object)"Location cannot be null");
        Preconditions.checkArgument(item != null, (Object)"ItemStack cannot be null");
        final double xs = Mth.nextDouble(this.world.random, -0.25, 0.25);
        final double ys = Mth.nextDouble(this.world.random, -0.25, 0.25) - EntityType.ITEM.getHeight() / 2.0;
        final double zs = Mth.nextDouble(this.world.random, -0.25, 0.25);
        location = location.clone().add(xs, ys, zs);
        return this.dropItem(location, item, function);
    }
    
    @Override
    public <T extends AbstractArrow> T spawnArrow(final Location location, final Vector direction, final float speed, final float spread, final Class<T> clazz) {
        Preconditions.checkArgument(location != null, (Object)"Location cannot be null");
        Preconditions.checkArgument(direction != null, (Object)"Vector cannot be null");
        Preconditions.checkArgument(clazz != null, (Object)"clazz Entity for the arrow cannot be null");
        net.minecraft.world.entity.projectile.arrow.AbstractArrow arrow;
        if (TippedArrow.class.isAssignableFrom(clazz)) {
            arrow = EntityType.ARROW.create(this.world, EntitySpawnReason.COMMAND);
            ((Arrow)arrow.getBukkitEntity()).setBasePotionType(PotionType.WATER);
        }
        else if (SpectralArrow.class.isAssignableFrom(clazz)) {
            arrow = EntityType.SPECTRAL_ARROW.create(this.world, EntitySpawnReason.COMMAND);
        }
        else if (Trident.class.isAssignableFrom(clazz)) {
            arrow = EntityType.TRIDENT.create(this.world, EntitySpawnReason.COMMAND);
        }
        else {
            arrow = EntityType.ARROW.create(this.world, EntitySpawnReason.COMMAND);
        }
        arrow.snapTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        arrow.shoot(direction.getX(), direction.getY(), direction.getZ(), speed, spread);
        this.world.addFreshEntity(arrow);
        return (T)arrow.getBukkitEntity();
    }
    
    @Override
    public LightningStrike strikeLightning(final Location loc) {
        return this.strikeLightning0(loc, false);
    }
    
    @Override
    public LightningStrike strikeLightningEffect(final Location loc) {
        return this.strikeLightning0(loc, true);
    }
    
    private LightningStrike strikeLightning0(final Location loc, final boolean isVisual) {
        Preconditions.checkArgument(loc != null, (Object)"Location cannot be null");
        final LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(this.world, EntitySpawnReason.COMMAND);
        lightning.snapTo(loc.getX(), loc.getY(), loc.getZ());
        lightning.isEffect = isVisual;
        this.world.strikeLightning(lightning, LightningStrikeEvent.Cause.CUSTOM);
        return (LightningStrike)lightning.getBukkitEntity();
    }
    
    @Override
    public Location findLightningRod(final Location location) {
        return this.world.findLightningRod(CraftLocation.toBlockPosition(location)).map(blockPos -> CraftLocation.toBukkit(blockPos, this.world).subtract(0.0, 1.0, 0.0)).orElse(null);
    }
    
    @Override
    public Location findLightningTarget(final Location location) {
        final BlockPos pos = this.world.findLightningTargetAround(CraftLocation.toBlockPosition(location), true);
        return (pos == null) ? null : CraftLocation.toBukkit(pos, this.world);
    }
    
    @Override
    public boolean generateTree(final Location loc, final TreeType type) {
        return this.generateTree(loc, CraftWorld.rand, type);
    }
    
    @Override
    public boolean generateTree(final Location loc, final TreeType type, final BlockChangeDelegate delegate) {
        if (UniverseConfig.enableParallelWorldTicking) {
            TickThread.ensureTickThread(this.world, loc.getX(), loc.getZ(), "Cannot generate tree asynchronously");
        }
        this.world.captureTreeGeneration = true;
        this.world.captureBlockStates = true;
        final boolean grownTree = this.generateTree(loc, type);
        this.world.captureBlockStates = false;
        this.world.captureTreeGeneration = false;
        if (grownTree) {
            for (final BlockState blockstate : this.world.capturedBlockStates.values()) {
                final BlockPos position = ((CraftBlockState)blockstate).getPosition();
                final net.minecraft.world.level.block.state.BlockState oldBlock = this.world.getBlockState(position);
                final int flags = ((CraftBlockState)blockstate).getFlags();
                delegate.setBlockData(blockstate.getX(), blockstate.getY(), blockstate.getZ(), blockstate.getBlockData());
                final net.minecraft.world.level.block.state.BlockState newBlock = this.world.getBlockState(position);
                this.world.notifyAndUpdatePhysics(position, null, oldBlock, newBlock, newBlock, flags, 512);
            }
            this.world.capturedBlockStates.clear();
            return true;
        }
        this.world.capturedBlockStates.clear();
        return false;
    }
    
    @Override
    public String getName() {
        return this.world.serverLevelData.getLevelName();
    }
    
    @Override
    public UUID getUID() {
        return this.world.uuid;
    }
    
    @Override
    public NamespacedKey getKey() {
        return CraftNamespacedKey.fromMinecraft(this.world.dimension().identifier());
    }
    
    @Override
    public String toString() {
        return "CraftWorld{name=" + this.getName();
    }
    
    @Override
    public long getTime() {
        long time = this.getFullTime() % 24000L;
        if (time < 0L) {
            time += 24000L;
        }
        return time;
    }
    
    @Override
    public void setTime(final long time) {
        long margin = (time - this.getFullTime()) % 24000L;
        if (margin < 0L) {
            margin += 24000L;
        }
        this.setFullTime(this.getFullTime() + margin);
    }
    
    @Override
    public long getFullTime() {
        return this.world.getDayTime();
    }
    
    @Override
    public void setFullTime(final long time) {
        final TimeSkipEvent event = new TimeSkipEvent(this, TimeSkipEvent.SkipReason.CUSTOM, time - this.world.getDayTime());
        this.server.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return;
        }
        this.world.setDayTime(this.world.getDayTime() + event.getSkipAmount());
        for (final Player p : this.getPlayers()) {
            final CraftPlayer cp = (CraftPlayer)p;
            if (cp.getHandle().connection == null) {
                continue;
            }
            cp.getHandle().connection.send(new ClientboundSetTimePacket(cp.getHandle().level().getGameTime(), cp.getHandle().getPlayerTime(), cp.getHandle().relativeTime && cp.getHandle().level().getGameRules().get(GameRules.ADVANCE_TIME)));
        }
    }
    
    @Override
    public boolean isDayTime() {
        return this.getHandle().isBrightOutside();
    }
    
    @Override
    public long getGameTime() {
        return this.world.levelData.getGameTime();
    }
    
    @Override
    public boolean createExplosion(final double x, final double y, final double z, final float power, final boolean setFire, final boolean breakBlocks, final org.bukkit.entity.Entity source) {
        return this.createExplosion(x, y, z, power, setFire, breakBlocks, source, null);
    }
    
    private boolean createExplosion(final double x, final double y, final double z, final float power, final boolean setFire, final boolean breakBlocks, final org.bukkit.entity.Entity source, final Consumer<ServerExplosion> configurator) {
        if (UniverseConfig.enableParallelWorldTicking) {
            TickThread.ensureTickThread(this.world, x, z, "Cannot create explosion asynchronously");
        }
        Level.ExplosionInteraction explosionType;
        if (!breakBlocks) {
            explosionType = Level.ExplosionInteraction.NONE;
        }
        else if (source == null) {
            explosionType = Level.ExplosionInteraction.STANDARD;
        }
        else if (source instanceof ExplosiveMinecart || source instanceof TNTPrimed) {
            explosionType = Level.ExplosionInteraction.TNT;
        }
        else {
            explosionType = Level.ExplosionInteraction.MOB;
        }
        final Entity entity = (source == null) ? null : ((CraftEntity)source).getHandle();
        return !this.world.explode0(entity, Explosion.getDefaultDamageSource(this.world, entity), null, x, y, z, power, setFire, explosionType, ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, Level.DEFAULT_EXPLOSION_BLOCK_PARTICLES, SoundEvents.GENERIC_EXPLODE, configurator).wasCanceled;
    }
    
    @Override
    public boolean createExplosion(final org.bukkit.entity.Entity source, final Location loc, final float power, final boolean setFire, final boolean breakBlocks, final boolean excludeSourceFromDamage) {
        return this.createExplosion(loc.x(), loc.getY(), loc.getZ(), power, setFire, breakBlocks, source, e -> e.excludeSourceFromDamage = excludeSourceFromDamage);
    }
    
    @Override
    public boolean createExplosion(final Location loc, final float power, final boolean setFire, final boolean breakBlocks, final org.bukkit.entity.Entity source) {
        Preconditions.checkArgument(loc != null, (Object)"Location is null");
        Preconditions.checkArgument(this.equals(loc.getWorld()), (Object)"Location not in world");
        return this.createExplosion(loc.getX(), loc.getY(), loc.getZ(), power, setFire, breakBlocks, source);
    }
    
    @NotNull
    @Override
    public Environment getEnvironment() {
        return this.environment;
    }
    
    @Nullable
    @Override
    public ChunkGenerator getGenerator() {
        return this.generator;
    }
    
    @Nullable
    @Override
    public BiomeProvider getBiomeProvider() {
        return this.biomeProvider;
    }
    
    @Override
    public List<BlockPopulator> getPopulators() {
        return this.populators;
    }
    
    @NotNull
    @Override
    public <T extends LivingEntity> T spawn(@NotNull final Location location, @NotNull final Class<T> clazz, @NotNull final CreatureSpawnEvent.SpawnReason spawnReason, final boolean randomizeData, @Nullable final Consumer<? super T> function) throws IllegalArgumentException {
        Preconditions.checkArgument(spawnReason != null, (Object)"Spawn reason cannot be null");
        return this.spawn(location, clazz, function, spawnReason, randomizeData);
    }
    
    @Override
    public int getHighestBlockYAt(final int x, final int z, final HeightMap heightMap) {
        if (UniverseConfig.enableParallelWorldTicking) {
            TickThread.ensureTickThread(this.world, x >> 4, z >> 4, "Cannot retrieve chunk asynchronously");
        }
        warnUnsafeChunk("getting a faraway chunk", x >> 4, z >> 4);
        return this.world.getChunk(x >> 4, z >> 4).getHeight(CraftHeightMap.toNMS(heightMap), x, z);
    }
    
    @Override
    public void setBiome(final int x, final int z, final Biome bio) {
        for (int y = this.getMinHeight(); y < this.getMaxHeight(); ++y) {
            this.setBiome(x, y, z, bio);
        }
    }
    
    @Override
    public void setBiome(final int x, final int y, final int z, final Holder<net.minecraft.world.level.biome.Biome> bb) {
        final BlockPos pos = new BlockPos(x, 0, z);
        if (UniverseConfig.enableParallelWorldTicking) {
            TickThread.ensureTickThread(this.world, pos, "Cannot retrieve chunk asynchronously");
        }
        if (this.world.hasChunkAt(pos)) {
            final LevelChunk chunk = this.world.getChunkAt(pos);
            chunk.setBiome(x >> 2, y >> 2, z >> 2, bb);
            chunk.markUnsaved();
        }
    }
    
    @Override
    public double getTemperature(final int x, final int y, final int z) {
        final BlockPos pos = new BlockPos(x, y, z);
        return this.world.getNoiseBiome(x >> 2, y >> 2, z >> 2).value().getTemperature(pos, this.world.getSeaLevel());
    }
    
    @Override
    public double getHumidity(final int x, final int y, final int z) {
        return this.world.getNoiseBiome(x >> 2, y >> 2, z >> 2).value().climateSettings.downfall();
    }
    
    @Deprecated
    @Override
    public <T extends org.bukkit.entity.Entity> Collection<T> getEntitiesByClass(final Class<T>... classes) {
        return (Collection<T>)this.getEntitiesByClasses((Class<?>[])classes);
    }
    
    @Override
    public Iterable<Entity> getNMSEntities() {
        return this.getHandle().getEntities().getAll();
    }
    
    @Override
    public void addEntityToWorld(final Entity entity, final CreatureSpawnEvent.SpawnReason reason) {
        this.getHandle().addFreshEntity(entity, reason);
    }
    
    @Override
    public void addEntityWithPassengers(final Entity entity, final CreatureSpawnEvent.SpawnReason reason) {
        this.getHandle().tryAddFreshEntityWithPassengers(entity, reason);
    }
    
    @Override
    public Collection<org.bukkit.entity.Entity> getNearbyEntities(final Location location, final double x, final double y, final double z, final Predicate<? super org.bukkit.entity.Entity> filter) {
        Preconditions.checkArgument(location != null, (Object)"Location cannot be null");
        Preconditions.checkArgument(this.equals(location.getWorld()), (Object)"Location cannot be in a different world");
        final BoundingBox aabb = BoundingBox.of(location, x, y, z);
        return this.getNearbyEntities(aabb, filter);
    }
    
    @Override
    public Collection<org.bukkit.entity.Entity> getNearbyEntities(final BoundingBox boundingBox, final Predicate<? super org.bukkit.entity.Entity> filter) {
        AsyncCatcher.catchOp("getNearbyEntities");
        Preconditions.checkArgument(boundingBox != null, (Object)"BoundingBox cannot be null");
        final AABB bb = new AABB(boundingBox.getMinX(), boundingBox.getMinY(), boundingBox.getMinZ(), boundingBox.getMaxX(), boundingBox.getMaxY(), boundingBox.getMaxZ());
        final List<Entity> entityList = this.getHandle().getEntities(null, bb, Predicates.alwaysTrue());
        final List<org.bukkit.entity.Entity> bukkitEntityList = new ArrayList<org.bukkit.entity.Entity>(entityList.size());
        for (final Entity entity : entityList) {
            final org.bukkit.entity.Entity bukkitEntity = entity.getBukkitEntity();
            if (filter == null || filter.test(bukkitEntity)) {
                bukkitEntityList.add(bukkitEntity);
            }
        }
        return bukkitEntityList;
    }
    
    @Override
    public RayTraceResult rayTraceEntities(final Position start, final Vector direction, final double maxDistance, final double raySize, final Predicate<? super org.bukkit.entity.Entity> filter) {
        Preconditions.checkArgument(start != null, (Object)"Location start cannot be null");
        boolean expression = false;
        Label_0045: {
            if (start instanceof final Location location) {
                if (!this.equals(location.getWorld())) {
                    expression = false;
                    break Label_0045;
                }
            }
            expression = true;
        }
        Preconditions.checkArgument(expression, (Object)"Location start cannot be in a different world");
        Preconditions.checkArgument(start.isFinite(), (Object)"Location start is not finite");
        Preconditions.checkArgument(direction != null, (Object)"Vector direction cannot be null");
        direction.checkFinite();
        Preconditions.checkArgument(direction.lengthSquared() > 0.0, "Direction's magnitude (%s) need to be greater than 0", (Object)direction.lengthSquared());
        if (maxDistance < 0.0) {
            return null;
        }
        final Vector startPos = start.toVector();
        final Vector dir = direction.clone().normalize().multiply(maxDistance);
        final BoundingBox aabb = BoundingBox.of(startPos, startPos).expandDirectional(dir).expand(raySize);
        final Collection<org.bukkit.entity.Entity> entities = this.getNearbyEntities(aabb, filter);
        org.bukkit.entity.Entity nearestHitEntity = null;
        RayTraceResult nearestHitResult = null;
        double nearestDistanceSq = Double.MAX_VALUE;
        for (final org.bukkit.entity.Entity entity : entities) {
            final BoundingBox boundingBox = entity.getBoundingBox().expand(raySize);
            final RayTraceResult hitResult = boundingBox.rayTrace(startPos, direction, maxDistance);
            if (hitResult != null) {
                final double distanceSq = startPos.distanceSquared(hitResult.getHitPosition());
                if (distanceSq >= nearestDistanceSq) {
                    continue;
                }
                nearestHitEntity = entity;
                nearestHitResult = hitResult;
                nearestDistanceSq = distanceSq;
            }
        }
        return (nearestHitEntity == null) ? null : new RayTraceResult(nearestHitResult.getHitPosition(), nearestHitEntity, nearestHitResult.getHitBlockFace());
    }
    
    @Override
    public RayTraceResult rayTraceBlocks(final Position start, final Vector direction, final double maxDistance, final FluidCollisionMode fluidCollisionMode, final boolean ignorePassableBlocks, final Predicate<? super Block> canCollide) {
        return this.rayTraceBlocks(start, direction, maxDistance, fluidCollisionMode, ignorePassableBlocks ? BlockCollisionMode.COLLIDER : BlockCollisionMode.OUTLINE, canCollide);
    }
    
    public RayTraceResult rayTraceBlocks(final Position start, final Vector direction, final double maxDistance, final FluidCollisionMode fluidCollisionMode, final BlockCollisionMode blockCollisionMode, final Predicate<? super Block> canCollide) {
        Preconditions.checkArgument(start != null, (Object)"Location start cannot be null");
        boolean expression = false;
        Label_0045: {
            if (start instanceof final Location location) {
                if (!this.equals(location.getWorld())) {
                    expression = false;
                    break Label_0045;
                }
            }
            expression = true;
        }
        Preconditions.checkArgument(expression, (Object)"Location start cannot be in a different world");
        Preconditions.checkArgument(start.isFinite(), (Object)"Location start is not finite");
        Preconditions.checkArgument(direction != null, (Object)"Vector direction cannot be null");
        direction.checkFinite();
        Preconditions.checkArgument(direction.lengthSquared() > 0.0, "Direction's magnitude (%s) need to be greater than 0", (Object)direction.lengthSquared());
        Preconditions.checkArgument(fluidCollisionMode != null, (Object)"FluidCollisionMode cannot be null");
        Preconditions.checkArgument(blockCollisionMode != null, (Object)"BlockCollisionMode cannot be null");
        if (maxDistance < 0.0) {
            return null;
        }
        final Vector dir = direction.clone().normalize().multiply(maxDistance);
        final Vec3 startPos = MCUtil.toVec3(start);
        final Vec3 endPos = startPos.add(dir.getX(), dir.getY(), dir.getZ());
        final HitResult hitResult = this.getHandle().clip(new ClipContext(startPos, endPos, ClipContext.Block.values()[blockCollisionMode.ordinal()], CraftFluidCollisionMode.toFluid(fluidCollisionMode), CollisionContext.empty()), canCollide);
        return CraftRayTraceResult.convertFromInternal(this.getHandle(), hitResult);
    }
    
    @Override
    public RayTraceResult rayTrace(final Position start, final Vector direction, final double maxDistance, final FluidCollisionMode fluidCollisionMode, final boolean ignorePassableBlocks, final double raySize, final Predicate<? super org.bukkit.entity.Entity> filter, final Predicate<? super Block> canCollide) {
        return this.rayTrace(start, direction, maxDistance, fluidCollisionMode, ignorePassableBlocks ? BlockCollisionMode.COLLIDER : BlockCollisionMode.OUTLINE, raySize, filter, canCollide);
    }
    
    public RayTraceResult rayTrace(final Position start, final Vector direction, final double maxDistance, final FluidCollisionMode fluidCollisionMode, final BlockCollisionMode blockCollisionMode, final double raySize, final Predicate<? super org.bukkit.entity.Entity> filter, final Predicate<? super Block> canCollide) {
        final RayTraceResult blockHit = this.rayTraceBlocks(start, direction, maxDistance, fluidCollisionMode, blockCollisionMode, canCollide);
        Vector startVec = null;
        double blockHitDistance = maxDistance;
        if (blockHit != null) {
            startVec = start.toVector();
            blockHitDistance = startVec.distance(blockHit.getHitPosition());
        }
        final RayTraceResult entityHit = this.rayTraceEntities(start, direction, blockHitDistance, raySize, filter);
        if (blockHit == null) {
            return entityHit;
        }
        if (entityHit == null) {
            return blockHit;
        }
        final double entityHitDistanceSquared = startVec.distanceSquared(entityHit.getHitPosition());
        if (entityHitDistanceSquared < blockHitDistance * blockHitDistance) {
            return entityHit;
        }
        return blockHit;
    }
    
    @Override
    public RayTraceResult rayTrace(final Consumer<PositionedRayTraceConfigurationBuilder> builderConsumer) {
        final PositionedRayTraceConfigurationBuilderImpl builder = new PositionedRayTraceConfigurationBuilderImpl();
        builderConsumer.accept(builder);
        Preconditions.checkArgument(builder.start != null, (Object)"Start location cannot be null");
        Preconditions.checkArgument(builder.direction != null, (Object)"Direction vector cannot be null");
        Preconditions.checkArgument(builder.maxDistance.isPresent(), (Object)"Max distance must be set");
        Preconditions.checkArgument(!builder.targets.isEmpty(), (Object)"At least one target");
        final double maxDistance = builder.maxDistance.getAsDouble();
        if (!builder.targets.contains(RayTraceTarget.ENTITY)) {
            return this.rayTraceBlocks(builder.start, builder.direction, maxDistance, builder.fluidCollisionMode, builder.blockCollisionMode, builder.blockFilter);
        }
        if (builder.targets.contains(RayTraceTarget.BLOCK)) {
            return this.rayTrace(builder.start, builder.direction, maxDistance, builder.fluidCollisionMode, builder.blockCollisionMode, builder.raySize, builder.entityFilter, builder.blockFilter);
        }
        return this.rayTraceEntities(builder.start, builder.direction, maxDistance, builder.raySize, builder.entityFilter);
    }
    
    @Override
    public List<Player> getPlayers() {
        final List<Player> list = new ArrayList<Player>(this.world.players().size());
        for (final net.minecraft.world.entity.player.Player human : this.world.players()) {
            final HumanEntity bukkitEntity = human.getBukkitEntity();
            if (bukkitEntity != null && bukkitEntity instanceof Player) {
                list.add((Player)bukkitEntity);
            }
        }
        return list;
    }
    
    @Override
    public org.bukkit.entity.Entity getEntity(final UUID uuid) {
        Preconditions.checkArgument(uuid != null, (Object)"UUID cannot be null");
        final Entity entity = this.world.getEntity(uuid);
        return (entity == null) ? null : entity.getBukkitEntity();
    }
    
    @Override
    public void save(final boolean flush) {
        if (this.world.inUnloadState) {
            throw new IllegalStateException("Tried to process a world save while server is already in unload state");
        }
        AsyncCatcher.catchOp("world save");
        this.server.checkSaveState();
        final boolean oldSave = this.world.noSave;
        this.world.noSave = false;
        this.world.save(null, flush, false);
        this.world.noSave = oldSave;
    }
    
    @Override
    public boolean isAutoSave() {
        return !this.world.noSave;
    }
    
    @Override
    public void setAutoSave(final boolean value) {
        this.world.noSave = !value;
    }
    
    @Override
    public void setDifficulty(final Difficulty difficulty) {
        this.getHandle().getServer().setDifficulty(this.getHandle(), CraftDifficulty.toMinecraft(difficulty), null, true);
    }
    
    @Override
    public Difficulty getDifficulty() {
        return CraftDifficulty.toBukkit(this.getHandle().getDifficulty());
    }
    
    @Override
    public int getViewDistance() {
        return FeatureHooks.getViewDistance(this.world);
    }
    
    @Override
    public int getSimulationDistance() {
        return FeatureHooks.getSimulationDistance(this.world);
    }
    
    public BlockMetadataStore getBlockMetadata() {
        return this.blockMetadata;
    }
    
    @Override
    public boolean hasStorm() {
        return this.world.levelData.isRaining();
    }
    
    @Override
    public void setStorm(final boolean hasStorm) {
        this.world.serverLevelData.setRaining(hasStorm, WeatherChangeEvent.Cause.PLUGIN);
        this.setWeatherDuration(0);
        this.setClearWeatherDuration(0);
    }
    
    @Override
    public int getWeatherDuration() {
        return this.world.serverLevelData.getRainTime();
    }
    
    @Override
    public void setWeatherDuration(final int duration) {
        this.world.serverLevelData.setRainTime(duration);
    }
    
    @Override
    public boolean isThundering() {
        return this.world.levelData.isThundering();
    }
    
    @Override
    public void setThundering(final boolean thundering) {
        this.world.serverLevelData.setThundering(thundering, ThunderChangeEvent.Cause.PLUGIN);
        this.setThunderDuration(0);
        this.setClearWeatherDuration(0);
    }
    
    @Override
    public int getThunderDuration() {
        return this.world.serverLevelData.getThunderTime();
    }
    
    @Override
    public void setThunderDuration(final int duration) {
        this.world.serverLevelData.setThunderTime(duration);
    }
    
    @Override
    public boolean isClearWeather() {
        return !this.hasStorm() && !this.isThundering();
    }
    
    @Override
    public void setClearWeatherDuration(final int duration) {
        this.world.serverLevelData.setClearWeatherTime(duration);
    }
    
    @Override
    public int getClearWeatherDuration() {
        return this.world.serverLevelData.getClearWeatherTime();
    }
    
    @Override
    public long getSeed() {
        return this.world.getSeed();
    }
    
    @Override
    public boolean getPVP() {
        return this.world.isPvpAllowed();
    }
    
    @Override
    public void setPVP(final boolean pvp) {
        this.world.getGameRules().set(GameRules.PVP, pvp, this.world);
    }
    
    @Override
    public <T> void playEffect(final Location loc, final Effect effect, final T data, final int radius) {
        if (data != null) {
            Preconditions.checkArgument(effect.getData() != null, "Effect.%s does not have a valid Data", effect);
            Preconditions.checkArgument(effect.isApplicable(data), "%s data cannot be used for the %s effect", data.getClass().getName(), effect);
        }
        else {
            Preconditions.checkArgument(effect.getData() == null || effect == Effect.ELECTRIC_SPARK, "Wrong kind of data for the %s effect", effect);
        }
        final int datavalue = CraftEffect.getDataValue(effect, data);
        this.playEffect(loc, effect, datavalue, radius);
    }
    
    @Override
    public void playEffect(final Location location, final Effect effect, final int data, int radius) {
        Preconditions.checkArgument(effect != null, (Object)"Effect cannot be null");
        Preconditions.checkArgument(location != null, (Object)"Location cannot be null");
        Preconditions.checkArgument(location.getWorld() != null, (Object)"World of Location cannot be null");
        final int packetData = effect.getId();
        final ClientboundLevelEventPacket packet = new ClientboundLevelEventPacket(packetData, CraftLocation.toBlockPosition(location), data, false);
        radius *= radius;
        for (final Player player : this.getPlayers()) {
            if (((CraftPlayer)player).getHandle().connection == null) {
                continue;
            }
            if (!location.getWorld().equals(player.getWorld())) {
                continue;
            }
            final int distance = (int)player.getLocation().distanceSquared(location);
            if (distance > radius) {
                continue;
            }
            ((CraftPlayer)player).getHandle().connection.send(packet);
        }
    }
    
    @Override
    public FallingBlock spawnFallingBlock(final Location location, final MaterialData data) throws IllegalArgumentException {
        Preconditions.checkArgument(data != null, (Object)"MaterialData cannot be null");
        return this.spawnFallingBlock(location, data.getItemType(), data.getData());
    }
    
    @Override
    public FallingBlock spawnFallingBlock(final Location location, final Material material, final byte data) throws IllegalArgumentException {
        Preconditions.checkArgument(location != null, (Object)"Location cannot be null");
        Preconditions.checkArgument(material != null, (Object)"Material cannot be null");
        Preconditions.checkArgument(material.isBlock(), "Material.%s must be a block", material);
        final FallingBlockEntity entity = new FallingBlockEntity(this.world, location.getX(), location.getY(), location.getZ(), CraftBlockType.bukkitToMinecraft(material).defaultBlockState());
        entity.time = 1;
        this.world.addFreshEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);
        return (FallingBlock)entity.getBukkitEntity();
    }
    
    @Override
    public FallingBlock spawnFallingBlock(final Location location, final BlockData data) throws IllegalArgumentException {
        Preconditions.checkArgument(location != null, (Object)"Location cannot be null");
        Preconditions.checkArgument(data != null, (Object)"BlockData cannot be null");
        final FallingBlockEntity entity = new FallingBlockEntity(this.world, location.getX(), location.getY(), location.getZ(), ((CraftBlockData)data).getState());
        entity.time = 1;
        this.world.addFreshEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);
        return (FallingBlock)entity.getBukkitEntity();
    }
    
    @Override
    public ChunkSnapshot getEmptyChunkSnapshot(final int x, final int z, final boolean includeBiome, final boolean includeBiomeTempRain) {
        return CraftChunk.getEmptyChunkSnapshot(x, z, this, includeBiome, includeBiomeTempRain);
    }
    
    @Override
    public void setSpawnFlags(final boolean allowMonsters, final boolean allowAnimals) {
        this.world.getChunkSource().setSpawnSettings(allowMonsters, allowAnimals);
    }
    
    @Override
    public boolean getAllowAnimals() {
        return this.world.getChunkSource().spawnFriendlies;
    }
    
    @Override
    public boolean getAllowMonsters() {
        return this.world.getChunkSource().spawnEnemies;
    }
    
    @Override
    public int getMinHeight() {
        return this.world.getMinY();
    }
    
    @Override
    public int getMaxHeight() {
        return this.world.getMaxY() + 1;
    }
    
    public int getMaxY() {
        return this.world.getMaxY();
    }
    
    @Override
    public int getLogicalHeight() {
        return this.world.dimensionType().logicalHeight();
    }
    
    @Override
    public boolean isNatural() {
        throw new UnsupportedOperationException("// TODO - snapshot");
    }
    
    @Override
    public boolean isBedWorks() {
        final BedRule bedRule = this.world.environmentAttributes().getDimensionValue(EnvironmentAttributes.BED_RULE);
        return !bedRule.explodes() && bedRule.canSleep().test(this.world);
    }
    
    @Override
    public boolean hasSkyLight() {
        return this.world.dimensionType().hasSkyLight();
    }
    
    @Override
    public boolean hasCeiling() {
        return this.world.dimensionType().hasCeiling();
    }
    
    @Override
    public boolean isPiglinSafe() {
        return !this.world.environmentAttributes().getDimensionValue(EnvironmentAttributes.PIGLINS_ZOMBIFY);
    }
    
    @Override
    public boolean isRespawnAnchorWorks() {
        return this.world.environmentAttributes().getDimensionValue(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS);
    }
    
    @Override
    public boolean hasRaids() {
        return this.world.environmentAttributes().getDimensionValue(EnvironmentAttributes.CAN_START_RAID);
    }
    
    @Override
    public boolean isUltraWarm() {
        return this.world.environmentAttributes().getDimensionValue(EnvironmentAttributes.WATER_EVAPORATES) && this.world.environmentAttributes().getDimensionValue(EnvironmentAttributes.FAST_LAVA) && this.world.environmentAttributes().getDimensionValue(EnvironmentAttributes.DEFAULT_DRIPSTONE_PARTICLE).equals(ParticleTypes.DRIPPING_DRIPSTONE_LAVA);
    }
    
    @Override
    public int getSeaLevel() {
        return this.world.getSeaLevel();
    }
    
    @Override
    public int hashCode() {
        return this.getUID().hashCode();
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj == null) {
            return false;
        }
        if (this.getClass() != obj.getClass()) {
            return false;
        }
        final CraftWorld other = (CraftWorld)obj;
        return this.getUID() == other.getUID();
    }
    
    @Override
    public Path getWorldPath() {
        return this.world.levelStorageAccess.getLevelPath(LevelResource.ROOT).getParent();
    }
    
    @Override
    public void sendPluginMessage(final Plugin source, final String channel, final byte[] message) {
        StandardMessenger.validatePluginMessage(this.server.getMessenger(), source, channel, message);
        for (final Player player : this.getPlayers()) {
            player.sendPluginMessage(source, channel, message);
        }
    }
    
    @Override
    public Set<String> getListeningPluginChannels() {
        final Set<String> result = new HashSet<String>();
        for (final Player player : this.getPlayers()) {
            result.addAll(player.getListeningPluginChannels());
        }
        return result;
    }
    
    @Override
    public WorldType getWorldType() {
        return this.world.isFlat() ? WorldType.FLAT : WorldType.NORMAL;
    }
    
    @Override
    public boolean canGenerateStructures() {
        return this.world.serverLevelData.worldGenOptions().generateStructures();
    }
    
    @Override
    public boolean hasBonusChest() {
        return this.world.serverLevelData.worldGenOptions().generateBonusChest();
    }
    
    @Override
    public boolean isHardcore() {
        return this.world.getLevelData().isHardcore();
    }
    
    @Override
    public void setHardcore(final boolean hardcore) {
        this.world.serverLevelData.settings.hardcore = hardcore;
    }
    
    @Override
    public void setTicksPerSpawns(final SpawnCategory spawnCategory, final int ticksPerCategorySpawn) {
        Preconditions.checkArgument(spawnCategory != null, (Object)"SpawnCategory cannot be null");
        Preconditions.checkArgument(CraftSpawnCategory.isValidForLimits(spawnCategory), "SpawnCategory.%s are not supported", spawnCategory);
        this.world.ticksPerSpawnCategory[spawnCategory.ordinal()] = ticksPerCategorySpawn;
    }
    
    @Override
    public long getTicksPerSpawns(final SpawnCategory spawnCategory) {
        Preconditions.checkArgument(spawnCategory != null, (Object)"SpawnCategory cannot be null");
        Preconditions.checkArgument(CraftSpawnCategory.isValidForLimits(spawnCategory), "SpawnCategory.%s are not supported", spawnCategory);
        return this.world.ticksPerSpawnCategory[spawnCategory.ordinal()];
    }
    
    @Override
    public void setMetadata(final String metadataKey, final MetadataValue newMetadataValue) {
        ((MetadataStoreBase<CraftWorld>)this.server.getWorldMetadata()).setMetadata(this, metadataKey, newMetadataValue);
    }
    
    @Override
    public List<MetadataValue> getMetadata(final String metadataKey) {
        return ((MetadataStoreBase<CraftWorld>)this.server.getWorldMetadata()).getMetadata(this, metadataKey);
    }
    
    @Override
    public boolean hasMetadata(final String metadataKey) {
        return ((MetadataStoreBase<CraftWorld>)this.server.getWorldMetadata()).hasMetadata(this, metadataKey);
    }
    
    @Override
    public void removeMetadata(final String metadataKey, final Plugin owningPlugin) {
        ((MetadataStoreBase<CraftWorld>)this.server.getWorldMetadata()).removeMetadata(this, metadataKey, owningPlugin);
    }
    
    @Override
    public int getSpawnLimit(final SpawnCategory spawnCategory) {
        Preconditions.checkArgument(spawnCategory != null, (Object)"SpawnCategory cannot be null");
        Preconditions.checkArgument(CraftSpawnCategory.isValidForLimits(spawnCategory), "SpawnCategory.%s are not supported", spawnCategory);
        return this.getSpawnLimitUnsafe(spawnCategory);
    }
    
    public final int getSpawnLimitUnsafe(final SpawnCategory spawnCategory) {
        int limit = this.spawnCategoryLimit[spawnCategory.ordinal()];
        if (limit < 0) {
            limit = this.server.getSpawnLimitUnsafe(spawnCategory);
        }
        return limit;
    }
    
    @Override
    public void setSpawnLimit(final SpawnCategory spawnCategory, final int limit) {
        Preconditions.checkArgument(spawnCategory != null, (Object)"SpawnCategory cannot be null");
        Preconditions.checkArgument(CraftSpawnCategory.isValidForLimits(spawnCategory), "SpawnCategory.%s are not supported", spawnCategory);
        this.spawnCategoryLimit[spawnCategory.ordinal()] = limit;
    }
    
    @Override
    public void playSound(final Location loc, final Sound sound, final SoundCategory category, final float volume, final float pitch) {
        this.playSound(loc, sound, category, volume, pitch, this.getHandle().random.nextLong());
    }
    
    @Override
    public void playSound(final Location loc, final String sound, final SoundCategory category, final float volume, final float pitch) {
        this.playSound(loc, sound, category, volume, pitch, this.getHandle().random.nextLong());
    }
    
    @Override
    public void playSound(final Location loc, final Sound sound, final SoundCategory category, final float volume, final float pitch, final long seed) {
        AsyncCatcher.catchOp("play sound");
        if (loc == null || sound == null || category == null) {
            return;
        }
        final double x = loc.getX();
        final double y = loc.getY();
        final double z = loc.getZ();
        this.getHandle().playSeededSound(null, x, y, z, CraftSound.bukkitToMinecraft(sound), SoundSource.valueOf(category.name()), volume, pitch, seed);
    }
    
    @Override
    public void playSound(final Location loc, final String sound, final SoundCategory category, final float volume, final float pitch, final long seed) {
        AsyncCatcher.catchOp("play sound");
        if (loc == null || sound == null || category == null) {
            return;
        }
        final double x = loc.getX();
        final double y = loc.getY();
        final double z = loc.getZ();
        final ClientboundSoundPacket packet = new ClientboundSoundPacket(Holder.direct(SoundEvent.createVariableRangeEvent(Identifier.parse(sound))), SoundSource.valueOf(category.name()), x, y, z, volume, pitch, seed);
        this.world.getServer().getPlayerList().broadcast(null, x, y, z, (volume > 1.0f) ? ((double)(16.0f * volume)) : 16.0, this.world.dimension(), packet);
    }
    
    @Override
    public void playSound(final org.bukkit.entity.Entity entity, final Sound sound, final SoundCategory category, final float volume, final float pitch) {
        this.playSound(entity, sound, category, volume, pitch, this.getHandle().random.nextLong());
    }
    
    @Override
    public void playSound(final org.bukkit.entity.Entity entity, final String sound, final SoundCategory category, final float volume, final float pitch) {
        this.playSound(entity, sound, category, volume, pitch, this.getHandle().random.nextLong());
    }
    
    @Override
    public void playSound(final org.bukkit.entity.Entity entity, final Sound sound, final SoundCategory category, final float volume, final float pitch, final long seed) {
        AsyncCatcher.catchOp("play sound");
        if (entity instanceof final CraftEntity craftEntity) {
            if (entity.getWorld() == this && sound != null && category != null) {
                final ClientboundSoundEntityPacket packet = new ClientboundSoundEntityPacket(CraftSound.bukkitToMinecraftHolder(sound), SoundSource.valueOf(category.name()), craftEntity.getHandle(), volume, pitch, seed);
                final ChunkMap.TrackedEntity entityTracker = this.getHandle().getChunkSource().chunkMap.entityMap.get(entity.getEntityId());
                if (entityTracker != null) {
                    entityTracker.sendToTrackingPlayersAndSelf(packet);
                }
            }
        }
    }
    
    @Override
    public void playSound(final net.kyori.adventure.sound.Sound sound) {
        AsyncCatcher.catchOp("play sound");
        final OptionalLong seed2 = sound.seed();
        final RandomSource random = this.world.getRandom();
        Objects.requireNonNull(random);
        final long seed = seed2.orElseGet(random::nextLong);
        for (final ServerPlayer player : this.getHandle().players()) {
            player.connection.send(PaperAdventure.asSoundPacket(sound, player.getX(), player.getY(), player.getZ(), seed, null));
        }
    }
    
    @Override
    public void playSound(final org.bukkit.entity.Entity entity, final String sound, final SoundCategory category, final float volume, final float pitch, final long seed) {
        AsyncCatcher.catchOp("play sound");
        if (entity instanceof final CraftEntity craftEntity) {
            if (entity.getWorld() == this && sound != null && category != null) {
                final ClientboundSoundEntityPacket packet = new ClientboundSoundEntityPacket(Holder.direct(SoundEvent.createVariableRangeEvent(Identifier.parse(sound))), SoundSource.valueOf(category.name()), craftEntity.getHandle(), volume, pitch, seed);
                final ChunkMap.TrackedEntity entityTracker = this.getHandle().getChunkSource().chunkMap.entityMap.get(entity.getEntityId());
                if (entityTracker != null) {
                    entityTracker.sendToTrackingPlayersAndSelf(packet);
                }
            }
        }
    }
    
    @Override
    public void playSound(final net.kyori.adventure.sound.Sound sound, final double x, final double y, final double z) {
        AsyncCatcher.catchOp("play sound");
        final OptionalLong seed = sound.seed();
        final RandomSource random = this.world.getRandom();
        Objects.requireNonNull(random);
        PaperAdventure.asSoundPacket(sound, x, y, z, seed.orElseGet(random::nextLong), this.playSound0(x, y, z));
    }
    
    @Override
    public void playSound(final net.kyori.adventure.sound.Sound sound, final net.kyori.adventure.sound.Sound.Emitter emitter) {
        AsyncCatcher.catchOp("play sound");
        final OptionalLong seed2 = sound.seed();
        final RandomSource random = this.getHandle().getRandom();
        Objects.requireNonNull(random);
        final long seed = seed2.orElseGet(random::nextLong);
        if (emitter == net.kyori.adventure.sound.Sound.Emitter.self()) {
            for (final ServerPlayer player : this.getHandle().players()) {
                player.connection.send(PaperAdventure.asSoundPacket(sound, player, seed, null));
            }
        }
        else {
            if (!(emitter instanceof CraftEntity)) {
                throw new IllegalArgumentException("Sound emitter must be an Entity or self(), but was: " + String.valueOf(emitter));
            }
            final CraftEntity craftEntity = (CraftEntity)emitter;
            final Entity entity = craftEntity.getHandle();
            PaperAdventure.asSoundPacket(sound, entity, seed, this.playSound0(entity.getX(), entity.getY(), entity.getZ()));
        }
    }
    
    private BiConsumer<Packet<?>, Float> playSound0(final double x, final double y, final double z) {
        return (packet, distance) -> this.world.getServer().getPlayerList().broadcast(null, x, y, z, distance, this.world.dimension(), packet);
    }
    
    @Override
    public String getGameRuleValue(final String rule) {
        if (rule == null) {
            return null;
        }
        final GameRule<?> bukkit = GameRule.getByName(rule);
        if (bukkit == null) {
            throw new IllegalArgumentException("Unknown gamerule: " + rule);
        }
        return this.getHandle().getGameRules().getAsString((net.minecraft.world.level.gamerules.GameRule<Object>)CraftGameRule.bukkitToMinecraft(bukkit));
    }
    
    @Override
    public boolean setGameRuleValue(final String rule, final String value) {
        if (rule == null || value == null) {
            return false;
        }
        final GameRule<?> bukkit = GameRule.getByName(rule);
        if (bukkit == null) {
            return false;
        }
        final net.minecraft.world.level.gamerules.GameRule nms = CraftGameRule.bukkitToMinecraft(bukkit);
        return this.getHandle().getGameRules().rules.has(nms) && !CraftEventFactory.handleGameRuleSet(nms, (Object)nms.deserialize(value).getOrThrow(), this.getHandle(), null).cancelled();
    }
    
    @Override
    public String[] getGameRules() {
        return this.getHandle().getGameRules().availableRules().map((Function<? super net.minecraft.world.level.gamerules.GameRule<?>, ?>)net.minecraft.world.level.gamerules.GameRule::id).toArray(String[]::new);
    }
    
    @Override
    public boolean isGameRule(final String rule) {
        Preconditions.checkArgument(rule != null, (Object)"String rule cannot be null");
        Preconditions.checkArgument(!rule.isEmpty(), (Object)"String rule cannot be empty");
        final GameRule<?> bukkit = GameRule.getByName(rule);
        return bukkit != null && this.getHandle().getGameRules().rules.has(CraftGameRule.bukkitToMinecraft(bukkit));
    }
    
    public static <T> T shimLegacyValue(final T value, final GameRule<?> gameRule) {
        if (gameRule instanceof final CraftGameRule.LegacyGameRuleWrapper legacyGameRuleWrapper) {
            return legacyGameRuleWrapper.getToLegacyFromModern().apply(value);
        }
        return value;
    }
    
    @Nullable
    @Override
    public <T> T getGameRuleValue(final GameRule<T> rule) {
        Preconditions.checkArgument(rule != null, (Object)"GameRule cannot be null");
        final T value = this.getHandle().getGameRules().get((net.minecraft.world.level.gamerules.GameRule<T>)CraftGameRule.bukkitToMinecraft((GameRule<T>)rule));
        return shimLegacyValue(value, rule);
    }
    
    @Nullable
    @Override
    public <T> T getGameRuleDefault(final GameRule<T> rule) {
        Preconditions.checkArgument(rule != null, (Object)"GameRule cannot be null");
        final T value = CraftGameRule.bukkitToMinecraft(rule).defaultValue();
        return shimLegacyValue(value, rule);
    }
    
    @Override
    public <T> boolean setGameRule(final GameRule<T> rule, @NotNull final T newValue) {
        Preconditions.checkArgument(rule != null, (Object)"GameRule cannot be null");
        Preconditions.checkArgument(newValue != null, (Object)"GameRule value cannot be null");
        final net.minecraft.world.level.gamerules.GameRule<T> nms = CraftGameRule.bukkitToMinecraft(rule);
        if (!this.getHandle().getGameRules().rules.has(nms)) {
            return false;
        }
        T convertedValue;
        if (rule instanceof final CraftGameRule.LegacyGameRuleWrapper legacyGameRuleWrapper) {
            convertedValue = legacyGameRuleWrapper.getFromLegacyToModern().apply(newValue);
        }
        else {
            nms.valueCodec().encodeStart((DynamicOps<Object>)NullOps.INSTANCE, newValue).ifError(error -> {
                throw CraftGameRule.INVALID_VALUE.apply(newValue.toString(), error);
            });
            convertedValue = newValue;
        }
        return !CraftEventFactory.handleGameRuleSet(nms, convertedValue, this.getHandle(), null).cancelled();
    }
    
    @Override
    public WorldBorder getWorldBorder() {
        if (this.worldBorder == null) {
            this.worldBorder = new CraftWorldBorder(this);
        }
        return this.worldBorder;
    }
    
    @Override
    public <T> void spawnParticle(final Particle particle, final double x, final double y, final double z, final int count, final double offsetX, final double offsetY, final double offsetZ, final double extra, final T data) {
        this.spawnParticle(particle, x, y, z, count, offsetX, offsetY, offsetZ, extra, data, false);
    }
    
    @Override
    public <T> void spawnParticle(final Particle particle, final List<Player> receivers, final Player sender, final double x, final double y, final double z, final int count, final double offsetX, final double offsetY, final double offsetZ, final double extra, T data, final boolean force) {
        data = CraftParticle.convertLegacy(data);
        if (data != null) {
            Preconditions.checkArgument(particle.getDataType().isInstance(data), "data (%s) should be %s", data.getClass(), particle.getDataType());
        }
        this.getHandle().sendParticlesSource((receivers == null) ? this.getHandle().players() : Lists.transform(receivers, player -> ((CraftPlayer)player).getHandle()), (sender != null) ? ((CraftPlayer)sender).getHandle() : null, CraftParticle.createParticleParam(particle, data), force, false, x, y, z, count, offsetX, offsetY, offsetZ, extra);
    }
    
    @Deprecated
    @Override
    public Location locateNearestStructure(final Location origin, final StructureType structureType, final int radius, final boolean findUnexplored) {
        StructureSearchResult result = null;
        if (StructureType.MINESHAFT == structureType) {
            result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.MINESHAFT, radius, findUnexplored);
        }
        else if (StructureType.VILLAGE == structureType) {
            result = this.locateNearestStructure(origin, List.of(Structure.VILLAGE_DESERT, Structure.VILLAGE_PLAINS, Structure.VILLAGE_SAVANNA, Structure.VILLAGE_SNOWY, Structure.VILLAGE_TAIGA), radius, findUnexplored);
        }
        else if (StructureType.NETHER_FORTRESS == structureType) {
            result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.FORTRESS, radius, findUnexplored);
        }
        else if (StructureType.STRONGHOLD == structureType) {
            result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.STRONGHOLD, radius, findUnexplored);
        }
        else if (StructureType.JUNGLE_PYRAMID == structureType) {
            result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.JUNGLE_TEMPLE, radius, findUnexplored);
        }
        else if (StructureType.OCEAN_RUIN == structureType) {
            result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.OCEAN_RUIN, radius, findUnexplored);
        }
        else if (StructureType.DESERT_PYRAMID == structureType) {
            result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.DESERT_PYRAMID, radius, findUnexplored);
        }
        else if (StructureType.IGLOO == structureType) {
            result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.IGLOO, radius, findUnexplored);
        }
        else if (StructureType.SWAMP_HUT == structureType) {
            result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.SWAMP_HUT, radius, findUnexplored);
        }
        else if (StructureType.OCEAN_MONUMENT == structureType) {
            result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.OCEAN_MONUMENT, radius, findUnexplored);
        }
        else if (StructureType.END_CITY == structureType) {
            result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.END_CITY, radius, findUnexplored);
        }
        else if (StructureType.WOODLAND_MANSION == structureType) {
            result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.WOODLAND_MANSION, radius, findUnexplored);
        }
        else if (StructureType.BURIED_TREASURE == structureType) {
            result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.BURIED_TREASURE, radius, findUnexplored);
        }
        else if (StructureType.SHIPWRECK == structureType) {
            result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.SHIPWRECK, radius, findUnexplored);
        }
        else if (StructureType.PILLAGER_OUTPOST == structureType) {
            result = this.locateNearestStructure(origin, Structure.PILLAGER_OUTPOST, radius, findUnexplored);
        }
        else if (StructureType.NETHER_FOSSIL == structureType) {
            result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.NETHER_FOSSIL, radius, findUnexplored);
        }
        else if (StructureType.RUINED_PORTAL == structureType) {
            result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.RUINED_PORTAL, radius, findUnexplored);
        }
        else if (StructureType.BASTION_REMNANT == structureType) {
            result = this.locateNearestStructure(origin, Structure.BASTION_REMNANT, radius, findUnexplored);
        }
        return (result == null) ? null : result.getLocation();
    }
    
    @Override
    public StructureSearchResult locateNearestStructure(final Location origin, final org.bukkit.generator.structure.StructureType structureType, final int radius, final boolean findUnexplored) {
        final List<Structure> structures = new ArrayList<Structure>();
        for (final Structure structure : RegistryAccess.registryAccess().getRegistry(RegistryKey.STRUCTURE)) {
            if (structure.getStructureType() == structureType) {
                structures.add(structure);
            }
        }
        return this.locateNearestStructure(origin, structures, radius, findUnexplored);
    }
    
    @Override
    public StructureSearchResult locateNearestStructure(final Location origin, final Structure structure, final int radius, final boolean findUnexplored) {
        return this.locateNearestStructure(origin, List.of(structure), radius, findUnexplored);
    }
    
    private StructureSearchResult locateNearestStructure(final Location origin, final List<Structure> structures, final int radius, final boolean findUnexplored) {
        final Pair<BlockPos, Holder<net.minecraft.world.level.levelgen.structure.Structure>> found = this.getHandle().getChunkSource().getGenerator().findNearestMapStructure(this.getHandle(), (HolderSet<net.minecraft.world.level.levelgen.structure.Structure>)HolderSet.direct(CraftStructure::bukkitToMinecraftHolder, structures), CraftLocation.toBlockPosition(origin), radius, findUnexplored);
        if (found == null) {
            return null;
        }
        return new CraftStructureSearchResult(CraftStructure.minecraftHolderToBukkit(found.getSecond()), CraftLocation.toBukkit(found.getFirst(), this));
    }
    
    @Override
    public double getCoordinateScale() {
        return this.getHandle().dimensionType().coordinateScale();
    }
    
    @Override
    public boolean isFixedTime() {
        return this.getHandle().dimensionType().hasFixedTime();
    }
    
    @Override
    public Collection<Material> getInfiniburn() {
        return (Collection<Material>)Sets.newHashSet(Iterators.transform(BuiltInRegistries.BLOCK.getTagOrEmpty(this.getHandle().dimensionType().infiniburn()).iterator(), blockHolder -> CraftBlockType.minecraftToBukkit(blockHolder.value())));
    }
    
    @Override
    public void sendGameEvent(final org.bukkit.entity.Entity sourceEntity, final GameEvent gameEvent, final Vector position) {
        if (UniverseConfig.enableParallelWorldTicking) {
            TickThread.ensureTickThread(this.world, position.getX(), position.getZ(), "Cannot send game event asynchronously");
        }
        this.getHandle().gameEvent((sourceEntity != null) ? ((CraftEntity)sourceEntity).getHandle() : null, (Holder<net.minecraft.world.level.gameevent.GameEvent>)BuiltInRegistries.GAME_EVENT.get(CraftNamespacedKey.toMinecraft(gameEvent.getKey())).orElseThrow(), CraftVector.toBlockPos(position));
    }
    
    @Override
    public BiomeSearchResult locateNearestBiome(final Location origin, final int radius, final int horizontalInterval, final int verticalInterval, final Biome... biomes) {
        final BlockPos originPos = CraftLocation.toBlockPosition(origin);
        final Set<Holder<net.minecraft.world.level.biome.Biome>> holders = new HashSet<Holder<net.minecraft.world.level.biome.Biome>>();
        for (final Biome biome : biomes) {
            holders.add(CraftBiome.bukkitToMinecraftHolder(biome));
        }
        final Climate.Sampler sampler = this.getHandle().getChunkSource().randomState().sampler();
        final BiomeSource biomeSource = this.getHandle().getChunkSource().getGenerator().getBiomeSource();
        final BlockPos pos = originPos;
        final Set<Holder<net.minecraft.world.level.biome.Biome>> obj = holders;
        Objects.requireNonNull((HashSet)obj);
        final Pair<BlockPos, Holder<net.minecraft.world.level.biome.Biome>> found = biomeSource.findClosestBiome3d(pos, radius, horizontalInterval, verticalInterval, (Predicate<Holder<net.minecraft.world.level.biome.Biome>>)obj::contains, sampler, this.getHandle());
        if (found == null) {
            return null;
        }
        return new CraftBiomeSearchResult(CraftBiome.minecraftHolderToBukkit(found.getSecond()), CraftLocation.toBukkit(found.getFirst(), this));
    }
    
    @Override
    public Raid locateNearestRaid(final Location location, final int radius) {
        Preconditions.checkArgument(location != null, (Object)"Location cannot be null");
        Preconditions.checkArgument(radius >= 0, "Radius value (%s) cannot be negative", radius);
        final Raids persistentRaid = this.world.getRaids();
        final net.minecraft.world.entity.raid.Raid raid = persistentRaid.getNearbyRaid(CraftLocation.toBlockPosition(location), radius * radius);
        return (raid == null) ? null : new CraftRaid(raid, this.world);
    }
    
    @Nullable
    @Override
    public Raid getRaid(final int id) {
        final net.minecraft.world.entity.raid.Raid nmsRaid = this.world.getRaids().raidMap.get(id);
        return (nmsRaid != null) ? new CraftRaid(nmsRaid, this.world) : null;
    }
    
    @Override
    public List<Raid> getRaids() {
        final Raids persistentRaid = this.world.getRaids();
        return persistentRaid.raidMap.values().stream().map(raid -> new CraftRaid(raid, this.world)).collect((Collector<? super Object, ?, List<Raid>>)Collectors.toList());
    }
    
    @Override
    public DragonBattle getEnderDragonBattle() {
        return (this.getHandle().getDragonFight() == null) ? null : new CraftDragonBattle(this.getHandle().getDragonFight());
    }
    
    @Override
    public Collection<GeneratedStructure> getStructures(final int x, final int z) {
        return this.getStructures(x, z, struct -> true);
    }
    
    @Override
    public Collection<GeneratedStructure> getStructures(final int x, final int z, final Structure structure) {
        Preconditions.checkArgument(structure != null, (Object)"Structure cannot be null");
        final Registry<net.minecraft.world.level.levelgen.structure.Structure> registry = CraftRegistry.getMinecraftRegistry((ResourceKey<? extends Registry<net.minecraft.world.level.levelgen.structure.Structure>>)Registries.STRUCTURE);
        final Identifier key = registry.getKey(CraftStructure.bukkitToMinecraft(structure));
        return this.getStructures(x, z, struct -> registry.getKey(struct).equals(key));
    }
    
    private List<GeneratedStructure> getStructures(final int x, final int z, final Predicate<net.minecraft.world.level.levelgen.structure.Structure> predicate) {
        final List<GeneratedStructure> structures = new ArrayList<GeneratedStructure>();
        for (final StructureStart start : this.getHandle().structureManager().startsForStructure(new ChunkPos(x, z), predicate)) {
            structures.add(new CraftGeneratedStructure(start));
        }
        return structures;
    }
    
    @Override
    public PersistentDataContainer getPersistentDataContainer() {
        return this.persistentDataContainer;
    }
    
    public void storeBukkitValues(final CompoundTag tag) {
        if (!this.persistentDataContainer.isEmpty()) {
            tag.put("BukkitValues", this.persistentDataContainer.toTagCompound());
        }
    }
    
    public void readBukkitValues(final Tag tag) {
        if (tag instanceof final CompoundTag compoundTag) {
            this.persistentDataContainer.putAll(compoundTag);
        }
    }
    
    @Override
    public Spigot spigot() {
        return this.spigot;
    }
    
    @Override
    public void getChunkAtAsync(final int x, final int z, final boolean gen, final boolean urgent, @NotNull final Consumer<? super Chunk> cb) {
        warnUnsafeChunk("getting a faraway chunk async", x, z);
        PlatformHooks.get().scheduleChunkLoad(this.getHandle(), x, z, gen, ChunkStatus.FULL, true, urgent ? Priority.HIGHER : Priority.NORMAL, chunk -> {
            CraftChunk craftChunk = null;
            if (chunk == null) {
                craftChunk = null;
            }
            else {
                new(org.bukkit.craftbukkit.CraftChunk.class)();
                new CraftChunk((LevelChunk)chunk);
            }
            cb.accept(craftChunk);
        });
    }
    
    @Override
    public void getChunksAtAsync(final int minX, final int minZ, final int maxX, final int maxZ, final boolean urgent, final Runnable cb) {
        warnUnsafeChunk("getting a faraway chunk async", minX, minZ);
        warnUnsafeChunk("getting a faraway chunk async", maxX, maxZ);
        this.getHandle().loadChunks(minX, minZ, maxX, maxZ, urgent ? Priority.HIGHER : Priority.NORMAL, chunks -> cb.run());
    }
    
    @Override
    public void setViewDistance(final int viewDistance) {
        FeatureHooks.setViewDistance(this.world, viewDistance);
    }
    
    @Override
    public void setSimulationDistance(final int simulationDistance) {
        FeatureHooks.setSimulationDistance(this.world, simulationDistance);
    }
    
    @Override
    public int getSendViewDistance() {
        return FeatureHooks.getSendViewDistance(this.world);
    }
    
    @Override
    public void setSendViewDistance(final int viewDistance) {
        FeatureHooks.setSendViewDistance(this.world, viewDistance);
    }
    
    @Override
    public Pointers pointers() {
        return CraftWorld.POINTERS_SUPPLIER.view(this);
    }
    
    public net.minecraft.world.level.levelgen.structure.Structure structureOf(final ResourceKey<net.minecraft.world.level.levelgen.structure.Structure> key) {
        return this.world.structureManager().registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends net.minecraft.world.level.levelgen.structure.Structure>>)Registries.STRUCTURE).getValueOrThrow(key);
    }
    
    public StructureBounds placeStructure(final Location location, final ResourceKey<net.minecraft.world.level.levelgen.structure.Structure> structureKey) {
        final BlockPos blockPos = new BlockPos(location.getBlockX(), location.getBlockY(), location.getBlockZ());
        return this.placeStructure(blockPos, this.structureOf(structureKey));
    }
    
    public ConfiguredFeature<?, ?> featureOf(final ResourceKey<ConfiguredFeature<?, ?>> key) {
        return this.world.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends ConfiguredFeature<?, ?>>>)Registries.CONFIGURED_FEATURE).getValueOrThrow(key);
    }
    
    public StructureBounds placeFeature(final Location location, final ResourceKey<ConfiguredFeature<?, ?>> featureKey) {
        final BlockPos blockPos = new BlockPos(location.getBlockX(), location.getBlockY(), location.getBlockZ());
        return this.placeFeature(blockPos, this.featureOf(featureKey));
    }
    
    @NotNull
    @Override
    public StructureBounds placeMineshaft(@NotNull final Location location) {
        return this.placeStructure(location, BuiltinStructures.MINESHAFT);
    }
    
    @NotNull
    @Override
    public StructureBounds placeStronghold(@NotNull final Location location) {
        return this.placeStructure(location, BuiltinStructures.STRONGHOLD);
    }
    
    @NotNull
    @Override
    public StructureBounds placeAncientCity(@NotNull final Location location) {
        return this.placeStructure(location, BuiltinStructures.ANCIENT_CITY);
    }
    
    @NotNull
    @Override
    public StructureBounds placeAmethyst(@NotNull final Location location) {
        return this.placeFeature(location, CaveFeatures.AMETHYST_GEODE);
    }
    
    @NotNull
    @Override
    public StructureBounds placeMonsterRoom(@NotNull final Location location) {
        return this.placeFeature(location, CaveFeatures.MONSTER_ROOM);
    }
    
    @NotNull
    @Override
    public StructureBounds placeBastion(@NotNull final Location location) {
        return this.placeStructure(location, BuiltinStructures.BASTION_REMNANT);
    }
    
    @NotNull
    @Override
    public StructureBounds placeFortress(@NotNull final Location location) {
        return this.placeStructure(location, BuiltinStructures.FORTRESS);
    }
    
    @NotNull
    @Override
    public StructureBounds placeNetherFossil(@NotNull final Location location) {
        return this.placeStructure(location, BuiltinStructures.NETHER_FOSSIL);
    }
    
    @NotNull
    @Override
    public StructureBounds placeRuinedPortalNether(@NotNull final Location location) {
        return this.placeStructure(location, BuiltinStructures.RUINED_PORTAL_NETHER);
    }
    
    @NotNull
    @Override
    public StructureBounds placeOceanMonument(@NotNull final Location location) {
        return this.placeStructure(location, BuiltinStructures.OCEAN_MONUMENT);
    }
    
    private StructureBounds placeStructure(final BlockPos blockPos, final net.minecraft.world.level.levelgen.structure.Structure structure) {
        final net.minecraft.core.RegistryAccess access = this.server.getServer().registryAccess();
        final ServerLevel serverLevel = this.world;
        final net.minecraft.world.level.chunk.ChunkGenerator chunkGenerator = serverLevel.getChunkSource().getGenerator();
        final Holder<net.minecraft.world.level.levelgen.structure.Structure> structureHolder = Holder.direct(structure);
        final ResourceKey<Level> levelKey = serverLevel.dimension();
        final int references = 0;
        final StructureStart structureStart = structure.generate(structureHolder, levelKey, access, chunkGenerator, chunkGenerator.getBiomeSource(), serverLevel.getChunkSource().randomState(), serverLevel.getStructureManager(), serverLevel.getSeed(), new ChunkPos(blockPos), references, serverLevel, holder -> true);
        final net.minecraft.world.level.levelgen.structure.BoundingBox boundingBox = structureStart.getBoundingBox();
        final ChunkPos chunkPos = new ChunkPos(SectionPos.blockToSectionCoord(boundingBox.minX()), SectionPos.blockToSectionCoord(boundingBox.minZ()));
        final ChunkPos chunkPos2 = new ChunkPos(SectionPos.blockToSectionCoord(boundingBox.maxX()), SectionPos.blockToSectionCoord(boundingBox.maxZ()));
        this.checkLoaded(serverLevel, chunkPos, chunkPos2);
        ChunkPos.rangeClosed(chunkPos, chunkPos2).forEach(chunkPosx -> structureStart.placeInChunk(serverLevel, serverLevel.structureManager(), chunkGenerator, serverLevel.getRandom(), new net.minecraft.world.level.levelgen.structure.BoundingBox(chunkPosx.getMinBlockX(), serverLevel.getMinY(), chunkPosx.getMinBlockZ(), chunkPosx.getMaxBlockX(), serverLevel.getMaxY(), chunkPosx.getMaxBlockZ()), chunkPosx));
        return new StructureBounds(new StructureBounds.ChunkBound(chunkPos.x, chunkPos.z), new StructureBounds.ChunkBound(chunkPos2.x, chunkPos2.z));
    }
    
    private StructureBounds placeFeature(final BlockPos pos, final ConfiguredFeature<?, ?> feature) {
        final ServerLevel serverLevel = this.world;
        final ChunkPos chunkPos = new ChunkPos(pos);
        this.checkLoaded(serverLevel, new ChunkPos(chunkPos.x - 1, chunkPos.z - 1), new ChunkPos(chunkPos.x + 1, chunkPos.z + 1));
        final FeaturePlaceContext<?> placeContext = new FeaturePlaceContext<Object>(Optional.empty(), this.world, serverLevel.getChunkSource().getGenerator(), serverLevel.getRandom(), pos, feature.config());
        final Object feature2 = feature.feature();
        if (feature2 instanceof final GeodeFeature geodeFeature) {
            geodeFeature.placeIgnoringAir((FeaturePlaceContext<GeodeConfiguration>)placeContext);
        }
        else {
            final Object feature3 = feature.feature();
            if (feature3 instanceof final MonsterRoomFeature monsterRoomFeature) {
                monsterRoomFeature.placeIgnoringRestrictions((FeaturePlaceContext<NoneFeatureConfiguration>)placeContext);
            }
            else {
                feature.place(serverLevel, serverLevel.getChunkSource().getGenerator(), serverLevel.getRandom(), pos);
            }
        }
        return new StructureBounds(new StructureBounds.ChunkBound(chunkPos.x - 1, chunkPos.z - 1), new StructureBounds.ChunkBound(chunkPos.x + 1, chunkPos.z + 1));
    }
    
    private void checkLoaded(final ServerLevel world, final ChunkPos pos1, final ChunkPos pos2) {
        ChunkPos.rangeClosed(pos1, pos2).anyMatch(pos -> !world.isLoaded(pos.getWorldPosition()));
    }
    
    static {
        DATA_TYPE_REGISTRY = new CraftPersistentDataTypeRegistry();
        POINTERS_SUPPLIER = PointersSupplier.builder().resolving(Identity.NAME, WorldInfo::getName).resolving(Identity.UUID, WorldInfo::getUID).build();
        rand = new Random();
    }
}
