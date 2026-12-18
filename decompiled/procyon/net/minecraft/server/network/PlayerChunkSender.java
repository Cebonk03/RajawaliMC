// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network;

import com.mojang.logging.LogUtils;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import java.util.function.Predicate;
import java.util.function.LongFunction;
import java.util.stream.Collector;
import com.google.common.collect.Comparators;
import java.util.function.ToIntFunction;
import java.util.Comparator;
import java.util.Objects;
import net.minecraft.util.Mth;
import net.minecraft.SharedConstants;
import org.bukkit.Chunk;
import org.bukkit.craftbukkit.CraftChunk;
import io.papermc.paper.event.packet.PlayerChunkLoadEvent;
import java.util.BitSet;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import java.util.Map;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.HashMap;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.universeprojects.config.UniverseConfig;
import java.util.Iterator;
import java.util.List;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.protocol.game.ClientboundChunkBatchFinishedPacket;
import net.minecraft.network.protocol.game.ClientboundChunkBatchStartPacket;
import org.bukkit.entity.Player;
import io.papermc.paper.event.packet.PlayerChunkUnloadEvent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundForgetLevelChunkPacket;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import org.slf4j.Logger;

public class PlayerChunkSender
{
    private static final Logger LOGGER;
    public static final float MIN_CHUNKS_PER_TICK = 0.01f;
    public static final float MAX_CHUNKS_PER_TICK = 64.0f;
    private static final float START_CHUNKS_PER_TICK = 9.0f;
    private static final int MAX_UNACKNOWLEDGED_BATCHES = 10;
    private final LongSet pendingChunks;
    private final boolean memoryConnection;
    private float desiredChunksPerTick;
    private float batchQuota;
    private int unacknowledgedBatches;
    private int maxUnacknowledgedBatches;
    
    public PlayerChunkSender(final boolean memoryConnection) {
        this.pendingChunks = new LongOpenHashSet();
        this.desiredChunksPerTick = 9.0f;
        this.maxUnacknowledgedBatches = 1;
        this.memoryConnection = memoryConnection;
    }
    
    public void markChunkPendingToSend(final LevelChunk chunk) {
        this.pendingChunks.add(chunk.getPos().toLong());
    }
    
    public void dropChunk(final ServerPlayer player, final ChunkPos chunkPos) {
        if (!this.pendingChunks.remove(chunkPos.toLong()) && player.isAlive()) {
            player.connection.send(new ClientboundForgetLevelChunkPacket(chunkPos));
            if (PlayerChunkUnloadEvent.getHandlerList().getRegisteredListeners().length > 0) {
                new PlayerChunkUnloadEvent(player.getBukkitEntity().getWorld().getChunkAt(chunkPos.longKey), player.getBukkitEntity()).callEvent();
            }
        }
    }
    
    public void sendNextChunks(final ServerPlayer player) {
        if (this.unacknowledgedBatches < this.maxUnacknowledgedBatches) {
            final float max = Math.max(1.0f, this.desiredChunksPerTick);
            this.batchQuota = Math.min(this.batchQuota + this.desiredChunksPerTick, max);
            if (this.batchQuota >= 1.0f && !this.pendingChunks.isEmpty()) {
                final ServerLevel serverLevel = player.level();
                final ChunkMap chunkMap = serverLevel.getChunkSource().chunkMap;
                final List<LevelChunk> list = this.collectChunksToSend(chunkMap, player.chunkPosition());
                if (!list.isEmpty()) {
                    final ServerGamePacketListenerImpl serverGamePacketListenerImpl = player.connection;
                    ++this.unacknowledgedBatches;
                    serverGamePacketListenerImpl.send(ClientboundChunkBatchStartPacket.INSTANCE);
                    for (final LevelChunk levelChunk : list) {
                        sendChunk(serverGamePacketListenerImpl, serverLevel, levelChunk);
                    }
                    serverGamePacketListenerImpl.send(new ClientboundChunkBatchFinishedPacket(list.size()));
                    this.batchQuota -= list.size();
                }
            }
        }
    }
    
    public static void sendChunk(final ServerGamePacketListenerImpl packetListener, final ServerLevel level, final LevelChunk chunk) {
        final boolean shouldModify = level.chunkPacketBlockController.shouldModify(packetListener.player, chunk);
        if (UniverseConfig.enableAsynchronousChunkSending) {
            final BlockEntity[] blockEntities = chunk.blockEntities.values().toArray(new BlockEntity[0]);
            final Map<Heightmap.Types, long[]> heightmaps = new HashMap<Heightmap.Types, long[]>();
            for (final Map.Entry<Heightmap.Types, Heightmap> entry : chunk.getHeightmaps()) {
                if (entry.getKey().sendToClient()) {
                    heightmaps.put(entry.getKey(), entry.getValue().getRawData());
                }
            }
            Thread.ofVirtual().name("universe-chunk-sender-thread").start(() -> packetListener.send(new ClientboundLevelChunkWithLightPacket(chunk, level.getLightEngine(), null, null, shouldModify, blockEntities, heightmaps)));
        }
        else {
            packetListener.send(new ClientboundLevelChunkWithLightPacket(chunk, level.getLightEngine(), null, null, shouldModify));
        }
        if (PlayerChunkLoadEvent.getHandlerList().getRegisteredListeners().length > 0) {
            new PlayerChunkLoadEvent(new CraftChunk(chunk), packetListener.getPlayer().getBukkitEntity()).callEvent();
        }
        final ChunkPos pos = chunk.getPos();
        if (SharedConstants.DEBUG_VERBOSE_SERVER_EVENTS) {
            PlayerChunkSender.LOGGER.debug("SEN {}", pos);
        }
        level.debugSynchronizers().startTrackingChunk(packetListener.player, chunk.getPos());
    }
    
    private List<LevelChunk> collectChunksToSend(final ChunkMap chunkMap, final ChunkPos chunkPos) {
        final int floor = Mth.floor(this.batchQuota);
        List<LevelChunk> list;
        if (!this.memoryConnection && this.pendingChunks.size() > floor) {
            final Stream<Long> stream = this.pendingChunks.stream();
            final int k = floor;
            Objects.requireNonNull(chunkPos);
            final LongStream mapToLong = stream.collect(Comparators.least(k, Comparator.comparingInt((ToIntFunction<? super Object>)chunkPos::distanceSquared))).stream().mapToLong(Long::longValue);
            Objects.requireNonNull(chunkMap);
            list = mapToLong.mapToObj((LongFunction<?>)chunkMap::getChunkToSend).filter((Predicate<? super LevelChunk>)Objects::nonNull).toList();
        }
        else {
            final LongStream longStream = this.pendingChunks.longStream();
            Objects.requireNonNull(chunkMap);
            list = longStream.mapToObj((LongFunction<?>)chunkMap::getChunkToSend).filter((Predicate<? super LevelChunk>)Objects::nonNull).sorted(Comparator.comparingInt(levelChunk1 -> chunkPos.distanceSquared(levelChunk1.getPos()))).toList();
        }
        for (final LevelChunk levelChunk : list) {
            this.pendingChunks.remove(levelChunk.getPos().toLong());
        }
        return list;
    }
    
    public void onChunkBatchReceivedByClient(final float desiredBatchSize) {
        --this.unacknowledgedBatches;
        this.desiredChunksPerTick = (Double.isNaN(desiredBatchSize) ? 0.01f : Mth.clamp(desiredBatchSize, 0.01f, 64.0f));
        if (this.unacknowledgedBatches == 0) {
            this.batchQuota = 1.0f;
        }
        this.maxUnacknowledgedBatches = 10;
    }
    
    public boolean isPending(final long chunkPos) {
        return this.pendingChunks.contains(chunkPos);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
