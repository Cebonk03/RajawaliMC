/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.network;

import com.google.common.collect.Comparators;
import com.mojang.logging.LogUtils;
import com.universeprojects.config.UniverseConfig;
import io.papermc.paper.event.packet.PlayerChunkLoadEvent;
import io.papermc.paper.event.packet.PlayerChunkUnloadEvent;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.SharedConstants;
import net.minecraft.network.protocol.game.ClientboundChunkBatchFinishedPacket;
import net.minecraft.network.protocol.game.ClientboundChunkBatchStartPacket;
import net.minecraft.network.protocol.game.ClientboundForgetLevelChunkPacket;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import org.bukkit.craftbukkit.CraftChunk;
import org.slf4j.Logger;

public class PlayerChunkSender {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final float MIN_CHUNKS_PER_TICK = 0.01f;
    public static final float MAX_CHUNKS_PER_TICK = 64.0f;
    private static final float START_CHUNKS_PER_TICK = 9.0f;
    private static final int MAX_UNACKNOWLEDGED_BATCHES = 10;
    private final LongSet pendingChunks = new LongOpenHashSet();
    private final boolean memoryConnection;
    private float desiredChunksPerTick = 9.0f;
    private float batchQuota;
    private int unacknowledgedBatches;
    private int maxUnacknowledgedBatches = 1;
    private static transient /* synthetic */ String yWaooLsGVP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PlayerChunkSender(boolean memoryConnection) {
        this.memoryConnection = memoryConnection;
    }

    public void markChunkPendingToSend(LevelChunk chunk) {
        this.pendingChunks.add(chunk.getPos().toLong());
    }

    public void dropChunk(ServerPlayer player, ChunkPos chunkPos) {
        if (!this.pendingChunks.remove(chunkPos.toLong()) && player.isAlive()) {
            player.connection.send(new ClientboundForgetLevelChunkPacket(chunkPos));
            if (PlayerChunkUnloadEvent.getHandlerList().getRegisteredListeners().length > 0) {
                new PlayerChunkUnloadEvent(player.getBukkitEntity().getWorld().getChunkAt(chunkPos.longKey), player.getBukkitEntity()).callEvent();
            }
        }
    }

    public void sendNextChunks(ServerPlayer player) {
        if (this.unacknowledgedBatches < this.maxUnacknowledgedBatches) {
            float max = Math.max(1.0f, this.desiredChunksPerTick);
            this.batchQuota = Math.min(this.batchQuota + this.desiredChunksPerTick, max);
            if (!(this.batchQuota < 1.0f) && !this.pendingChunks.isEmpty()) {
                ServerLevel serverLevel = player.level();
                ChunkMap chunkMap = serverLevel.getChunkSource().chunkMap;
                List<LevelChunk> list = this.collectChunksToSend(chunkMap, player.chunkPosition());
                if (!list.isEmpty()) {
                    ServerGamePacketListenerImpl serverGamePacketListenerImpl = player.connection;
                    ++this.unacknowledgedBatches;
                    serverGamePacketListenerImpl.send(ClientboundChunkBatchStartPacket.INSTANCE);
                    for (LevelChunk levelChunk : list) {
                        PlayerChunkSender.sendChunk(serverGamePacketListenerImpl, serverLevel, levelChunk);
                    }
                    serverGamePacketListenerImpl.send(new ClientboundChunkBatchFinishedPacket(list.size()));
                    this.batchQuota -= (float)list.size();
                }
            }
        }
    }

    public static void sendChunk(ServerGamePacketListenerImpl packetListener, ServerLevel level, LevelChunk chunk) {
        boolean shouldModify = level.chunkPacketBlockController.shouldModify(packetListener.player, chunk);
        if (UniverseConfig.enableAsynchronousChunkSending) {
            BlockEntity[] blockEntities = chunk.blockEntities.values().toArray(new BlockEntity[0]);
            HashMap<Heightmap.Types, long[]> heightmaps = new HashMap<Heightmap.Types, long[]>();
            for (Map.Entry<Heightmap.Types, Heightmap> entry : chunk.getHeightmaps()) {
                if (!entry.getKey().sendToClient()) continue;
                heightmaps.put(entry.getKey(), entry.getValue().getRawData());
            }
            Thread.ofVirtual().name("universe-chunk-sender-thread").start(() -> packetListener.send(new ClientboundLevelChunkWithLightPacket(chunk, level.getLightEngine(), null, null, shouldModify, blockEntities, heightmaps)));
        } else {
            packetListener.send(new ClientboundLevelChunkWithLightPacket(chunk, level.getLightEngine(), null, null, shouldModify));
        }
        if (PlayerChunkLoadEvent.getHandlerList().getRegisteredListeners().length > 0) {
            new PlayerChunkLoadEvent(new CraftChunk(chunk), packetListener.getPlayer().getBukkitEntity()).callEvent();
        }
        ChunkPos pos = chunk.getPos();
        if (SharedConstants.DEBUG_VERBOSE_SERVER_EVENTS) {
            LOGGER.debug("SEN {}", (Object)pos);
        }
        level.debugSynchronizers().startTrackingChunk(packetListener.player, chunk.getPos());
    }

    private List<LevelChunk> collectChunksToSend(ChunkMap chunkMap, ChunkPos chunkPos) {
        int floor = Mth.floor(this.batchQuota);
        List<LevelChunk> list = !this.memoryConnection && this.pendingChunks.size() > floor ? this.pendingChunks.stream().collect(Comparators.least(floor, Comparator.comparingInt(chunkPos::distanceSquared))).stream().mapToLong(Long::longValue).mapToObj(chunkMap::getChunkToSend).filter(Objects::nonNull).toList() : this.pendingChunks.longStream().mapToObj(chunkMap::getChunkToSend).filter(Objects::nonNull).sorted(Comparator.comparingInt(levelChunk1 -> chunkPos.distanceSquared(levelChunk1.getPos()))).toList();
        for (LevelChunk levelChunk : list) {
            this.pendingChunks.remove(levelChunk.getPos().toLong());
        }
        return list;
    }

    public void onChunkBatchReceivedByClient(float desiredBatchSize) {
        --this.unacknowledgedBatches;
        float f = this.desiredChunksPerTick = Double.isNaN(desiredBatchSize) ? 0.01f : Mth.clamp(desiredBatchSize, 0.01f, 64.0f);
        if (this.unacknowledgedBatches == 0) {
            this.batchQuota = 1.0f;
        }
        this.maxUnacknowledgedBatches = 10;
    }

    public boolean isPending(long chunkPos) {
        return this.pendingChunks.contains(chunkPos);
    }
}

