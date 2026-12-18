package ca.spottedleaf.moonrise.common.misc;

import ca.spottedleaf.moonrise.common.PlatformHooks;
import ca.spottedleaf.moonrise.common.list.ReferenceList;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import ca.spottedleaf.moonrise.common.util.MoonriseConstants;
import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData;
import com.universeprojects.config.UniverseConfig;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMaps;
import it.unimi.dsi.fastutil.longs.Long2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

public final class NearbyPlayers {
   private static final NearbyPlayers.NearbyMapType[] MAP_TYPES = NearbyPlayers.NearbyMapType.values();
   public static final int TOTAL_MAP_TYPES = MAP_TYPES.length;
   private static final int GENERAL_AREA_VIEW_DISTANCE = MoonriseConstants.MAX_VIEW_DISTANCE + 1;
   private static final int GENERAL_SMALL_VIEW_DISTANCE = 10;
   private static final int GENERAL_REALLY_SMALL_VIEW_DISTANCE = 3;
   public static final int GENERAL_AREA_VIEW_DISTANCE_BLOCKS = GENERAL_AREA_VIEW_DISTANCE << 4;
   public static final int GENERAL_SMALL_AREA_VIEW_DISTANCE_BLOCKS = 160;
   public static final int GENERAL_REALLY_SMALL_AREA_VIEW_DISTANCE_BLOCKS = 48;
   private final ServerLevel world;
   private final Reference2ReferenceOpenHashMap<ServerPlayer, NearbyPlayers.TrackedPlayer[]> players = new Reference2ReferenceOpenHashMap<>();
   private final Long2ReferenceMap<NearbyPlayers.TrackedChunk> byChunk = UniverseConfig.enableAsynchronousTracker
      ? Long2ReferenceMaps.synchronize(new Long2ReferenceOpenHashMap<>())
      : new Long2ReferenceOpenHashMap<>();
   private final Long2ReferenceOpenHashMap<ReferenceList<ServerPlayer>>[] directByChunk = new Long2ReferenceOpenHashMap[TOTAL_MAP_TYPES];

   public NearbyPlayers(ServerLevel world) {
      for (int i = 0; i < this.directByChunk.length; i++) {
         this.directByChunk[i] = new Long2ReferenceOpenHashMap<>();
      }

      this.world = world;
   }

   public void addPlayer(ServerPlayer player) {
      NearbyPlayers.TrackedPlayer[] newTrackers = new NearbyPlayers.TrackedPlayer[TOTAL_MAP_TYPES];
      if (this.players.putIfAbsent(player, newTrackers) != null) {
         throw new IllegalStateException("Already have player " + player);
      }

      ChunkPos chunk = player.chunkPosition();

      for (int i = 0; i < TOTAL_MAP_TYPES; i++) {
         (newTrackers[i] = new NearbyPlayers.TrackedPlayer(player, MAP_TYPES[i])).add(chunk.x, chunk.z, 0);
      }

      this.tickPlayer(player);
   }

   public void removePlayer(ServerPlayer player) {
      NearbyPlayers.TrackedPlayer[] players = this.players.remove(player);
      if (players != null) {
         for (NearbyPlayers.TrackedPlayer tracker : players) {
            tracker.remove();
         }
      }
   }

   public void clear() {
      if (!this.players.isEmpty()) {
         for (ServerPlayer player : new ArrayList<>(this.players.keySet())) {
            this.removePlayer(player);
         }
      }
   }

   public void tickPlayer(ServerPlayer player) {
      NearbyPlayers.TrackedPlayer[] players = this.players.get(player);
      if (players == null) {
         throw new IllegalStateException("Don't have player " + player);
      }

      ChunkPos chunk = player.chunkPosition();
      players[NearbyPlayers.NearbyMapType.GENERAL.ordinal()].update(chunk.x, chunk.z, GENERAL_AREA_VIEW_DISTANCE);
      players[NearbyPlayers.NearbyMapType.TICK_VIEW_DISTANCE.ordinal()].update(chunk.x, chunk.z, PlatformHooks.get().getTickViewDistance(player));
      players[NearbyPlayers.NearbyMapType.VIEW_DISTANCE.ordinal()].update(chunk.x, chunk.z, PlatformHooks.get().getViewDistance(player));
      players[NearbyPlayers.NearbyMapType.SPAWN_RANGE.ordinal()].update(chunk.x, chunk.z, 8);
   }

   public NearbyPlayers.TrackedChunk getChunk(ChunkPos pos) {
      return this.byChunk.get(pos.longKey);
   }

   public NearbyPlayers.TrackedChunk getChunk(BlockPos pos) {
      return this.byChunk.get(CoordinateUtils.getChunkKey(pos));
   }

   public NearbyPlayers.TrackedChunk getChunk(int chunkX, int chunkZ) {
      return this.byChunk.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
   }

   public ReferenceList<ServerPlayer> getPlayers(BlockPos pos, NearbyPlayers.NearbyMapType type) {
      return this.directByChunk[type.ordinal()].get(CoordinateUtils.getChunkKey(pos));
   }

   public ReferenceList<ServerPlayer> getPlayers(ChunkPos pos, NearbyPlayers.NearbyMapType type) {
      return this.directByChunk[type.ordinal()].get(pos.longKey);
   }

   public ReferenceList<ServerPlayer> getPlayersByChunk(int chunkX, int chunkZ, NearbyPlayers.NearbyMapType type) {
      return this.directByChunk[type.ordinal()].get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
   }

   public ReferenceList<ServerPlayer> getPlayersByBlock(int blockX, int blockZ, NearbyPlayers.NearbyMapType type) {
      return this.directByChunk[type.ordinal()].get(CoordinateUtils.getChunkKey(blockX >> 4, blockZ >> 4));
   }

   public enum NearbyMapType {
      GENERAL,
      GENERAL_SMALL,
      GENERAL_REALLY_SMALL,
      TICK_VIEW_DISTANCE,
      VIEW_DISTANCE,
      SPAWN_RANGE {
         @Override
         void addTo(ServerPlayer player, ServerLevel world, int chunkX, int chunkZ) {
            world.moonrise$addPlayerTickingRequest(chunkX, chunkZ);
         }

         @Override
         void removeFrom(ServerPlayer player, ServerLevel world, int chunkX, int chunkZ) {
            world.moonrise$removePlayerTickingRequest(chunkX, chunkZ);
         }
      };

      void addTo(ServerPlayer player, ServerLevel world, int chunkX, int chunkZ) {
      }

      void removeFrom(ServerPlayer player, ServerLevel world, int chunkX, int chunkZ) {
      }
   }

   public static final class TrackedChunk {
      private static final ServerPlayer[] EMPTY_PLAYERS_ARRAY = new ServerPlayer[0];
      private final long chunkKey;
      private final NearbyPlayers nearbyPlayers;
      private final ReferenceList<ServerPlayer>[] players = new ReferenceList[NearbyPlayers.TOTAL_MAP_TYPES];
      private int nonEmptyLists;
      private long updateCount;

      public TrackedChunk(long chunkKey, NearbyPlayers nearbyPlayers) {
         this.chunkKey = chunkKey;
         this.nearbyPlayers = nearbyPlayers;
      }

      public boolean isEmpty() {
         return this.nonEmptyLists == 0;
      }

      public long getUpdateCount() {
         return this.updateCount;
      }

      public ReferenceList<ServerPlayer> getPlayers(NearbyPlayers.NearbyMapType type) {
         return this.players[type.ordinal()];
      }

      public void addPlayer(ServerPlayer player, NearbyPlayers.NearbyMapType type) {
         this.updateCount++;
         int idx = type.ordinal();
         ReferenceList<ServerPlayer> list = this.players[idx];
         if (list == null) {
            this.nonEmptyLists++;
            ReferenceList<ServerPlayer> players = this.players[idx] = new ReferenceList<>(EMPTY_PLAYERS_ARRAY);
            this.nearbyPlayers.directByChunk[idx].put(this.chunkKey, players);
            players.add(player);
         } else {
            if (!list.add(player)) {
               throw new IllegalStateException("Already contains player " + player);
            }
         }
      }

      public void removePlayer(ServerPlayer player, NearbyPlayers.NearbyMapType type) {
         this.updateCount++;
         int idx = type.ordinal();
         ReferenceList<ServerPlayer> list = this.players[idx];
         if (list == null) {
            throw new IllegalStateException("Does not contain player " + player);
         }

         if (!list.remove(player)) {
            throw new IllegalStateException("Does not contain player " + player);
         }

         if (list.size() == 0) {
            this.players[idx] = null;
            this.nearbyPlayers.directByChunk[idx].remove(this.chunkKey);
            this.nonEmptyLists--;
         }
      }
   }

   private final class TrackedPlayer extends SingleUserAreaMap<ServerPlayer> {
      private final NearbyPlayers.NearbyMapType type;

      public TrackedPlayer(final ServerPlayer player, final NearbyPlayers.NearbyMapType type) {
         super(player);
         this.type = type;
      }

      protected void addCallback(ServerPlayer parameter, int chunkX, int chunkZ) {
         long chunkKey = CoordinateUtils.getChunkKey(chunkX, chunkZ);
         NearbyPlayers.TrackedChunk chunk = NearbyPlayers.this.byChunk.get(chunkKey);
         NearbyPlayers.NearbyMapType type = this.type;
         if (chunk != null) {
            chunk.addPlayer(parameter, type);
            type.addTo(parameter, NearbyPlayers.this.world, chunkX, chunkZ);
         } else {
            NearbyPlayers.TrackedChunk created = new NearbyPlayers.TrackedChunk(chunkKey, NearbyPlayers.this);
            NearbyPlayers.this.byChunk.put(chunkKey, created);
            created.addPlayer(parameter, type);
            type.addTo(parameter, NearbyPlayers.this.world, chunkX, chunkZ);
            NearbyPlayers.this.world.moonrise$requestChunkData(chunkKey).nearbyPlayers = created;
         }
      }

      protected void removeCallback(ServerPlayer parameter, int chunkX, int chunkZ) {
         long chunkKey = CoordinateUtils.getChunkKey(chunkX, chunkZ);
         NearbyPlayers.TrackedChunk chunk = NearbyPlayers.this.byChunk.get(chunkKey);
         if (chunk == null) {
            throw new IllegalStateException("Chunk should exist at " + new ChunkPos(chunkKey));
         }

         NearbyPlayers.NearbyMapType type = this.type;
         chunk.removePlayer(parameter, type);
         type.removeFrom(parameter, NearbyPlayers.this.world, chunkX, chunkZ);
         if (chunk.isEmpty()) {
            NearbyPlayers.this.byChunk.remove(chunkKey);
            ChunkData chunkData = NearbyPlayers.this.world.moonrise$releaseChunkData(chunkKey);
            if (chunkData != null) {
               chunkData.nearbyPlayers = null;
            }
         }
      }
   }
}
