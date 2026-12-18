package org.bukkit.craftbukkit;

import ca.spottedleaf.concurrentutil.util.Priority;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import ca.spottedleaf.moonrise.common.list.ReferenceList;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import ca.spottedleaf.moonrise.common.util.TickThread;
import com.google.common.base.Preconditions;
import com.google.common.base.Predicates;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.universeprojects.config.UniverseConfig;
import gg.hoplite.silvera.structure.StructureBounds;
import io.papermc.paper.FeatureHooks;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.math.Position;
import io.papermc.paper.raytracing.BlockCollisionMode;
import io.papermc.paper.raytracing.PositionedRayTraceConfigurationBuilder;
import io.papermc.paper.raytracing.PositionedRayTraceConfigurationBuilderImpl;
import io.papermc.paper.raytracing.RayTraceTarget;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.util.MCUtil;
import io.papermc.paper.util.StackWalkerUtil;
import io.papermc.paper.util.TraceUtil;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.PrimitiveIterator.OfLong;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.pointer.Pointers;
import net.kyori.adventure.pointer.PointersSupplier;
import net.kyori.adventure.sound.Sound$Emitter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.CaveFeatures;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.DistanceManager;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.NullOps;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.raid.Raids;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.GeodeFeature;
import net.minecraft.world.level.levelgen.feature.MonsterRoomFeature;
import net.minecraft.world.level.levelgen.feature.configurations.GeodeConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.bukkit.BlockChangeDelegate;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.ChunkSnapshot;
import org.bukkit.Difficulty;
import org.bukkit.Effect;
import org.bukkit.FluidCollisionMode;
import org.bukkit.GameEvent;
import org.bukkit.GameRule;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Raid;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.StructureType;
import org.bukkit.TreeType;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.WorldType;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.boss.DragonBattle;
import org.bukkit.craftbukkit.block.CraftBiome;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.craftbukkit.block.CraftBlockType;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.boss.CraftDragonBattle;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.craftbukkit.generator.CustomChunkGenerator;
import org.bukkit.craftbukkit.generator.CustomWorldChunkManager;
import org.bukkit.craftbukkit.generator.structure.CraftGeneratedStructure;
import org.bukkit.craftbukkit.generator.structure.CraftStructure;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.metadata.BlockMetadataStore;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry;
import org.bukkit.craftbukkit.util.CraftBiomeSearchResult;
import org.bukkit.craftbukkit.util.CraftDifficulty;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.craftbukkit.util.CraftRayTraceResult;
import org.bukkit.craftbukkit.util.CraftSpawnCategory;
import org.bukkit.craftbukkit.util.CraftStructureSearchResult;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LightningStrike;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.SpawnCategory;
import org.bukkit.entity.SpectralArrow;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.TippedArrow;
import org.bukkit.entity.Trident;
import org.bukkit.entity.minecart.ExplosiveMinecart;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.weather.LightningStrikeEvent;
import org.bukkit.event.weather.ThunderChangeEvent;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.event.world.SpawnChangeEvent;
import org.bukkit.event.world.TimeSkipEvent;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.bukkit.generator.structure.GeneratedStructure;
import org.bukkit.generator.structure.Structure;
import org.bukkit.inventory.ItemStack;
import org.bukkit.material.MaterialData;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.messaging.StandardMessenger;
import org.bukkit.potion.PotionType;
import org.bukkit.util.BiomeSearchResult;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.NumberConversions;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.StructureSearchResult;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spigotmc.AsyncCatcher;

public class CraftWorld extends CraftRegionAccessor implements World {
   private static final CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY = new CraftPersistentDataTypeRegistry();
   private static final PointersSupplier<World> POINTERS_SUPPLIER = PointersSupplier.<World>builder()
      .resolving(Identity.NAME, WorldInfo::getName)
      .resolving(Identity.UUID, WorldInfo::getUID)
      .build();
   private final ServerLevel world;
   private WorldBorder worldBorder;
   private World.Environment environment;
   private final CraftServer server = (CraftServer)Bukkit.getServer();
   @Nullable
   private final ChunkGenerator generator;
   @Nullable
   private final BiomeProvider biomeProvider;
   private final List<BlockPopulator> populators = new ArrayList<>();
   private final BlockMetadataStore blockMetadata = new BlockMetadataStore(this);
   private final int[] spawnCategoryLimit = new int[SpawnCategory.values().length];
   private final CraftPersistentDataContainer persistentDataContainer = new CraftPersistentDataContainer(DATA_TYPE_REGISTRY);
   private boolean voidDamageEnabled;
   private float voidDamageAmount;
   private double voidDamageMinBuildHeightOffset;
   private static final Random rand = new Random();
   private final World.Spigot spigot = new World.Spigot() {
      @Override
      public LightningStrike strikeLightning(Location loc, boolean isSilent) {
         return CraftWorld.this.strikeLightning(loc);
      }

      @Override
      public LightningStrike strikeLightningEffect(Location loc, boolean isSilent) {
         return CraftWorld.this.strikeLightningEffect(loc);
      }
   };

   @Override
   public boolean isVoidDamageEnabled() {
      return this.voidDamageEnabled;
   }

   @Override
   public void setVoidDamageEnabled(boolean enabled) {
      this.voidDamageEnabled = enabled;
   }

   @Override
   public float getVoidDamageAmount() {
      return this.voidDamageAmount;
   }

   @Override
   public void setVoidDamageAmount(float voidDamageAmount) {
      this.voidDamageAmount = voidDamageAmount;
   }

   @Override
   public double getVoidDamageMinBuildHeightOffset() {
      return this.voidDamageMinBuildHeightOffset;
   }

   @Override
   public void setVoidDamageMinBuildHeightOffset(double minBuildHeightOffset) {
      this.voidDamageMinBuildHeightOffset = minBuildHeightOffset;
   }

   @Override
   public int getEntityCount() {
      return this.world.getEntityCount();
   }

   @Override
   public int getTileEntityCount() {
      int size = 0;

      for (ChunkHolder playerchunk : PlatformHooks.get().getVisibleChunkHolders(this.world)) {
         LevelChunk chunk = playerchunk.getTickingChunk();
         if (chunk != null) {
            size += chunk.blockEntities.size();
         }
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
      ServerChunkCache serverCache = this.getHandle().chunkSource;
      net.minecraft.world.level.chunk.ChunkGenerator gen = serverCache.getGenerator();
      BiomeSource biomeSource;
      if (gen instanceof CustomChunkGenerator custom) {
         biomeSource = custom.getDelegate().getBiomeSource();
      } else {
         biomeSource = gen.getBiomeSource();
      }

      if (biomeSource instanceof CustomWorldChunkManager customBiomeSource) {
         biomeSource = customBiomeSource.vanillaBiomeSource;
      }

      final BiomeSource finalBiomeSource = biomeSource;
      final Climate.Sampler sampler = serverCache.randomState().sampler();
      final List<Biome> possibleBiomes = finalBiomeSource.possibleBiomes().stream().map(CraftBiome::minecraftHolderToBukkit).toList();
      return new BiomeProvider() {
         @Override
         public Biome getBiome(WorldInfo worldInfo, int x, int y, int z) {
            return CraftBiome.minecraftHolderToBukkit(finalBiomeSource.getNoiseBiome(x >> 2, y >> 2, z >> 2, sampler));
         }

         @Override
         public List<Biome> getBiomes(WorldInfo worldInfo) {
            return possibleBiomes;
         }
      };
   }

   @Override
   public boolean hasStructureAt(Position position, Structure structure) {
      return this.world.structureManager().getStructureWithPieceAt(MCUtil.toBlockPos(position), CraftStructure.bukkitToMinecraft(structure)).isValid();
   }

   public CraftWorld(ServerLevel world, @Nullable ChunkGenerator generator, @Nullable BiomeProvider biomeProvider, World.Environment environment) {
      this.world = world;
      this.generator = generator;
      this.biomeProvider = biomeProvider;
      this.environment = environment;

      for (SpawnCategory spawnCategory : SpawnCategory.values()) {
         if (CraftSpawnCategory.isValidForLimits(spawnCategory)) {
            this.setSpawnLimit(spawnCategory, this.world.paperConfig().entities.spawning.spawnLimits.getInt(CraftSpawnCategory.toNMS(spawnCategory)));
         } else {
            this.spawnCategoryLimit[spawnCategory.ordinal()] = -1;
         }
      }

      this.voidDamageEnabled = this.world.paperConfig().environment.voidDamageAmount.enabled();
      this.voidDamageMinBuildHeightOffset = this.world.paperConfig().environment.voidDamageMinBuildHeightOffset;
      this.voidDamageAmount = (float)this.world.paperConfig().environment.voidDamageAmount.or(0.0);
   }

   @Override
   public Block getBlockAt(int x, int y, int z) {
      return CraftBlock.at(this.world, new BlockPos(x, y, z));
   }

   @Override
   public Location getSpawnLocation() {
      LevelData.RespawnData respawnData = this.world.serverLevelData.getRespawnData();
      return CraftLocation.toBukkit(respawnData.pos(), this, respawnData.yaw(), respawnData.pitch());
   }

   @Override
   public boolean setSpawnLocation(Location location) {
      Preconditions.checkArgument(location != null, "location");
      return this.equals(location.getWorld())
         ? this.setSpawnLocation(location.getBlockX(), location.getBlockY(), location.getBlockZ(), location.getYaw(), location.getPitch())
         : false;
   }

   private boolean setSpawnLocation(int x, int y, int z, float yaw, float pitch) {
      try {
         Location previousLocation = this.getSpawnLocation();
         this.world.serverLevelData.setSpawn(LevelData.RespawnData.of(this.world.dimension(), new BlockPos(x, y, z), yaw, pitch));
         this.server.getServer().updateEffectiveRespawnData();
         new SpawnChangeEvent(this, previousLocation).callEvent();
         return true;
      } catch (Exception e) {
         return false;
      }
   }

   @Override
   public boolean setSpawnLocation(int x, int y, int z, float yaw) {
      return this.setSpawnLocation(x, y, z, yaw, 0.0F);
   }

   private static void warnUnsafeChunk(String reason, int x, int z) {
      int max = 1875625;
      if (x > max || z > max || x < -max || z < -max) {
         Plugin plugin = StackWalkerUtil.getFirstPluginCaller();
         if (plugin != null) {
            plugin.getLogger().warning("Plugin is %s at (%s, %s), this might cause issues.".formatted(reason, x, z));
         }

         if (MinecraftServer.getServer().isDebugging()) {
            TraceUtil.dumpTraceForThread("Dangerous chunk retrieval");
         }
      }
   }

   @Override
   public Chunk getChunkAt(int x, int z) {
      warnUnsafeChunk("getting a faraway chunk", x, z);
      LevelChunk chunk = (LevelChunk)this.world.getChunk(x, z, ChunkStatus.FULL, true);
      return new CraftChunk(chunk);
   }

   @NotNull
   @Override
   public Chunk getChunkAt(int x, int z, boolean generate) {
      return generate ? this.getChunkAt(x, z) : new CraftChunk(this.getHandle(), x, z);
   }

   @Override
   public Chunk getChunkAt(Block block) {
      Preconditions.checkArgument(block != null, "null block");
      return this.getChunkAt(block.getX() >> 4, block.getZ() >> 4);
   }

   @Override
   public boolean isChunkLoaded(int x, int z) {
      return this.world.getChunkSource().isChunkLoaded(x, z);
   }

   @Override
   public boolean isChunkGenerated(int x, int z) {
      if (!Bukkit.isPrimaryThread()) {
         return CompletableFuture.<Boolean>supplyAsync(() -> this.isChunkGenerated(x, z), this.world.getChunkSource().mainThreadProcessor).join();
      } else {
         ChunkAccess chunk = this.world.getChunkSource().getChunkAtImmediately(x, z);
         if (chunk == null) {
            CompletableFuture<ChunkAccess> future = new CompletableFuture<>();
            PlatformHooks.get().scheduleChunkLoad(this.world, x, z, false, ChunkStatus.EMPTY, true, Priority.NORMAL, future::complete);
            this.world.getChunkSource().mainThreadProcessor.managedBlock(future::isDone);
            return future.<Boolean>thenApply(c -> c != null ? c.getPersistedStatus() == ChunkStatus.FULL : false).join();
         } else {
            return chunk instanceof ImposterProtoChunk || chunk instanceof LevelChunk;
         }
      }
   }

   @Override
   public Chunk[] getLoadedChunks() {
      ServerChunkCache serverChunkCache = this.getHandle().chunkSource;
      ReferenceList<Chunk> chunks = new ReferenceList<>(new Chunk[serverChunkCache.fullChunks.size()]);
      OfLong iterator = serverChunkCache.fullChunks.keyIterator();

      while (iterator.hasNext()) {
         long chunk = iterator.nextLong();
         chunks.add(new CraftChunk(this.world, CoordinateUtils.getChunkX(chunk), CoordinateUtils.getChunkZ(chunk)));
      }

      Chunk[] raw = chunks.getRawDataUnchecked();
      int size = chunks.size();
      return raw.length == size ? raw : Arrays.copyOf(raw, size);
   }

   @Override
   public boolean unloadChunk(int x, int z, boolean save) {
      return this.unloadChunk0(x, z, save);
   }

   @Override
   public boolean unloadChunkRequest(int x, int z) {
      AsyncCatcher.catchOp("chunk unload");
      if (this.isChunkLoaded(x, z)) {
         this.world.getChunkSource().removeTicketWithRadius(TicketType.PLUGIN, new ChunkPos(x, z), 1);
      }

      return true;
   }

   private boolean unloadChunk0(int x, int z, boolean save) {
      TickThread.ensureTickThread(this.world, x, z, "Cannot unload chunk asynchronously");
      if (!this.isChunkLoaded(x, z)) {
         return true;
      }

      LevelChunk chunk = this.world.getChunk(x, z);
      if (!save) {
         chunk.tryMarkSaved();
      }

      this.unloadChunkRequest(x, z);
      this.world.getChunkSource().purgeUnload();
      return !this.isChunkLoaded(x, z);
   }

   @Override
   public boolean refreshChunk(int x, int z) {
      if (UniverseConfig.enableParallelWorldTicking) {
         TickThread.ensureTickThread(this.world, x, z, "Cannot refresh chunk asynchronously");
      }

      ChunkHolder playerChunk = this.world.getChunkSource().chunkMap.getVisibleChunkIfPresent(ChunkPos.asLong(x, z));
      if (playerChunk == null) {
         return false;
      }

      LevelChunk chunk = playerChunk.getChunkToSend();
      if (chunk == null) {
         return false;
      }

      List<ServerPlayer> playersInRange = playerChunk.playerProvider.getPlayers(playerChunk.getPos(), false);
      if (playersInRange.isEmpty()) {
         return true;
      }

      FeatureHooks.sendChunkRefreshPackets(playersInRange, chunk);
      return true;
   }

   @Override
   public Collection<Player> getPlayersSeeingChunk(Chunk chunk) {
      Preconditions.checkArgument(chunk != null, "chunk cannot be null");
      return this.getPlayersSeeingChunk(chunk.getX(), chunk.getZ());
   }

   @Override
   public Collection<Player> getPlayersSeeingChunk(int x, int z) {
      if (!this.isChunkLoaded(x, z)) {
         return Collections.emptySet();
      }

      List<ServerPlayer> players = this.world.getChunkSource().chunkMap.getPlayers(new ChunkPos(x, z), false);
      return players.isEmpty()
         ? Collections.emptySet()
         : players.stream().filter(Objects::nonNull).map(ServerPlayer::getBukkitEntity).collect(Collectors.toUnmodifiableSet());
   }

   @Override
   public boolean isChunkInUse(int x, int z) {
      return this.isChunkLoaded(x, z);
   }

   @Override
   public boolean loadChunk(int x, int z, boolean generate) {
      TickThread.ensureTickThread(this.getHandle(), x, z, "May not sync load chunks asynchronously");
      warnUnsafeChunk("loading a faraway chunk", x, z);
      ChunkAccess chunk = this.world.getChunkSource().getChunk(x, z, !generate && !this.isChunkGenerated(x, z) ? ChunkStatus.EMPTY : ChunkStatus.FULL, true);
      if (chunk instanceof ImposterProtoChunk) {
         chunk = this.world.getChunkSource().getChunk(x, z, ChunkStatus.FULL, true);
      }

      if (chunk instanceof LevelChunk) {
         this.world.getChunkSource().addTicketWithRadius(TicketType.PLUGIN, new ChunkPos(x, z), 1);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean isChunkLoaded(Chunk chunk) {
      Preconditions.checkArgument(chunk != null, "null chunk");
      return this.isChunkLoaded(chunk.getX(), chunk.getZ());
   }

   @Override
   public void loadChunk(Chunk chunk) {
      Preconditions.checkArgument(chunk != null, "null chunk");
      this.loadChunk(chunk.getX(), chunk.getZ());
   }

   @Override
   public boolean addPluginChunkTicket(int x, int z, Plugin plugin) {
      warnUnsafeChunk("adding a faraway chunk ticket", x, z);
      Preconditions.checkArgument(plugin != null, "null plugin");
      Preconditions.checkArgument(plugin.isEnabled(), "plugin is not enabled");
      DistanceManager distanceManager = this.world.getChunkSource().chunkMap.distanceManager;
      if (distanceManager.ticketStorage.addPluginRegionTicket(new ChunkPos(x, z), plugin)) {
         this.getChunkAt(x, z);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean removePluginChunkTicket(int x, int z, Plugin plugin) {
      Preconditions.checkNotNull(plugin, "null plugin");
      DistanceManager distanceManager = this.world.getChunkSource().chunkMap.distanceManager;
      return distanceManager.ticketStorage.removePluginRegionTicket(new ChunkPos(x, z), plugin);
   }

   @Override
   public void removePluginChunkTickets(Plugin plugin) {
      Preconditions.checkNotNull(plugin, "null plugin");
      DistanceManager chunkDistanceManager = this.world.getChunkSource().chunkMap.distanceManager;
      chunkDistanceManager.ticketStorage.removeAllPluginRegionTickets(TicketType.PLUGIN_TICKET, ChunkMap.FORCED_TICKET_LEVEL, plugin);
   }

   @Override
   public Collection<Plugin> getPluginChunkTickets(int x, int z) {
      return FeatureHooks.getPluginChunkTickets(this.world, x, z);
   }

   @Override
   public Map<Plugin, Collection<Chunk>> getPluginChunkTickets() {
      return FeatureHooks.getPluginChunkTickets(this.world);
   }

   @NotNull
   @Override
   public Collection<Chunk> getIntersectingChunks(@NotNull BoundingBox boundingBox) {
      List<Chunk> chunks = new ArrayList<>();
      int minX = NumberConversions.floor(boundingBox.getMinX()) >> 4;
      int maxX = NumberConversions.floor(boundingBox.getMaxX()) >> 4;
      int minZ = NumberConversions.floor(boundingBox.getMinZ()) >> 4;
      int maxZ = NumberConversions.floor(boundingBox.getMaxZ()) >> 4;

      for (int x = minX; x <= maxX; x++) {
         for (int z = minZ; z <= maxZ; z++) {
            chunks.add(this.getChunkAt(x, z, false));
         }
      }

      return chunks;
   }

   @Override
   public boolean isChunkForceLoaded(int x, int z) {
      return this.getHandle().getForceLoadedChunks().contains(ChunkPos.asLong(x, z));
   }

   @Override
   public void setChunkForceLoaded(int x, int z, boolean forced) {
      warnUnsafeChunk("forceloading a faraway chunk", x, z);
      this.getHandle().setChunkForced(x, z, forced);
   }

   @Override
   public Collection<Chunk> getForceLoadedChunks() {
      Set<Chunk> chunks = new HashSet<>();

      for (long coord : this.getHandle().getForceLoadedChunks()) {
         chunks.add(new CraftChunk(this.getHandle(), ChunkPos.getX(coord), ChunkPos.getZ(coord)));
      }

      return Collections.unmodifiableCollection(chunks);
   }

   public ServerLevel getHandle() {
      return this.world;
   }

   @Override
   public Item dropItemWithoutDispersion(Location loc, ItemStack item) {
      return this.dropItemWithoutDispersion(loc, item, null);
   }

   @Override
   public Item dropItemWithoutDispersion(Location loc, ItemStack item, Consumer<Item> function) {
      Preconditions.checkArgument(loc != null, "Location cannot be null");
      Preconditions.checkArgument(item != null, "ItemStack cannot be null");
      ItemEntity entity = new ItemEntity(this.world, loc.getX(), loc.getY(), loc.getZ(), CraftItemStack.asNMSCopy(item), false);
      Item itemEntity = (Item)entity.getBukkitEntity();
      entity.pickupDelay = 10;
      if (function != null) {
         function.accept(itemEntity);
      }

      this.world.addFreshEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);
      return itemEntity;
   }

   @Override
   public Item dropItem(Location location, ItemStack item, Consumer<? super Item> function) {
      Preconditions.checkArgument(location != null, "Location cannot be null");
      Preconditions.checkArgument(item != null, "ItemStack cannot be null");
      ItemEntity entity = new ItemEntity(this.world, location.getX(), location.getY(), location.getZ(), CraftItemStack.asNMSCopy(item));
      Item itemEntity = (Item)entity.getBukkitEntity();
      entity.pickupDelay = 10;
      if (function != null) {
         function.accept(itemEntity);
      }

      this.world.addFreshEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);
      return itemEntity;
   }

   @Override
   public Item dropItemNaturally(Location location, ItemStack item, Consumer<? super Item> function) {
      Preconditions.checkArgument(location != null, "Location cannot be null");
      Preconditions.checkArgument(item != null, "ItemStack cannot be null");
      double xs = Mth.nextDouble(this.world.random, -0.25, 0.25);
      double ys = Mth.nextDouble(this.world.random, -0.25, 0.25) - EntityType.ITEM.getHeight() / 2.0;
      double zs = Mth.nextDouble(this.world.random, -0.25, 0.25);
      location = location.clone().add(xs, ys, zs);
      return this.dropItem(location, item, function);
   }

   @Override
   public <T extends AbstractArrow> T spawnArrow(Location location, Vector direction, float speed, float spread, Class<T> clazz) {
      Preconditions.checkArgument(location != null, "Location cannot be null");
      Preconditions.checkArgument(direction != null, "Vector cannot be null");
      Preconditions.checkArgument(clazz != null, "clazz Entity for the arrow cannot be null");
      net.minecraft.world.entity.projectile.arrow.AbstractArrow arrow;
      if (TippedArrow.class.isAssignableFrom(clazz)) {
         arrow = EntityType.ARROW.create(this.world, EntitySpawnReason.COMMAND);
         ((Arrow)arrow.getBukkitEntity()).setBasePotionType(PotionType.WATER);
      } else if (SpectralArrow.class.isAssignableFrom(clazz)) {
         arrow = EntityType.SPECTRAL_ARROW.create(this.world, EntitySpawnReason.COMMAND);
      } else if (Trident.class.isAssignableFrom(clazz)) {
         arrow = EntityType.TRIDENT.create(this.world, EntitySpawnReason.COMMAND);
      } else {
         arrow = EntityType.ARROW.create(this.world, EntitySpawnReason.COMMAND);
      }

      arrow.snapTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
      arrow.shoot(direction.getX(), direction.getY(), direction.getZ(), speed, spread);
      this.world.addFreshEntity(arrow);
      return (T)arrow.getBukkitEntity();
   }

   @Override
   public LightningStrike strikeLightning(Location loc) {
      return this.strikeLightning0(loc, false);
   }

   @Override
   public LightningStrike strikeLightningEffect(Location loc) {
      return this.strikeLightning0(loc, true);
   }

   private LightningStrike strikeLightning0(Location loc, boolean isVisual) {
      Preconditions.checkArgument(loc != null, "Location cannot be null");
      LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(this.world, EntitySpawnReason.COMMAND);
      lightning.snapTo(loc.getX(), loc.getY(), loc.getZ());
      lightning.isEffect = isVisual;
      this.world.strikeLightning(lightning, LightningStrikeEvent.Cause.CUSTOM);
      return (LightningStrike)lightning.getBukkitEntity();
   }

   @Override
   public Location findLightningRod(Location location) {
      return this.world
         .findLightningRod(CraftLocation.toBlockPosition(location))
         .map(blockPos -> CraftLocation.toBukkit(blockPos, this.world).subtract(0.0, 1.0, 0.0))
         .orElse(null);
   }

   @Override
   public Location findLightningTarget(Location location) {
      BlockPos pos = this.world.findLightningTargetAround(CraftLocation.toBlockPosition(location), true);
      return pos == null ? null : CraftLocation.toBukkit(pos, this.world);
   }

   @Override
   public boolean generateTree(Location loc, TreeType type) {
      return this.generateTree(loc, rand, type);
   }

   @Override
   public boolean generateTree(Location loc, TreeType type, BlockChangeDelegate delegate) {
      if (UniverseConfig.enableParallelWorldTicking) {
         TickThread.ensureTickThread(this.world, loc.getX(), loc.getZ(), "Cannot generate tree asynchronously");
      }

      this.world.captureTreeGeneration = true;
      this.world.captureBlockStates = true;
      boolean grownTree = this.generateTree(loc, type);
      this.world.captureBlockStates = false;
      this.world.captureTreeGeneration = false;
      if (!grownTree) {
         this.world.capturedBlockStates.clear();
         return false;
      }

      for (BlockState blockstate : this.world.capturedBlockStates.values()) {
         BlockPos position = ((CraftBlockState)blockstate).getPosition();
         net.minecraft.world.level.block.state.BlockState oldBlock = this.world.getBlockState(position);
         int flags = ((CraftBlockState)blockstate).getFlags();
         delegate.setBlockData(blockstate.getX(), blockstate.getY(), blockstate.getZ(), blockstate.getBlockData());
         net.minecraft.world.level.block.state.BlockState newBlock = this.world.getBlockState(position);
         this.world.notifyAndUpdatePhysics(position, null, oldBlock, newBlock, newBlock, flags, 512);
      }

      this.world.capturedBlockStates.clear();
      return true;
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
      return "CraftWorld{name=" + this.getName() + "}";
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
   public void setTime(long time) {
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
   public void setFullTime(long time) {
      TimeSkipEvent event = new TimeSkipEvent(this, TimeSkipEvent.SkipReason.CUSTOM, time - this.world.getDayTime());
      this.server.getPluginManager().callEvent(event);
      if (!event.isCancelled()) {
         this.world.setDayTime(this.world.getDayTime() + event.getSkipAmount());

         for (Player p : this.getPlayers()) {
            CraftPlayer cp = (CraftPlayer)p;
            if (cp.getHandle().connection != null) {
               cp.getHandle()
                  .connection
                  .send(
                     new ClientboundSetTimePacket(
                        cp.getHandle().level().getGameTime(),
                        cp.getHandle().getPlayerTime(),
                        cp.getHandle().relativeTime && cp.getHandle().level().getGameRules().get(GameRules.ADVANCE_TIME)
                     )
                  );
            }
         }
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
   public boolean createExplosion(double x, double y, double z, float power, boolean setFire, boolean breakBlocks, Entity source) {
      return this.createExplosion(x, y, z, power, setFire, breakBlocks, source, null);
   }

   private boolean createExplosion(
      double x, double y, double z, float power, boolean setFire, boolean breakBlocks, Entity source, Consumer<ServerExplosion> configurator
   ) {
      if (UniverseConfig.enableParallelWorldTicking) {
         TickThread.ensureTickThread(this.world, x, z, "Cannot create explosion asynchronously");
      }

      Level.ExplosionInteraction explosionType;
      if (!breakBlocks) {
         explosionType = Level.ExplosionInteraction.NONE;
      } else if (source == null) {
         explosionType = Level.ExplosionInteraction.STANDARD;
      } else if (!(source instanceof ExplosiveMinecart) && !(source instanceof TNTPrimed)) {
         explosionType = Level.ExplosionInteraction.MOB;
      } else {
         explosionType = Level.ExplosionInteraction.TNT;
      }

      net.minecraft.world.entity.Entity entity = source == null ? null : ((CraftEntity)source).getHandle();
      return !this.world
         .explode0(
            entity,
            Explosion.getDefaultDamageSource(this.world, entity),
            null,
            x,
            y,
            z,
            power,
            setFire,
            explosionType,
            ParticleTypes.EXPLOSION,
            ParticleTypes.EXPLOSION_EMITTER,
            Level.DEFAULT_EXPLOSION_BLOCK_PARTICLES,
            SoundEvents.GENERIC_EXPLODE,
            configurator
         )
         .wasCanceled;
   }

   @Override
   public boolean createExplosion(Entity source, Location loc, float power, boolean setFire, boolean breakBlocks, boolean excludeSourceFromDamage) {
      return this.createExplosion(
         loc.x(), loc.getY(), loc.getZ(), power, setFire, breakBlocks, source, e -> e.excludeSourceFromDamage = excludeSourceFromDamage
      );
   }

   @Override
   public boolean createExplosion(Location loc, float power, boolean setFire, boolean breakBlocks, Entity source) {
      Preconditions.checkArgument(loc != null, "Location is null");
      Preconditions.checkArgument(this.equals(loc.getWorld()), "Location not in world");
      return this.createExplosion(loc.getX(), loc.getY(), loc.getZ(), power, setFire, breakBlocks, source);
   }

   @NotNull
   @Override
   public World.Environment getEnvironment() {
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
   public <T extends LivingEntity> T spawn(
      @NotNull Location location,
      @NotNull Class<T> clazz,
      @NotNull CreatureSpawnEvent.SpawnReason spawnReason,
      boolean randomizeData,
      @Nullable Consumer<? super T> function
   ) throws IllegalArgumentException {
      Preconditions.checkArgument(spawnReason != null, "Spawn reason cannot be null");
      return this.spawn(location, clazz, function, spawnReason, randomizeData);
   }

   @Override
   public int getHighestBlockYAt(int x, int z, HeightMap heightMap) {
      if (UniverseConfig.enableParallelWorldTicking) {
         TickThread.ensureTickThread(this.world, x >> 4, z >> 4, "Cannot retrieve chunk asynchronously");
      }

      warnUnsafeChunk("getting a faraway chunk", x >> 4, z >> 4);
      return this.world.getChunk(x >> 4, z >> 4).getHeight(CraftHeightMap.toNMS(heightMap), x, z);
   }

   @Override
   public void setBiome(int x, int z, Biome bio) {
      for (int y = this.getMinHeight(); y < this.getMaxHeight(); y++) {
         this.setBiome(x, y, z, bio);
      }
   }

   @Override
   public void setBiome(int x, int y, int z, Holder<net.minecraft.world.level.biome.Biome> bb) {
      BlockPos pos = new BlockPos(x, 0, z);
      if (UniverseConfig.enableParallelWorldTicking) {
         TickThread.ensureTickThread(this.world, pos, "Cannot retrieve chunk asynchronously");
      }

      if (this.world.hasChunkAt(pos)) {
         LevelChunk chunk = this.world.getChunkAt(pos);
         chunk.setBiome(x >> 2, y >> 2, z >> 2, bb);
         chunk.markUnsaved();
      }
   }

   @Override
   public double getTemperature(int x, int y, int z) {
      BlockPos pos = new BlockPos(x, y, z);
      return this.world.getNoiseBiome(x >> 2, y >> 2, z >> 2).value().getTemperature(pos, this.world.getSeaLevel());
   }

   @Override
   public double getHumidity(int x, int y, int z) {
      return this.world.getNoiseBiome(x >> 2, y >> 2, z >> 2).value().climateSettings.downfall();
   }

   @Deprecated
   @Override
   public <T extends Entity> Collection<T> getEntitiesByClass(Class<T>... classes) {
      return (Collection<T>)this.getEntitiesByClasses(classes);
   }

   @Override
   public Iterable<net.minecraft.world.entity.Entity> getNMSEntities() {
      return this.getHandle().getEntities().getAll();
   }

   @Override
   public void addEntityToWorld(net.minecraft.world.entity.Entity entity, CreatureSpawnEvent.SpawnReason reason) {
      this.getHandle().addFreshEntity(entity, reason);
   }

   @Override
   public void addEntityWithPassengers(net.minecraft.world.entity.Entity entity, CreatureSpawnEvent.SpawnReason reason) {
      this.getHandle().tryAddFreshEntityWithPassengers(entity, reason);
   }

   @Override
   public Collection<Entity> getNearbyEntities(Location location, double x, double y, double z, Predicate<? super Entity> filter) {
      Preconditions.checkArgument(location != null, "Location cannot be null");
      Preconditions.checkArgument(this.equals(location.getWorld()), "Location cannot be in a different world");
      BoundingBox aabb = BoundingBox.of(location, x, y, z);
      return this.getNearbyEntities(aabb, filter);
   }

   @Override
   public Collection<Entity> getNearbyEntities(BoundingBox boundingBox, Predicate<? super Entity> filter) {
      AsyncCatcher.catchOp("getNearbyEntities");
      Preconditions.checkArgument(boundingBox != null, "BoundingBox cannot be null");
      AABB bb = new AABB(
         boundingBox.getMinX(), boundingBox.getMinY(), boundingBox.getMinZ(), boundingBox.getMaxX(), boundingBox.getMaxY(), boundingBox.getMaxZ()
      );
      List<net.minecraft.world.entity.Entity> entityList = this.getHandle().getEntities((net.minecraft.world.entity.Entity)null, bb, Predicates.alwaysTrue());
      List<Entity> bukkitEntityList = new ArrayList<>(entityList.size());

      for (net.minecraft.world.entity.Entity entity : entityList) {
         Entity bukkitEntity = entity.getBukkitEntity();
         if (filter == null || filter.test(bukkitEntity)) {
            bukkitEntityList.add(bukkitEntity);
         }
      }

      return bukkitEntityList;
   }

   @Override
   public RayTraceResult rayTraceEntities(Position start, Vector direction, double maxDistance, double raySize, Predicate<? super Entity> filter) {
      Preconditions.checkArgument(start != null, "Location start cannot be null");
      Preconditions.checkArgument(!(start instanceof Location location && !this.equals(location.getWorld())), "Location start cannot be in a different world");
      Preconditions.checkArgument(start.isFinite(), "Location start is not finite");
      Preconditions.checkArgument(direction != null, "Vector direction cannot be null");
      direction.checkFinite();
      Preconditions.checkArgument(direction.lengthSquared() > 0.0, "Direction's magnitude (%s) need to be greater than 0", direction.lengthSquared());
      if (maxDistance < 0.0) {
         return null;
      }

      Vector startPos = start.toVector();
      Vector dir = direction.clone().normalize().multiply(maxDistance);
      BoundingBox aabb = BoundingBox.of(startPos, startPos).expandDirectional(dir).expand(raySize);
      Collection<Entity> entities = this.getNearbyEntities(aabb, filter);
      Entity nearestHitEntity = null;
      RayTraceResult nearestHitResult = null;
      double nearestDistanceSq = Double.MAX_VALUE;

      for (Entity entity : entities) {
         BoundingBox boundingBox = entity.getBoundingBox().expand(raySize);
         RayTraceResult hitResult = boundingBox.rayTrace(startPos, direction, maxDistance);
         if (hitResult != null) {
            double distanceSq = startPos.distanceSquared(hitResult.getHitPosition());
            if (distanceSq < nearestDistanceSq) {
               nearestHitEntity = entity;
               nearestHitResult = hitResult;
               nearestDistanceSq = distanceSq;
            }
         }
      }

      return nearestHitEntity == null ? null : new RayTraceResult(nearestHitResult.getHitPosition(), nearestHitEntity, nearestHitResult.getHitBlockFace());
   }

   @Override
   public RayTraceResult rayTraceBlocks(
      Position start,
      Vector direction,
      double maxDistance,
      FluidCollisionMode fluidCollisionMode,
      boolean ignorePassableBlocks,
      Predicate<? super Block> canCollide
   ) {
      return this.rayTraceBlocks(
         start, direction, maxDistance, fluidCollisionMode, ignorePassableBlocks ? BlockCollisionMode.COLLIDER : BlockCollisionMode.OUTLINE, canCollide
      );
   }

   public RayTraceResult rayTraceBlocks(
      Position start,
      Vector direction,
      double maxDistance,
      FluidCollisionMode fluidCollisionMode,
      BlockCollisionMode blockCollisionMode,
      Predicate<? super Block> canCollide
   ) {
      Preconditions.checkArgument(start != null, "Location start cannot be null");
      Preconditions.checkArgument(!(start instanceof Location location && !this.equals(location.getWorld())), "Location start cannot be in a different world");
      Preconditions.checkArgument(start.isFinite(), "Location start is not finite");
      Preconditions.checkArgument(direction != null, "Vector direction cannot be null");
      direction.checkFinite();
      Preconditions.checkArgument(direction.lengthSquared() > 0.0, "Direction's magnitude (%s) need to be greater than 0", direction.lengthSquared());
      Preconditions.checkArgument(fluidCollisionMode != null, "FluidCollisionMode cannot be null");
      Preconditions.checkArgument(blockCollisionMode != null, "BlockCollisionMode cannot be null");
      if (maxDistance < 0.0) {
         return null;
      }

      Vector dir = direction.clone().normalize().multiply(maxDistance);
      Vec3 startPos = MCUtil.toVec3(start);
      Vec3 endPos = startPos.add(dir.getX(), dir.getY(), dir.getZ());
      HitResult hitResult = this.getHandle()
         .clip(
            new ClipContext(
               startPos,
               endPos,
               ClipContext.Block.values()[blockCollisionMode.ordinal()],
               CraftFluidCollisionMode.toFluid(fluidCollisionMode),
               CollisionContext.empty()
            ),
            canCollide
         );
      return CraftRayTraceResult.convertFromInternal(this.getHandle(), hitResult);
   }

   @Override
   public RayTraceResult rayTrace(
      Position start,
      Vector direction,
      double maxDistance,
      FluidCollisionMode fluidCollisionMode,
      boolean ignorePassableBlocks,
      double raySize,
      Predicate<? super Entity> filter,
      Predicate<? super Block> canCollide
   ) {
      return this.rayTrace(
         start,
         direction,
         maxDistance,
         fluidCollisionMode,
         ignorePassableBlocks ? BlockCollisionMode.COLLIDER : BlockCollisionMode.OUTLINE,
         raySize,
         filter,
         canCollide
      );
   }

   public RayTraceResult rayTrace(
      Position start,
      Vector direction,
      double maxDistance,
      FluidCollisionMode fluidCollisionMode,
      BlockCollisionMode blockCollisionMode,
      double raySize,
      Predicate<? super Entity> filter,
      Predicate<? super Block> canCollide
   ) {
      RayTraceResult blockHit = this.rayTraceBlocks(start, direction, maxDistance, fluidCollisionMode, blockCollisionMode, canCollide);
      Vector startVec = null;
      double blockHitDistance = maxDistance;
      if (blockHit != null) {
         startVec = start.toVector();
         blockHitDistance = startVec.distance(blockHit.getHitPosition());
      }

      RayTraceResult entityHit = this.rayTraceEntities(start, direction, blockHitDistance, raySize, filter);
      if (blockHit == null) {
         return entityHit;
      }

      if (entityHit == null) {
         return blockHit;
      }

      double entityHitDistanceSquared = startVec.distanceSquared(entityHit.getHitPosition());
      return entityHitDistanceSquared < blockHitDistance * blockHitDistance ? entityHit : blockHit;
   }

   @Override
   public RayTraceResult rayTrace(Consumer<PositionedRayTraceConfigurationBuilder> builderConsumer) {
      PositionedRayTraceConfigurationBuilderImpl builder = new PositionedRayTraceConfigurationBuilderImpl();
      builderConsumer.accept(builder);
      Preconditions.checkArgument(builder.start != null, "Start location cannot be null");
      Preconditions.checkArgument(builder.direction != null, "Direction vector cannot be null");
      Preconditions.checkArgument(builder.maxDistance.isPresent(), "Max distance must be set");
      Preconditions.checkArgument(!builder.targets.isEmpty(), "At least one target");
      double maxDistance = builder.maxDistance.getAsDouble();
      if (builder.targets.contains(RayTraceTarget.ENTITY)) {
         return builder.targets.contains(RayTraceTarget.BLOCK)
            ? this.rayTrace(
               builder.start,
               builder.direction,
               maxDistance,
               builder.fluidCollisionMode,
               builder.blockCollisionMode,
               builder.raySize,
               builder.entityFilter,
               builder.blockFilter
            )
            : this.rayTraceEntities(builder.start, builder.direction, maxDistance, builder.raySize, builder.entityFilter);
      } else {
         return this.rayTraceBlocks(builder.start, builder.direction, maxDistance, builder.fluidCollisionMode, builder.blockCollisionMode, builder.blockFilter);
      }
   }

   @Override
   public List<Player> getPlayers() {
      List<Player> list = new ArrayList<>(this.world.players().size());

      for (net.minecraft.world.entity.player.Player human : this.world.players()) {
         HumanEntity bukkitEntity = human.getBukkitEntity();
         if (bukkitEntity != null && bukkitEntity instanceof Player) {
            list.add((Player)bukkitEntity);
         }
      }

      return list;
   }

   @Override
   public Entity getEntity(UUID uuid) {
      Preconditions.checkArgument(uuid != null, "UUID cannot be null");
      net.minecraft.world.entity.Entity entity = this.world.getEntity(uuid);
      return entity == null ? null : entity.getBukkitEntity();
   }

   @Override
   public void save(boolean flush) {
      if (this.world.inUnloadState) {
         throw new IllegalStateException("Tried to process a world save while server is already in unload state");
      }

      AsyncCatcher.catchOp("world save");
      this.server.checkSaveState();
      boolean oldSave = this.world.noSave;
      this.world.noSave = false;
      this.world.save(null, flush, false);
      this.world.noSave = oldSave;
   }

   @Override
   public boolean isAutoSave() {
      return !this.world.noSave;
   }

   @Override
   public void setAutoSave(boolean value) {
      this.world.noSave = !value;
   }

   @Override
   public void setDifficulty(Difficulty difficulty) {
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
   public void setStorm(boolean hasStorm) {
      this.world.serverLevelData.setRaining(hasStorm, WeatherChangeEvent.Cause.PLUGIN);
      this.setWeatherDuration(0);
      this.setClearWeatherDuration(0);
   }

   @Override
   public int getWeatherDuration() {
      return this.world.serverLevelData.getRainTime();
   }

   @Override
   public void setWeatherDuration(int duration) {
      this.world.serverLevelData.setRainTime(duration);
   }

   @Override
   public boolean isThundering() {
      return this.world.levelData.isThundering();
   }

   @Override
   public void setThundering(boolean thundering) {
      this.world.serverLevelData.setThundering(thundering, ThunderChangeEvent.Cause.PLUGIN);
      this.setThunderDuration(0);
      this.setClearWeatherDuration(0);
   }

   @Override
   public int getThunderDuration() {
      return this.world.serverLevelData.getThunderTime();
   }

   @Override
   public void setThunderDuration(int duration) {
      this.world.serverLevelData.setThunderTime(duration);
   }

   @Override
   public boolean isClearWeather() {
      return !this.hasStorm() && !this.isThundering();
   }

   @Override
   public void setClearWeatherDuration(int duration) {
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
   public void setPVP(boolean pvp) {
      this.world.getGameRules().set(GameRules.PVP, pvp, this.world);
   }

   @Override
   public <T> void playEffect(Location loc, Effect effect, T data, int radius) {
      if (data != null) {
         Preconditions.checkArgument(effect.getData() != null, "Effect.%s does not have a valid Data", effect);
         Preconditions.checkArgument(effect.isApplicable(data), "%s data cannot be used for the %s effect", data.getClass().getName(), effect);
      } else {
         Preconditions.checkArgument(effect.getData() == null || effect == Effect.ELECTRIC_SPARK, "Wrong kind of data for the %s effect", effect);
      }

      int datavalue = CraftEffect.getDataValue(effect, data);
      this.playEffect(loc, effect, datavalue, radius);
   }

   @Override
   public void playEffect(Location location, Effect effect, int data, int radius) {
      Preconditions.checkArgument(effect != null, "Effect cannot be null");
      Preconditions.checkArgument(location != null, "Location cannot be null");
      Preconditions.checkArgument(location.getWorld() != null, "World of Location cannot be null");
      int packetData = effect.getId();
      ClientboundLevelEventPacket packet = new ClientboundLevelEventPacket(packetData, CraftLocation.toBlockPosition(location), data, false);
      radius *= radius;

      for (Player player : this.getPlayers()) {
         if (((CraftPlayer)player).getHandle().connection != null && location.getWorld().equals(player.getWorld())) {
            int distance = (int)player.getLocation().distanceSquared(location);
            if (distance <= radius) {
               ((CraftPlayer)player).getHandle().connection.send(packet);
            }
         }
      }
   }

   @Override
   public FallingBlock spawnFallingBlock(Location location, MaterialData data) throws IllegalArgumentException {
      Preconditions.checkArgument(data != null, "MaterialData cannot be null");
      return this.spawnFallingBlock(location, data.getItemType(), data.getData());
   }

   @Override
   public FallingBlock spawnFallingBlock(Location location, Material material, byte data) throws IllegalArgumentException {
      Preconditions.checkArgument(location != null, "Location cannot be null");
      Preconditions.checkArgument(material != null, "Material cannot be null");
      Preconditions.checkArgument(material.isBlock(), "Material.%s must be a block", material);
      FallingBlockEntity entity = new FallingBlockEntity(
         this.world, location.getX(), location.getY(), location.getZ(), CraftBlockType.bukkitToMinecraft(material).defaultBlockState()
      );
      entity.time = 1;
      this.world.addFreshEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);
      return (FallingBlock)entity.getBukkitEntity();
   }

   @Override
   public FallingBlock spawnFallingBlock(Location location, BlockData data) throws IllegalArgumentException {
      Preconditions.checkArgument(location != null, "Location cannot be null");
      Preconditions.checkArgument(data != null, "BlockData cannot be null");
      FallingBlockEntity entity = new FallingBlockEntity(this.world, location.getX(), location.getY(), location.getZ(), ((CraftBlockData)data).getState());
      entity.time = 1;
      this.world.addFreshEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);
      return (FallingBlock)entity.getBukkitEntity();
   }

   @Override
   public ChunkSnapshot getEmptyChunkSnapshot(int x, int z, boolean includeBiome, boolean includeBiomeTempRain) {
      return CraftChunk.getEmptyChunkSnapshot(x, z, this, includeBiome, includeBiomeTempRain);
   }

   @Override
   public void setSpawnFlags(boolean allowMonsters, boolean allowAnimals) {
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
      BedRule bedRule = this.world.environmentAttributes().getDimensionValue(EnvironmentAttributes.BED_RULE);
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
      return this.world.environmentAttributes().getDimensionValue(EnvironmentAttributes.WATER_EVAPORATES)
         && this.world.environmentAttributes().getDimensionValue(EnvironmentAttributes.FAST_LAVA)
         && this.world
            .environmentAttributes()
            .getDimensionValue(EnvironmentAttributes.DEFAULT_DRIPSTONE_PARTICLE)
            .equals(ParticleTypes.DRIPPING_DRIPSTONE_LAVA);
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
   public boolean equals(Object obj) {
      if (obj == null) {
         return false;
      }

      if (this.getClass() != obj.getClass()) {
         return false;
      }

      CraftWorld other = (CraftWorld)obj;
      return this.getUID() == other.getUID();
   }

   @Override
   public Path getWorldPath() {
      return this.world.levelStorageAccess.getLevelPath(LevelResource.ROOT).getParent();
   }

   @Override
   public void sendPluginMessage(Plugin source, String channel, byte[] message) {
      StandardMessenger.validatePluginMessage(this.server.getMessenger(), source, channel, message);

      for (Player player : this.getPlayers()) {
         player.sendPluginMessage(source, channel, message);
      }
   }

   @Override
   public Set<String> getListeningPluginChannels() {
      Set<String> result = new HashSet<>();

      for (Player player : this.getPlayers()) {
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
   public void setHardcore(boolean hardcore) {
      this.world.serverLevelData.settings.hardcore = hardcore;
   }

   @Override
   public void setTicksPerSpawns(SpawnCategory spawnCategory, int ticksPerCategorySpawn) {
      Preconditions.checkArgument(spawnCategory != null, "SpawnCategory cannot be null");
      Preconditions.checkArgument(CraftSpawnCategory.isValidForLimits(spawnCategory), "SpawnCategory.%s are not supported", spawnCategory);
      this.world.ticksPerSpawnCategory[spawnCategory.ordinal()] = ticksPerCategorySpawn;
   }

   @Override
   public long getTicksPerSpawns(SpawnCategory spawnCategory) {
      Preconditions.checkArgument(spawnCategory != null, "SpawnCategory cannot be null");
      Preconditions.checkArgument(CraftSpawnCategory.isValidForLimits(spawnCategory), "SpawnCategory.%s are not supported", spawnCategory);
      return this.world.ticksPerSpawnCategory[spawnCategory.ordinal()];
   }

   @Override
   public void setMetadata(String metadataKey, MetadataValue newMetadataValue) {
      this.server.getWorldMetadata().setMetadata(this, metadataKey, newMetadataValue);
   }

   @Override
   public List<MetadataValue> getMetadata(String metadataKey) {
      return this.server.getWorldMetadata().getMetadata(this, metadataKey);
   }

   @Override
   public boolean hasMetadata(String metadataKey) {
      return this.server.getWorldMetadata().hasMetadata(this, metadataKey);
   }

   @Override
   public void removeMetadata(String metadataKey, Plugin owningPlugin) {
      this.server.getWorldMetadata().removeMetadata(this, metadataKey, owningPlugin);
   }

   @Override
   public int getSpawnLimit(SpawnCategory spawnCategory) {
      Preconditions.checkArgument(spawnCategory != null, "SpawnCategory cannot be null");
      Preconditions.checkArgument(CraftSpawnCategory.isValidForLimits(spawnCategory), "SpawnCategory.%s are not supported", spawnCategory);
      return this.getSpawnLimitUnsafe(spawnCategory);
   }

   public final int getSpawnLimitUnsafe(SpawnCategory spawnCategory) {
      int limit = this.spawnCategoryLimit[spawnCategory.ordinal()];
      if (limit < 0) {
         limit = this.server.getSpawnLimitUnsafe(spawnCategory);
      }

      return limit;
   }

   @Override
   public void setSpawnLimit(SpawnCategory spawnCategory, int limit) {
      Preconditions.checkArgument(spawnCategory != null, "SpawnCategory cannot be null");
      Preconditions.checkArgument(CraftSpawnCategory.isValidForLimits(spawnCategory), "SpawnCategory.%s are not supported", spawnCategory);
      this.spawnCategoryLimit[spawnCategory.ordinal()] = limit;
   }

   @Override
   public void playSound(Location loc, Sound sound, SoundCategory category, float volume, float pitch) {
      this.playSound(loc, sound, category, volume, pitch, this.getHandle().random.nextLong());
   }

   @Override
   public void playSound(Location loc, String sound, SoundCategory category, float volume, float pitch) {
      this.playSound(loc, sound, category, volume, pitch, this.getHandle().random.nextLong());
   }

   @Override
   public void playSound(Location loc, Sound sound, SoundCategory category, float volume, float pitch, long seed) {
      AsyncCatcher.catchOp("play sound");
      if (loc != null && sound != null && category != null) {
         double x = loc.getX();
         double y = loc.getY();
         double z = loc.getZ();
         this.getHandle().playSeededSound(null, x, y, z, CraftSound.bukkitToMinecraft(sound), SoundSource.valueOf(category.name()), volume, pitch, seed);
      }
   }

   @Override
   public void playSound(Location loc, String sound, SoundCategory category, float volume, float pitch, long seed) {
      AsyncCatcher.catchOp("play sound");
      if (loc != null && sound != null && category != null) {
         double x = loc.getX();
         double y = loc.getY();
         double z = loc.getZ();
         ClientboundSoundPacket packet = new ClientboundSoundPacket(
            Holder.direct(SoundEvent.createVariableRangeEvent(Identifier.parse(sound))), SoundSource.valueOf(category.name()), x, y, z, volume, pitch, seed
         );
         this.world.getServer().getPlayerList().broadcast(null, x, y, z, volume > 1.0F ? 16.0F * volume : 16.0, this.world.dimension(), packet);
      }
   }

   @Override
   public void playSound(Entity entity, Sound sound, SoundCategory category, float volume, float pitch) {
      this.playSound(entity, sound, category, volume, pitch, this.getHandle().random.nextLong());
   }

   @Override
   public void playSound(Entity entity, String sound, SoundCategory category, float volume, float pitch) {
      this.playSound(entity, sound, category, volume, pitch, this.getHandle().random.nextLong());
   }

   @Override
   public void playSound(Entity entity, Sound sound, SoundCategory category, float volume, float pitch, long seed) {
      AsyncCatcher.catchOp("play sound");
      if (entity instanceof CraftEntity craftEntity && entity.getWorld() == this && sound != null && category != null) {
         ClientboundSoundEntityPacket packet = new ClientboundSoundEntityPacket(
            CraftSound.bukkitToMinecraftHolder(sound), SoundSource.valueOf(category.name()), craftEntity.getHandle(), volume, pitch, seed
         );
         ChunkMap.TrackedEntity entityTracker = this.getHandle().getChunkSource().chunkMap.entityMap.get(entity.getEntityId());
         if (entityTracker != null) {
            entityTracker.sendToTrackingPlayersAndSelf(packet);
         }
      }
   }

   @Override
   public void playSound(net.kyori.adventure.sound.Sound sound) {
      AsyncCatcher.catchOp("play sound");
      long seed = sound.seed().orElseGet(this.world.getRandom()::nextLong);

      for (ServerPlayer player : this.getHandle().players()) {
         player.connection.send(PaperAdventure.asSoundPacket(sound, player.getX(), player.getY(), player.getZ(), seed, null));
      }
   }

   @Override
   public void playSound(Entity entity, String sound, SoundCategory category, float volume, float pitch, long seed) {
      AsyncCatcher.catchOp("play sound");
      if (entity instanceof CraftEntity craftEntity && entity.getWorld() == this && sound != null && category != null) {
         ClientboundSoundEntityPacket packet = new ClientboundSoundEntityPacket(
            Holder.direct(SoundEvent.createVariableRangeEvent(Identifier.parse(sound))),
            SoundSource.valueOf(category.name()),
            craftEntity.getHandle(),
            volume,
            pitch,
            seed
         );
         ChunkMap.TrackedEntity entityTracker = this.getHandle().getChunkSource().chunkMap.entityMap.get(entity.getEntityId());
         if (entityTracker != null) {
            entityTracker.sendToTrackingPlayersAndSelf(packet);
         }
      }
   }

   @Override
   public void playSound(net.kyori.adventure.sound.Sound sound, double x, double y, double z) {
      AsyncCatcher.catchOp("play sound");
      PaperAdventure.asSoundPacket(sound, x, y, z, sound.seed().orElseGet(this.world.getRandom()::nextLong), this.playSound0(x, y, z));
   }

   @Override
   public void playSound(net.kyori.adventure.sound.Sound sound, Sound$Emitter emitter) {
      AsyncCatcher.catchOp("play sound");
      long seed = sound.seed().orElseGet(this.getHandle().getRandom()::nextLong);
      if (emitter == Sound$Emitter.self()) {
         for (ServerPlayer player : this.getHandle().players()) {
            player.connection.send(PaperAdventure.asSoundPacket(sound, player, seed, null));
         }
      } else {
         if (!(emitter instanceof CraftEntity craftEntity)) {
            throw new IllegalArgumentException("Sound emitter must be an Entity or self(), but was: " + emitter);
         }

         net.minecraft.world.entity.Entity entity = craftEntity.getHandle();
         PaperAdventure.asSoundPacket(sound, entity, seed, this.playSound0(entity.getX(), entity.getY(), entity.getZ()));
      }
   }

   private BiConsumer<Packet<?>, Float> playSound0(double x, double y, double z) {
      return (packet, distance) -> this.world.getServer().getPlayerList().broadcast(null, x, y, z, distance.floatValue(), this.world.dimension(), packet);
   }

   @Override
   public String getGameRuleValue(String rule) {
      if (rule == null) {
         return null;
      } else {
         GameRule<?> bukkit = GameRule.getByName(rule);
         if (bukkit == null) {
            throw new IllegalArgumentException("Unknown gamerule: " + rule);
         } else {
            return this.getHandle().getGameRules().getAsString(CraftGameRule.bukkitToMinecraft(bukkit));
         }
      }
   }

   @Override
   public boolean setGameRuleValue(String rule, String value) {
      if (rule != null && value != null) {
         GameRule<?> bukkit = GameRule.getByName(rule);
         if (bukkit == null) {
            return false;
         }

         net.minecraft.world.level.gamerules.GameRule nms = CraftGameRule.bukkitToMinecraft(bukkit);
         return !this.getHandle().getGameRules().rules.has(nms)
            ? false
            : !CraftEventFactory.handleGameRuleSet(nms, nms.deserialize(value).getOrThrow(), this.getHandle(), null).cancelled();
      } else {
         return false;
      }
   }

   @Override
   public String[] getGameRules() {
      return this.getHandle().getGameRules().availableRules().map(net.minecraft.world.level.gamerules.GameRule::id).toArray(String[]::new);
   }

   @Override
   public boolean isGameRule(String rule) {
      Preconditions.checkArgument(rule != null, "String rule cannot be null");
      Preconditions.checkArgument(!rule.isEmpty(), "String rule cannot be empty");
      GameRule<?> bukkit = GameRule.getByName(rule);
      return bukkit == null ? false : this.getHandle().getGameRules().rules.has(CraftGameRule.bukkitToMinecraft(bukkit));
   }

   public static <T> T shimLegacyValue(T value, GameRule<?> gameRule) {
      return (T)(gameRule instanceof CraftGameRule.LegacyGameRuleWrapper legacyGameRuleWrapper
         ? legacyGameRuleWrapper.getToLegacyFromModern().apply(value)
         : value);
   }

   @Nullable
   @Override
   public <T> T getGameRuleValue(@NotNull GameRule<T> rule) {
      Preconditions.checkArgument(rule != null, "GameRule cannot be null");
      T value = this.getHandle().getGameRules().get(CraftGameRule.bukkitToMinecraft(rule));
      return shimLegacyValue(value, rule);
   }

   @Nullable
   @Override
   public <T> T getGameRuleDefault(@NotNull GameRule<T> rule) {
      Preconditions.checkArgument(rule != null, "GameRule cannot be null");
      T value = CraftGameRule.bukkitToMinecraft(rule).defaultValue();
      return shimLegacyValue(value, rule);
   }

   @Override
   public <T> boolean setGameRule(GameRule<T> rule, @NotNull T newValue) {
      Preconditions.checkArgument(rule != null, "GameRule cannot be null");
      Preconditions.checkArgument(newValue != null, "GameRule value cannot be null");
      net.minecraft.world.level.gamerules.GameRule<T> nms = CraftGameRule.bukkitToMinecraft(rule);
      if (!this.getHandle().getGameRules().rules.has(nms)) {
         return false;
      }

      T convertedValue;
      if (rule instanceof CraftGameRule.LegacyGameRuleWrapper legacyGameRuleWrapper) {
         convertedValue = (T)legacyGameRuleWrapper.getFromLegacyToModern().apply(newValue);
      } else {
         nms.valueCodec().encodeStart(NullOps.INSTANCE, newValue).ifError(error -> {
            throw (IllegalArgumentException)CraftGameRule.INVALID_VALUE.apply(newValue.toString(), (DataResult.Error<?>)error);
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
   public <T> void spawnParticle(
      Particle particle, double x, double y, double z, int count, double offsetX, double offsetY, double offsetZ, double extra, T data
   ) {
      this.spawnParticle(particle, x, y, z, count, offsetX, offsetY, offsetZ, extra, data, false);
   }

   @Override
   public <T> void spawnParticle(
      Particle particle,
      List<Player> receivers,
      Player sender,
      double x,
      double y,
      double z,
      int count,
      double offsetX,
      double offsetY,
      double offsetZ,
      double extra,
      T data,
      boolean force
   ) {
      data = CraftParticle.convertLegacy(data);
      if (data != null) {
         Preconditions.checkArgument(particle.getDataType().isInstance(data), "data (%s) should be %s", data.getClass(), particle.getDataType());
      }

      this.getHandle()
         .sendParticlesSource(
            receivers == null ? this.getHandle().players() : Lists.transform(receivers, player -> ((CraftPlayer)player).getHandle()),
            sender != null ? ((CraftPlayer)sender).getHandle() : null,
            CraftParticle.createParticleParam(particle, data),
            force,
            false,
            x,
            y,
            z,
            count,
            offsetX,
            offsetY,
            offsetZ,
            extra
         );
   }

   @Deprecated
   @Override
   public Location locateNearestStructure(Location origin, StructureType structureType, int radius, boolean findUnexplored) {
      StructureSearchResult result = null;
      if (StructureType.MINESHAFT == structureType) {
         result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.MINESHAFT, radius, findUnexplored);
      } else if (StructureType.VILLAGE == structureType) {
         result = this.locateNearestStructure(
            origin,
            List.of(Structure.VILLAGE_DESERT, Structure.VILLAGE_PLAINS, Structure.VILLAGE_SAVANNA, Structure.VILLAGE_SNOWY, Structure.VILLAGE_TAIGA),
            radius,
            findUnexplored
         );
      } else if (StructureType.NETHER_FORTRESS == structureType) {
         result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.FORTRESS, radius, findUnexplored);
      } else if (StructureType.STRONGHOLD == structureType) {
         result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.STRONGHOLD, radius, findUnexplored);
      } else if (StructureType.JUNGLE_PYRAMID == structureType) {
         result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.JUNGLE_TEMPLE, radius, findUnexplored);
      } else if (StructureType.OCEAN_RUIN == structureType) {
         result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.OCEAN_RUIN, radius, findUnexplored);
      } else if (StructureType.DESERT_PYRAMID == structureType) {
         result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.DESERT_PYRAMID, radius, findUnexplored);
      } else if (StructureType.IGLOO == structureType) {
         result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.IGLOO, radius, findUnexplored);
      } else if (StructureType.SWAMP_HUT == structureType) {
         result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.SWAMP_HUT, radius, findUnexplored);
      } else if (StructureType.OCEAN_MONUMENT == structureType) {
         result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.OCEAN_MONUMENT, radius, findUnexplored);
      } else if (StructureType.END_CITY == structureType) {
         result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.END_CITY, radius, findUnexplored);
      } else if (StructureType.WOODLAND_MANSION == structureType) {
         result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.WOODLAND_MANSION, radius, findUnexplored);
      } else if (StructureType.BURIED_TREASURE == structureType) {
         result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.BURIED_TREASURE, radius, findUnexplored);
      } else if (StructureType.SHIPWRECK == structureType) {
         result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.SHIPWRECK, radius, findUnexplored);
      } else if (StructureType.PILLAGER_OUTPOST == structureType) {
         result = this.locateNearestStructure(origin, Structure.PILLAGER_OUTPOST, radius, findUnexplored);
      } else if (StructureType.NETHER_FOSSIL == structureType) {
         result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.NETHER_FOSSIL, radius, findUnexplored);
      } else if (StructureType.RUINED_PORTAL == structureType) {
         result = this.locateNearestStructure(origin, org.bukkit.generator.structure.StructureType.RUINED_PORTAL, radius, findUnexplored);
      } else if (StructureType.BASTION_REMNANT == structureType) {
         result = this.locateNearestStructure(origin, Structure.BASTION_REMNANT, radius, findUnexplored);
      }

      return result == null ? null : result.getLocation();
   }

   @Override
   public StructureSearchResult locateNearestStructure(
      Location origin, org.bukkit.generator.structure.StructureType structureType, int radius, boolean findUnexplored
   ) {
      List<Structure> structures = new ArrayList<>();

      for (Structure structure : RegistryAccess.registryAccess().getRegistry(RegistryKey.STRUCTURE)) {
         if (structure.getStructureType() == structureType) {
            structures.add(structure);
         }
      }

      return this.locateNearestStructure(origin, structures, radius, findUnexplored);
   }

   @Override
   public StructureSearchResult locateNearestStructure(Location origin, Structure structure, int radius, boolean findUnexplored) {
      return this.locateNearestStructure(origin, List.of(structure), radius, findUnexplored);
   }

   private StructureSearchResult locateNearestStructure(Location origin, List<Structure> structures, int radius, boolean findUnexplored) {
      Pair<BlockPos, Holder<net.minecraft.world.level.levelgen.structure.Structure>> found = this.getHandle()
         .getChunkSource()
         .getGenerator()
         .findNearestMapStructure(
            this.getHandle(),
            HolderSet.direct(CraftStructure::bukkitToMinecraftHolder, structures),
            CraftLocation.toBlockPosition(origin),
            radius,
            findUnexplored
         );
      return found == null
         ? null
         : new CraftStructureSearchResult(CraftStructure.minecraftHolderToBukkit(found.getSecond()), CraftLocation.toBukkit(found.getFirst(), this));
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
      return Sets.newHashSet(
         Iterators.transform(
            BuiltInRegistries.BLOCK.getTagOrEmpty(this.getHandle().dimensionType().infiniburn()).iterator(),
            blockHolder -> CraftBlockType.minecraftToBukkit(blockHolder.value())
         )
      );
   }

   @Override
   public void sendGameEvent(Entity sourceEntity, GameEvent gameEvent, Vector position) {
      if (UniverseConfig.enableParallelWorldTicking) {
         TickThread.ensureTickThread(this.world, position.getX(), position.getZ(), "Cannot send game event asynchronously");
      }

      this.getHandle()
         .gameEvent(
            sourceEntity != null ? ((CraftEntity)sourceEntity).getHandle() : null,
            BuiltInRegistries.GAME_EVENT.get(CraftNamespacedKey.toMinecraft(gameEvent.getKey())).orElseThrow(),
            CraftVector.toBlockPos(position)
         );
   }

   @Override
   public BiomeSearchResult locateNearestBiome(Location origin, int radius, int horizontalInterval, int verticalInterval, Biome... biomes) {
      BlockPos originPos = CraftLocation.toBlockPosition(origin);
      Set<Holder<net.minecraft.world.level.biome.Biome>> holders = new HashSet<>();

      for (Biome biome : biomes) {
         holders.add(CraftBiome.bukkitToMinecraftHolder(biome));
      }

      Climate.Sampler sampler = this.getHandle().getChunkSource().randomState().sampler();
      Pair<BlockPos, Holder<net.minecraft.world.level.biome.Biome>> found = this.getHandle()
         .getChunkSource()
         .getGenerator()
         .getBiomeSource()
         .findClosestBiome3d(originPos, radius, horizontalInterval, verticalInterval, holders::contains, sampler, this.getHandle());
      return found == null
         ? null
         : new CraftBiomeSearchResult(CraftBiome.minecraftHolderToBukkit(found.getSecond()), CraftLocation.toBukkit(found.getFirst(), this));
   }

   @Override
   public Raid locateNearestRaid(Location location, int radius) {
      Preconditions.checkArgument(location != null, "Location cannot be null");
      Preconditions.checkArgument(radius >= 0, "Radius value (%s) cannot be negative", radius);
      Raids persistentRaid = this.world.getRaids();
      net.minecraft.world.entity.raid.Raid raid = persistentRaid.getNearbyRaid(CraftLocation.toBlockPosition(location), radius * radius);
      return raid == null ? null : new CraftRaid(raid, this.world);
   }

   @Nullable
   @Override
   public Raid getRaid(int id) {
      net.minecraft.world.entity.raid.Raid nmsRaid = this.world.getRaids().raidMap.get(id);
      return nmsRaid != null ? new CraftRaid(nmsRaid, this.world) : null;
   }

   @Override
   public List<Raid> getRaids() {
      Raids persistentRaid = this.world.getRaids();
      return persistentRaid.raidMap.values().stream().map(raid -> new CraftRaid(raid, this.world)).collect(Collectors.toList());
   }

   @Override
   public DragonBattle getEnderDragonBattle() {
      return this.getHandle().getDragonFight() == null ? null : new CraftDragonBattle(this.getHandle().getDragonFight());
   }

   @Override
   public Collection<GeneratedStructure> getStructures(int x, int z) {
      return this.getStructures(x, z, struct -> true);
   }

   @Override
   public Collection<GeneratedStructure> getStructures(int x, int z, Structure structure) {
      Preconditions.checkArgument(structure != null, "Structure cannot be null");
      Registry<net.minecraft.world.level.levelgen.structure.Structure> registry = CraftRegistry.getMinecraftRegistry(Registries.STRUCTURE);
      Identifier key = registry.getKey(CraftStructure.bukkitToMinecraft(structure));
      return this.getStructures(x, z, struct -> registry.getKey(struct).equals(key));
   }

   private List<GeneratedStructure> getStructures(int x, int z, Predicate<net.minecraft.world.level.levelgen.structure.Structure> predicate) {
      List<GeneratedStructure> structures = new ArrayList<>();

      for (StructureStart start : this.getHandle().structureManager().startsForStructure(new ChunkPos(x, z), predicate)) {
         structures.add(new CraftGeneratedStructure(start));
      }

      return structures;
   }

   @Override
   public PersistentDataContainer getPersistentDataContainer() {
      return this.persistentDataContainer;
   }

   public void storeBukkitValues(CompoundTag tag) {
      if (!this.persistentDataContainer.isEmpty()) {
         tag.put("BukkitValues", this.persistentDataContainer.toTagCompound());
      }
   }

   public void readBukkitValues(Tag tag) {
      if (tag instanceof CompoundTag compoundTag) {
         this.persistentDataContainer.putAll(compoundTag);
      }
   }

   @Override
   public World.Spigot spigot() {
      return this.spigot;
   }

   @Override
   public void getChunkAtAsync(int x, int z, boolean gen, boolean urgent, @NotNull Consumer<? super Chunk> cb) {
      warnUnsafeChunk("getting a faraway chunk async", x, z);
      PlatformHooks.get()
         .scheduleChunkLoad(
            this.getHandle(),
            x,
            z,
            gen,
            ChunkStatus.FULL,
            true,
            urgent ? Priority.HIGHER : Priority.NORMAL,
            chunk -> cb.accept(chunk == null ? null : new CraftChunk((LevelChunk)chunk))
         );
   }

   @Override
   public void getChunksAtAsync(int minX, int minZ, int maxX, int maxZ, boolean urgent, Runnable cb) {
      warnUnsafeChunk("getting a faraway chunk async", minX, minZ);
      warnUnsafeChunk("getting a faraway chunk async", maxX, maxZ);
      this.getHandle().loadChunks(minX, minZ, maxX, maxZ, urgent ? Priority.HIGHER : Priority.NORMAL, chunks -> cb.run());
   }

   @Override
   public void setViewDistance(int viewDistance) {
      FeatureHooks.setViewDistance(this.world, viewDistance);
   }

   @Override
   public void setSimulationDistance(int simulationDistance) {
      FeatureHooks.setSimulationDistance(this.world, simulationDistance);
   }

   @Override
   public int getSendViewDistance() {
      return FeatureHooks.getSendViewDistance(this.world);
   }

   @Override
   public void setSendViewDistance(int viewDistance) {
      FeatureHooks.setSendViewDistance(this.world, viewDistance);
   }

   @Override
   public Pointers pointers() {
      return POINTERS_SUPPLIER.view(this);
   }

   public net.minecraft.world.level.levelgen.structure.Structure structureOf(ResourceKey<net.minecraft.world.level.levelgen.structure.Structure> key) {
      return this.world.structureManager().registryAccess().lookupOrThrow(Registries.STRUCTURE).getValueOrThrow(key);
   }

   public StructureBounds placeStructure(Location location, ResourceKey<net.minecraft.world.level.levelgen.structure.Structure> structureKey) {
      BlockPos blockPos = new BlockPos(location.getBlockX(), location.getBlockY(), location.getBlockZ());
      return this.placeStructure(blockPos, this.structureOf(structureKey));
   }

   public ConfiguredFeature<?, ?> featureOf(ResourceKey<ConfiguredFeature<?, ?>> key) {
      return this.world.registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE).getValueOrThrow(key);
   }

   public StructureBounds placeFeature(Location location, ResourceKey<ConfiguredFeature<?, ?>> featureKey) {
      BlockPos blockPos = new BlockPos(location.getBlockX(), location.getBlockY(), location.getBlockZ());
      return this.placeFeature(blockPos, this.featureOf(featureKey));
   }

   @NotNull
   @Override
   public StructureBounds placeMineshaft(@NotNull Location location) {
      return this.placeStructure(location, BuiltinStructures.MINESHAFT);
   }

   @NotNull
   @Override
   public StructureBounds placeStronghold(@NotNull Location location) {
      return this.placeStructure(location, BuiltinStructures.STRONGHOLD);
   }

   @NotNull
   @Override
   public StructureBounds placeAncientCity(@NotNull Location location) {
      return this.placeStructure(location, BuiltinStructures.ANCIENT_CITY);
   }

   @NotNull
   @Override
   public StructureBounds placeAmethyst(@NotNull Location location) {
      return this.placeFeature(location, CaveFeatures.AMETHYST_GEODE);
   }

   @NotNull
   @Override
   public StructureBounds placeMonsterRoom(@NotNull Location location) {
      return this.placeFeature(location, CaveFeatures.MONSTER_ROOM);
   }

   @NotNull
   @Override
   public StructureBounds placeBastion(@NotNull Location location) {
      return this.placeStructure(location, BuiltinStructures.BASTION_REMNANT);
   }

   @NotNull
   @Override
   public StructureBounds placeFortress(@NotNull Location location) {
      return this.placeStructure(location, BuiltinStructures.FORTRESS);
   }

   @NotNull
   @Override
   public StructureBounds placeNetherFossil(@NotNull Location location) {
      return this.placeStructure(location, BuiltinStructures.NETHER_FOSSIL);
   }

   @NotNull
   @Override
   public StructureBounds placeRuinedPortalNether(@NotNull Location location) {
      return this.placeStructure(location, BuiltinStructures.RUINED_PORTAL_NETHER);
   }

   @NotNull
   @Override
   public StructureBounds placeOceanMonument(@NotNull Location location) {
      return this.placeStructure(location, BuiltinStructures.OCEAN_MONUMENT);
   }

   private StructureBounds placeStructure(BlockPos blockPos, net.minecraft.world.level.levelgen.structure.Structure structure) {
      net.minecraft.core.RegistryAccess access = this.server.getServer().registryAccess();
      ServerLevel serverLevel = this.world;
      net.minecraft.world.level.chunk.ChunkGenerator chunkGenerator = serverLevel.getChunkSource().getGenerator();
      Holder<net.minecraft.world.level.levelgen.structure.Structure> structureHolder = Holder.direct(structure);
      ResourceKey<Level> levelKey = serverLevel.dimension();
      int references = 0;
      StructureStart structureStart = structure.generate(
         structureHolder,
         levelKey,
         access,
         chunkGenerator,
         chunkGenerator.getBiomeSource(),
         serverLevel.getChunkSource().randomState(),
         serverLevel.getStructureManager(),
         serverLevel.getSeed(),
         new ChunkPos(blockPos),
         references,
         serverLevel,
         holder -> true
      );
      net.minecraft.world.level.levelgen.structure.BoundingBox boundingBox = structureStart.getBoundingBox();
      ChunkPos chunkPos = new ChunkPos(SectionPos.blockToSectionCoord(boundingBox.minX()), SectionPos.blockToSectionCoord(boundingBox.minZ()));
      ChunkPos chunkPos2 = new ChunkPos(SectionPos.blockToSectionCoord(boundingBox.maxX()), SectionPos.blockToSectionCoord(boundingBox.maxZ()));
      this.checkLoaded(serverLevel, chunkPos, chunkPos2);
      ChunkPos.rangeClosed(chunkPos, chunkPos2)
         .forEach(
            chunkPosx -> structureStart.placeInChunk(
               serverLevel,
               serverLevel.structureManager(),
               chunkGenerator,
               serverLevel.getRandom(),
               new net.minecraft.world.level.levelgen.structure.BoundingBox(
                  chunkPosx.getMinBlockX(),
                  serverLevel.getMinY(),
                  chunkPosx.getMinBlockZ(),
                  chunkPosx.getMaxBlockX(),
                  serverLevel.getMaxY(),
                  chunkPosx.getMaxBlockZ()
               ),
               chunkPosx
            )
         );
      return new StructureBounds(new StructureBounds.ChunkBound(chunkPos.x, chunkPos.z), new StructureBounds.ChunkBound(chunkPos2.x, chunkPos2.z));
   }

   private StructureBounds placeFeature(BlockPos pos, ConfiguredFeature<?, ?> feature) {
      ServerLevel serverLevel = this.world;
      ChunkPos chunkPos = new ChunkPos(pos);
      this.checkLoaded(serverLevel, new ChunkPos(chunkPos.x - 1, chunkPos.z - 1), new ChunkPos(chunkPos.x + 1, chunkPos.z + 1));
      FeaturePlaceContext<?> placeContext = new FeaturePlaceContext<>(
         Optional.empty(), this.world, serverLevel.getChunkSource().getGenerator(), serverLevel.getRandom(), pos, feature.config()
      );
      if (feature.feature() instanceof GeodeFeature geodeFeature) {
         geodeFeature.placeIgnoringAir((FeaturePlaceContext<GeodeConfiguration>)placeContext);
      } else if (feature.feature() instanceof MonsterRoomFeature monsterRoomFeature) {
         monsterRoomFeature.placeIgnoringRestrictions((FeaturePlaceContext<NoneFeatureConfiguration>)placeContext);
      } else {
         feature.place(serverLevel, serverLevel.getChunkSource().getGenerator(), serverLevel.getRandom(), pos);
      }

      return new StructureBounds(new StructureBounds.ChunkBound(chunkPos.x - 1, chunkPos.z - 1), new StructureBounds.ChunkBound(chunkPos.x + 1, chunkPos.z + 1));
   }

   private void checkLoaded(ServerLevel world, ChunkPos pos1, ChunkPos pos2) {
      ChunkPos.rangeClosed(pos1, pos2).anyMatch(pos -> !world.isLoaded(pos.getWorldPosition()));
   }
}
