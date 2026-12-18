/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.common.misc;

import ca.spottedleaf.moonrise.common.PlatformHooks;
import ca.spottedleaf.moonrise.common.list.ReferenceList;
import ca.spottedleaf.moonrise.common.misc.SingleUserAreaMap;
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
    private static final NearbyMapType[] MAP_TYPES = NearbyMapType.values();
    public static final int TOTAL_MAP_TYPES = MAP_TYPES.length;
    private static final int GENERAL_AREA_VIEW_DISTANCE = MoonriseConstants.MAX_VIEW_DISTANCE + 1;
    private static final int GENERAL_SMALL_VIEW_DISTANCE = 10;
    private static final int GENERAL_REALLY_SMALL_VIEW_DISTANCE = 3;
    public static final int GENERAL_AREA_VIEW_DISTANCE_BLOCKS = GENERAL_AREA_VIEW_DISTANCE << 4;
    public static final int GENERAL_SMALL_AREA_VIEW_DISTANCE_BLOCKS = 160;
    public static final int GENERAL_REALLY_SMALL_AREA_VIEW_DISTANCE_BLOCKS = 48;
    private final ServerLevel world;
    private final Reference2ReferenceOpenHashMap<ServerPlayer, TrackedPlayer[]> players = new Reference2ReferenceOpenHashMap();
    private final Long2ReferenceMap<TrackedChunk> byChunk = UniverseConfig.enableAsynchronousTracker ? Long2ReferenceMaps.synchronize(new Long2ReferenceOpenHashMap()) : new Long2ReferenceOpenHashMap();
    private final Long2ReferenceOpenHashMap<ReferenceList<ServerPlayer>>[] directByChunk = new Long2ReferenceOpenHashMap[TOTAL_MAP_TYPES];
    private static transient /* synthetic */ String MzHkONADOP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public NearbyPlayers(ServerLevel world) {
        for (int i = 0; i < this.directByChunk.length; ++i) {
            this.directByChunk[i] = new Long2ReferenceOpenHashMap();
        }
        this.world = world;
    }

    public void addPlayer(ServerPlayer player) {
        TrackedPlayer[] newTrackers = new TrackedPlayer[TOTAL_MAP_TYPES];
        if (this.players.putIfAbsent(player, newTrackers) != null) {
            throw new IllegalStateException("Already have player " + String.valueOf(player));
        }
        ChunkPos chunk = player.chunkPosition();
        for (int i = 0; i < TOTAL_MAP_TYPES; ++i) {
            newTrackers[i] = new TrackedPlayer(player, MAP_TYPES[i]);
            newTrackers[i].add(chunk.x, chunk.z, 0);
        }
        this.tickPlayer(player);
    }

    public void removePlayer(ServerPlayer player) {
        TrackedPlayer[] players = this.players.remove(player);
        if (players == null) {
            return;
        }
        for (TrackedPlayer tracker : players) {
            tracker.remove();
        }
    }

    public void clear() {
        if (this.players.isEmpty()) {
            return;
        }
        for (ServerPlayer player : new ArrayList(this.players.keySet())) {
            this.removePlayer(player);
        }
    }

    public void tickPlayer(ServerPlayer player) {
        TrackedPlayer[] players = this.players.get(player);
        if (players == null) {
            throw new IllegalStateException("Don't have player " + String.valueOf(player));
        }
        ChunkPos chunk = player.chunkPosition();
        players[NearbyMapType.GENERAL.ordinal()].update(chunk.x, chunk.z, GENERAL_AREA_VIEW_DISTANCE);
        players[NearbyMapType.TICK_VIEW_DISTANCE.ordinal()].update(chunk.x, chunk.z, PlatformHooks.get().getTickViewDistance(player));
        players[NearbyMapType.VIEW_DISTANCE.ordinal()].update(chunk.x, chunk.z, PlatformHooks.get().getViewDistance(player));
        players[NearbyMapType.SPAWN_RANGE.ordinal()].update(chunk.x, chunk.z, 8);
    }

    public TrackedChunk getChunk(ChunkPos pos) {
        return (TrackedChunk)this.byChunk.get(pos.longKey);
    }

    public TrackedChunk getChunk(BlockPos pos) {
        return (TrackedChunk)this.byChunk.get(CoordinateUtils.getChunkKey(pos));
    }

    public TrackedChunk getChunk(int chunkX, int chunkZ) {
        return (TrackedChunk)this.byChunk.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
    }

    public ReferenceList<ServerPlayer> getPlayers(BlockPos pos, NearbyMapType type) {
        return this.directByChunk[type.ordinal()].get(CoordinateUtils.getChunkKey(pos));
    }

    public ReferenceList<ServerPlayer> getPlayers(ChunkPos pos, NearbyMapType type) {
        return this.directByChunk[type.ordinal()].get(pos.longKey);
    }

    public ReferenceList<ServerPlayer> getPlayersByChunk(int chunkX, int chunkZ, NearbyMapType type) {
        return this.directByChunk[type.ordinal()].get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
    }

    public ReferenceList<ServerPlayer> getPlayersByBlock(int blockX, int blockZ, NearbyMapType type) {
        return this.directByChunk[type.ordinal()].get(CoordinateUtils.getChunkKey(blockX >> 4, blockZ >> 4));
    }

    private final class TrackedPlayer
    extends SingleUserAreaMap<ServerPlayer> {
        private final NearbyMapType type;
        private static transient /* synthetic */ String ORVuDOeYfV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public TrackedPlayer(ServerPlayer player, NearbyMapType type) {
            super(player);
            this.type = type;
        }

        @Override
        protected void addCallback(ServerPlayer parameter, int chunkX, int chunkZ) {
            long chunkKey = CoordinateUtils.getChunkKey(chunkX, chunkZ);
            TrackedChunk chunk = (TrackedChunk)NearbyPlayers.this.byChunk.get(chunkKey);
            NearbyMapType type = this.type;
            if (chunk != null) {
                chunk.addPlayer(parameter, type);
                type.addTo(parameter, NearbyPlayers.this.world, chunkX, chunkZ);
            } else {
                TrackedChunk created = new TrackedChunk(chunkKey, NearbyPlayers.this);
                NearbyPlayers.this.byChunk.put(chunkKey, created);
                created.addPlayer(parameter, type);
                type.addTo(parameter, NearbyPlayers.this.world, chunkX, chunkZ);
                NearbyPlayers.this.world.moonrise$requestChunkData((long)chunkKey).nearbyPlayers = created;
            }
        }

        @Override
        protected void removeCallback(ServerPlayer parameter, int chunkX, int chunkZ) {
            long chunkKey = CoordinateUtils.getChunkKey(chunkX, chunkZ);
            TrackedChunk chunk = (TrackedChunk)NearbyPlayers.this.byChunk.get(chunkKey);
            if (chunk == null) {
                throw new IllegalStateException("Chunk should exist at " + String.valueOf(new ChunkPos(chunkKey)));
            }
            NearbyMapType type = this.type;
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

    public static enum NearbyMapType {
        GENERAL,
        GENERAL_SMALL,
        GENERAL_REALLY_SMALL,
        TICK_VIEW_DISTANCE,
        VIEW_DISTANCE,
        SPAWN_RANGE{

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
        private final ReferenceList<ServerPlayer>[] players = new ReferenceList[TOTAL_MAP_TYPES];
        private int nonEmptyLists;
        private long updateCount;
        private static transient /* synthetic */ String BeiMAuMJbo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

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

        public ReferenceList<ServerPlayer> getPlayers(NearbyMapType type) {
            return this.players[type.ordinal()];
        }

        public void addPlayer(ServerPlayer player, NearbyMapType type) {
            ++this.updateCount;
            int idx = type.ordinal();
            ReferenceList<ServerPlayer> list = this.players[idx];
            if (list == null) {
                ++this.nonEmptyLists;
                this.players[idx] = new ReferenceList<ServerPlayer>(EMPTY_PLAYERS_ARRAY);
                ReferenceList<ServerPlayer> players = this.players[idx];
                this.nearbyPlayers.directByChunk[idx].put(this.chunkKey, players);
                players.add(player);
                return;
            }
            if (!list.add(player)) {
                throw new IllegalStateException("Already contains player " + String.valueOf(player));
            }
        }

        public void removePlayer(ServerPlayer player, NearbyMapType type) {
            ++this.updateCount;
            int idx = type.ordinal();
            ReferenceList<ServerPlayer> list = this.players[idx];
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
    }
}

