// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.misc;

import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData;
import ca.spottedleaf.moonrise.common.util.MoonriseConstants;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import net.minecraft.core.BlockPos;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import java.util.Iterator;
import java.util.Collection;
import java.util.ArrayList;
import net.minecraft.world.level.ChunkPos;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMaps;
import com.universeprojects.config.UniverseConfig;
import ca.spottedleaf.moonrise.common.list.ReferenceList;
import it.unimi.dsi.fastutil.longs.Long2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import net.minecraft.server.level.ServerPlayer;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import net.minecraft.server.level.ServerLevel;

public final class NearbyPlayers
{
    private static final NearbyMapType[] MAP_TYPES;
    public static final int TOTAL_MAP_TYPES;
    private static final int GENERAL_AREA_VIEW_DISTANCE;
    private static final int GENERAL_SMALL_VIEW_DISTANCE = 10;
    private static final int GENERAL_REALLY_SMALL_VIEW_DISTANCE = 3;
    public static final int GENERAL_AREA_VIEW_DISTANCE_BLOCKS;
    public static final int GENERAL_SMALL_AREA_VIEW_DISTANCE_BLOCKS = 160;
    public static final int GENERAL_REALLY_SMALL_AREA_VIEW_DISTANCE_BLOCKS = 48;
    private final ServerLevel world;
    private final Reference2ReferenceOpenHashMap<ServerPlayer, TrackedPlayer[]> players;
    private final Long2ReferenceMap<TrackedChunk> byChunk;
    private final Long2ReferenceOpenHashMap<ReferenceList<ServerPlayer>>[] directByChunk;
    
    public NearbyPlayers(final ServerLevel world) {
        this.players = new Reference2ReferenceOpenHashMap<ServerPlayer, TrackedPlayer[]>();
        this.byChunk = (UniverseConfig.enableAsynchronousTracker ? Long2ReferenceMaps.synchronize((Long2ReferenceMap)new Long2ReferenceOpenHashMap()) : new Long2ReferenceOpenHashMap<TrackedChunk>());
        this.directByChunk = new Long2ReferenceOpenHashMap[NearbyPlayers.TOTAL_MAP_TYPES];
        for (int i = 0; i < this.directByChunk.length; ++i) {
            this.directByChunk[i] = new Long2ReferenceOpenHashMap<ReferenceList<ServerPlayer>>();
        }
        this.world = world;
    }
    
    public void addPlayer(final ServerPlayer player) {
        final TrackedPlayer[] newTrackers = new TrackedPlayer[NearbyPlayers.TOTAL_MAP_TYPES];
        if (this.players.putIfAbsent(player, newTrackers) != null) {
            throw new IllegalStateException("Already have player " + String.valueOf(player));
        }
        final ChunkPos chunk = player.chunkPosition();
        for (int i = 0; i < NearbyPlayers.TOTAL_MAP_TYPES; ++i) {
            (newTrackers[i] = new TrackedPlayer(player, NearbyPlayers.MAP_TYPES[i])).add(chunk.x, chunk.z, 0);
        }
        this.tickPlayer(player);
    }
    
    public void removePlayer(final ServerPlayer player) {
        final TrackedPlayer[] players = this.players.remove(player);
        if (players == null) {
            return;
        }
        for (final TrackedPlayer tracker : players) {
            tracker.remove();
        }
    }
    
    public void clear() {
        if (this.players.isEmpty()) {
            return;
        }
        for (final ServerPlayer player : new ArrayList(this.players.keySet())) {
            this.removePlayer(player);
        }
    }
    
    public void tickPlayer(final ServerPlayer player) {
        final TrackedPlayer[] players = this.players.get(player);
        if (players == null) {
            throw new IllegalStateException("Don't have player " + String.valueOf(player));
        }
        final ChunkPos chunk = player.chunkPosition();
        players[NearbyMapType.GENERAL.ordinal()].update(chunk.x, chunk.z, NearbyPlayers.GENERAL_AREA_VIEW_DISTANCE);
        players[NearbyMapType.TICK_VIEW_DISTANCE.ordinal()].update(chunk.x, chunk.z, PlatformHooks.get().getTickViewDistance(player));
        players[NearbyMapType.VIEW_DISTANCE.ordinal()].update(chunk.x, chunk.z, PlatformHooks.get().getViewDistance(player));
        players[NearbyMapType.SPAWN_RANGE.ordinal()].update(chunk.x, chunk.z, 8);
    }
    
    public TrackedChunk getChunk(final ChunkPos pos) {
        return this.byChunk.get(pos.longKey);
    }
    
    public TrackedChunk getChunk(final BlockPos pos) {
        return this.byChunk.get(CoordinateUtils.getChunkKey(pos));
    }
    
    public TrackedChunk getChunk(final int chunkX, final int chunkZ) {
        return this.byChunk.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
    }
    
    public ReferenceList<ServerPlayer> getPlayers(final BlockPos pos, final NearbyMapType type) {
        return this.directByChunk[type.ordinal()].get(CoordinateUtils.getChunkKey(pos));
    }
    
    public ReferenceList<ServerPlayer> getPlayers(final ChunkPos pos, final NearbyMapType type) {
        return this.directByChunk[type.ordinal()].get(pos.longKey);
    }
    
    public ReferenceList<ServerPlayer> getPlayersByChunk(final int chunkX, final int chunkZ, final NearbyMapType type) {
        return this.directByChunk[type.ordinal()].get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
    }
    
    public ReferenceList<ServerPlayer> getPlayersByBlock(final int blockX, final int blockZ, final NearbyMapType type) {
        return this.directByChunk[type.ordinal()].get(CoordinateUtils.getChunkKey(blockX >> 4, blockZ >> 4));
    }
    
    static {
        MAP_TYPES = NearbyMapType.values();
        TOTAL_MAP_TYPES = NearbyPlayers.MAP_TYPES.length;
        GENERAL_AREA_VIEW_DISTANCE = MoonriseConstants.MAX_VIEW_DISTANCE + 1;
        GENERAL_AREA_VIEW_DISTANCE_BLOCKS = NearbyPlayers.GENERAL_AREA_VIEW_DISTANCE << 4;
    }
    
    public enum NearbyMapType permits NearbyPlayers$NearbyMapType$1
    {
        GENERAL, 
        GENERAL_SMALL, 
        GENERAL_REALLY_SMALL, 
        TICK_VIEW_DISTANCE, 
        VIEW_DISTANCE, 
        SPAWN_RANGE {
            @Override
            void addTo(final ServerPlayer player, final ServerLevel world, final int chunkX, final int chunkZ) {
                world.moonrise$addPlayerTickingRequest(chunkX, chunkZ);
            }
            
            @Override
            void removeFrom(final ServerPlayer player, final ServerLevel world, final int chunkX, final int chunkZ) {
                world.moonrise$removePlayerTickingRequest(chunkX, chunkZ);
            }
        };
        
        void addTo(final ServerPlayer player, final ServerLevel world, final int chunkX, final int chunkZ) {
        }
        
        void removeFrom(final ServerPlayer player, final ServerLevel world, final int chunkX, final int chunkZ) {
        }
    }
    
    public static final class TrackedChunk
    {
        private static final ServerPlayer[] EMPTY_PLAYERS_ARRAY;
        private final long chunkKey;
        private final NearbyPlayers nearbyPlayers;
        private final ReferenceList<ServerPlayer>[] players;
        private int nonEmptyLists;
        private long updateCount;
        
        public TrackedChunk(final long chunkKey, final NearbyPlayers nearbyPlayers) {
            this.players = new ReferenceList[NearbyPlayers.TOTAL_MAP_TYPES];
            this.chunkKey = chunkKey;
            this.nearbyPlayers = nearbyPlayers;
        }
        
        public boolean isEmpty() {
            return this.nonEmptyLists == 0;
        }
        
        public long getUpdateCount() {
            return this.updateCount;
        }
        
        public ReferenceList<ServerPlayer> getPlayers(final NearbyMapType type) {
            return this.players[type.ordinal()];
        }
        
        public void addPlayer(final ServerPlayer player, final NearbyMapType type) {
            ++this.updateCount;
            final int idx = type.ordinal();
            final ReferenceList<ServerPlayer> list = this.players[idx];
            if (list == null) {
                ++this.nonEmptyLists;
                final ReferenceList<ServerPlayer>[] players2 = this.players;
                final int n = idx;
                final ReferenceList<ServerPlayer> list2 = new ReferenceList<ServerPlayer>(TrackedChunk.EMPTY_PLAYERS_ARRAY);
                players2[n] = list2;
                final ReferenceList<ServerPlayer> players = list2;
                this.nearbyPlayers.directByChunk[idx].put(this.chunkKey, players);
                players.add(player);
                return;
            }
            if (!list.add(player)) {
                throw new IllegalStateException("Already contains player " + String.valueOf(player));
            }
        }
        
        public void removePlayer(final ServerPlayer player, final NearbyMapType type) {
            ++this.updateCount;
            final int idx = type.ordinal();
            final ReferenceList<ServerPlayer> list = this.players[idx];
            if (list == null) {
                throw new IllegalStateException("Does not contain player " + String.valueOf(player));
            }
            if (!list.remove(player)) {
                throw new IllegalStateException("Does not contain player " + String.valueOf(player));
            }
            if (list.size() == 0) {
                this.players[idx] = null;
                this.nearbyPlayers.directByChunk[idx].remove(this.chunkKey);
                --this.nonEmptyLists;
            }
        }
        
        static {
            EMPTY_PLAYERS_ARRAY = new ServerPlayer[0];
        }
    }
    
    private final class TrackedPlayer extends SingleUserAreaMap<ServerPlayer>
    {
        private final NearbyMapType type;
        
        public TrackedPlayer(final ServerPlayer player, final NearbyMapType type) {
            super(player);
            this.type = type;
        }
        
        @Override
        protected void addCallback(final ServerPlayer parameter, final int chunkX, final int chunkZ) {
            final long chunkKey = CoordinateUtils.getChunkKey(chunkX, chunkZ);
            final TrackedChunk chunk = NearbyPlayers.this.byChunk.get(chunkKey);
            final NearbyMapType type = this.type;
            if (chunk != null) {
                chunk.addPlayer(parameter, type);
                type.addTo(parameter, NearbyPlayers.this.world, chunkX, chunkZ);
            }
            else {
                final TrackedChunk created = new TrackedChunk(chunkKey, NearbyPlayers.this);
                NearbyPlayers.this.byChunk.put(chunkKey, created);
                created.addPlayer(parameter, type);
                type.addTo(parameter, NearbyPlayers.this.world, chunkX, chunkZ);
                NearbyPlayers.this.world.moonrise$requestChunkData(chunkKey).nearbyPlayers = created;
            }
        }
        
        @Override
        protected void removeCallback(final ServerPlayer parameter, final int chunkX, final int chunkZ) {
            final long chunkKey = CoordinateUtils.getChunkKey(chunkX, chunkZ);
            final TrackedChunk chunk = NearbyPlayers.this.byChunk.get(chunkKey);
            if (chunk == null) {
                throw new IllegalStateException("Chunk should exist at " + String.valueOf(new ChunkPos(chunkKey)));
            }
            final NearbyMapType type = this.type;
            chunk.removePlayer(parameter, type);
            type.removeFrom(parameter, NearbyPlayers.this.world, chunkX, chunkZ);
            if (chunk.isEmpty()) {
                NearbyPlayers.this.byChunk.remove(chunkKey);
                final ChunkData chunkData = NearbyPlayers.this.world.moonrise$releaseChunkData(chunkKey);
                if (chunkData != null) {
                    chunkData.nearbyPlayers = null;
                }
            }
        }
    }
}
