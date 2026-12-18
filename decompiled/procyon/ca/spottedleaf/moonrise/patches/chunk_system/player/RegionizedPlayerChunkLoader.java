// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.player;

import java.util.concurrent.TimeUnit;
import ca.spottedleaf.moonrise.patches.chunk_system.util.ParallelSearchRadiusIteration;
import net.minecraft.world.level.levelgen.BelowZeroRetrogen;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import java.util.function.Consumer;
import ca.spottedleaf.concurrentutil.util.Priority;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheCenterPacket;
import net.minecraft.network.protocol.game.ClientboundSetSimulationDistancePacket;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheRadiusPacket;
import net.minecraft.server.level.ChunkTrackingView;
import org.bukkit.entity.Player;
import io.papermc.paper.event.packet.PlayerChunkUnloadEvent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundForgetLevelChunkPacket;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.network.PlayerChunkSender;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import ca.spottedleaf.moonrise.common.misc.SingleUserAreaMap;
import it.unimi.dsi.fastutil.longs.LongHeapPriorityQueue;
import it.unimi.dsi.fastutil.longs.LongComparator;
import ca.spottedleaf.moonrise.common.misc.AllocatingRateLimiter;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager;
import java.util.ArrayDeque;
import java.util.concurrent.atomic.AtomicLong;
import ca.spottedleaf.moonrise.common.util.MoonriseConstants;
import com.google.gson.JsonObject;
import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import java.util.function.Function;
import java.lang.invoke.VarHandle;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import java.util.Iterator;
import java.util.Collection;
import java.util.ArrayList;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import net.minecraft.world.entity.Entity;
import ca.spottedleaf.moonrise.common.util.TickThread;
import net.minecraft.server.level.ServerPlayer;
import ca.spottedleaf.moonrise.patches.chunk_system.ticket.ChunkSystemTicketType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;

public final class RegionizedPlayerChunkLoader
{
    public static final TicketType PLAYER_TICKET;
    public static final TicketType PLAYER_TICKET_DELAYED;
    public static final int GENERATED_TICKET_LEVEL = 33;
    public static final int LOADED_TICKET_LEVEL;
    public static final int TICK_TICKET_LEVEL = 31;
    private final ServerLevel world;
    
    public static void setUnloadDelay(final long ticks) {
        RegionizedPlayerChunkLoader.PLAYER_TICKET_DELAYED.moonrise$setTimeout(Math.max(1L, ticks));
    }
    
    public static int getAPITickViewDistance(final ServerPlayer player) {
        final ServerLevel level = player.level();
        final PlayerChunkLoaderData data = player.moonrise$getChunkLoader();
        if (data == null) {
            return level.moonrise$getPlayerChunkLoader().getAPITickDistance();
        }
        return data.lastTickDistance;
    }
    
    public static int getAPIViewDistance(final ServerPlayer player) {
        final ServerLevel level = player.level();
        final PlayerChunkLoaderData data = player.moonrise$getChunkLoader();
        if (data == null) {
            return level.moonrise$getPlayerChunkLoader().getAPIViewDistance();
        }
        return data.lastLoadDistance - 1;
    }
    
    public static int getAPISendViewDistance(final ServerPlayer player) {
        final ServerLevel level = player.level();
        final PlayerChunkLoaderData data = player.moonrise$getChunkLoader();
        if (data == null) {
            return level.moonrise$getPlayerChunkLoader().getAPISendViewDistance();
        }
        return data.lastSendDistance;
    }
    
    public RegionizedPlayerChunkLoader(final ServerLevel world) {
        this.world = world;
    }
    
    public void addPlayer(final ServerPlayer player) {
        TickThread.ensureTickThread(player, "Cannot add player to player chunk loader async");
        if (!player.moonrise$isRealPlayer()) {
            return;
        }
        if (player.moonrise$getChunkLoader() != null) {
            throw new IllegalStateException("Player is already added to player chunk loader");
        }
        final PlayerChunkLoaderData loader = new PlayerChunkLoaderData(this.world, player);
        player.moonrise$setChunkLoader(loader);
        loader.add();
    }
    
    public void updatePlayer(final ServerPlayer player) {
        final PlayerChunkLoaderData loader = player.moonrise$getChunkLoader();
        if (loader != null) {
            loader.update();
            loader.world.moonrise$getNearbyPlayers().tickPlayer(player);
        }
    }
    
    public void removePlayer(final ServerPlayer player) {
        TickThread.ensureTickThread(player, "Cannot remove player from player chunk loader async");
        if (!player.moonrise$isRealPlayer()) {
            return;
        }
        final PlayerChunkLoaderData loader = player.moonrise$getChunkLoader();
        if (loader == null) {
            return;
        }
        loader.remove();
        player.moonrise$setChunkLoader(null);
    }
    
    public void setSendDistance(final int distance) {
        this.world.moonrise$getViewDistanceHolder().setSendViewDistance(distance);
    }
    
    public void setLoadDistance(final int distance) {
        this.world.moonrise$getViewDistanceHolder().setLoadViewDistance(distance);
    }
    
    public void setTickDistance(final int distance) {
        this.world.moonrise$getViewDistanceHolder().setTickViewDistance(distance);
    }
    
    public int getAPITickDistance() {
        final ViewDistances distances = this.world.moonrise$getViewDistanceHolder().getViewDistances();
        final int tickViewDistance = PlayerChunkLoaderData.getTickDistance(-1, distances.tickViewDistance, -1, distances.loadViewDistance);
        return tickViewDistance;
    }
    
    public int getAPIViewDistance() {
        final ViewDistances distances = this.world.moonrise$getViewDistanceHolder().getViewDistances();
        final int tickViewDistance = PlayerChunkLoaderData.getTickDistance(-1, distances.tickViewDistance, -1, distances.loadViewDistance);
        final int loadDistance = PlayerChunkLoaderData.getLoadViewDistance(tickViewDistance, -1, distances.loadViewDistance);
        return loadDistance - 1;
    }
    
    public int getAPISendViewDistance() {
        final ViewDistances distances = this.world.moonrise$getViewDistanceHolder().getViewDistances();
        final int tickViewDistance = PlayerChunkLoaderData.getTickDistance(-1, distances.tickViewDistance, -1, distances.loadViewDistance);
        final int loadDistance = PlayerChunkLoaderData.getLoadViewDistance(tickViewDistance, -1, distances.loadViewDistance);
        final int sendViewDistance = PlayerChunkLoaderData.getSendViewDistance(loadDistance, -1, -1, distances.sendViewDistance);
        return sendViewDistance;
    }
    
    public boolean isChunkSent(final ServerPlayer player, final int chunkX, final int chunkZ, final boolean borderOnly) {
        return borderOnly ? this.isChunkSentBorderOnly(player, chunkX, chunkZ) : this.isChunkSent(player, chunkX, chunkZ);
    }
    
    public boolean isChunkSent(final ServerPlayer player, final int chunkX, final int chunkZ) {
        final PlayerChunkLoaderData loader = player.moonrise$getChunkLoader();
        return loader != null && loader.sentChunks.contains(CoordinateUtils.getChunkKey(chunkX, chunkZ));
    }
    
    public boolean isChunkSentBorderOnly(final ServerPlayer player, final int chunkX, final int chunkZ) {
        final PlayerChunkLoaderData loader = player.moonrise$getChunkLoader();
        if (loader == null) {
            return false;
        }
        for (int dz = -1; dz <= 1; ++dz) {
            for (int dx = -1; dx <= 1; ++dx) {
                if (!loader.sentChunks.contains(CoordinateUtils.getChunkKey(dx + chunkX, dz + chunkZ))) {
                    return true;
                }
            }
        }
        return false;
    }
    
    public void tick() {
        TickThread.ensureTickThread("Cannot tick player chunk loader async");
        final long currTime = System.nanoTime();
        for (final ServerPlayer player : new ArrayList(this.world.players())) {
            final PlayerChunkLoaderData loader = player.moonrise$getChunkLoader();
            if (loader != null && !loader.removed) {
                if (loader.world != this.world) {
                    continue;
                }
                loader.update();
                loader.updateQueues(currTime);
            }
        }
    }
    
    static {
        PLAYER_TICKET = ChunkSystemTicketType.create("chunk_system:player_ticket", Long::compareTo, 0L, 14);
        PLAYER_TICKET_DELAYED = ChunkSystemTicketType.create("chunk_system:player_ticket_delayed", Long::compareTo, 1L, 14);
        LOADED_TICKET_LEVEL = ChunkTaskScheduler.getTicketLevel(ChunkStatus.EMPTY);
    }
    
    public static final class ViewDistanceHolder
    {
        private volatile ViewDistances viewDistances;
        private static final VarHandle VIEW_DISTANCES_HANDLE;
        
        public ViewDistanceHolder() {
            ViewDistanceHolder.VIEW_DISTANCES_HANDLE.setVolatile(this, new ViewDistances(-1, -1, -1));
        }
        
        public ViewDistances getViewDistances() {
            return ViewDistanceHolder.VIEW_DISTANCES_HANDLE.getVolatile(this);
        }
        
        public ViewDistances compareAndExchangeViewDistance(final ViewDistances expect, final ViewDistances update) {
            return ViewDistanceHolder.VIEW_DISTANCES_HANDLE.compareAndExchange(this, expect, update);
        }
        
        public void updateViewDistance(final Function<ViewDistances, ViewDistances> update) {
            int failures = 0;
            ViewDistances curr = this.getViewDistances();
            while (true) {
                for (int i = 0; i < failures; ++i) {
                    ConcurrentUtil.backoff();
                }
                if (curr == (curr = this.compareAndExchangeViewDistance(curr, update.apply(curr)))) {
                    break;
                }
                ++failures;
            }
        }
        
        public void setTickViewDistance(final int distance) {
            this.updateViewDistance(param -> param.setTickViewDistance(distance));
        }
        
        public void setLoadViewDistance(final int distance) {
            this.updateViewDistance(param -> param.setLoadViewDistance(distance));
        }
        
        public void setSendViewDistance(final int distance) {
            this.updateViewDistance(param -> param.setSendViewDistance(distance));
        }
        
        public JsonObject toJson() {
            return this.getViewDistances().toJson();
        }
        
        static {
            VIEW_DISTANCES_HANDLE = ConcurrentUtil.getVarHandle(ViewDistanceHolder.class, "viewDistances", ViewDistances.class);
        }
    }
    
    record ViewDistances(int tickViewDistance, int loadViewDistance, int sendViewDistance) {
        public ViewDistances setTickViewDistance(final int distance) {
            if (distance != -1 && (distance < 0 || distance > MoonriseConstants.MAX_VIEW_DISTANCE)) {
                throw new IllegalArgumentException(Integer.toString(distance));
            }
            return new ViewDistances(distance, this.loadViewDistance, this.sendViewDistance);
        }
        
        public ViewDistances setLoadViewDistance(final int distance) {
            if (distance != -1 && (distance < 3 || distance > MoonriseConstants.MAX_VIEW_DISTANCE + 1)) {
                throw new IllegalArgumentException(Integer.toString(distance));
            }
            return new ViewDistances(this.tickViewDistance, distance, this.sendViewDistance);
        }
        
        public ViewDistances setSendViewDistance(final int distance) {
            if (distance != -1 && (distance < 0 || distance > MoonriseConstants.MAX_VIEW_DISTANCE)) {
                throw new IllegalArgumentException(Integer.toString(distance));
            }
            return new ViewDistances(this.tickViewDistance, this.loadViewDistance, distance);
        }
        
        public JsonObject toJson() {
            final JsonObject ret = new JsonObject();
            ret.addProperty("tick-view-distance", this.tickViewDistance);
            ret.addProperty("load-view-distance", this.loadViewDistance);
            ret.addProperty("send-view-distance", this.sendViewDistance);
            return ret;
        }
    }
    
    public static final class PlayerChunkLoaderData
    {
        private static final AtomicLong ID_GENERATOR;
        private final long id;
        private final Long idBoxed;
        private static final long MAX_RATE = 10000L;
        private final ServerPlayer player;
        private final ServerLevel world;
        private int lastChunkX;
        private int lastChunkZ;
        private int lastSendDistance;
        private int lastLoadDistance;
        private int lastTickDistance;
        private int lastSentChunkCenterX;
        private int lastSentChunkCenterZ;
        private int lastSentChunkRadius;
        private int lastSentSimulationDistance;
        private boolean canGenerateChunks;
        private final ArrayDeque<ChunkHolderManager.TicketOperation<?, ?>> delayedTicketOps;
        private final LongOpenHashSet sentChunks;
        private static final byte CHUNK_TICKET_STAGE_NONE = 0;
        private static final byte CHUNK_TICKET_STAGE_LOADING = 1;
        private static final byte CHUNK_TICKET_STAGE_LOADED = 2;
        private static final byte CHUNK_TICKET_STAGE_GENERATING = 3;
        private static final byte CHUNK_TICKET_STAGE_GENERATED = 4;
        private static final byte CHUNK_TICKET_STAGE_TICK = 5;
        private static final int[] TICKET_STAGE_TO_LEVEL;
        private final Long2ByteOpenHashMap chunkTicketStage;
        private static final long ALLOCATION_GRANULARITY;
        private final AllocatingRateLimiter chunkSendLimiter;
        private final AllocatingRateLimiter chunkLoadTicketLimiter;
        private final AllocatingRateLimiter chunkGenerateTicketLimiter;
        private final LongComparator CLOSEST_MANHATTAN_DIST;
        private final LongHeapPriorityQueue sendQueue;
        private final LongHeapPriorityQueue tickingQueue;
        private final LongHeapPriorityQueue generatingQueue;
        private final LongHeapPriorityQueue genQueue;
        private final LongHeapPriorityQueue loadingQueue;
        private final LongHeapPriorityQueue loadQueue;
        private volatile boolean removed;
        private final SingleUserAreaMap<PlayerChunkLoaderData> broadcastMap;
        private final SingleUserAreaMap<PlayerChunkLoaderData> loadTicketCleanup;
        private final SingleUserAreaMap<PlayerChunkLoaderData> tickMap;
        
        public PlayerChunkLoaderData(final ServerLevel world, final ServerPlayer player) {
            this.id = PlayerChunkLoaderData.ID_GENERATOR.incrementAndGet();
            this.idBoxed = this.id;
            this.lastChunkX = Integer.MIN_VALUE;
            this.lastChunkZ = Integer.MIN_VALUE;
            this.lastSendDistance = Integer.MIN_VALUE;
            this.lastLoadDistance = Integer.MIN_VALUE;
            this.lastTickDistance = Integer.MIN_VALUE;
            this.lastSentChunkCenterX = Integer.MIN_VALUE;
            this.lastSentChunkCenterZ = Integer.MIN_VALUE;
            this.lastSentChunkRadius = Integer.MIN_VALUE;
            this.lastSentSimulationDistance = Integer.MIN_VALUE;
            this.canGenerateChunks = true;
            this.delayedTicketOps = new ArrayDeque<ChunkHolderManager.TicketOperation<?, ?>>();
            this.sentChunks = new LongOpenHashSet();
            (this.chunkTicketStage = new Long2ByteOpenHashMap()).defaultReturnValue((byte)0);
            this.chunkSendLimiter = new AllocatingRateLimiter(PlayerChunkLoaderData.ALLOCATION_GRANULARITY);
            this.chunkLoadTicketLimiter = new AllocatingRateLimiter(PlayerChunkLoaderData.ALLOCATION_GRANULARITY);
            this.chunkGenerateTicketLimiter = new AllocatingRateLimiter(PlayerChunkLoaderData.ALLOCATION_GRANULARITY);
            this.CLOSEST_MANHATTAN_DIST = ((c1, c2) -> {
                final int c1x = CoordinateUtils.getChunkX(c1);
                final int c1z = CoordinateUtils.getChunkZ(c1);
                final int c2x = CoordinateUtils.getChunkX(c2);
                final int c2z = CoordinateUtils.getChunkZ(c2);
                final int centerX = this.lastChunkX;
                final int centerZ = this.lastChunkZ;
                return Integer.compare(Math.abs(c1x - centerX) + Math.abs(c1z - centerZ), Math.abs(c2x - centerX) + Math.abs(c2z - centerZ));
            });
            this.sendQueue = new LongHeapPriorityQueue(this.CLOSEST_MANHATTAN_DIST);
            this.tickingQueue = new LongHeapPriorityQueue(this.CLOSEST_MANHATTAN_DIST);
            this.generatingQueue = new LongHeapPriorityQueue(this.CLOSEST_MANHATTAN_DIST);
            this.genQueue = new LongHeapPriorityQueue(this.CLOSEST_MANHATTAN_DIST);
            this.loadingQueue = new LongHeapPriorityQueue(this.CLOSEST_MANHATTAN_DIST);
            this.loadQueue = new LongHeapPriorityQueue(this.CLOSEST_MANHATTAN_DIST);
            this.broadcastMap = new SingleUserAreaMap<PlayerChunkLoaderData>(this) {
                @Override
                protected void addCallback(final PlayerChunkLoaderData parameter, final int chunkX, final int chunkZ) {
                }
                
                @Override
                protected void removeCallback(final PlayerChunkLoaderData parameter, final int chunkX, final int chunkZ) {
                    parameter.sendUnloadChunk(chunkX, chunkZ);
                }
            };
            this.loadTicketCleanup = new SingleUserAreaMap<PlayerChunkLoaderData>(this) {
                @Override
                protected void addCallback(final PlayerChunkLoaderData parameter, final int chunkX, final int chunkZ) {
                }
                
                @Override
                protected void removeCallback(final PlayerChunkLoaderData parameter, final int chunkX, final int chunkZ) {
                    final long chunk = CoordinateUtils.getChunkKey(chunkX, chunkZ);
                    final byte ticketStage = parameter.chunkTicketStage.remove(chunk);
                    final int level = PlayerChunkLoaderData.TICKET_STAGE_TO_LEVEL[ticketStage];
                    if (level > ChunkHolderManager.MAX_TICKET_LEVEL) {
                        return;
                    }
                    parameter.pushDelayedTicketOp(ChunkHolderManager.TicketOperation.addAndRemove(chunk, RegionizedPlayerChunkLoader.PLAYER_TICKET_DELAYED, level, parameter.idBoxed, RegionizedPlayerChunkLoader.PLAYER_TICKET, level, parameter.idBoxed));
                }
            };
            this.tickMap = new SingleUserAreaMap<PlayerChunkLoaderData>(this) {
                @Override
                protected void addCallback(final PlayerChunkLoaderData parameter, final int chunkX, final int chunkZ) {
                }
                
                @Override
                protected void removeCallback(final PlayerChunkLoaderData parameter, final int chunkX, final int chunkZ) {
                    final long chunk = CoordinateUtils.getChunkKey(chunkX, chunkZ);
                    if (!parameter.chunkTicketStage.replace(chunk, (byte)5, (byte)4)) {
                        return;
                    }
                    parameter.pushDelayedTicketOp(ChunkHolderManager.TicketOperation.addAndRemove(chunk, RegionizedPlayerChunkLoader.PLAYER_TICKET_DELAYED, 31, parameter.idBoxed, RegionizedPlayerChunkLoader.PLAYER_TICKET, 31, parameter.idBoxed));
                    parameter.pushDelayedTicketOp(ChunkHolderManager.TicketOperation.addOp(chunk, RegionizedPlayerChunkLoader.PLAYER_TICKET, 33, parameter.idBoxed));
                }
            };
            this.world = world;
            this.player = player;
        }
        
        private void flushDelayedTicketOps() {
            if (this.delayedTicketOps.isEmpty()) {
                return;
            }
            this.world.moonrise$getChunkTaskScheduler().chunkHolderManager.performTicketUpdates(this.delayedTicketOps);
            this.delayedTicketOps.clear();
        }
        
        private void pushDelayedTicketOp(final ChunkHolderManager.TicketOperation<?, ?> op) {
            this.delayedTicketOps.addLast(op);
        }
        
        private void sendChunk(final int chunkX, final int chunkZ) {
            if (this.sentChunks.add(CoordinateUtils.getChunkKey(chunkX, chunkZ))) {
                this.world.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkX, chunkZ).vanillaChunkHolder.moonrise$addReceivedChunk(this.player);
                final LevelChunk chunk = this.world.moonrise$getFullChunkIfLoaded(chunkX, chunkZ);
                PlatformHooks.get().onChunkWatch(this.world, chunk, this.player);
                PlayerChunkSender.sendChunk(this.player.connection, this.world, chunk);
                return;
            }
            throw new IllegalStateException();
        }
        
        private void sendUnloadChunk(final int chunkX, final int chunkZ) {
            if (!this.sentChunks.remove(CoordinateUtils.getChunkKey(chunkX, chunkZ))) {
                return;
            }
            this.sendUnloadChunkRaw(chunkX, chunkZ);
        }
        
        private void sendUnloadChunkRaw(final int chunkX, final int chunkZ) {
            PlatformHooks.get().onChunkUnWatch(this.world, new ChunkPos(chunkX, chunkZ), this.player);
            this.world.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkX, chunkZ).vanillaChunkHolder.moonrise$removeReceivedChunk(this.player);
            this.player.connection.send(new ClientboundForgetLevelChunkPacket(new ChunkPos(chunkX, chunkZ)));
            if (PlayerChunkUnloadEvent.getHandlerList().getRegisteredListeners().length > 0) {
                new PlayerChunkUnloadEvent(this.player.getBukkitEntity().getWorld().getChunkAt(new ChunkPos(chunkX, chunkZ).longKey), this.player.getBukkitEntity()).callEvent();
            }
        }
        
        private static boolean wantChunkLoaded(final int centerX, final int centerZ, final int chunkX, final int chunkZ, final int sendRadius) {
            return ChunkTrackingView.isWithinDistance(centerX, centerZ, sendRadius, chunkX, chunkZ, true);
        }
        
        private static int getClientViewDistance(final ServerPlayer player) {
            final Integer vd = player.requestedViewDistance();
            return (vd == null) ? -1 : Math.max(0, vd);
        }
        
        private static int getTickDistance(final int playerTickViewDistance, final int worldTickViewDistance, final int playerLoadViewDistance, final int worldLoadViewDistance) {
            return Math.min((playerTickViewDistance < 0) ? worldTickViewDistance : playerTickViewDistance, (playerLoadViewDistance < 0) ? (worldLoadViewDistance - 1) : (playerLoadViewDistance - 1));
        }
        
        private static int getLoadViewDistance(final int tickViewDistance, final int playerLoadViewDistance, final int worldLoadViewDistance) {
            return Math.max(tickViewDistance + 1, (playerLoadViewDistance < 0) ? worldLoadViewDistance : playerLoadViewDistance);
        }
        
        private static int getSendViewDistance(final int loadViewDistance, final int clientViewDistance, final int playerSendViewDistance, final int worldSendViewDistance) {
            return Math.min(loadViewDistance - 1, (playerSendViewDistance < 0) ? ((!PlatformHooks.get().configAutoConfigSendDistance() || clientViewDistance < 0) ? ((worldSendViewDistance < 0) ? (loadViewDistance - 1) : worldSendViewDistance) : (clientViewDistance + 1)) : playerSendViewDistance);
        }
        
        private Packet<?> updateClientChunkRadius(final int radius) {
            this.lastSentChunkRadius = radius;
            return new ClientboundSetChunkCacheRadiusPacket(radius);
        }
        
        private Packet<?> updateClientSimulationDistance(final int distance) {
            this.lastSentSimulationDistance = distance;
            return new ClientboundSetSimulationDistancePacket(distance);
        }
        
        private Packet<?> updateClientChunkCenter(final int chunkX, final int chunkZ) {
            this.lastSentChunkCenterX = chunkX;
            this.lastSentChunkCenterZ = chunkZ;
            return new ClientboundSetChunkCacheCenterPacket(chunkX, chunkZ);
        }
        
        private boolean canPlayerGenerateChunks() {
            return !this.player.isSpectator() || this.world.getGameRules().get(GameRules.SPECTATORS_GENERATE_CHUNKS);
        }
        
        private double getMaxChunkLoadRate() {
            final double configRate = PlatformHooks.get().configPlayerMaxLoadRate();
            return (configRate <= 0.0 || configRate > 10000.0) ? 10000.0 : Math.max(1.0, configRate);
        }
        
        private double getMaxChunkGenRate() {
            final double configRate = PlatformHooks.get().configPlayerMaxGenRate();
            return (configRate <= 0.0 || configRate > 10000.0) ? 10000.0 : Math.max(1.0, configRate);
        }
        
        private double getMaxChunkSendRate() {
            final double configRate = PlatformHooks.get().configPlayerMaxSendRate();
            return (configRate <= 0.0 || configRate > 10000.0) ? 10000.0 : Math.max(1.0, configRate);
        }
        
        private long getMaxChunkLoads() {
            final long radiusChunks = (2L * this.lastLoadDistance + 1L) * (2L * this.lastLoadDistance + 1L);
            long configLimit = PlatformHooks.get().configPlayerMaxConcurrentLoads();
            if (configLimit == 0L) {
                configLimit = Math.max(5L, radiusChunks / 5L);
            }
            else if (configLimit < 0L) {
                configLimit = 2147483647L;
            }
            configLimit -= this.loadingQueue.size();
            return configLimit;
        }
        
        private long getMaxChunkGenerates() {
            final long radiusChunks = (2L * this.lastLoadDistance + 1L) * (2L * this.lastLoadDistance + 1L);
            long configLimit = PlatformHooks.get().configPlayerMaxConcurrentGens();
            if (configLimit == 0L) {
                configLimit = Math.max(5L, radiusChunks / 5L);
            }
            else if (configLimit < 0L) {
                configLimit = 2147483647L;
            }
            configLimit -= this.generatingQueue.size();
            return configLimit;
        }
        
        private boolean wantChunkSent(final int chunkX, final int chunkZ) {
            final int dx = this.lastChunkX - chunkX;
            final int dz = this.lastChunkZ - chunkZ;
            return Math.max(Math.abs(dx), Math.abs(dz)) <= this.lastSendDistance + 1 && wantChunkLoaded(this.lastChunkX, this.lastChunkZ, chunkX, chunkZ, this.lastSendDistance);
        }
        
        private boolean wantChunkTicked(final int chunkX, final int chunkZ) {
            final int dx = this.lastChunkX - chunkX;
            final int dz = this.lastChunkZ - chunkZ;
            return Math.max(Math.abs(dx), Math.abs(dz)) <= this.lastTickDistance;
        }
        
        private boolean areNeighboursGenerated(final int chunkX, final int chunkZ, final int radius) {
            for (int dz = -radius; dz <= radius; ++dz) {
                for (int dx = -radius; dx <= radius; ++dx) {
                    if ((dx | dz) != 0x0) {
                        final long neighbour = CoordinateUtils.getChunkKey(dx + chunkX, dz + chunkZ);
                        final byte stage = this.chunkTicketStage.get(neighbour);
                        if (stage != 4 && stage != 5) {
                            return false;
                        }
                    }
                }
            }
            return true;
        }
        
        void updateQueues(final long time) {
            TickThread.ensureTickThread(this.player, "Cannot tick player chunk loader async");
            if (this.removed) {
                throw new IllegalStateException("Ticking removed player chunk loader");
            }
            final double loadRate = this.getMaxChunkLoadRate();
            final double genRate = this.getMaxChunkGenRate();
            final double sendRate = this.getMaxChunkSendRate();
            this.chunkLoadTicketLimiter.tickAllocation(time, loadRate, loadRate);
            this.chunkGenerateTicketLimiter.tickAllocation(time, genRate, genRate);
            this.chunkSendLimiter.tickAllocation(time, sendRate, sendRate);
            while (!this.loadingQueue.isEmpty()) {
                final long pendingLoadChunk = this.loadingQueue.firstLong();
                final int pendingChunkX = CoordinateUtils.getChunkX(pendingLoadChunk);
                final int pendingChunkZ = CoordinateUtils.getChunkZ(pendingLoadChunk);
                final ChunkAccess pending = this.world.moonrise$getAnyChunkIfLoaded(pendingChunkX, pendingChunkZ);
                if (pending == null) {
                    break;
                }
                this.loadingQueue.dequeueLong();
                final byte prev = this.chunkTicketStage.put(pendingLoadChunk, (byte)2);
                if (prev != 1) {
                    throw new IllegalStateException("Previous state should be 1, not " + prev);
                }
                if (!this.canGenerateChunks && !this.isLoadedChunkGeneratable(pending)) {
                    continue;
                }
                this.genQueue.enqueue(pendingLoadChunk);
            }
            final long maxLoads = Math.max(0L, Math.min(10000L, Math.min(this.loadQueue.size(), this.getMaxChunkLoads())));
            final int maxLoadsThisTick = (int)this.chunkLoadTicketLimiter.takeAllocation(time, loadRate, maxLoads);
            if (maxLoadsThisTick > 0) {
                final LongArrayList chunks = new LongArrayList(maxLoadsThisTick);
                for (int i = 0; i < maxLoadsThisTick; ++i) {
                    final long chunk = this.loadQueue.dequeueLong();
                    final byte prev2 = this.chunkTicketStage.put(chunk, (byte)1);
                    if (prev2 != 0) {
                        throw new IllegalStateException("Previous state should be 0, not " + prev2);
                    }
                    this.pushDelayedTicketOp(ChunkHolderManager.TicketOperation.addOp(chunk, RegionizedPlayerChunkLoader.PLAYER_TICKET, RegionizedPlayerChunkLoader.LOADED_TICKET_LEVEL, this.idBoxed));
                    chunks.add(chunk);
                    this.loadingQueue.enqueue(chunk);
                }
                this.flushDelayedTicketOps();
                this.world.moonrise$getChunkTaskScheduler().chunkHolderManager.processTicketUpdates();
                if (this.removed) {
                    return;
                }
                for (int i = 0; i < maxLoadsThisTick; ++i) {
                    final long queuedLoadChunk = chunks.getLong(i);
                    final int queuedChunkX = CoordinateUtils.getChunkX(queuedLoadChunk);
                    final int queuedChunkZ = CoordinateUtils.getChunkZ(queuedLoadChunk);
                    this.world.moonrise$getChunkTaskScheduler().scheduleChunkLoad(queuedChunkX, queuedChunkZ, ChunkStatus.EMPTY, false, Priority.NORMAL, null);
                    if (this.removed) {
                        return;
                    }
                }
            }
            while (!this.generatingQueue.isEmpty()) {
                final long pendingGenChunk = this.generatingQueue.firstLong();
                final int pendingChunkX2 = CoordinateUtils.getChunkX(pendingGenChunk);
                final int pendingChunkZ2 = CoordinateUtils.getChunkZ(pendingGenChunk);
                final LevelChunk pending2 = this.world.moonrise$getFullChunkIfLoaded(pendingChunkX2, pendingChunkZ2);
                if (pending2 == null) {
                    break;
                }
                this.generatingQueue.dequeueLong();
                final byte prev3 = this.chunkTicketStage.put(pendingGenChunk, (byte)4);
                if (prev3 != 3) {
                    throw new IllegalStateException("Previous state should be 3, not " + prev3);
                }
                if (this.wantChunkSent(pendingChunkX2, pendingChunkZ2)) {
                    this.sendQueue.enqueue(pendingGenChunk);
                }
                if (!this.wantChunkTicked(pendingChunkX2, pendingChunkZ2)) {
                    continue;
                }
                this.tickingQueue.enqueue(pendingGenChunk);
            }
            final long maxGens = Math.max(0L, Math.min(10000L, Math.min(this.genQueue.size(), this.getMaxChunkGenerates())));
            final long maxGensThisTick = this.chunkGenerateTicketLimiter.previewAllocation(time, genRate, maxGens);
            long ratedGensThisTick = 0L;
            while (!this.genQueue.isEmpty()) {
                final long chunkKey = this.genQueue.firstLong();
                final int chunkX = CoordinateUtils.getChunkX(chunkKey);
                final int chunkZ = CoordinateUtils.getChunkZ(chunkKey);
                final ChunkAccess chunk2 = this.world.moonrise$getAnyChunkIfLoaded(chunkX, chunkZ);
                if (chunk2.getPersistedStatus() != ChunkStatus.FULL) {
                    if (ratedGensThisTick + 1L > maxGensThisTick) {
                        break;
                    }
                    ++ratedGensThisTick;
                }
                this.genQueue.dequeueLong();
                final byte prev4 = this.chunkTicketStage.put(chunkKey, (byte)3);
                if (prev4 != 2) {
                    throw new IllegalStateException("Previous state should be 2, not " + prev4);
                }
                this.pushDelayedTicketOp(ChunkHolderManager.TicketOperation.addAndRemove(chunkKey, RegionizedPlayerChunkLoader.PLAYER_TICKET, 33, this.idBoxed, RegionizedPlayerChunkLoader.PLAYER_TICKET, RegionizedPlayerChunkLoader.LOADED_TICKET_LEVEL, this.idBoxed));
                this.generatingQueue.enqueue(chunkKey);
            }
            this.chunkGenerateTicketLimiter.takeAllocation(time, genRate, ratedGensThisTick);
            while (!this.tickingQueue.isEmpty()) {
                final long pendingTicking = this.tickingQueue.firstLong();
                final int pendingChunkX3 = CoordinateUtils.getChunkX(pendingTicking);
                final int pendingChunkZ3 = CoordinateUtils.getChunkZ(pendingTicking);
                if (!this.areNeighboursGenerated(pendingChunkX3, pendingChunkZ3, 2)) {
                    break;
                }
                this.tickingQueue.dequeueLong();
                this.pushDelayedTicketOp(ChunkHolderManager.TicketOperation.addAndRemove(pendingTicking, RegionizedPlayerChunkLoader.PLAYER_TICKET, 31, this.idBoxed, RegionizedPlayerChunkLoader.PLAYER_TICKET, 33, this.idBoxed));
                final byte prev5 = this.chunkTicketStage.put(pendingTicking, (byte)5);
                if (prev5 != 4) {
                    throw new IllegalStateException("Previous state should be 4, not " + prev5);
                }
            }
            final long maxSends = Math.max(0L, Math.min(10000L, 2147483647L));
            for (int maxSendsThisTick = Math.min((int)this.chunkSendLimiter.takeAllocation(time, sendRate, maxSends), this.sendQueue.size()), j = 0; j < maxSendsThisTick; ++j) {
                final long pendingSend = this.sendQueue.firstLong();
                final int pendingSendX = CoordinateUtils.getChunkX(pendingSend);
                final int pendingSendZ = CoordinateUtils.getChunkZ(pendingSend);
                final LevelChunk chunk3 = this.world.moonrise$getFullChunkIfLoaded(pendingSendX, pendingSendZ);
                if (!this.areNeighboursGenerated(pendingSendX, pendingSendZ, 1)) {
                    break;
                }
                if (!TickThread.isTickThreadFor(this.world, pendingSendX, pendingSendZ)) {
                    break;
                }
                if (!chunk3.moonrise$isPostProcessingDone()) {
                    chunk3.postProcessGeneration(this.world);
                    if (this.removed || this.sendQueue.isEmpty() || this.sendQueue.firstLong() != pendingSend) {
                        return;
                    }
                }
                this.sendQueue.dequeueLong();
                this.sendChunk(pendingSendX, pendingSendZ);
                if (this.removed) {
                    return;
                }
            }
            this.flushDelayedTicketOps();
        }
        
        void add() {
            TickThread.ensureTickThread(this.player, "Cannot add player asynchronously");
            if (this.removed) {
                throw new IllegalStateException("Adding removed player chunk loader");
            }
            final ViewDistances playerDistances = this.player.moonrise$getViewDistanceHolder().getViewDistances();
            final ViewDistances worldDistances = this.world.moonrise$getViewDistanceHolder().getViewDistances();
            final int chunkX = this.player.chunkPosition().x;
            final int chunkZ = this.player.chunkPosition().z;
            final int tickViewDistance = getTickDistance(playerDistances.tickViewDistance, worldDistances.tickViewDistance, playerDistances.loadViewDistance, worldDistances.loadViewDistance);
            final int loadViewDistance = getLoadViewDistance(tickViewDistance, playerDistances.loadViewDistance, worldDistances.loadViewDistance);
            final int clientViewDistance = getClientViewDistance(this.player);
            final int sendViewDistance = getSendViewDistance(loadViewDistance, clientViewDistance, playerDistances.sendViewDistance, worldDistances.sendViewDistance);
            this.player.connection.send(this.updateClientChunkRadius(sendViewDistance));
            this.player.connection.send(this.updateClientSimulationDistance(tickViewDistance));
            this.broadcastMap.add(chunkX, chunkZ, sendViewDistance + 1);
            this.loadTicketCleanup.add(chunkX, chunkZ, loadViewDistance + 1);
            this.tickMap.add(chunkX, chunkZ, tickViewDistance);
            this.player.connection.send(this.updateClientChunkCenter(chunkX, chunkZ));
            final long time = System.nanoTime();
            this.chunkLoadTicketLimiter.reset(time);
            this.chunkGenerateTicketLimiter.reset(time);
            this.chunkSendLimiter.reset(time);
            this.update();
        }
        
        private boolean isLoadedChunkGeneratable(final int chunkX, final int chunkZ) {
            return this.isLoadedChunkGeneratable(this.world.moonrise$getAnyChunkIfLoaded(chunkX, chunkZ));
        }
        
        private boolean isLoadedChunkGeneratable(final ChunkAccess chunkAccess) {
            final BelowZeroRetrogen belowZeroRetrogen;
            return chunkAccess != null && (chunkAccess.getPersistedStatus() == ChunkStatus.FULL || ((belowZeroRetrogen = chunkAccess.getBelowZeroRetrogen()) != null && belowZeroRetrogen.targetStatus().isOrAfter(ChunkStatus.SPAWN)));
        }
        
        void update() {
            TickThread.ensureTickThread(this.player, "Cannot update player asynchronously");
            if (this.removed) {
                throw new IllegalStateException("Updating removed player chunk loader");
            }
            final ViewDistances playerDistances = this.player.moonrise$getViewDistanceHolder().getViewDistances();
            final ViewDistances worldDistances = this.world.moonrise$getViewDistanceHolder().getViewDistances();
            final int tickViewDistance = getTickDistance(playerDistances.tickViewDistance, worldDistances.tickViewDistance, playerDistances.loadViewDistance, worldDistances.loadViewDistance);
            final int loadViewDistance = getLoadViewDistance(tickViewDistance, playerDistances.loadViewDistance, worldDistances.loadViewDistance);
            final int clientViewDistance = getClientViewDistance(this.player);
            final int sendViewDistance = getSendViewDistance(loadViewDistance, clientViewDistance, playerDistances.sendViewDistance, worldDistances.sendViewDistance);
            final ChunkPos playerPos = this.player.chunkPosition();
            final boolean canGenerateChunks = this.canPlayerGenerateChunks();
            final int currentChunkX = playerPos.x;
            final int currentChunkZ = playerPos.z;
            final int prevChunkX = this.lastChunkX;
            final int prevChunkZ = this.lastChunkZ;
            if (sendViewDistance == this.lastSendDistance && loadViewDistance == this.lastLoadDistance && tickViewDistance == this.lastTickDistance && prevChunkX == currentChunkX && prevChunkZ == currentChunkZ && this.canGenerateChunks == canGenerateChunks) {
                return;
            }
            this.broadcastMap.update(currentChunkX, currentChunkZ, sendViewDistance + 1);
            this.loadTicketCleanup.update(currentChunkX, currentChunkZ, loadViewDistance + 1);
            this.tickMap.update(currentChunkX, currentChunkZ, tickViewDistance);
            if (sendViewDistance > loadViewDistance || tickViewDistance > loadViewDistance) {
                throw new IllegalStateException();
            }
            if (this.lastSentChunkRadius != sendViewDistance) {
                this.player.connection.send(this.updateClientChunkRadius(sendViewDistance));
            }
            if (this.lastSentSimulationDistance != tickViewDistance) {
                this.player.connection.send(this.updateClientSimulationDistance(tickViewDistance));
            }
            this.sendQueue.clear();
            this.tickingQueue.clear();
            this.generatingQueue.clear();
            this.genQueue.clear();
            this.loadingQueue.clear();
            this.loadQueue.clear();
            this.lastChunkX = currentChunkX;
            this.lastChunkZ = currentChunkZ;
            this.lastSendDistance = sendViewDistance;
            this.lastLoadDistance = loadViewDistance;
            this.lastTickDistance = tickViewDistance;
            this.canGenerateChunks = canGenerateChunks;
            final long[] searchIteration;
            final long[] toIterate = searchIteration = ParallelSearchRadiusIteration.getSearchIteration(loadViewDistance + 1);
            for (final long deltaChunk : searchIteration) {
                final int dx = CoordinateUtils.getChunkX(deltaChunk);
                final int dz = CoordinateUtils.getChunkZ(deltaChunk);
                final int chunkX = dx + currentChunkX;
                final int chunkZ = dz + currentChunkZ;
                final long chunk = CoordinateUtils.getChunkKey(chunkX, chunkZ);
                final int squareDistance = Math.max(Math.abs(dx), Math.abs(dz));
                final int manhattanDistance = Math.abs(dx) + Math.abs(dz);
                final boolean sendChunk = squareDistance <= sendViewDistance + 1 && wantChunkLoaded(currentChunkX, currentChunkZ, chunkX, chunkZ, sendViewDistance);
                final boolean sentChunk = sendChunk ? this.sentChunks.contains(chunk) : this.sentChunks.remove(chunk);
                if (!sendChunk && sentChunk) {
                    this.sendUnloadChunkRaw(chunkX, chunkZ);
                }
                final byte stage = this.chunkTicketStage.get(chunk);
                switch (stage) {
                    case 0: {
                        this.loadQueue.enqueue(chunk);
                        break;
                    }
                    case 1: {
                        this.loadingQueue.enqueue(chunk);
                        break;
                    }
                    case 2: {
                        if (canGenerateChunks || this.isLoadedChunkGeneratable(chunkX, chunkZ)) {
                            this.genQueue.enqueue(chunk);
                            break;
                        }
                        break;
                    }
                    case 3: {
                        this.generatingQueue.enqueue(chunk);
                        break;
                    }
                    case 4: {
                        if (sendChunk && !sentChunk) {
                            this.sendQueue.enqueue(chunk);
                        }
                        if (squareDistance <= tickViewDistance) {
                            this.tickingQueue.enqueue(chunk);
                            break;
                        }
                        break;
                    }
                    case 5: {
                        if (sendChunk && !sentChunk) {
                            this.sendQueue.enqueue(chunk);
                            break;
                        }
                        break;
                    }
                    default: {
                        throw new IllegalStateException("Unknown stage: " + stage);
                    }
                }
            }
            if (this.lastSentChunkCenterX != currentChunkX || this.lastSentChunkCenterZ != currentChunkZ) {
                this.player.connection.send(this.updateClientChunkCenter(currentChunkX, currentChunkZ));
            }
            this.flushDelayedTicketOps();
        }
        
        void remove() {
            TickThread.ensureTickThread(this.player, "Cannot add player asynchronously");
            if (this.removed) {
                throw new IllegalStateException("Removing removed player chunk loader");
            }
            this.removed = true;
            this.broadcastMap.remove();
            this.loadTicketCleanup.remove();
            this.tickMap.remove();
            this.sendQueue.clear();
            this.tickingQueue.clear();
            this.generatingQueue.clear();
            this.genQueue.clear();
            this.loadingQueue.clear();
            this.loadQueue.clear();
            this.flushDelayedTicketOps();
        }
        
        public LongOpenHashSet getSentChunksRaw() {
            return this.sentChunks;
        }
        
        static {
            ID_GENERATOR = new AtomicLong();
            TICKET_STAGE_TO_LEVEL = new int[] { ChunkHolderManager.MAX_TICKET_LEVEL + 1, RegionizedPlayerChunkLoader.LOADED_TICKET_LEVEL, RegionizedPlayerChunkLoader.LOADED_TICKET_LEVEL, 33, 33, 31 };
            ALLOCATION_GRANULARITY = TimeUnit.SECONDS.toNanos(1L);
        }
    }
}
